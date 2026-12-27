package br.com.callcenter.modulorh.application.service;

import br.com.callcenter.modulorh.domain.entity.Beneficio;
import br.com.callcenter.modulorh.domain.entity.FuncionarioBeneficio;
import br.com.callcenter.modulorh.infrastructure.repository.BeneficioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioBeneficioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock private BeneficioRepository beneficioRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private FuncionarioBeneficioRepository funcionarioBeneficioRepository;
    @InjectMocks private BeneficioService service;

    @Test
    void listar_delega() {
        when(beneficioRepository.findByAtivoTrue()).thenReturn(List.of(new Beneficio()));
        when(beneficioRepository.findBeneficiosOpcionaisAtivos()).thenReturn(List.of());
        when(beneficioRepository.findByObrigatorioTrueAndAtivoTrue()).thenReturn(List.of());
        assertEquals(1, service.listarBeneficiosAtivos().size());
        assertTrue(service.listarBeneficiosOpcionaisAtivos().isEmpty());
        assertTrue(service.listarBeneficiosObrigatoriosAtivos().isEmpty());
    }

    @Test
    void buscarPorId_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(beneficioRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarBeneficioPorId(id));
    }

    @Test
    void criar_nomeDuplicado_lanca() {
        Beneficio b = new Beneficio();
        b.setNome("VR");
        b.setValor(new BigDecimal("10"));
        b.setPercentualDesconto(BigDecimal.ZERO);
        when(beneficioRepository.findByNomeAndAtivoTrue("VR")).thenReturn(Optional.of(new Beneficio()));
        assertThrows(RuntimeException.class, () -> service.criarBeneficio(b));
    }

    @Test
    void criar_sucesso() {
        Beneficio b = new Beneficio();
        b.setNome("VR");
        b.setValor(new BigDecimal("10"));
        b.setPercentualDesconto(BigDecimal.ZERO);
        b.setAtivo(true);
        when(beneficioRepository.findByNomeAndAtivoTrue("VR")).thenReturn(Optional.empty());
        when(beneficioRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Beneficio salvo = service.criarBeneficio(b);
        assertEquals("VR", salvo.getNome());
    }

    @Test
    void atualizar_nomeDuplicado_lanca() {
        UUID id = UUID.randomUUID();
        Beneficio existente = new Beneficio(); existente.setId(id); existente.setNome("Antigo"); existente.setValor(BigDecimal.ONE); existente.setPercentualDesconto(BigDecimal.ZERO);
        Beneficio novo = new Beneficio(); novo.setNome("Novo"); novo.setValor(BigDecimal.ONE); novo.setPercentualDesconto(BigDecimal.ZERO);
        when(beneficioRepository.findById(id)).thenReturn(Optional.of(existente));
        when(beneficioRepository.findByNomeAndAtivoTrue("Novo")).thenReturn(Optional.of(new Beneficio()));

        assertThrows(RuntimeException.class, () -> service.atualizarBeneficio(id, novo));
    }

    @Test
    void atualizar_sucesso() {
        UUID id = UUID.randomUUID();
        Beneficio existente = new Beneficio(); existente.setId(id); existente.setNome("VR"); existente.setValor(BigDecimal.ONE); existente.setPercentualDesconto(BigDecimal.ZERO);
        Beneficio novo = new Beneficio(); novo.setNome("VR"); novo.setDescricao("desc"); novo.setValor(new BigDecimal("20")); novo.setPercentualDesconto(BigDecimal.ZERO); novo.setAtivo(true); novo.setObrigatorio(false);
        when(beneficioRepository.findById(id)).thenReturn(Optional.of(existente));
        when(beneficioRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Beneficio salvo = service.atualizarBeneficio(id, novo);
        assertEquals(new BigDecimal("20"), salvo.getValor());
        assertEquals("desc", salvo.getDescricao());
    }

    @Test
    void desativar_comAssociacoesAtivas_lanca() {
        UUID id = UUID.randomUUID();
        Beneficio b = new Beneficio(); b.setId(id); b.setNome("VR"); b.setAtivo(true);
        when(beneficioRepository.findById(id)).thenReturn(Optional.of(b));
        when(funcionarioBeneficioRepository.findFuncionariosAtivosPorBeneficio(id)).thenReturn(List.of(new FuncionarioBeneficio()));

        assertThrows(RuntimeException.class, () -> service.desativarBeneficio(id));
        verify(beneficioRepository, never()).save(any());
    }

    @Test
    void desativar_sucesso() {
        UUID id = UUID.randomUUID();
        Beneficio b = new Beneficio(); b.setId(id); b.setNome("VR"); b.setAtivo(true);
        when(beneficioRepository.findById(id)).thenReturn(Optional.of(b));
        when(funcionarioBeneficioRepository.findFuncionariosAtivosPorBeneficio(id)).thenReturn(List.of());

        service.desativarBeneficio(id);
        assertFalse(b.getAtivo());
        verify(beneficioRepository).save(b);
    }

    @Test
    void adicionarBeneficioAFuncionario_fluxos() {
        UUID funcId = UUID.randomUUID();
        UUID benId = UUID.randomUUID();
        br.com.callcenter.modulorh.domain.entity.Funcionario f = new br.com.callcenter.modulorh.domain.entity.Funcionario();
        f.setId(funcId); f.setSalarioBase(2000.0);
        Beneficio b = new Beneficio(); b.setId(benId); b.setNome("VR"); b.setAtivo(true);
        b.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.VALOR_FIXO);
        b.setValor(new BigDecimal("100.00"));
        b.setPercentualDesconto(BigDecimal.ZERO);

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        when(beneficioRepository.findById(benId)).thenReturn(Optional.of(b));
        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.empty());
        when(funcionarioBeneficioRepository.save(any())).thenAnswer(i->i.getArgument(0));

        FuncionarioBeneficio fb = service.adicionarBeneficioAFuncionario(funcId, benId, java.time.LocalDate.now(), null);
        assertNotNull(fb);

        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.of(new FuncionarioBeneficio()));
        assertThrows(RuntimeException.class, () -> service.adicionarBeneficioAFuncionario(funcId, benId, java.time.LocalDate.now(), null));
    }

    @Test
    void adicionarBeneficio_beneficioInativo_lanca() {
        UUID funcId = UUID.randomUUID();
        UUID benId = UUID.randomUUID();
        br.com.callcenter.modulorh.domain.entity.Funcionario f = new br.com.callcenter.modulorh.domain.entity.Funcionario();
        f.setId(funcId); f.setSalarioBase(2000.0);
        Beneficio b = new Beneficio(); b.setId(benId); b.setAtivo(false);
        b.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.VALOR_FIXO);
        b.setValor(BigDecimal.TEN); b.setPercentualDesconto(BigDecimal.ZERO);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        when(beneficioRepository.findById(benId)).thenReturn(Optional.of(b));
        assertThrows(RuntimeException.class, () -> service.adicionarBeneficioAFuncionario(funcId, benId, java.time.LocalDate.now(), null));
    }

    @Test
    void listarBeneficiosPorFuncionario_naoEncontrado_lanca() {
        UUID funcId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.listarBeneficiosPorFuncionario(funcId));
    }

    @Test
    void listarBeneficiosPorFuncionario_e_todos() {
        UUID funcId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new br.com.callcenter.modulorh.domain.entity.Funcionario()));
        when(funcionarioBeneficioRepository.findByFuncionarioIdAndAtivoTrue(funcId)).thenReturn(List.of(new FuncionarioBeneficio()));
        assertEquals(1, service.listarBeneficiosPorFuncionario(funcId).size());

        FuncionarioBeneficio fb = new FuncionarioBeneficio();
        fb.setId(UUID.randomUUID());
        fb.setDataInicio(java.time.LocalDate.now());
        fb.setValorFuncionario(new BigDecimal("10"));
        fb.setValorEmpresa(new BigDecimal("5"));
        fb.setAtivo(true);
        when(funcionarioBeneficioRepository.findAll()).thenReturn(List.of(fb));
        assertEquals(1, service.listarTodosFuncionariosBeneficios().size());
    }

    @Test
    void removerEAtualizarDataFim() {
        UUID funcId = UUID.randomUUID();
        UUID benId = UUID.randomUUID();
        FuncionarioBeneficio fb = new FuncionarioBeneficio();
        Beneficio b = new Beneficio(); b.setNome("VR");
        fb.setBeneficio(b);
        fb.setDataInicio(java.time.LocalDate.of(2026,1,1));
        fb.setAtivo(true);
        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.of(fb));

        service.removerBeneficioDeFuncionario(funcId, benId);
        assertFalse(fb.getAtivo());
        assertNotNull(fb.getDataFim());

        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.of(fb));
        assertThrows(RuntimeException.class, () -> service.atualizarDataFimBeneficio(funcId, benId, java.time.LocalDate.of(2025,1,1)));

        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.of(fb));
        service.atualizarDataFimBeneficio(funcId, benId, java.time.LocalDate.of(2026,12,31));
        assertEquals(java.time.LocalDate.of(2026,12,31), fb.getDataFim());
    }

    @Test
    void removerBeneficio_naoEncontrado_lanca() {
        UUID funcId = UUID.randomUUID();
        UUID benId = UUID.randomUUID();
        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(funcId, benId)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.removerBeneficioDeFuncionario(funcId, benId));
    }

    @Test
    void adicionarBeneficio_tiposCobranca() {
        UUID funcId = UUID.randomUUID();
        br.com.callcenter.modulorh.domain.entity.Funcionario f = new br.com.callcenter.modulorh.domain.entity.Funcionario();
        f.setId(funcId); f.setSalarioBase(2000.0);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        when(funcionarioBeneficioRepository.findByFuncionarioIdAndBeneficioIdAndAtivoTrue(any(), any())).thenReturn(Optional.empty());
        when(funcionarioBeneficioRepository.save(any())).thenAnswer(i->i.getArgument(0));

        // PERCENTUAL_SALARIO
        Beneficio b1 = new Beneficio(); b1.setId(UUID.randomUUID()); b1.setNome("P"); b1.setAtivo(true);
        b1.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.PERCENTUAL_SALARIO);
        b1.setPercentualDesconto(new BigDecimal("10")); b1.setValor(new BigDecimal("200"));
        when(beneficioRepository.findById(b1.getId())).thenReturn(Optional.of(b1));
        FuncionarioBeneficio fb1 = service.adicionarBeneficioAFuncionario(funcId, b1.getId(), java.time.LocalDate.now(), null);
        assertEquals(new BigDecimal("200.00"), fb1.getValorFuncionario());

        // COMPARTILHADO
        Beneficio b2 = new Beneficio(); b2.setId(UUID.randomUUID()); b2.setNome("C"); b2.setAtivo(true);
        b2.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.COMPARTILHADO);
        b2.setValor(new BigDecimal("100")); b2.setPercentualDesconto(BigDecimal.ZERO);
        when(beneficioRepository.findById(b2.getId())).thenReturn(Optional.of(b2));
        FuncionarioBeneficio fb2 = service.adicionarBeneficioAFuncionario(funcId, b2.getId(), java.time.LocalDate.now(), null);
        assertEquals(new BigDecimal("50.00"), fb2.getValorFuncionario());
        assertEquals(new BigDecimal("50.00"), fb2.getValorEmpresa());

        // EMPRESA_CUSTEIA_TOTAL
        Beneficio b3 = new Beneficio(); b3.setId(UUID.randomUUID()); b3.setNome("E"); b3.setAtivo(true);
        b3.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.EMPRESA_CUSTEIA_TOTAL);
        b3.setValor(new BigDecimal("300")); b3.setPercentualDesconto(BigDecimal.ZERO);
        when(beneficioRepository.findById(b3.getId())).thenReturn(Optional.of(b3));
        FuncionarioBeneficio fb3 = service.adicionarBeneficioAFuncionario(funcId, b3.getId(), java.time.LocalDate.now(), null);
        assertEquals(BigDecimal.ZERO, fb3.getValorFuncionario());
    }

    @Test
    void validarBeneficio_regras() {
        Beneficio b = new Beneficio(); b.setNome("X"); b.setAtivo(true);
        b.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.VALOR_FIXO);
        b.setValor(null); b.setPercentualDesconto(BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.criarBeneficio(b));

        Beneficio b2 = new Beneficio(); b2.setNome("Y"); b2.setAtivo(true);
        b2.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.PERCENTUAL_SALARIO);
        b2.setValor(null); b2.setPercentualDesconto(null);
        assertThrows(RuntimeException.class, () -> service.criarBeneficio(b2));

        Beneficio b3 = new Beneficio(); b3.setNome("Z"); b3.setAtivo(true);
        b3.setTipoCobranca(br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio.VALOR_FIXO);
        b3.setValor(BigDecimal.TEN); b3.setPercentualDesconto(new BigDecimal("101"));
        assertThrows(RuntimeException.class, () -> service.criarBeneficio(b3));
    }

    @Test
    void calcularCustoTotalEContagens() {
        when(beneficioRepository.countBeneficiosAtivos()).thenReturn(3L);
        when(funcionarioBeneficioRepository.findFuncionariosAtivosPorBeneficio(any())).thenReturn(List.of(new FuncionarioBeneficio(), new FuncionarioBeneficio()));
        FuncionarioBeneficio fb = new FuncionarioBeneficio();
        fb.setAtivo(true);
        fb.setDataInicio(java.time.LocalDate.now().minusDays(10));
        fb.setDataFim(null);
        fb.setValorEmpresa(new BigDecimal("50"));
        when(funcionarioBeneficioRepository.findAll()).thenReturn(List.of(fb));
        when(funcionarioBeneficioRepository.findResumoBeneficiosAtivos()).thenReturn(List.<Object[]>of(new Object[]{"VR"}));

        assertEquals(3L, service.contarBeneficiosAtivos());
        assertEquals(2L, service.contarFuncionariosComBeneficio(UUID.randomUUID()));
        assertEquals(new BigDecimal("50"), service.calcularCustoTotalMensalEmpresa());
        Object[] resumo = service.obterResumoBeneficios();
        assertEquals("Resumo de benefícios", resumo[0]);
    }
}
