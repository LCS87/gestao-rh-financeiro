package br.com.callcenter.modulorecrutamento.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "entrevistas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entrevista {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "candidatura_id", nullable = false)
    private UUID candidaturaId;

    @Column(name = "etapa_id")
    private UUID etapaId;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoEntrevista tipo;

    @Column(length = 255)
    private String local;

    @Column(name = "entrevistador_id")
    private UUID entrevistadorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusEntrevista status;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(precision = 5, scale = 2)
    private BigDecimal nota;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime agora = LocalDateTime.now();
        createdAt = agora;
        updatedAt = agora;
        if (tipo == null) tipo = TipoEntrevista.ONLINE;
        if (status == null) status = StatusEntrevista.AGENDADA;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
