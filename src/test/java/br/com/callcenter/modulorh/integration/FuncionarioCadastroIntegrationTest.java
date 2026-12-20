package br.com.callcenter.modulorh.integration;

import br.com.callcenter.core.lgpd.LgpdCryptoService;
import br.com.callcenter.core.lgpd.LgpdDadosSensiveisMigracao;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Fluxo real de cadastro de funcionario usando o payload do formulario do
 * frontend (cargo/departamento por nome, salario como string, 45+ campos).
 */
@ExtendWith(DockerAvailableCondition.class)
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
class FuncionarioCadastroIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LgpdCryptoService lgpdCryptoService;

    @Autowired
    private LgpdDadosSensiveisMigracao lgpdDadosSensiveisMigracao;

    @Test
    @DisplayName("Cadastro completo do frontend e persistido, reutiliza cargo/departamento e atualiza")
    void cadastroCompletoPersistidoEAtualizado() throws Exception {
        String token = loginComoAdmin();
        String cpf = String.format("%011d",
                Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));
        String sufixo = cpf.substring(7);

        String payload = """
                {
                  "nome": "Maria Cadastro %s",
                  "cpf": "%s",
                  "rg": "12.345.678-9",
                  "orgaoEmissor": "SSP/SP",
                  "dataNascimento": "1992-03-15",
                  "estadoCivil": "Casado",
                  "nacionalidade": "Brasileira",
                  "naturalidade": "São Paulo/SP",
                  "nomeMae": "Mãe da Maria",
                  "nomePai": "Pai da Maria",
                  "genero": "Feminino",
                  "deficiencia": "Nenhuma",
                  "endereco": "Rua das Flores",
                  "numero": "123",
                  "complemento": "Apto 45",
                  "bairro": "Centro",
                  "cidade": "São Paulo",
                  "estado": "SP",
                  "cep": "01000-000",
                  "telefoneCelular": "(11) 99999-1111",
                  "telefoneFixo": "(11) 3333-2222",
                  "emailPessoal": "maria.%s@pessoal.local",
                  "emailCorporativo": "maria.%s@empresa.local",
                  "pis": "123.45678.90-1",
                  "ctpsNumero": "12345",
                  "ctpsSerie": "001",
                  "ctpsUf": "SP",
                  "tituloEleitor": "1234 5678 9012",
                  "tituloZona": "010",
                  "tituloSecao": "0001",
                  "reservista": "987654",
                  "cnh": "12345678901",
                  "cnhCategoria": "B",
                  "escolaridade": "Superior",
                  "profissao": "Analista",
                  "banco": "Banco Teste",
                  "agencia": "0001-2",
                  "conta": "12345-6",
                  "tipoConta": "Corrente",
                  "chavePix": "maria.%s@empresa.local",
                  "dataAdmissao": "2026-02-01",
                  "cargo": "Vendedor",
                  "departamento": "Comercial",
                  "salario": "3500.00",
                  "tipoContrato": "CLT",
                  "horarioTrabalho": "09h às 18h",
                  "centroCusto": "Matriz",
                  "supervisor": "João Supervisor",
                  "emergenciaNome": "Ana Contato",
                  "emergenciaParentesco": "Cônjuge",
                  "emergenciaTelefone": "(11) 98888-7777",
                  "tamanhoUniforme": "M",
                  "planoSaude": "Plano Teste",
                  "restricaoAlimentar": "Sem lactose",
                  "status": "ATIVO"
                }
                """.formatted(sufixo, cpf, sufixo, sufixo, sufixo);

        MvcResult criadoResult = mockMvc.perform(post("/rh/funcionarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode criado = lerJson(criadoResult);
        String id = criado.path("id").asText();
        assertThat(id).isNotBlank();

        assertThat(criado.path("cpf").asText()).isEqualTo(cpf);
        assertThat(criado.path("rg").asText()).isEqualTo("12.345.678-9");
        assertThat(criado.path("orgaoEmissor").asText()).isEqualTo("SSP/SP");
        assertThat(criado.path("estadoCivil").asText()).isEqualTo("Casado");
        assertThat(criado.path("genero").asText()).isEqualTo("Feminino");
        assertThat(criado.path("nacionalidade").asText()).isEqualTo("Brasileira");
        assertThat(criado.path("naturalidade").asText()).isEqualTo("São Paulo/SP");
        assertThat(criado.path("nomeMae").asText()).isEqualTo("Mãe da Maria");
        assertThat(criado.path("nomePai").asText()).isEqualTo("Pai da Maria");
        assertThat(criado.path("deficiencia").asText()).isEqualTo("Nenhuma");
        assertThat(criado.path("endereco").asText()).isEqualTo("Rua das Flores");
        assertThat(criado.path("numero").asText()).isEqualTo("123");
        assertThat(criado.path("complemento").asText()).isEqualTo("Apto 45");
        assertThat(criado.path("bairro").asText()).isEqualTo("Centro");
        assertThat(criado.path("cidade").asText()).isEqualTo("São Paulo");
        assertThat(criado.path("estado").asText()).isEqualTo("SP");
        assertThat(criado.path("cep").asText()).isEqualTo("01000-000");
        assertThat(criado.path("telefoneCelular").asText()).isEqualTo("(11) 99999-1111");
        assertThat(criado.path("telefoneFixo").asText()).isEqualTo("(11) 3333-2222");
        assertThat(criado.path("emailPessoal").asText()).isEqualTo("maria." + sufixo + "@pessoal.local");
        assertThat(criado.path("emailCorporativo").asText()).isEqualTo("maria." + sufixo + "@empresa.local");
        assertThat(criado.path("email").asText()).isEqualTo("maria." + sufixo + "@empresa.local");
        assertThat(criado.path("telefone").asText()).isEqualTo("(11) 99999-1111");
        assertThat(criado.path("pis").asText()).isEqualTo("123.45678.90-1");
        assertThat(criado.path("ctpsNumero").asText()).isEqualTo("12345");
        assertThat(criado.path("ctpsSerie").asText()).isEqualTo("001");
        assertThat(criado.path("ctpsUf").asText()).isEqualTo("SP");
        assertThat(criado.path("tituloEleitor").asText()).isEqualTo("1234 5678 9012");
        assertThat(criado.path("tituloZona").asText()).isEqualTo("010");
        assertThat(criado.path("tituloSecao").asText()).isEqualTo("0001");
        assertThat(criado.path("reservista").asText()).isEqualTo("987654");
        assertThat(criado.path("cnh").asText()).isEqualTo("12345678901");
        assertThat(criado.path("cnhCategoria").asText()).isEqualTo("B");
        assertThat(criado.path("escolaridade").asText()).isEqualTo("Superior");
        assertThat(criado.path("profissao").asText()).isEqualTo("Analista");
        assertThat(criado.path("banco").asText()).isEqualTo("Banco Teste");
        assertThat(criado.path("agencia").asText()).isEqualTo("0001-2");
        assertThat(criado.path("conta").asText()).isEqualTo("12345-6");
        assertThat(criado.path("tipoConta").asText()).isEqualTo("Corrente");
        assertThat(criado.path("chavePix").asText()).isEqualTo("maria." + sufixo + "@empresa.local");
        assertThat(criado.path("cargo").asText()).isEqualTo("Vendedor");
        assertThat(criado.path("departamento").asText()).isEqualTo("Comercial");
        assertThat(criado.path("salario").decimalValue()).isEqualByComparingTo("3500.00");
        assertThat(criado.path("salarioBase").decimalValue()).isEqualByComparingTo("3500.00");
        assertThat(criado.path("tipoContrato").asText()).isEqualTo("CLT");
        assertThat(criado.path("horarioTrabalho").asText()).isEqualTo("09h às 18h");
        assertThat(criado.path("centroCusto").asText()).isEqualTo("Matriz");
        assertThat(criado.path("supervisor").asText()).isEqualTo("João Supervisor");
        assertThat(criado.path("emergenciaNome").asText()).isEqualTo("Ana Contato");
        assertThat(criado.path("emergenciaParentesco").asText()).isEqualTo("Cônjuge");
        assertThat(criado.path("emergenciaTelefone").asText()).isEqualTo("(11) 98888-7777");
        assertThat(criado.path("tamanhoUniforme").asText()).isEqualTo("M");
        assertThat(criado.path("planoSaude").asText()).isEqualTo("Plano Teste");
        assertThat(criado.path("restricaoAlimentar").asText()).isEqualTo("Sem lactose");
        assertThat(criado.path("cargoId").asText()).isNotBlank();
        assertThat(criado.path("departamentoId").asText()).isNotBlank();

        String cargoId = criado.path("cargoId").asText();
        String departamentoId = criado.path("departamentoId").asText();

        MvcResult buscadoResult = mockMvc.perform(get("/rh/funcionarios/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode buscado = lerJson(buscadoResult);
        assertThat(buscado.path("nomeMae").asText()).isEqualTo("Mãe da Maria");
        assertThat(buscado.path("chavePix").asText()).isEqualTo("maria." + sufixo + "@empresa.local");
        assertThat(buscado.path("salario").decimalValue()).isEqualByComparingTo("3500.00");

        // LGPD em repouso: colunas sensíveis não podem aparecer em texto claro no banco.
        Map<String, Object> linhaBruta = jdbcTemplate.queryForMap(
                "SELECT cpf, cpf_hash, conta, deficiencia FROM funcionarios WHERE id = ?",
                UUID.fromString(id));
        assertThat(linhaBruta.get("cpf").toString())
                .startsWith(LgpdCryptoService.PREFIXO)
                .doesNotContain(cpf);
        assertThat(linhaBruta.get("cpf_hash")).isEqualTo(lgpdCryptoService.hashCpf(cpf));
        assertThat(linhaBruta.get("conta").toString())
                .startsWith(LgpdCryptoService.PREFIXO)
                .doesNotContain("12345-6");
        assertThat(linhaBruta.get("deficiencia").toString())
                .startsWith(LgpdCryptoService.PREFIXO)
                .doesNotContain("Nenhuma");

        // Perfil sem necessidade de acesso integral recebe dados mascarados.
        JsonNode mascarado = lerJson(mockMvc.perform(get("/rh/funcionarios/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + login("supervisor", "admin123")))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(mascarado.path("cpf").asText()).isEqualTo("***" + cpf.substring(9));
        assertThat(mascarado.path("cpf").asText()).isNotEqualTo(cpf);
        assertThat(mascarado.path("conta").asText()).isEqualTo("***45-6");
        assertThat(mascarado.path("chavePix").asText()).startsWith("m***@");
        assertThat(mascarado.path("deficiencia").asText()).isEqualTo("***");
        assertThat(mascarado.path("salario").decimalValue()).isEqualByComparingTo("3500.00");

        String payloadAtualizado = payload
                .replace("Maria Cadastro " + sufixo, "Maria Atualizada " + sufixo)
                .replace("\"salario\": \"3500.00\"", "\"salario\": \"4200.50\"")
                .replace("\"tamanhoUniforme\": \"M\"", "\"tamanhoUniforme\": \"G\"");
        MvcResult atualizadoResult = mockMvc.perform(put("/rh/funcionarios/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadAtualizado))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode atualizado = lerJson(atualizadoResult);
        assertThat(atualizado.path("nome").asText()).isEqualTo("Maria Atualizada " + sufixo);
        assertThat(atualizado.path("salarioBase").decimalValue()).isEqualByComparingTo("4200.50");
        assertThat(atualizado.path("tamanhoUniforme").asText()).isEqualTo("G");
        assertThat(atualizado.path("cargoId").asText()).isEqualTo(cargoId);
        assertThat(atualizado.path("departamentoId").asText()).isEqualTo(departamentoId);

        funcionarioRepository.deleteById(UUID.fromString(id));
    }

    @Test
    @DisplayName("Migracao LGPD criptografa e indexa registros legados em texto claro")
    void migracaoDeDadosLegados() {
        UUID id = UUID.randomUUID();
        String cpf = String.format("%011d",
                Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L));
        jdbcTemplate.update(
                "INSERT INTO funcionarios (id, nome, cpf, rg, conta, deficiencia) VALUES (?, ?, ?, ?, ?, ?)",
                id, "Legado Teste", cpf, "99.888.777-6", "998877-1", "Auditiva");

        int migrados = lgpdDadosSensiveisMigracao.migrarPendentes();
        assertThat(migrados).isGreaterThanOrEqualTo(1);

        Map<String, Object> linha = jdbcTemplate.queryForMap(
                "SELECT cpf, cpf_hash, rg, conta, deficiencia FROM funcionarios WHERE id = ?", id);
        assertThat(linha.get("cpf").toString()).startsWith(LgpdCryptoService.PREFIXO).doesNotContain(cpf);
        assertThat(linha.get("cpf_hash")).isEqualTo(lgpdCryptoService.hashCpf(cpf));
        assertThat(linha.get("rg").toString()).startsWith(LgpdCryptoService.PREFIXO);
        assertThat(linha.get("conta").toString()).startsWith(LgpdCryptoService.PREFIXO);
        assertThat(linha.get("deficiencia").toString()).startsWith(LgpdCryptoService.PREFIXO);

        Funcionario lido = funcionarioRepository.findById(id).orElseThrow();
        assertThat(lido.getCpf()).isEqualTo(cpf);
        assertThat(lido.getConta()).isEqualTo("998877-1");

        // Idempotencia: segunda execucao nao altera mais nenhuma linha.
        assertThat(lgpdDadosSensiveisMigracao.migrarPendentes()).isZero();

        funcionarioRepository.deleteById(id);
    }

    private String loginComoAdmin() throws Exception {
        return login("admin", "admin123");
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();

        String token = lerJson(result).path("accessToken").asText();
        assertThat(token).isNotBlank();
        return token;
    }

    private JsonNode lerJson(MvcResult result) throws Exception {
        String conteudo = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return conteudo.isBlank() ? objectMapper.nullNode() : objectMapper.readTree(conteudo);
    }
}
