package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import br.com.callcenter.modulooperacao.api.dto.CampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaRequest;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;
import br.com.callcenter.modulooperacao.domain.repository.EquipeCampanhaRepository;
import br.com.callcenter.modulorh.domain.entity.Equipe;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.EquipeRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampanhaServiceCoverageTest {

    @Mock private CampanhaRepository campanhaRepository;
    @Mock private EquipeCampanhaRepository equipeCampanhaRepository;
    @Mock private ContratoRepository contratoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private EquipeRepository equipeRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private CampanhaService service;

    private CampanhaRequest req(UUID contratoId, Campanha.StatusCampanha status, LocalDate ini, LocalDate fim) {
        return new CampanhaRequest(contratoId, " Campanha X ", "  desc  ", status, ini, fim, BigDecimal.TEN);
    }

    @Test
    void listarMontaRespostasComEContratoOuClienteRemovido() {
        UUID contratoId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID c1 = UUID.randomUUID();
        UUID c2 = UUID.randomUUID();
        UUID c3 = UUID.randomUUID();
        Campanha camp1 = Campanha.builder().id(c1).contratoId(contratoId).nome("C1")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Campanha camp2 = Campanha.builder().id(c2).contratoId(UUID.randomUUID()).nome("C2")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Campanha camp3 = Campanha.builder().id(c3).contratoId(UUID.randomUUID()).nome("C3")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Contrato contrato = Contrato.builder().id(contratoId).clienteId(clienteId).numero("CT-1").build();
        Cliente cliente = new Cliente();
        cliente.setId(clienteId);
        cliente.setRazaoSocial("ACME");

        when(campanhaRepository.findAllByOrderByNomeAsc()).thenReturn(List.of(camp1, camp2, camp3));
        when(contratoRepository.findAllById(any())).thenReturn(List.of(contrato));
        when(clienteRepository.findAllById(any())).thenReturn(List.of(cliente));
        when(equipeCampanhaRepository.countByCampanhaId(c1)).thenReturn(2L);
        when(equipeCampanhaRepository.countByCampanhaId(c2)).thenReturn(0L);
        when(equipeCampanhaRepository.countByCampanhaId(c3)).thenReturn(0L);

        var out = service.listar();

        assertEquals(3, out.size());
        assertEquals("ACME", out.get(0).clienteNome());
        assertEquals("CT-1", out.get(0).contratoNumero());
        assertEquals(2L, out.get(0).equipesAlocadas());
        assertEquals("Cliente removido", out.get(1).clienteNome());
        assertEquals("Contrato removido", out.get(1).contratoNumero());
        assertEquals("Cliente removido", out.get(2).clienteNome());
        assertEquals("Contrato removido", out.get(2).contratoNumero());
    }

    @Test
    void listarPorContratoEBuscarPorId() {
        UUID contratoId = UUID.randomUUID();
        Campanha camp = Campanha.builder().id(UUID.randomUUID()).contratoId(contratoId).nome("C")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        when(contratoRepository.existsById(contratoId)).thenReturn(true);
        when(campanhaRepository.findByContratoIdOrderByNomeAsc(contratoId)).thenReturn(List.of(camp));
        when(contratoRepository.findAllById(any())).thenReturn(List.of());
        when(clienteRepository.findAllById(any())).thenReturn(List.of());
        when(equipeCampanhaRepository.countByCampanhaId(any())).thenReturn(0L);

        assertEquals(1, service.listarPorContrato(contratoId).size());

        UUID id = UUID.randomUUID();
        when(campanhaRepository.findById(id)).thenReturn(Optional.of(camp));
        assertEquals("C", service.buscarPorId(id).nome());

        when(campanhaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
    }

    @Test
    void atualizarSucessoEValidacoes() {
        UUID id = UUID.randomUUID();
        UUID contratoId = UUID.randomUUID();
        Campanha camp = Campanha.builder().id(id).contratoId(UUID.randomUUID()).nome("Antiga")
                .status(Campanha.StatusCampanha.PLANEJADA).dataInicio(LocalDate.now()).build();
        when(campanhaRepository.findById(id)).thenReturn(Optional.of(camp));
        when(contratoRepository.existsById(contratoId)).thenReturn(true);
        when(campanhaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(contratoRepository.findAllById(any())).thenReturn(List.of());
        when(clienteRepository.findAllById(any())).thenReturn(List.of());
        when(equipeCampanhaRepository.countByCampanhaId(id)).thenReturn(0L);

        var r = service.atualizar(id, req(contratoId, Campanha.StatusCampanha.ATIVA,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        assertEquals("Campanha X", r.nome());
        assertEquals("desc", r.descricao());
        assertEquals(Campanha.StatusCampanha.ATIVA, r.status());

        var r2 = service.atualizar(id, req(contratoId, null, LocalDate.of(2026, 1, 1), null));
        assertEquals(Campanha.StatusCampanha.ATIVA, r2.status());

        when(contratoRepository.existsById(contratoId)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.atualizar(id, req(contratoId, null, LocalDate.now(), null)));

        when(contratoRepository.existsById(contratoId)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.atualizar(id,
                req(contratoId, null, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 1))));

        when(campanhaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
    }

    @Test
    void listarEquipesComSupervisorECampanhaRemovida() {
        UUID campanhaId = UUID.randomUUID();
        UUID equipeId = UUID.randomUUID();
        UUID supervisorId = UUID.randomUUID();
        Campanha camp = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Equipe equipe = new Equipe();
        equipe.setId(equipeId);
        equipe.setNome("Eq");
        equipe.setSupervisorId(supervisorId);
        Funcionario sup = new Funcionario();
        sup.setId(supervisorId);
        sup.setNome("Supervisor");
        EquipeCampanha aloc = EquipeCampanha.builder().id(UUID.randomUUID()).campanhaId(campanhaId)
                .equipeId(equipeId).dataInicio(LocalDate.now()).build();
        EquipeCampanha alocSemEquipe = EquipeCampanha.builder().id(UUID.randomUUID()).campanhaId(campanhaId)
                .equipeId(UUID.randomUUID()).dataInicio(LocalDate.now()).build();

        when(campanhaRepository.findById(campanhaId)).thenReturn(Optional.of(camp));
        when(equipeCampanhaRepository.findByCampanhaId(campanhaId)).thenReturn(List.of(aloc, alocSemEquipe));
        when(equipeRepository.findAllById(any())).thenReturn(List.of(equipe));
        when(funcionarioRepository.findAllById(any())).thenReturn(List.of(sup));

        var out = service.listarEquipes(campanhaId);
        assertEquals(2, out.size());
        assertEquals("Supervisor", out.get(0).supervisorNome());
        assertEquals("Supervisor", out.get(0).supervisorId() != null ? "Supervisor" : null);
        assertEquals("Equipe removida", out.get(1).equipeNome());
        assertNull(out.get(1).supervisorId());
    }

    @Test
    void listarCampanhasPorEquipe() {
        UUID equipeId = UUID.randomUUID();
        UUID campanhaId = UUID.randomUUID();
        Equipe equipe = new Equipe();
        equipe.setId(equipeId);
        equipe.setNome("Eq");
        Campanha camp = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        EquipeCampanha aloc = EquipeCampanha.builder().id(UUID.randomUUID()).campanhaId(campanhaId)
                .equipeId(equipeId).dataInicio(LocalDate.now()).build();
        EquipeCampanha alocRemovida = EquipeCampanha.builder().id(UUID.randomUUID()).campanhaId(UUID.randomUUID())
                .equipeId(equipeId).dataInicio(LocalDate.now()).build();

        when(equipeRepository.findById(equipeId)).thenReturn(Optional.of(equipe));
        when(equipeCampanhaRepository.findByEquipeId(equipeId)).thenReturn(List.of(aloc, alocRemovida));
        when(campanhaRepository.findAllById(any())).thenReturn(List.of(camp));
        when(funcionarioRepository.findAllById(any())).thenReturn(List.of());

        var out = service.listarCampanhasPorEquipe(equipeId);
        assertEquals(2, out.size());
        assertEquals("Camp", out.get(0).campanhaNome());
        assertEquals("Campanha removida", out.get(1).campanhaNome());

        when(equipeRepository.findById(equipeId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.listarCampanhasPorEquipe(equipeId));
    }

    @Test
    void alocarEquipeComSupervisorEEquipeInexistente() {
        UUID campanhaId = UUID.randomUUID();
        UUID equipeId = UUID.randomUUID();
        UUID supervisorId = UUID.randomUUID();
        Campanha camp = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Equipe equipe = new Equipe();
        equipe.setId(equipeId);
        equipe.setNome("Eq");
        equipe.setSupervisorId(supervisorId);
        Funcionario sup = new Funcionario();
        sup.setId(supervisorId);
        sup.setNome("Sup");

        when(campanhaRepository.findById(campanhaId)).thenReturn(Optional.of(camp));
        when(equipeRepository.findById(equipeId)).thenReturn(Optional.of(equipe));
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(campanhaId, equipeId)).thenReturn(false);
        when(equipeCampanhaRepository.save(any())).thenAnswer(i -> {
            EquipeCampanha ec = i.getArgument(0);
            ec.setId(UUID.randomUUID());
            return ec;
        });
        when(funcionarioRepository.findAllById(any())).thenReturn(List.of(sup));

        var r = service.alocarEquipe(new EquipeCampanhaRequest(campanhaId, equipeId, LocalDate.now(), null));
        assertEquals("Sup", r.supervisorNome());

        when(equipeRepository.findById(equipeId)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.alocarEquipe(
                new EquipeCampanhaRequest(campanhaId, equipeId, LocalDate.now(), null)));
    }
}
