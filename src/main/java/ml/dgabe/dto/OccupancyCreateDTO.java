package ml.dgabe.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OccupancyCreateDTO {
    @NotBlank(message = "L'occupant est obligatoire")
    private String occupant;

    @NotBlank(message = "L'usage est obligatoire")
    private String usage;

    @NotBlank(message = "La référence ou le motif est obligatoire")
    private String refDocument;
    
    private String notes;
}
