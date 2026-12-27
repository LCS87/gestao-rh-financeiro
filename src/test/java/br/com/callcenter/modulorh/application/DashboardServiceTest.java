package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.Documento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.DemissaoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private DemissaoRepository demissaoRepository;
    @Mock private DocumentoService documentoService;
    @InjectMocks private DashboardService service;

    @Test
    void obterIndicadores_agregaStatusEDocumentos() {
        Funcionario ativo = new Funcionario(); ativo.setStatus(Funcionario.StatusFuncionario.ATIVO);
        Funcionario inativo = new Funcionario(); inativo.setStatus(Funcionario.StatusFuncionario.INATIVO);
        Funcionario ferias = new Funcionario(); ferias.setStatus(Funcionario.StatusFuncionario.FERIAS);
        Funcionario afastado = new Funcionario(); afastado.setStatus(Funcionario.StatusFuncionario.AFASTADO);
        when(funcionarioRepository.findAll()).thenReturn(List.of(ativo, inativo, ferias, afastado));
        when(demissaoRepository.count()).thenReturn(3L);
        when(documentoService.buscarDocumentosVencidos()).thenReturn(List.of(new Documento(), new Documento()));
        when(documentoService.buscarDocumentosAVencer(30)).thenReturn(List.of(new Documento()));

        Map<String, Object> r = service.obterIndicadores();

        assertEquals(1, r.get("headcount"));
        assertEquals(4, r.get("totalFuncionarios"));
        assertEquals(1, r.get("inativos"));
        assertEquals(1, r.get("emFerias"));
        assertEquals(1, r.get("afastados"));
        assertEquals(3L, r.get("demissoesMes"));
        assertEquals(2, r.get("documentosVencidos"));
        assertEquals(1, r.get("documentosAVencer"));
    }

    @Test
    void obterIndicadores_listaVazia_retornaZeros() {
        when(funcionarioRepository.findAll()).thenReturn(List.of());
        when(demissaoRepository.count()).thenReturn(0L);
        when(documentoService.buscarDocumentosVencidos()).thenReturn(List.of());
        when(documentoService.buscarDocumentosAVencer(30)).thenReturn(List.of());

        Map<String, Object> r = service.obterIndicadores();

        assertEquals(0, r.get("headcount"));
        assertEquals(0, r.get("totalFuncionarios"));
        assertEquals(0L, r.get("demissoesMes"));
    }
}
