package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import br.com.callcenter.modulooperacao.api.dto.OperacaoResumoResponse;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;
import br.com.callcenter.modulooperacao.domain.repository.EquipeCampanhaRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.VendaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperacaoDashboardServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ContratoRepository contratoRepository;
    @Mock
    private CampanhaRepository campanhaRepository;
    @Mock
    private EquipeCampanhaRepository equipeCampanhaRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private VendaRepository vendaRepository;
    @Mock
    private CustoFuncionarioService custoFuncionarioService;

    @InjectMocks
    private OperacaoDashboardService service;

    @Test
    @DisplayName("Resumo usa apenas campanhas ativas, contratos ativos e alocações vigentes")
    void deveCalcularResumoDaOperacaoAtiva() {
        UUID contratoAtivoId = UUID.randomUUID();
        UUID contratoEncerradoId = UUID.randomUUID();
        UUID campanhaAtivaId = UUID.randomUUID();
        UUID campanhaEncerradaId = UUID.randomUUID();
        UUID equipeVigenteId = UUID.randomUUID();
        UUID equipeFuturaId = UUID.randomUUID();
        UUID equipeEncerradaId = UUID.randomUUID();

        Contrato contratoAtivo = Contrato.builder()
                .id(contratoAtivoId)
                .status(Contrato.StatusContrato.ATIVO)
                .valorMensal(new BigDecimal("6000.00"))
                .build();
        Contrato contratoEncerrado = Contrato.builder()
                .id(contratoEncerradoId)
                .status(Contrato.StatusContrato.ENCERRADO)
                .valorMensal(new BigDecimal("9000.00"))
                .build();

        Campanha campanhaAtiva = Campanha.builder()
                .id(campanhaAtivaId)
                .contratoId(contratoAtivoId)
                .nome("Campanha Ativa")
                .status(Campanha.StatusCampanha.ATIVA)
                .metaVendasMensal(new BigDecimal("20000.00"))
                .build();
        Campanha campanhaEncerrada = Campanha.builder()
                .id(campanhaEncerradaId)
                .contratoId(contratoEncerradoId)
                .nome("Campanha Encerrada")
                .status(Campanha.StatusCampanha.ENCERRADA)
                .build();

        LocalDate hoje = LocalDate.now();
        EquipeCampanha alocacaoVigente = EquipeCampanha.builder()
                .campanhaId(campanhaAtivaId)
                .equipeId(equipeVigenteId)
                .dataInicio(hoje.minusDays(10))
                .build();
        EquipeCampanha alocacaoFutura = EquipeCampanha.builder()
                .campanhaId(campanhaAtivaId)
                .equipeId(equipeFuturaId)
                .dataInicio(hoje.plusDays(10))
                .build();
        EquipeCampanha alocacaoEncerrada = EquipeCampanha.builder()
                .campanhaId(campanhaEncerradaId)
                .equipeId(equipeEncerradaId)
                .dataInicio(hoje.minusDays(60))
                .dataFim(hoje.minusDays(30))
                .build();

        Funcionario funcionarioVigente = Funcionario.builder()
                .nome("Operador Vigente")
                .status(Funcionario.StatusFuncionario.ATIVO)
                .equipeId(equipeVigenteId)
                .salarioBase(3000.0)
                .build();
        Funcionario funcionarioFuturo = Funcionario.builder()
                .nome("Operador Futuro")
                .status(Funcionario.StatusFuncionario.ATIVO)
                .equipeId(equipeFuturaId)
                .salarioBase(7000.0)
                .build();
        Funcionario funcionarioEncerrado = Funcionario.builder()
                .nome("Operador Encerrado")
                .status(Funcionario.StatusFuncionario.ATIVO)
                .equipeId(equipeEncerradaId)
                .salarioBase(5000.0)
                .build();

        when(contratoRepository.findAll()).thenReturn(List.of(contratoAtivo, contratoEncerrado));
        when(campanhaRepository.findAll()).thenReturn(List.of(campanhaAtiva, campanhaEncerrada));
        when(equipeCampanhaRepository.findAll())
                .thenReturn(List.of(alocacaoVigente, alocacaoFutura, alocacaoEncerrada));
        when(funcionarioRepository.findAll())
                .thenReturn(List.of(funcionarioVigente, funcionarioFuturo, funcionarioEncerrado));
        when(clienteRepository.countByStatus(Cliente.StatusCliente.ATIVO)).thenReturn(1L);
        when(contratoRepository.countByStatus(Contrato.StatusContrato.ATIVO)).thenReturn(1L);
        when(campanhaRepository.countByStatus(Campanha.StatusCampanha.ATIVA)).thenReturn(1L);
        when(vendaRepository.sumValorByPeriodo(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(10000.0);
        when(custoFuncionarioService.calcularCustoMensal(anyList(), any(LocalDate.class)))
                .thenReturn(new BigDecimal("4597.20"));

        OperacaoResumoResponse resumo = service.resumo();

        assertEquals(1L, resumo.clientesAtivos());
        assertEquals(1L, resumo.contratosAtivos());
        assertEquals(1L, resumo.campanhasAtivas());
        assertEquals(1L, resumo.equipesAlocadas());
        assertEquals(1L, resumo.headcountAlocado());
        assertEquals(0, resumo.receitaContratadaMes().compareTo(new BigDecimal("6000")));
        assertEquals(0, resumo.receitaOperacionalMes().compareTo(new BigDecimal("6000")));
        assertEquals(0, resumo.custoEstimadoMes().compareTo(new BigDecimal("4597.20")));
        assertEquals(0, resumo.margemEstimada().compareTo(new BigDecimal("1402.80")));
        assertEquals(0, resumo.margemPercentual().compareTo(new BigDecimal("23.38")));
        assertEquals(0, resumo.vendasMes().compareTo(new BigDecimal("10000")));
        assertEquals(0L, resumo.campanhasSemMeta());
    }
}
