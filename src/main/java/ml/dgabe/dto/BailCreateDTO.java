package ml.dgabe.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ml.dgabe.enums.PeriodiciteLover;
import ml.dgabe.enums.StatutBail;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BailCreateDTO {

    @NotBlank(message = "Le nom du propriétaire est obligatoire")
    private String proprietaireNom;

    private String proprietaireContact;
    private String proprietaireAdresse;

    @NotBlank(message = "Le numéro de contrat est obligatoire")
    private String numContratBail;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebutBail;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFinBail;

    @NotNull(message = "Le montant du loyer est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le loyer doit être strictement positif")
    private BigDecimal montantLoyer;

    @NotNull(message = "La périodicité est obligatoire")
    private PeriodiciteLover periodicite;

    @NotNull(message = "Le statut du bail est obligatoire")
    private StatutBail statut;

    private String conditionsBail;
    private String docBailUrl;
}
