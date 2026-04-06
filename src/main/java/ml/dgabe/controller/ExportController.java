package ml.dgabe.controller;

import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/export")
@CrossOrigin("*")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @GetMapping
    public ResponseEntity<byte[]> exportBuildings(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String usage,
            @RequestParam(required = false) BuildingType buildingType,
            @RequestParam(required = false) String statut) throws IOException {

        BuildingStatut statutEnum = null;
        if (statut != null && !statut.isBlank()) {
            try { statutEnum = BuildingStatut.valueOf(statut); } catch (IllegalArgumentException ignored) {}
        }

        byte[] excelContent = exportService.exportBuildingsToExcel(search, region, buildingType, statutEnum, usage);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "buildings_export.xlsx");
        
        return ResponseEntity.ok().headers(headers).body(excelContent);
    }


    @GetMapping("/baillers")
    public ResponseEntity<byte[]> exportBaillers() throws IOException {
        byte[] excelContent = exportService.exportBaillersToExcel();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "baillers.xlsx");
        
        return ResponseEntity.ok().headers(headers).body(excelContent);
    }
}
