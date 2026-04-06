package ml.dgabe.dto;

import lombok.Data;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;

import java.time.Instant;
import java.util.UUID;

@Data
public class BuildingResponseDTO {
    private UUID id;
    private String identifiantSigbae;
    private String code;
    private BuildingType buildingType;
    private BuildingStatut statut;
    private String region;
    private String localisation;
    private String adresse;
    private String refAffectation;
    private Integer nbreBatiments;
    private String refParcelle;
    private Double lat;
    private Double lng;
    private String observations;
    private Boolean archived;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Champs extraits de l'occupation active
    private String currentOccupant;
    private String currentUsage;
    
    // Champs si bâtiment type BAILLER (optionnels)
    private BailCreateDTO bailActif;
}
