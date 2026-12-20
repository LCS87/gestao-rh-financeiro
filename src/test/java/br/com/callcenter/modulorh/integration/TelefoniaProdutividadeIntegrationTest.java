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
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(DockerAvailableCondition.class)
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
class TelefoniaProdutividadeIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void registroManualEIndicadores() throws Exception {
        String token = loginAdmin();
        String chamada = "{\"externalId\":\"call-1\",\"agentId\":\"ag1\",\"agentName\":\"Agente 1\",\"telefone\":\"11999990000\",\"direcao\":\"OUTBOUND\",\"status\":\"ATENDIDA\",\"inicioAt\":\"2026-12-19T10:00:00\",\"fimAt\":\"2026-12-19T10:05:00\",\"duracaoSegundos\":300,\"campanha\":\"C1\"}";
        mockMvc.perform(post("/telefonia/chamadas").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(chamada)).andExpect(status().isOk());

        String pausa = "{\"externalId\":\"pause-1\",\"agentId\":\"ag1\",\"agentName\":\"Agente 1\",\"tipoPausa\":\"DESCANSO_NR17\",\"inicioAt\":\"2026-12-19T10:10:00\",\"fimAt\":\"2026-12-19T10:20:00\",\"duracaoSegundos\":600}";
        JsonNode pausaResp = lerJson(mockMvc.perform(post("/telefonia/pausas").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(pausa)).andExpect(status().isOk()).andReturn());
        assertThat(pausaResp.path("classificacaoNr17").asText()).isEqualTo("PAUSA_DESCANSO");

        JsonNode indicadores = lerJson(mockMvc.perform(get("/telefonia/indicadores")
                .param("inicio", "2026-12-19T00:00:00").param("fim", "2026-12-19T23:59:59")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)).andExpect(status().isOk()).andReturn());
        assertThat(indicadores.path("totalChamadas").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(indicadores.path("chamadasAtendidas").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(indicadores.path("tempoTotalPausaSegundos").asLong()).isGreaterThanOrEqualTo(600);
    }

    private String loginAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}")).andExpect(status().isOk()).andReturn();
        return lerJson(result).path("accessToken").asText();
    }
    private JsonNode lerJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
