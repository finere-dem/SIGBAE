package ml.dgabe.dto;

import lombok.Data;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.enums.StatutBail;

import java.util.UUID;

@Data
public class BuildingMapDTO {
    private UUID id;
    private Double lat;
    private Double lng;
    private String identifiantSigbae;
    private String region;
    private String usage;
    private BuildingType buildingType;
    private BuildingStatut statut;
    private StatutBail statutBail; // Seulement si BAILLER
}
