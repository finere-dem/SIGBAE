package ml.dgabe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ml.dgabe.enums.BuildingStatut;

@Data
public class StatutChangeDTO {
    
    @NotNull(message = "Le nouveau statut est obligatoire")
    private BuildingStatut nouveauStatut;

    @NotBlank(message = "Le motif du changement de statut est obligatoire")
    private String motif;
}
