package br.com.callcenter.moduloclientes.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "contratos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @Column(length = 500)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "modelo_cobranca", nullable = false, length = 30)
    @Builder.Default
    private ModeloCobranca modeloCobranca = ModeloCobranca.POSICAO;

    @Column(name = "valor_mensal", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal valorMensal = BigDecimal.ZERO;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(length = 200)
    private String sla;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusContrato status = StatusContrato.ATIVO;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (status == null) {
            status = StatusContrato.ATIVO;
        }
        if (modeloCobranca == null) {
            modeloCobranca = ModeloCobranca.POSICAO;
        }
        if (valorMensal == null) {
            valorMensal = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }

    public enum StatusContrato {
        ATIVO, SUSPENSO, ENCERRADO
    }

    public enum ModeloCobranca {
        POSICAO, HORA, ATENDIMENTO, VENDA, MISTO
    }
}
