package br.com.callcenter.modulorelatorios.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "dre_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DRE {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Período: YYYY-MM
    @Column(nullable = false, length = 7)
    private String periodo;

    // Receitas
    @Column(name = "receita_vendas")
    private Double receitaVendas;

    @Column(name = "outras_receitas")
    private Double outrasReceitas;

    // Receita Total
    @Column(name = "receita_total")
    private Double receitaTotal;

    // Custo das Vendas (COGS)
    @Column(name = "custo_vendas")
    private Double custoVendas;

    // Lucro Bruto
    @Column(name = "lucro_bruto")
    private Double lucroBruto;

    // Despesas Operacionais
    @Column(name = "despesas_administrativas")
    private Double despesasAdministrativas;

    @Column(name = "despesas_comerciais")
    private Double despesasComerciais;

    @Column(name = "despesas_financeiras")
    private Double despesasFinanceiras;

    @Column(name = "outras_despesas")
    private Double outrasDespesas;

    // Despesas Total
    @Column(name = "despesas_total")
    private Double despesasTotal;

    // Lucro Operacional (EBITDA)
    @Column(name = "lucro_operacional")
    private Double lucroOperacional;

    // Resultado Financeiro
    @Column(name = "resultado_financeiro")
    private Double resultadoFinanceiro;

    // Lucro Antes do Imposto (EBIT)
    @Column(name = "lucro_antes_imposto")
    private Double lucroAntesImposto;

    // Impostos
    @Column(name = "impostos")
    private Double impostos;

    // Lucro Líquido
    @Column(name = "lucro_liquido")
    private Double lucroLiquido;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
