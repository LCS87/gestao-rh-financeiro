package br.com.callcenter.modulooperacao.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "equipe_campanha",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_equipe_campanha",
                columnNames = {"campanha_id", "equipe_id"}
        )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipeCampanha {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "campanha_id", nullable = false)
    private UUID campanhaId;

    @Column(name = "equipe_id", nullable = false)
    private UUID equipeId;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        if (dataInicio == null) {
            dataInicio = LocalDate.now();
        }
    }
}
