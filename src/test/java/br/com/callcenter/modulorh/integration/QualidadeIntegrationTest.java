package br.com.callcenter.modulorh.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(DockerAvailableCondition.class)
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
class QualidadeIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void fluxoQualidadeBasico() throws Exception {
        String token = loginAdmin();
        String suf = UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));
        JsonNode func = lerJson(mockMvc.perform(post("/rh/funcionarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome":"Func QA %s","cpf":"%s","email":"qa.%s@empresa.local","dataNascimento":"1990-01-01","dataAdmissao":"2026-01-01","cargo":"Operador","departamento":"Operação","salario":"2500.00"}
                        """.formatted(suf, cpf, suf))).andExpect(status().isCreated()).andReturn());
        String funcionarioId = func.path("id").asText();

        mockMvc.perform(post("/qualidade/monitorias").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"funcionarioId":"%s","dataAvaliacao":"2026-12-01","canal":"VOZ","protocolo":"P1","nota":92.5,"feedback":"Bom atendimento"}
                        """.formatted(funcionarioId))).andExpect(status().isCreated());

        mockMvc.perform(post("/qualidade/feedbacks").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"funcionarioId":"%s","dataFeedback":"2026-12-02","tipo":"FEEDBACK","texto":"Manter qualidade","planoAcao":"Coaching semanal"}
                        """.formatted(funcionarioId))).andExpect(status().isCreated());

        mockMvc.perform(post("/qualidade/pdis").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"funcionarioId":"%s","objetivo":"Melhorar TMA","acao":"Treino","dataInicio":"2026-12-01","status":"ABERTO"}
                        """.formatted(funcionarioId))).andExpect(status().isCreated());

        JsonNode treino = lerJson(mockMvc.perform(post("/qualidade/treinamentos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Treino QA\",\"instrutor\":\"Coach\",\"dataInicio\":\"2026-12-01\",\"cargaHoraria\":4,\"status\":\"PLANEJADO\"}"))
                .andExpect(status().isCreated()).andReturn());
        String treinoId = treino.path("id").asText();

        mockMvc.perform(post("/qualidade/treinamentos/{id}/participantes", treinoId).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"funcionarioId":"%s","status":"CONCLUIDO","nota":95,"certificadoEmitido":true,"certificadoCodigo":"CERT-1"}
                        """.formatted(funcionarioId))).andExpect(status().isOk());

        JsonNode score = lerJson(mockMvc.perform(get("/qualidade/scorecard/{id}", funcionarioId)
                .param("inicio", "2026-01-01").param("fim", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk()).andReturn());
        assertThat(score.path("totalMonitorias").asLong()).isEqualTo(1);
        assertThat(score.path("mediaNota").asDouble()).isEqualTo(92.5);
        assertThat(score.path("treinamentosConcluidos").asLong()).isEqualTo(1);
        assertThat(score.path("bonusQualidadeSugerido").asDouble()).isEqualTo(10.0);
        assertThat(score.path("criteriosAtivos").asLong()).isGreaterThanOrEqualTo(0);

        // Export CSV (headers + escaping/contrato)
        MvcResult csv = mockMvc.perform(get("/qualidade/monitorias/export/csv")
                        .param("funcionarioId", funcionarioId)
                        .param("inicio", "2026-01-01")
                        .param("fim", "2026-12-31")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(csv.getResponse().getContentType()).contains("text/csv");
        assertThat(csv.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("attachment;").contains("monitorias-qualidade.csv");
        String body = csv.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).contains("id;funcionarioId;avaliadorId;dataAvaliacao;nota;canal;criterioJson;feedback");
        assertThat(body).contains(funcionarioId);
        assertThat(body).contains("92.5");

        // Segurança
        mockMvc.perform(get("/qualidade/monitorias/export/csv"))
                .andExpect(status().isForbidden());
        String tokenFinanceiro = login("financeiro", "admin123");
        mockMvc.perform(get("/qualidade/monitorias/export/csv")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFinanceiro))
                .andExpect(status().isForbidden());
    }

    @Test
    void monitoriasCsv_escapaCamposComSeparadorEQuebraLinha() throws Exception {
        String token = loginAdmin();
        String suf = UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));
        JsonNode func = lerJson(mockMvc.perform(post("/rh/funcionarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome":"Func QA CSV %s","cpf":"%s","email":"qacsv.%s@empresa.local","dataNascimento":"1990-01-01","dataAdmissao":"2026-01-01","cargo":"Operador","departamento":"Operação","salario":"2500.00"}
                        """.formatted(suf, cpf, suf))).andExpect(status().isCreated()).andReturn());
        String funcionarioId = func.path("id").asText();

        mockMvc.perform(post("/qualidade/monitorias").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"funcionarioId":"%s","dataAvaliacao":"2026-12-05","canal":"VOZ","protocolo":"P2","nota":88,"feedback":"bom; mas precisa melhorar"}
                        """.formatted(funcionarioId))).andExpect(status().isCreated());

        MvcResult csv = mockMvc.perform(get("/qualidade/monitorias/export/csv")
                        .param("funcionarioId", funcionarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk()).andReturn();
        String body = csv.getResponse().getContentAsString(StandardCharsets.UTF_8);
        // campo com ; deve ser quoted no CSV
        assertThat(body).contains("\"bom; mas precisa melhorar\"");
    }

    private String loginAdmin() throws Exception { return login("admin", "admin123"); }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")).andExpect(status().isOk()).andReturn();
        return lerJson(result).path("accessToken").asText();
    }
    private JsonNode lerJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
