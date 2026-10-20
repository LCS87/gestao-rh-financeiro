package br.com.callcenter.modulooperacao.application;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * Alíquotas usadas na estimativa de custo mensal por funcionário alocado.
 *
 * Os valores padrão refletem uma composição gerencial conservadora
 * (encargos patronais + FGTS + provisões de 13º e férias). Eles podem ser
 * substituídos por variáveis de ambiente sem alterar o código.
 */
@Data
@Component
@ConfigurationProperties(prefix = "operacao.custo")
public class CustoOperacaoProperties {

    /** INSS patronal + Sistema S/FAT, em percentual sobre o salário base. */
    private BigDecimal encargosPercentual = new BigDecimal("25.80");

    /** FGTS mensal depositado pelo empregador. */
    private BigDecimal fgtsPercentual = new BigDecimal("8.00");

    /** Provisão mensal de 13º salário (1/12). */
    private BigDecimal decimoTerceiroPercentual = new BigDecimal("8.33");

    /** Provisão mensal de férias + 1/3 constitucional (1/12 * 4/3). */
    private BigDecimal feriasPercentual = new BigDecimal("11.11");

    /** Soma o valor pago pela empresa nos benefícios ativos do funcionário. */
    private boolean incluirBeneficios = true;
}
