package ml.dgabe.scripts;

import ml.dgabe.dto.BuildingCreateDTO;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.service.BuildingService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@Component
@Profile("import")
public class ImportRecensement implements CommandLineRunner {

    @Autowired
    private BuildingService buildingService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Démarrage de l'import des données RECENSEMENT_NATIONAL_30_06_2022.xlsx");

        String filePath = "RECENSEMENT_NATIONAL_30.06.2022.xlsx"; // Doit être à la racine ou chemin complet
        int importedCount = 0;
        int validGpsCount = 0;

        List<String> sheetNames = Arrays.asList("Recap Bko", "Recap Kayes", "recap Kkro", "recap Sikasso", "recap Segou");

        try (InputStream inp = new FileInputStream(filePath);
             Workbook wb = new XSSFWorkbook(inp)) {

            for (String sheetName : sheetNames) {
                Sheet sheet = wb.getSheet(sheetName);
                if (sheet == null) continue;

                // Ligne d'en-tête: 10 (index 9), donc données depuis l'index 10
                int startRow = 10;
                
                for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;

                    // Extrait valeurs
                    String localisation = getCellVal(row, 1);
                    String adresse = getCellVal(row, 2);
                    String occupant = getCellVal(row, 3);
                    String usage = getCellVal(row, 4);
                    String refAffectation = getCellVal(row, 5);
                    
                    Integer nbreBatiments = null;
                    try {
                        String nbStr = getCellVal(row, 6);
                        if (!nbStr.isEmpty()) nbreBatiments = Integer.parseInt(nbStr.replaceAll("\\.0", ""));
                    } catch (Exception e) { }
                    
                    String refParcelle = getCellVal(row, 7);
                    String code = getCellVal(row, 8);
                    
                    String rawGps = getCellVal(row, 9);
                    String coordUtmE = "";
                    String coordUtmN = "";
                    String obs = "";

                    // Gestion intelligente de la colonne GPS (soit fusionnée en 1 col, soit séparée en 2)
                    if (rawGps.contains("\n") || rawGps.contains("\r")) {
                        // Cas: Fusionnées avec saut de ligne
                        String[] parts = rawGps.split("[\n\r]+");
                        coordUtmE = parts[0].trim();
                        if (parts.length > 1) {
                            coordUtmN = parts[1].trim();
                        }
                        obs = getCellVal(row, 10); // Les observations sont décalées à la colonne 10
                    } else if (rawGps.toUpperCase().contains("E") && rawGps.toUpperCase().contains("N")) {
                        // Cas: Fusionnées avec espace "E00617877 N01400663"
                        int idxN = rawGps.toUpperCase().indexOf("N");
                        coordUtmE = rawGps.substring(0, idxN).trim();
                        coordUtmN = rawGps.substring(idxN).trim();
                        obs = getCellVal(row, 10);
                    } else {
                        // Cas: Séparées en 2 colonnes comme dans la spécification initiale
                        coordUtmE = rawGps;
                        coordUtmN = getCellVal(row, 10);
                        obs = getCellVal(row, 11);
                    }

                    if (code.isEmpty() && localisation.isEmpty() && occupant.isEmpty()) {
                        continue; // Ligne vide
                    }

                    // Mapping DTO
                    BuildingCreateDTO dto = new BuildingCreateDTO();
                    dto.setCode(code);
                    dto.setBuildingType(BuildingType.PUBLIC);
                    dto.setStatut(BuildingStatut.ACTIF);
                    
                    // Région déduite de la feuille
                    String region = sheetName.replace("Recap ", "").replace("recap ", "");
                    dto.setRegion(region.substring(0, 1).toUpperCase() + region.substring(1));
                    
                    dto.setLocalisation(localisation.isEmpty() ? "NR" : localisation);
                    dto.setAdresse(adresse);
                    dto.setRefAffectation(refAffectation);
                    dto.setNbreBatiments(nbreBatiments);
                    dto.setRefParcelle(refParcelle);
                    dto.setCoordUtmE(coordUtmE);
                    dto.setCoordUtmN(coordUtmN);
                    dto.setObservations(obs);
                    
                    dto.setOccupantInitial(occupant.isEmpty() ? "NR" : occupant);
                    dto.setUsageInitial(usage.isEmpty() ? "NR" : usage);

                    try {
                        ml.dgabe.entity.Building b = buildingService.createBuilding(dto);
                        importedCount++;
                        if (b.getLat() != null && b.getLng() != null) {
                            validGpsCount++;
                        }
                    } catch (Exception e) {
                        System.err.println("Ligne " + i + " de la feuille " + sheetName + " ignorée (erreur, code potentiellement dupliqué) : " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur globale lors de l'import: " + e.getMessage());
        }

        System.out.println("============== BILAN DE L'IMPORT ==============");
        System.out.println("Total des bâtiments importés : " + importedCount);
        System.out.println("Nombre de géolocalisations (WGS84) valides : " + validGpsCount);
        System.out.println("===============================================");
    }

    private String getCellVal(Row row, int colIdx) {
        if (row.getCell(colIdx) == null) return "";
        try {
            switch (row.getCell(colIdx).getCellType()) {
                case STRING: return row.getCell(colIdx).getStringCellValue().trim();
                case NUMERIC: return String.valueOf(row.getCell(colIdx).getNumericCellValue()).trim();
                default: return "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}
