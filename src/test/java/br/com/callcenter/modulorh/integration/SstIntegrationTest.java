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
class SstIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void fluxoSstBasico() throws Exception {
        String token = loginAdmin();
        String suf = UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));
        String funcPayload = """
                {"nome":"Func SST %s","cpf":"%s","email":"sst.%s@empresa.local","dataNascimento":"1990-01-01","dataAdmissao":"2026-01-01","cargo":"Operador","departamento":"Operação","salario":"2500.00"}
                """.formatted(suf, cpf, suf);
        JsonNode func = lerJson(mockMvc.perform(post("/rh/funcionarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(funcPayload)).andExpect(status().isCreated()).andReturn());
        String funcionarioId = func.path("id").asText();

        // ASO
        String asoPayload = """
                {"funcionarioId":"%s","tipoExame":"ADMISSIONAL","dataExame":"2026-01-10","dataVencimento":"2027-01-10","resultado":"APTO","medicoNome":"Dr. Silva","crm":"12345","clinica":"Clinica X","observacoes":"ok","restricoes":null}
                """.formatted(funcionarioId);
        JsonNode aso = lerJson(mockMvc.perform(post("/sst/asos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(asoPayload)).andExpect(status().isCreated()).andReturn());
        assertThat(aso.path("funcionarioId").asText()).isEqualTo(funcionarioId);

        mockMvc.perform(get("/sst/asos/funcionarios/{id}/validar", funcionarioId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk());

        // Atestado (CID sensível)
        String atestadoPayload = """
                {"funcionarioId":"%s","dataInicio":"2026-02-01","dataFim":"2026-02-03","cidCodigo":"M54.5","cidDescricao":"Dor lombar","tipoAfastamento":"DOENCA","medicoNome":"Dra. Ana","crm":"999","observacoes":"repouso"}
                """.formatted(funcionarioId);
        mockMvc.perform(post("/sst/atestados").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(atestadoPayload)).andExpect(status().isCreated());

        // Absenteísmo agregado por CID (sem indivíduo)
        JsonNode abs = lerJson(mockMvc.perform(get("/sst/atestados/absenteismo-cid")
                .param("inicio", "2026-01-01").param("fim", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk()).andReturn());
        assertThat(abs.toString()).contains("M54");
        assertThat(abs.toString()).doesNotContain(funcionarioId); // não expõe indivíduo

        // CAT
        String catPayload = """
                {"funcionarioId":"%s","dataAcidente":"2026-03-01T08:30:00","tipo":"TIPICA","houveAfastamento":false,"localAcidente":"Posto 2","descricao":"Queda leve","parteCorpoAtingida":"Joelho","cidCodigo":"S80","cidDescricao":"Contusao joelho","numeroCat":"CAT-001"}
                """.formatted(funcionarioId);
        mockMvc.perform(post("/sst/cats").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(catPayload)).andExpect(status().isCreated());

        // PCMSO
        String pcmsoPayload = """
                {"funcionarioId":"%s","tipoEvento":"EXAME","titulo":"Exame periódico","dataPrevista":"2026-06-01","status":"PENDENTE","responsavel":"RH"}
                """.formatted(funcionarioId);
        JsonNode pcmso = lerJson(mockMvc.perform(post("/sst/pcmso").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(pcmsoPayload)).andExpect(status().isCreated()).andReturn());
        String pcmsoId = pcmso.path("id").asText();
        mockMvc.perform(patch("/sst/pcmso/{id}/status", pcmsoId).param("status", "REALIZADO")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk());

        // Status ASO (pré-checagem operacional)
        JsonNode statusAso = lerJson(mockMvc.perform(get("/sst/asos/funcionarios/{id}/status", funcionarioId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk()).andReturn());
        assertThat(statusAso.path("possuiAso").asBoolean()).isTrue();
        assertThat(statusAso.path("vigente").asBoolean()).isTrue();
        assertThat(statusAso.path("inapto").asBoolean()).isFalse();
        assertThat(statusAso.path("vencido").asBoolean()).isFalse();

        // Matriz 401/403 em endpoint clínico (M3)
        mockMvc.perform(get("/sst/asos/funcionarios/{id}/status", funcionarioId))
                .andExpect(status().isForbidden());
        String tokenFinanceiro = login("financeiro", "admin123");
        mockMvc.perform(get("/sst/asos/funcionarios/{id}/status", funcionarioId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFinanceiro))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/sst/atestados")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFinanceiro))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/sst/asos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFinanceiro)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asoPayload))
                .andExpect(status().isForbidden());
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
