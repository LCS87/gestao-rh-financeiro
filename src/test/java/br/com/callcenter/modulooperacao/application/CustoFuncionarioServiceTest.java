package br.com.callcenter.modulooperacao.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioBeneficioRepository;

@ExtendWith(MockitoExtension.class)
class CustoFuncionarioServiceTest {

    @Mock
    private FuncionarioBeneficioRepository funcionarioBeneficioRepository;

    private CustoOperacaoProperties properties;
    private CustoFuncionarioService service;

    @BeforeEach
    void setUp() {
        properties = new CustoOperacaoProperties();
        service = new CustoFuncionarioService(funcionarioBeneficioRepository, properties);
    }

    @Test
    @DisplayName("Aplica encargos, FGTS e provisões sobre o salário base")
    void deveAplicarEncargosEProvisoes() {
        Funcionario funcionario = funcionario(new BigDecimal("3000.00"));
        when(funcionarioBeneficioRepository
                .sumValorEmpresaPorFuncionariosNaData(anyCollection(), any(LocalDate.class)))
                .thenReturn(List.of());

        BigDecimal custo = service.calcularCustoMensal(List.of(funcionario), LocalDate.now());

        assertEquals(0, custo.compareTo(new BigDecimal("4597.20")));
    }

    @Test
    @DisplayName("Soma o valor empresa dos benefícios ativos")
    void deveSomarBeneficiosDaEmpresa() {
        Funcionario funcionario = funcionario(new BigDecimal("3000.00"));
        when(funcionarioBeneficioRepository
                .sumValorEmpresaPorFuncionariosNaData(anyCollection(), any(LocalDate.class)))
                .thenReturn(List.<Object[]>of(new Object[]{funcionario.getId(), new BigDecimal("500.00")}));

        BigDecimal custo = service.calcularCustoMensal(List.of(funcionario), LocalDate.now());

        assertEquals(0, custo.compareTo(new BigDecimal("5097.20")));
    }

    @Test
    @DisplayName("Mantém o benefício quando o salário base não está informado")
    void deveManterBeneficioSemSalario() {
        Funcionario funcionario = funcionario(null);
        when(funcionarioBeneficioRepository
                .sumValorEmpresaPorFuncionariosNaData(anyCollection(), any(LocalDate.class)))
                .thenReturn(List.<Object[]>of(new Object[]{funcionario.getId(), new BigDecimal("250.00")}));

        BigDecimal custo = service.calcularCustoMensal(List.of(funcionario), LocalDate.now());

        assertEquals(0, custo.compareTo(new BigDecimal("250.00")));
    }

    @Test
    @DisplayName("Não consulta benefícios quando a composição está desabilitada")
    void naoDeveConsultarBeneficiosQuandoDesabilitado() {
        properties.setIncluirBeneficios(false);
        Funcionario funcionario = funcionario(new BigDecimal("3000.00"));

        BigDecimal custo = service.calcularCustoMensal(List.of(funcionario), LocalDate.now());

        assertEquals(0, custo.compareTo(new BigDecimal("4597.20")));
        verifyNoInteractions(funcionarioBeneficioRepository);
    }

    private Funcionario funcionario(BigDecimal salario) {
        return Funcionario.builder()
                .id(UUID.randomUUID())
                .nome("Operador de teste")
                .status(Funcionario.StatusFuncionario.ATIVO)
                .salarioBase(salario != null ? salario.doubleValue() : null)
                .build();
    }
}
