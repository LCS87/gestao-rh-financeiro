package br.com.callcenter.modulofinanceiro.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;

@Entity
@Table(name = "parametro_folha_faixa")
@Getter
public class ParametroFolhaFaixa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parametro_id", nullable = false)
    private ParametroFolha parametro;

    @Column(name = "limite_inferior", nullable = false, precision = 14, scale = 2)
    private BigDecimal limiteInferior;

    @Column(name = "limite_superior", precision = 14, scale = 2)
    private BigDecimal limiteSuperior;

    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal aliquota;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal deducao;

    protected ParametroFolhaFaixa() {
    }

    ParametroFolhaFaixa(ParametroFolha parametro, BigDecimal limiteInferior, BigDecimal limiteSuperior,
            BigDecimal aliquota, BigDecimal deducao) {
        this.parametro = parametro;
        this.limiteInferior = limiteInferior;
        this.limiteSuperior = limiteSuperior;
        this.aliquota = aliquota;
        this.deducao = deducao == null ? BigDecimal.ZERO : deducao;
    }
}
