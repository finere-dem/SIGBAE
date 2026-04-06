package ml.dgabe.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "buildings")
@Getter
@Setter
@NoArgsConstructor
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "identifiant_sigbae", unique = true, nullable = false)
    private String identifiantSigbae;

    @Column(unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "building_type", nullable = false)
    private BuildingType buildingType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BuildingStatut statut;

    private String region;
    private String localisation;
    private String adresse;

    @Column(name = "ref_affectation")
    private String refAffectation;

    @Column(name = "nbre_batiments")
    private Integer nbreBatiments;

    @Column(name = "ref_parcelle")
    private String refParcelle;

    private Double lat;
    private Double lng;

    @Column(name = "coord_utm_e")
    private String coordUtmE;

    @Column(name = "coord_utm_n")
    private String coordUtmN;

    private String observations;

    @Column(nullable = false)
    private Boolean archived = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @JsonIgnore
    @OneToOne(mappedBy = "building", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Bail bail;

    @JsonIgnore
    @OneToMany(mappedBy = "building", fetch = FetchType.LAZY)
    private List<Occupancy> occupancies = new ArrayList<>();

}
