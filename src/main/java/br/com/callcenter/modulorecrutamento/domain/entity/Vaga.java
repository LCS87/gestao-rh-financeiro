package br.com.callcenter.modulorecrutamento.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vagas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(name = "departamento_id")
    private UUID departamentoId;

    @Column(name = "cargo_id")
    private UUID cargoId;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(columnDefinition = "TEXT")
    private String requisitos;

    @Column(name = "quantidade_vagas", nullable = false)
    private Integer quantidadeVagas;

    @Column(name = "tipo_contrato", length = 30)
    private String tipoContrato;

    @Column(length = 30)
    private String modalidade;

    @Column(length = 120)
    private String localidade;

    @Column(name = "salario_minimo", precision = 10, scale = 2)
    private BigDecimal salarioMinimo;

    @Column(name = "salario_maximo", precision = 10, scale = 2)
    private BigDecimal salarioMaximo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VagaStatus status;

    @Column(name = "data_abertura", nullable = false)
    private LocalDate dataAbertura;

    @Column(name = "data_fechamento")
    private LocalDate dataFechamento;

    @Column(name = "responsavel_id")
    private UUID responsavelId;

    @Column(name = "etapas_template", columnDefinition = "TEXT")
    private String etapasTemplate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime agora = LocalDateTime.now();
        createdAt = agora;
        updatedAt = agora;
        if (status == null) status = VagaStatus.ABERTA;
        if (dataAbertura == null) dataAbertura = LocalDate.now();
        if (quantidadeVagas == null) quantidadeVagas = 1;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
