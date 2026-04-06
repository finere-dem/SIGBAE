package ml.dgabe.service;

import ml.dgabe.entity.Bail;
import ml.dgabe.entity.Building;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.enums.StatutBail;
import ml.dgabe.repository.BailRepository;
import ml.dgabe.repository.BuildingRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExportService {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private BailRepository bailRepository;

    /**
     * Export des bâtiments avec JOIN FETCH en une seule requête SQL.
     * Filtres dynamiques passés via paramètres nommés.
     */
    public byte[] exportBuildingsToExcel(
            String search, String region, BuildingType buildingType,
            BuildingStatut statut, String usage) throws IOException {

        // Construction dynamique de JPQL — JOIN FETCH garantit 1 seule requête SQL
        StringBuilder jpql = new StringBuilder(
            "SELECT DISTINCT b FROM Building b LEFT JOIN FETCH b.occupancies o WHERE b.archived = false");

        List<String> conditions = new ArrayList<>();
        if (search != null && !search.isBlank())
            conditions.add("LOWER(b.identifiantSigbae) LIKE :search");
        if (region != null && !region.isBlank())
            conditions.add("b.region = :region");
        if (buildingType != null)
            conditions.add("b.buildingType = :buildingType");
        if (statut != null)
            conditions.add("b.statut = :statut");
        if (usage != null && !usage.isBlank())
            conditions.add("(LOWER(o.usage) LIKE :usage AND o.endDate IS NULL)");

        for (String cond : conditions) jpql.append(" AND ").append(cond);

        TypedQuery<Building> query = em.createQuery(jpql.toString(), Building.class);

        if (search != null && !search.isBlank()) query.setParameter("search", "%" + search.toLowerCase() + "%");
        if (region != null && !region.isBlank()) query.setParameter("region", region);
        if (buildingType != null) query.setParameter("buildingType", buildingType);
        if (statut != null) query.setParameter("statut", statut);
        if (usage != null && !usage.isBlank()) query.setParameter("usage", "%" + usage.toLowerCase() + "%");

        List<Building> buildings = query.getResultList();

        // Génération Excel
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Bâtiments");
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Identifiant SIGBAE", "Type", "Statut", "Région", "Localisation", "Usage Actuel"};
            for (int i = 0; i < columns.length; i++) headerRow.createCell(i).setCellValue(columns[i]);

            int rowIdx = 1;
            for (Building b : buildings) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(b.getIdentifiantSigbae());
                row.createCell(1).setCellValue(b.getBuildingType().name());
                row.createCell(2).setCellValue(b.getStatut().name());
                row.createCell(3).setCellValue(b.getRegion() != null ? b.getRegion() : "");
                row.createCell(4).setCellValue(b.getLocalisation() != null ? b.getLocalisation() : "");
                // Les occupancies sont déjà en mémoire grâce au JOIN FETCH
                String usageActuel = b.getOccupancies().stream()
                        .filter(o -> o.getEndDate() == null)
                        .map(o -> o.getUsage())
                        .findFirst().orElse("");
                row.createCell(5).setCellValue(usageActuel);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }


    public byte[] exportBaillersToExcel() throws IOException {
        List<Bail> bails = bailRepository.findAllByStatut(StatutBail.ACTIF);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Baux Actifs");

            // En-tête (export comptable)
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Identifiant", "Propriétaire", "Loyer (FCFA)", "Échéance", "Statut", "Région"};
            
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Lignes
            int rowIdx = 1;
            for (Bail bail : bails) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(bail.getBuilding().getIdentifiantSigbae());
                row.createCell(1).setCellValue(bail.getProprietaireNom());
                row.createCell(2).setCellValue(bail.getMontantLoyer().doubleValue());
                
                Cell dateCell = row.createCell(3);
                dateCell.setCellValue(bail.getDateFinBail().toString());
                
                row.createCell(4).setCellValue(bail.getStatut().name());
                row.createCell(5).setCellValue(bail.getBuilding().getRegion());
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
