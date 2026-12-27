package br.com.callcenter.modulorh.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(DockerAvailableCondition.class)
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
class RecrutamentoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fluxo ATS: vaga -> candidato -> candidatura -> kanban/entrevista -> aprovação com admissão")
    void fluxoAtsBasico() throws Exception {
        String token = loginAdmin();
        String suf = UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));

        // Vaga
        String vagaPayload = """
                {
                  "titulo": "Operador Call Center %s",
                  "descricao": "Atendimento ativo",
                  "quantidadeVagas": 2,
                  "tipoContrato": "CLT",
                  "modalidade": "PRESENCIAL",
                  "status": "ABERTA"
                }
                """.formatted(suf);
        JsonNode vaga = lerJson(mockMvc.perform(post("/recrutamento/vagas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vagaPayload))
                .andExpect(status().isCreated()).andReturn());
        String vagaId = vaga.path("id").asText();

        // Candidato (CPF deve ser persistido cifrado; resposta mostra valor)
        String candidatoPayload = """
                {
                  "nome": "Candidato %s",
                  "cpf": "%s",
                  "email": "cand.%s@teste.local",
                  "telefone": "11999990000",
                  "cidade": "São Paulo",
                  "estado": "SP",
                  "fonte": "LINKEDIN",
                  "bancoTalentos": false,
                  "consentimentoLgpd": true
                }
                """.formatted(suf, cpf, suf);
        JsonNode candidato = lerJson(mockMvc.perform(post("/recrutamento/candidatos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidatoPayload))
                .andExpect(status().isCreated()).andReturn());
        String candidatoId = candidato.path("id").asText();
        assertThat(candidato.path("cpf").asText()).isEqualTo(cpf);
        assertThat(candidato.path("consentimentoLgpd").asBoolean()).isTrue();

        // Candidatura
        String candidaturaPayload = """
                {"vagaId":"%s","candidatoId":"%s","origem":"SITE","observacoes":"triagem inicial"}
                """.formatted(vagaId, candidatoId);
        JsonNode candidatura = lerJson(mockMvc.perform(post("/recrutamento/candidaturas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidaturaPayload))
                .andExpect(status().isCreated()).andReturn());
        String candidaturaId = candidatura.path("id").asText();
        assertThat(candidatura.path("status").asText()).isEqualTo("TRIAGEM");

        // Kanban
        JsonNode kanban = lerJson(mockMvc.perform(get("/recrutamento/candidaturas/kanban")
                        .param("vagaId", vagaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(kanban.path("TRIAGEM").toString()).contains(candidaturaId);

        // Mover etapa
        JsonNode movida = lerJson(mockMvc.perform(patch("/recrutamento/candidaturas/{id}/mover", candidaturaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ENTREVISTA\",\"etapaAtual\":\"ENTREVISTA\"}"))
                .andExpect(status().isOk()).andReturn());
        assertThat(movida.path("status").asText()).isEqualTo("ENTREVISTA");

        // Entrevista
        String entrevistaPayload = """
                {
                  "candidaturaId":"%s",
                  "dataHora":"2026-12-20T10:00:00",
                  "tipo":"ONLINE",
                  "local":"Meet",
                  "feedback":"Boa comunicação"
                }
                """.formatted(candidaturaId);
        JsonNode entrevista = lerJson(mockMvc.perform(post("/recrutamento/entrevistas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entrevistaPayload))
                .andExpect(status().isCreated()).andReturn());
        assertThat(entrevista.path("candidaturaId").asText()).isEqualTo(candidaturaId);

        // Indicadores / CSV
        JsonNode indicadores = lerJson(mockMvc.perform(get("/recrutamento/indicadores")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(indicadores.path("totalVagasAbertas").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(indicadores.path("totalCandidatos").asLong()).isGreaterThanOrEqualTo(1);

        MvcResult csv = mockMvc.perform(get("/recrutamento/candidatos/export/csv")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        String body = csv.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(csv.getResponse().getContentType()).contains("text/csv");
        assertThat(csv.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("attachment;").contains("candidatos.csv");
        assertThat(body).contains("id;nome;cpf;email;telefone;cidade;estado;fonte;bancoTalentos;consentimentoLgpd;anonimizadoEm");
        assertThat(body).contains("Candidato " + suf);
        assertThat(body).doesNotContain(cpf); // CSV mascara CPF

        // Paginação server-side (contrato HTTP)
        JsonNode paginado = lerJson(mockMvc.perform(get("/recrutamento/candidatos/paginado")
                        .param("q", "Candidato " + suf)
                        .param("page", "0")
                        .param("size", "1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(paginado.path("content").isArray()).isTrue();
        assertThat(paginado.path("content").size()).isEqualTo(1);
        assertThat(paginado.path("page").asInt()).isEqualTo(0);
        assertThat(paginado.path("size").asInt()).isEqualTo(1);
        assertThat(paginado.path("totalElements").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(paginado.path("totalPages").asInt()).isGreaterThanOrEqualTo(1);

        JsonNode vagasPaginado = lerJson(mockMvc.perform(get("/recrutamento/vagas/paginado")
                        .param("q", "Operador Call Center " + suf)
                        .param("page", "0")
                        .param("size", "5")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(vagasPaginado.path("content").toString()).contains(vagaId);
        assertThat(vagasPaginado.path("size").asInt()).isEqualTo(5);

        JsonNode candPaginado = lerJson(mockMvc.perform(get("/recrutamento/candidaturas/paginado")
                        .param("vagaId", vagaId)
                        .param("page", "0")
                        .param("size", "10")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(candPaginado.path("content").toString()).contains(candidaturaId);

        // Segurança básica
        mockMvc.perform(get("/recrutamento/candidatos/paginado"))
                .andExpect(status().isForbidden());
        String tokenFinanceiro = login("financeiro", "admin123");
        mockMvc.perform(get("/recrutamento/candidatos/paginado")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFinanceiro))
                .andExpect(status().isForbidden());

        // Cria funcionário e aprova candidatura gerando admissão
        String funcionarioCpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getLeastSignificantBits(), 100_000_000_000L));
        String funcionarioPayload = """
                {"nome":"Func Aprovado %s","cpf":"%s","email":"fa.%s@empresa.local","dataNascimento":"1995-01-01","dataAdmissao":"2026-12-20","cargo":"Operador","departamento":"Operação","salario":"2500.00"}
                """.formatted(suf, funcionarioCpf, suf);
        JsonNode funcionario = lerJson(mockMvc.perform(post("/rh/funcionarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(funcionarioPayload))
                .andExpect(status().isCreated()).andReturn());
        String funcionarioId = funcionario.path("id").asText();

        JsonNode aprovada = lerJson(mockMvc.perform(post("/recrutamento/candidaturas/{id}/aprovar", candidaturaId)
                        .param("funcionarioId", funcionarioId)
                        .param("dataAdmissao", "2026-12-20")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(aprovada.path("status").asText()).isEqualTo("APROVADA");
        assertThat(aprovada.path("funcionarioId").asText()).isEqualTo(funcionarioId);
        assertThat(aprovada.path("admissaoId").asText()).isNotBlank();
    }

    private String loginAdmin() throws Exception {
        return login("admin", "admin123");
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return lerJson(result).path("accessToken").asText();
    }

    @Test
    @DisplayName("M1 ATS: filtros, etapas, consentimento e curriculo")
    void filtrosEtapasConsentimentoCurriculo() throws Exception {
        String token = loginAdmin();
        String suf = UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));

        JsonNode vaga = lerJson(mockMvc.perform(post("/recrutamento/vagas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Vaga Filtro %s","descricao":"vaga teste","status":"ABERTA","quantidadeVagas":1,"etapasTemplate":"TRIAGEM,ENTREVISTA,OFERTA"}
                                """.formatted(suf)))
                .andExpect(status().isCreated()).andReturn());
        String vagaId = vaga.path("id").asText();
        assertThat(vaga.path("etapasTemplate").asText()).isEqualTo("TRIAGEM,ENTREVISTA,OFERTA");

        JsonNode candidato = lerJson(mockMvc.perform(post("/recrutamento/candidatos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cand Filtro %s","cpf":"%s","email":"f.%s@t.local","cidade":"Recife","estado":"PE","fonte":"INDICACAO","consentimentoLgpd":false}
                                """.formatted(suf, cpf, suf)))
                .andExpect(status().isCreated()).andReturn());
        String candidatoId = candidato.path("id").asText();
        assertThat(candidato.path("consentimentoLgpd").asBoolean()).isFalse();

        // filtros
        JsonNode filtrados = lerJson(mockMvc.perform(get("/recrutamento/candidatos")
                        .param("q", "Cand Filtro " + suf)
                        .param("cidade", "Recife")
                        .param("fonte", "INDICACAO")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(filtrados.toString()).contains(candidatoId);

        JsonNode vagasFiltradas = lerJson(mockMvc.perform(get("/recrutamento/vagas")
                        .param("q", "Filtro " + suf)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(vagasFiltradas.toString()).contains(vagaId);

        // consentimento
        JsonNode consentido = lerJson(mockMvc.perform(post("/recrutamento/candidatos/{id}/consentimento", candidatoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"consentimentoLgpd\":true,\"origem\":\"formulario_web\",\"versao\":\"v1\"}"))
                .andExpect(status().isOk()).andReturn());
        assertThat(consentido.path("consentimentoLgpd").asBoolean()).isTrue();
        assertThat(consentido.path("consentimentoOrigem").asText()).isEqualTo("formulario_web");
        assertThat(consentido.path("consentimentoVersao").asText()).isEqualTo("v1");
        assertThat(consentido.path("consentimentoEm").asText()).isNotBlank();

        // candidatura + etapas
        JsonNode candidatura = lerJson(mockMvc.perform(post("/recrutamento/candidaturas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vagaId\":\"%s\",\"candidatoId\":\"%s\",\"origem\":\"SITE\"}".formatted(vagaId, candidatoId)))
                .andExpect(status().isCreated()).andReturn());
        String candidaturaId = candidatura.path("id").asText();

        JsonNode etapas = lerJson(mockMvc.perform(get("/recrutamento/candidaturas/{id}/etapas", candidaturaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(etapas.isArray()).isTrue();
        assertThat(etapas.size()).isEqualTo(3); // template da vaga: TRIAGEM,ENTREVISTA,OFERTA
        String etapaId = etapas.get(0).path("id").asText();

        JsonNode etapaAtualizada = lerJson(mockMvc.perform(patch("/recrutamento/candidaturas/{id}/etapas/{etapaId}", candidaturaId, etapaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONCLUIDA\",\"resultado\":\"APROVADO\",\"observacoes\":\"ok\"}"))
                .andExpect(status().isOk()).andReturn());
        assertThat(etapaAtualizada.path("status").asText()).isEqualTo("CONCLUIDA");

        JsonNode novaEtapa = lerJson(mockMvc.perform(post("/recrutamento/candidaturas/{id}/etapas", candidaturaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"DINAMICA\",\"status\":\"PENDENTE\",\"observacoes\":\"extra\"}"))
                .andExpect(status().isCreated()).andReturn());
        assertThat(novaEtapa.path("nome").asText()).isEqualTo("DINAMICA");

        // evidencia consentimento
        org.springframework.mock.web.MockMultipartFile evidencia = new org.springframework.mock.web.MockMultipartFile(
                "arquivo", "consentimento.pdf", "application/pdf", "evidencia".getBytes(StandardCharsets.UTF_8));
        JsonNode comEvidencia = lerJson(mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/recrutamento/candidatos/{id}/consentimento/evidencia", candidatoId)
                        .file(evidencia)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(comEvidencia.path("consentimentoEvidenciaNome").asText()).isEqualTo("consentimento.pdf");
        assertThat(comEvidencia.path("consentimentoEvidenciaUrl").asText()).contains("consentimentos");

        // upload curriculo
        org.springframework.mock.web.MockMultipartFile arquivo = new org.springframework.mock.web.MockMultipartFile(
                "arquivo", "cv.pdf", "application/pdf", "pdf-fake".getBytes(StandardCharsets.UTF_8));
        JsonNode comCurriculo = lerJson(mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/recrutamento/candidatos/{id}/curriculo", candidatoId)
                        .file(arquivo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(comCurriculo.path("curriculoNome").asText()).isEqualTo("cv.pdf");
        assertThat(comCurriculo.path("curriculoUrl").asText()).contains("curriculos");
    }

    private JsonNode lerJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}


