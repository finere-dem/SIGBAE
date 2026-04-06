package ml.dgabe.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ml.dgabe.enums.PeriodiciteLover;
import ml.dgabe.enums.StatutBail;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bails")
@Getter
@Setter
@NoArgsConstructor
public class Bail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", unique = true, nullable = false)
    private Building building;

    @Column(name = "proprietaire_nom", nullable = false)
    private String proprietaireNom;

    @Column(name = "proprietaire_contact")
    private String proprietaireContact;

    @Column(name = "proprietaire_adresse")
    private String proprietaireAdresse;

    @Column(name = "num_contrat_bail", unique = true, nullable = false)
    private String numContratBail;

    @Column(name = "date_debut_bail", nullable = false)
    private LocalDate dateDebutBail;

    @Column(name = "date_fin_bail", nullable = false)
    private LocalDate dateFinBail;

    @Column(name = "montant_loyer", nullable = false)
    private BigDecimal montantLoyer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PeriodiciteLover periodicite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutBail statut;

    @Column(name = "conditions_bail")
    private String conditionsBail;

    @Column(name = "doc_bail_url")
    private String docBailUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
