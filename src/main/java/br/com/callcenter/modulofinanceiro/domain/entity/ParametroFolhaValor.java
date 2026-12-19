package br.com.callcenter.modulofinanceiro.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;

@Entity
@Table(name = "parametro_folha_valor")
@Getter
public class ParametroFolhaValor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parametro_id", nullable = false)
    private ParametroFolha parametro;

    @Column(nullable = false, length = 40)
    private String nome;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valor;

    protected ParametroFolhaValor() {
    }

    ParametroFolhaValor(ParametroFolha parametro, String nome, BigDecimal valor) {
        this.parametro = parametro;
        this.nome = nome;
        this.valor = valor;
    }
}
