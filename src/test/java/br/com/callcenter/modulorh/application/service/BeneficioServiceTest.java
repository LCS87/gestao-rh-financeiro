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
}
