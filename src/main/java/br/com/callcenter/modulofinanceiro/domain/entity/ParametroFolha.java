package br.com.callcenter.modulofinanceiro.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "parametro_folha")
@Getter
public class ParametroFolha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoParametroFolha tipo;

    @Column(name = "vigencia_inicio", nullable = false)
    private LocalDate vigenciaInicio;

    @Column(name = "vigencia_fim")
    private LocalDate vigenciaFim;

    @OneToMany(mappedBy = "parametro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("limiteInferior ASC")
    private List<ParametroFolhaFaixa> faixas = new ArrayList<>();

    @OneToMany(mappedBy = "parametro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParametroFolhaValor> valores = new ArrayList<>();

    protected ParametroFolha() {
    }

    public ParametroFolha(TipoParametroFolha tipo, LocalDate vigenciaInicio, LocalDate vigenciaFim) {
        this.tipo = tipo;
        this.vigenciaInicio = vigenciaInicio;
        this.vigenciaFim = vigenciaFim;
    }

    public ParametroFolhaFaixa adicionarFaixa(BigDecimal limiteInferior, BigDecimal limiteSuperior,
            BigDecimal aliquota, BigDecimal deducao) {
        ParametroFolhaFaixa faixa = new ParametroFolhaFaixa(this, limiteInferior, limiteSuperior, aliquota, deducao);
        faixas.add(faixa);
        return faixa;
    }

    public ParametroFolhaValor adicionarValor(String nome, BigDecimal valor) {
        ParametroFolhaValor parametroValor = new ParametroFolhaValor(this, nome, valor);
        valores.add(parametroValor);
        return parametroValor;
    }
}
