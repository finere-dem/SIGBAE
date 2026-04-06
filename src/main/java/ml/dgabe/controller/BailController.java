package ml.dgabe.controller;

import ml.dgabe.entity.Bail;
import ml.dgabe.enums.StatutBail;
import ml.dgabe.repository.BailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/baillers")
@CrossOrigin("*")
public class BailController {

    @Autowired
    private BailRepository bailRepository;

    @GetMapping("/alertes")
    public ResponseEntity<Map<String, Object>> getAlertes() {
        LocalDate today = LocalDate.now();
        List<Bail> alertes30j = bailRepository.findByStatutAndDateFinBailBetween(StatutBail.ACTIF, today, today.plusDays(30));
        List<Bail> alertes90j = bailRepository.findByStatutAndDateFinBailBetween(StatutBail.ACTIF, today, today.plusDays(90));
        List<Bail> expires = bailRepository.findByStatutAndDateFinBailBefore(StatutBail.ACTIF, today);

        Map<String, Object> data = new HashMap<>();
        data.put("expireDans30Jours", alertes30j);
        data.put("expireDans90Jours", alertes90j);
        data.put("dejaExpires", expires);

        Map<String, Object> response = new HashMap<>();
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}
