package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.api.dto.FuncionarioResponse;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LgpdAcessoServiceTest {

    private final LgpdAcessoService service = new LgpdAcessoService();

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void adminERhRecebemDadosIntegrais() {
        for (String role : List.of("ROLE_ADMIN", "ROLE_RH")) {
            autenticar(role);
            FuncionarioResponse resposta = service.mascararSeNecessario(respostaSensivel());
            assertThat(resposta.getCpf()).isEqualTo("12345678901");
            assertThat(resposta.getConta()).isEqualTo("12345-6");
            assertThat(resposta.getDeficiencia()).isEqualTo("Auditiva");
        }
    }

    @Test
    void supervisorFinanceiroTiEAnonimoRecebemDadosMascarados() {
        for (String role : List.of("ROLE_SUPERVISOR", "ROLE_FINANCEIRO", "ROLE_TI", "ROLE_VISUALIZADOR")) {
            autenticar(role);
            FuncionarioResponse resposta = service.mascararSeNecessario(respostaSensivel());
            assertThat(resposta.getCpf()).isEqualTo("***01");
            assertThat(resposta.getRg()).isEqualTo("***-9");
            assertThat(resposta.getPis()).isEqualTo("***-1");
            assertThat(resposta.getTituloEleitor()).isEqualTo("***12");
            assertThat(resposta.getCnh()).isEqualTo("***01");
            assertThat(resposta.getBanco()).isEqualTo("***");
            assertThat(resposta.getAgencia()).isEqualTo("***-2");
            assertThat(resposta.getConta()).isEqualTo("***45-6");
            assertThat(resposta.getChavePix()).isEqualTo("m***@empresa.local");
            assertThat(resposta.getDeficiencia()).isEqualTo("***");
            assertThat(resposta.getPlanoSaude()).isEqualTo("***");
            assertThat(resposta.getRestricaoAlimentar()).isEqualTo("***");
            assertThat(resposta.getNome()).isEqualTo("Maria Teste");
            assertThat(resposta.getSalarioBase()).isEqualTo(3500.0);
        }
    }

    @Test
    void semAutenticacaoMascaraPorPadrao() {
        SecurityContextHolder.clearContext();

        assertThat(service.podeVerDadosSensiveis()).isFalse();
        assertThat(service.mascararSeNecessario(respostaSensivel()).getCpf()).isEqualTo("***01");
    }

    private void autenticar(String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "usuario", "senha", List.of(new SimpleGrantedAuthority(role))));
    }

    private FuncionarioResponse respostaSensivel() {
        return FuncionarioResponse.from(
                Funcionario.builder()
                        .nome("Maria Teste")
                        .cpf("12345678901")
                        .rg("12.345.678-9")
                        .pis("123.45678.90-1")
                        .tituloEleitor("123456789012")
                        .cnh("12345678901")
                        .banco("Banco Teste")
                        .agencia("0001-2")
                        .conta("12345-6")
                        .chavePix("maria@empresa.local")
                        .deficiencia("Auditiva")
                        .planoSaude("Plano Teste")
                        .restricaoAlimentar("Sem lactose")
                        .salarioBase(3500.0)
                        .status(Funcionario.StatusFuncionario.ATIVO)
                        .build(),
                "Vendedor", "Comercial");
    }
}
