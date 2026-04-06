package ml.dgabe.scheduler;

import ml.dgabe.entity.Bail;
import ml.dgabe.entity.HistoryEvent;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.EventType;
import ml.dgabe.enums.StatutBail;
import ml.dgabe.repository.BailRepository;
import ml.dgabe.repository.HistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BailAlertScheduler {

    @Autowired
    private BailRepository bailRepository;

    @Autowired
    private HistoryEventRepository historyEventRepository;

    @Scheduled(cron = "0 0 8 * * *") // tous les matins à 8h00
    @Transactional
    public void checkBailExpiries() {
        LocalDate today = LocalDate.now();

        // 1. Marquer automatiquement les bails expirés
        List<Bail> expiredBails = bailRepository.findByStatutAndDateFinBailBefore(StatutBail.ACTIF, today);
        
        expiredBails.forEach(bail -> {
            bail.setStatut(StatutBail.EXPIRE);
            
            BuildingStatut oldStatut = bail.getBuilding().getStatut();
            bail.getBuilding().setStatut(BuildingStatut.EXPIRE);
            
            bailRepository.save(bail);
            
            // Enregistrer HistoryEvent STATUT_CHANGE automatique
            Map<String, Object> oldValue = new HashMap<>();
            oldValue.put("statut", oldStatut.name());
            oldValue.put("statutBail", StatutBail.ACTIF.name());

            Map<String, Object> newValue = new HashMap<>();
            newValue.put("statut", BuildingStatut.EXPIRE.name());
            newValue.put("statutBail", StatutBail.EXPIRE.name());
            newValue.put("motif", "Expiration automatique du bail au " + today.toString());

            historyEventRepository.save(new HistoryEvent(bail.getBuilding(), EventType.STATUT_CHANGE, oldValue, newValue));
        });

        // 2 & 3. Seront exposés par l'API /baillers/alertes
        // Exécution de logs si nécessaire
        System.out.println("Scheduler exécuté: " + expiredBails.size() + " baux ont expiré.");
    }
}
