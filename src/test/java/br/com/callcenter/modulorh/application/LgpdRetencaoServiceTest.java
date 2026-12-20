package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LgpdRetencaoServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Test
    void anonimizaDadosPessoaisDeExFuncionariosElegiveis() {
        UUID id = UUID.randomUUID();
        Funcionario funcionario = funcionarioCompleto(id);
        when(funcionarioRepository.findByDataDemissaoBeforeAndAnonimizadoEmIsNull(any(LocalDate.class)))
                .thenReturn(List.of(funcionario));
        LgpdRetencaoService service = new LgpdRetencaoService(funcionarioRepository, 5, true);

        int anonimizados = service.executarRetencao();

        assertThat(anonimizados).isEqualTo(1);
        assertThat(funcionario.getNome()).isEqualTo("Titular anonimizado");
        assertThat(funcionario.getCpf()).isEqualTo("ANON-" + id);
        assertThat(funcionario.getCpfHash()).isNull();
        assertThat(funcionario.getRg()).isNull();
        assertThat(funcionario.getDataNascimento()).isNull();
        assertThat(funcionario.getNomeMae()).isNull();
        assertThat(funcionario.getEmail()).isNull();
        assertThat(funcionario.getEndereco()).isNull();
        assertThat(funcionario.getPis()).isNull();
        assertThat(funcionario.getBanco()).isNull();
        assertThat(funcionario.getConta()).isNull();
        assertThat(funcionario.getChavePix()).isNull();
        assertThat(funcionario.getDeficiencia()).isNull();
        assertThat(funcionario.getEmergenciaNome()).isNull();
        assertThat(funcionario.getAnonimizadoEm()).isEqualTo(LocalDate.now());
        // Dados trabalhistas anonimizados permanecem para obrigações legais.
        assertThat(funcionario.getDataAdmissao()).isNotNull();
        assertThat(funcionario.getDataDemissao()).isNotNull();
        assertThat(funcionario.getSalarioBase()).isEqualTo(3500.0);
        assertThat(funcionario.getStatus()).isEqualTo(Funcionario.StatusFuncionario.INATIVO);
        verify(funcionarioRepository).saveAll(List.of(funcionario));
    }

    @Test
    void naoExecutaQuandoDesabilitadaOuSemElegiveis() {
        LgpdRetencaoService desabilitada = new LgpdRetencaoService(funcionarioRepository, 5, false);
        desabilitada.executarAgendado();
        assertThat(desabilitada.executarRetencao()).isZero();
        verify(funcionarioRepository, never()).findByDataDemissaoBeforeAndAnonimizadoEmIsNull(any());

        LgpdRetencaoService habilitada = new LgpdRetencaoService(funcionarioRepository, 5, true);
        when(funcionarioRepository.findByDataDemissaoBeforeAndAnonimizadoEmIsNull(any(LocalDate.class)))
                .thenReturn(List.of());
        assertThat(habilitada.executarRetencao()).isZero();
        verify(funcionarioRepository, never()).saveAll(any());
    }

    @Test
    void ignoraPrazoInvalido() {
        LgpdRetencaoService service = new LgpdRetencaoService(funcionarioRepository, 0, true);

        assertThat(service.executarRetencao()).isZero();
        verify(funcionarioRepository, never()).findByDataDemissaoBeforeAndAnonimizadoEmIsNull(any());
    }

    private Funcionario funcionarioCompleto(UUID id) {
        return Funcionario.builder()
                .id(id)
                .nome("João Ex-funcionário")
                .cpf("12345678901")
                .cpfHash("hash")
                .rg("12.345.678-9")
                .dataNascimento(LocalDate.of(1990, 1, 1))
                .nomeMae("Mãe")
                .email("joao@empresa.local")
                .endereco("Rua A")
                .pis("12345678901")
                .banco("Banco")
                .conta("12345-6")
                .chavePix("joao@empresa.local")
                .deficiencia("Nenhuma")
                .emergenciaNome("Contato")
                .dataAdmissao(LocalDate.of(2020, 1, 1))
                .dataDemissao(LocalDate.of(2020, 12, 31))
                .salarioBase(3500.0)
                .status(Funcionario.StatusFuncionario.INATIVO)
                .build();
    }
}
