package ml.dgabe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;

@Data
public class BuildingCreateDTO {

    private String code;

    @NotNull(message = "Le type de bâtiment est obligatoire")
    private BuildingType buildingType;

    @NotNull(message = "Le statut est obligatoire")
    private BuildingStatut statut;

    @NotBlank(message = "La région est obligatoire")
    private String region;

    @NotBlank(message = "La localisation est obligatoire")
    private String localisation;

    private String adresse;
    private String refAffectation;
    private Integer nbreBatiments;
    private String refParcelle;
    
    // Pour la création initiale ou maj GPS
    private Double lat;
    private Double lng;
    private String coordUtmE;
    private String coordUtmN;
    
    private String observations;

    // Infos d'occupation initiales (si présentes)
    private String occupantInitial;
    private String usageInitial;
}
