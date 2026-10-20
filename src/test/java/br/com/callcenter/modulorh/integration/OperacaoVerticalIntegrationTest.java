package br.com.callcenter.modulorh.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.StreamSupport;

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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Fluxo vertical real contra Postgres: cliente -> contrato -> campanha ->
 * equipe -> funcionário -> alocação -> venda -> resumo operacional.
 *
 * Usa o mesmo container e o mesmo schema Flyway do teste de validação. O login
 * é feito pelo endpoint real, com o usuário admin semeado pelo DataInitializer.
 */
@ExtendWith(DockerAvailableCondition.class)
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
class OperacaoVerticalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fluxo vertical de operação calcula receita, custo, margem e vendas")
    void fluxoCompletoDeOperacao() throws Exception {
        String token = loginComoAdmin();

        String sufixo = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        String cnpj = String.format("%014d",
                Math.abs(UUID.randomUUID().getMostSignificantBits()) % 100_000_000_000_000L);
        String cpf = String.format("%011d",
                Math.abs(UUID.randomUUID().getMostSignificantBits()) % 100_000_000_000L);
        LocalDate ontem = LocalDate.now().minusDays(1);
        LocalDate hoje = LocalDate.now();

        JsonNode cliente = postJson("/clientes", token, """
                {
                  "razaoSocial": "Cliente Vertical %s",
                  "nomeFantasia": "Vertical %s",
                  "cnpj": "%s",
                  "email": "cliente.%s@teste.local",
                  "status": "ATIVO"
                }
                """.formatted(sufixo, sufixo, cnpj, sufixo.toLowerCase()), 201);
        String clienteId = cliente.path("id").asText();
        assertThat(clienteId).isNotBlank();

        JsonNode contrato = postJson("/contratos", token, """
                {
                  "clienteId": "%s",
                  "numero": "CT-%s",
                  "descricao": "Contrato do fluxo vertical",
                  "modeloCobranca": "POSICAO",
                  "valorMensal": 6000.00,
                  "dataInicio": "%s",
                  "status": "ATIVO"
                }
                """.formatted(clienteId, sufixo, ontem), 201);
        String contratoId = contrato.path("id").asText();
        assertThat(contratoId).isNotBlank();

        JsonNode campanha = postJson("/operacao/campanhas", token, """
                {
                  "contratoId": "%s",
                  "nome": "Campanha Vertical %s",
                  "descricao": "Campanha do fluxo vertical",
                  "status": "ATIVA",
                  "dataInicio": "%s",
                  "metaVendasMensal": 10000.00
                }
                """.formatted(contratoId, sufixo, ontem), 201);
        String campanhaId = campanha.path("id").asText();
        assertThat(campanhaId).isNotBlank();

        JsonNode equipe = postJson("/rh/equipes", token, """
                {
                  "nome": "Equipe Vertical %s"
                }
                """.formatted(sufixo), 201);
        String equipeId = equipe.path("id").asText();
        assertThat(equipeId).isNotBlank();

        JsonNode funcionario = postJson("/rh/funcionarios", token, """
                {
                  "nome": "Operador Vertical %s",
                  "cpf": "%s",
                  "email": "operador.%s@teste.local",
                  "dataNascimento": "1990-01-01",
                  "dataAdmissao": "%s",
                  "status": "ATIVO",
                  "equipeId": "%s",
                  "salarioBase": 3000.00
                }
                """.formatted(sufixo, cpf, sufixo.toLowerCase(), ontem, equipeId), 201);
        String funcionarioId = funcionario.path("id").asText();
        assertThat(funcionarioId).isNotBlank();

        postJson("/operacao/campanhas/equipes", token, """
                {
                  "campanhaId": "%s",
                  "equipeId": "%s",
                  "dataInicio": "%s"
                }
                """.formatted(campanhaId, equipeId, hoje), 201);

        JsonNode venda = postJson("/rh/vendas", token, """
                {
                  "sellerId": "%s",
                  "amount": 10000.00,
                  "campanhaId": "%s"
                }
                """.formatted(funcionarioId, campanhaId), 201);
        assertThat(venda.path("campanhaId").asText()).isEqualTo(campanhaId);
        assertThat(venda.path("valor").decimalValue()).isEqualByComparingTo("10000.00");

        JsonNode resumo = getJson("/operacao/resumo", token);
        assertThat(resumo.path("clientesAtivos").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(resumo.path("contratosAtivos").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(resumo.path("campanhasAtivas").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(resumo.path("equipesAlocadas").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(resumo.path("headcountAlocado").asLong()).isGreaterThanOrEqualTo(1);
        assertThat(resumo.path("receitaContratadaMes").decimalValue())
                .isGreaterThanOrEqualTo(new BigDecimal("6000.00"));
        assertThat(resumo.path("receitaOperacionalMes").decimalValue())
                .isGreaterThanOrEqualTo(new BigDecimal("6000.00"));
        assertThat(resumo.path("custoEstimadoMes").decimalValue())
                .isGreaterThanOrEqualTo(new BigDecimal("4597.20"));
        assertThat(resumo.path("margemEstimada").decimalValue())
                .isGreaterThanOrEqualTo(new BigDecimal("1402.80"));
        assertThat(resumo.path("vendasMes").decimalValue())
                .isGreaterThanOrEqualTo(new BigDecimal("10000.00"));

        JsonNode indicadores = getJson("/operacao/indicadores", token);
        JsonNode indicador = StreamSupport.stream(indicadores.spliterator(), false)
                .filter(node -> campanhaId.equals(node.path("campanhaId").asText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Campanha não encontrada nos indicadores"));

        assertThat(indicador.path("campanhaStatus").asText()).isEqualTo("ATIVA");
        assertThat(indicador.path("equipesAlocadas").asLong()).isEqualTo(1);
        assertThat(indicador.path("headcount").asLong()).isEqualTo(1);
        assertThat(indicador.path("receitaMensalRateada").decimalValue())
                .isEqualByComparingTo("6000.00");
        assertThat(indicador.path("custoMensalEstimado").decimalValue())
                .isEqualByComparingTo("4597.20");
        assertThat(indicador.path("margemEstimada").decimalValue())
                .isEqualByComparingTo("1402.80");
        assertThat(indicador.path("vendasMes").decimalValue())
                .isEqualByComparingTo("10000.00");
        assertThat(indicador.path("vendasTotal").decimalValue())
                .isEqualByComparingTo("10000.00");
        assertThat(indicador.path("atingimentoMetaPercentual").decimalValue())
                .isEqualByComparingTo("100.00");
    }

    private String loginComoAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "admin", "password": "admin123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = lerJson(result);
        String token = body.path("accessToken").asText();
        assertThat(token).isNotBlank();
        return token;
    }

    private JsonNode postJson(String path, String token, String body, int statusEsperado) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(statusEsperado))
                .andReturn();

        return lerJson(result);
    }

    private JsonNode getJson(String path, String token) throws Exception {
        MvcResult result = mockMvc.perform(get(path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return lerJson(result);
    }

    private JsonNode lerJson(MvcResult result) throws Exception {
        String conteudo = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return conteudo.isBlank() ? objectMapper.nullNode() : objectMapper.readTree(conteudo);
    }
}
