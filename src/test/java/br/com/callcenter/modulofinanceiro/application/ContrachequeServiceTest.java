package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.FolhaPagamentoRepository;
import br.com.callcenter.modulorh.domain.entity.Cargo;
import br.com.callcenter.modulorh.domain.entity.Departamento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.CargoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.DepartamentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContrachequeServiceTest {

    @Mock private FolhaPagamentoRepository folhaPagamentoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private CargoRepository cargoRepository;
    @Mock private DepartamentoRepository departamentoRepository;
    @InjectMocks private ContrachequeService service;

    private FolhaPagamento folha(UUID funcionarioId) {
        FolhaPagamento f = new FolhaPagamento();
        f.setFuncionarioId(funcionarioId);
        f.setAnoMes("2026-12");
        f.setSalarioBase(new BigDecimal("3000.00"));
        f.setHorasExtras(new BigDecimal("100.00"));
        f.setAdicionalNoturno(new BigDecimal("50.00"));
        f.setComissoes(new BigDecimal("200.00"));
        f.setBonus(new BigDecimal("0.00"));
        f.setFerias(null);
        f.setDecimoTerceiro(null);
        f.setOutrosProventos(null);
        f.setTotalProventos(new BigDecimal("3350.00"));
        f.setInss(new BigDecimal("300.00"));
        f.setIrrf(new BigDecimal("50.00"));
        f.setFgts(new BigDecimal("240.00"));
        f.setValeTransporte(new BigDecimal("100.00"));
        f.setValeRefeicao(new BigDecimal("200.00"));
        f.setPlanoSaude(null);
        f.setOutrosDescontos(null);
        f.setTotalDescontos(new BigDecimal("650.00"));
        f.setSalarioLiquido(new BigDecimal("2700.00"));
        f.setBancoPagamento("001");
        f.setAgenciaPagamento("1234");
        f.setContaPagamento("99999-9");
        return f;
    }

    @Test
    void gerarContracheque_folhaNaoEncontrada_lanca() {
        UUID id = UUID.randomUUID();
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.gerarContracheque(id));
    }

    @Test
    void gerarContracheque_funcionarioNaoEncontrado_lanca() {
        UUID folhaId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        when(folhaPagamentoRepository.findById(folhaId)).thenReturn(Optional.of(folha(funcId)));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.gerarContracheque(folhaId));
    }

    @Test
    void gerarContracheque_comCargoDepartamentoEDadosBancarios_geraPdf() throws Exception {
        UUID folhaId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        UUID cargoId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        FolhaPagamento f = folha(funcId);

        Funcionario func = new Funcionario();
        func.setId(funcId);
        func.setNome("Maria Silva");
        func.setCpf("12345678901");
        func.setCargoId(cargoId);
        func.setDepartamentoId(deptoId);

        Cargo cargo = new Cargo(); cargo.setNome("Operador");
        Departamento depto = new Departamento(); depto.setNome("Operação");

        when(folhaPagamentoRepository.findById(folhaId)).thenReturn(Optional.of(f));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(func));
        when(cargoRepository.findById(cargoId)).thenReturn(Optional.of(cargo));
        when(departamentoRepository.findById(deptoId)).thenReturn(Optional.of(depto));

        byte[] pdf = service.gerarContracheque(folhaId);

        assertNotNull(pdf);
        assertTrue(pdf.length > 100);
        // PDF header
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);
        assertEquals('D', (char) pdf[2]);
        assertEquals('F', (char) pdf[3]);
    }

    @Test
    void gerarContracheque_semCargoDeptoBanco_mesInvalido_valorNulo_geraPdf() throws Exception {
        UUID folhaId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        FolhaPagamento f = folha(funcId);
        f.setAnoMes("inval");
        f.setSalarioBase(null);
        f.setBancoPagamento(null);
        f.setAgenciaPagamento(null);
        f.setContaPagamento(null);

        Funcionario func = new Funcionario();
        func.setId(funcId);
        func.setNome("Sem Cargo");
        func.setCpf("00000000000");
        func.setCargoId(null);
        func.setDepartamentoId(null);

        when(folhaPagamentoRepository.findById(folhaId)).thenReturn(Optional.of(f));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(func));

        byte[] pdf = service.gerarContracheque(folhaId);

        assertNotNull(pdf);
        assertTrue(pdf.length > 100);
        verifyNoInteractions(cargoRepository, departamentoRepository);
    }

    @Test
    void gerarContracheque_cargoDeptoNaoEncontradosOuExcecao_naoQuebra() throws Exception {
        UUID folhaId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        UUID cargoId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        FolhaPagamento f = folha(funcId);

        Funcionario func = new Funcionario();
        func.setId(funcId);
        func.setNome("Teste");
        func.setCpf("11111111111");
        func.setCargoId(cargoId);
        func.setDepartamentoId(deptoId);

        when(folhaPagamentoRepository.findById(folhaId)).thenReturn(Optional.of(f));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(func));
        when(cargoRepository.findById(cargoId)).thenReturn(Optional.empty());
        when(departamentoRepository.findById(deptoId)).thenThrow(new RuntimeException("db"));

        byte[] pdf = service.gerarContracheque(folhaId);

        assertNotNull(pdf);
        assertTrue(pdf.length > 100);
    }
}
