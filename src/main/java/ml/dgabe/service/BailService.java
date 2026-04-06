package ml.dgabe.service;

import ml.dgabe.dto.BailCreateDTO;
import ml.dgabe.entity.Bail;
import ml.dgabe.entity.Building;
import ml.dgabe.entity.HistoryEvent;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.enums.EventType;
import ml.dgabe.enums.StatutBail;
import ml.dgabe.exception.BusinessRuleException;
import ml.dgabe.exception.NotFoundException;
import ml.dgabe.repository.BailRepository;
import ml.dgabe.repository.BuildingRepository;
import ml.dgabe.repository.HistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class BailService {

    @Autowired
    private BailRepository bailRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private HistoryEventRepository historyEventRepository;

    public Bail getBailActif(UUID buildingId) {
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new NotFoundException("Bâtiment introuvable"));

        if (building.getBuildingType() == BuildingType.PUBLIC) {
            throw new NotFoundException("Les bâtiments publics n'ont pas de bail");
        }

        return bailRepository.findByBuildingIdAndStatut(buildingId, StatutBail.ACTIF)
                .orElseThrow(() -> new NotFoundException("Aucun bail actif pour ce bâtiment"));
    }

    public Bail creerOuRenouvelerBail(UUID buildingId, BailCreateDTO dto) {
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new NotFoundException("Bâtiment introuvable"));

        if (building.getBuildingType() == BuildingType.PUBLIC) {
            throw new BusinessRuleException("Un bâtiment PUBLIC ne peut PAS avoir de bail");
        }

        Map<String, Object> oldValue = new HashMap<>();

        // Traiter le remplacement de l'ancien bail actif si présent
        bailRepository.findByBuildingIdAndStatut(buildingId, StatutBail.ACTIF).ifPresent(ancien -> {
            ancien.setStatut(StatutBail.RESILIE);
            bailRepository.save(ancien);
            
            oldValue.put("numContratBail", ancien.getNumContratBail());
            oldValue.put("statut", ancien.getStatut());
            oldValue.put("dateFinBail", ancien.getDateFinBail().toString());
        });

        // Supprimer l'éventuel bail rattaché pour éviter la contrainte OneToOne (si remplaçant le même ID, ça casse OneToOne)
        // Mais Building <-> Bail est OneToOne. Ainsi un bâtiment n'a qu'un Bail dans son historique relié à la Foreign Key OneToOne
        // Wait, la spécification dit @OneToOne. Ce qui signifie 1 bâtiment = 1 bail maximum dans la table bails.
        // Or "RB-03 : Le renouvellement de bail ARCHIVE l'ancien (StatutBail=RESILIE) sans le supprimer".
        // Si OneToOne sur building_id UNIQUE, on ne peut physiquement pas avoir 2 baux pour le même bâtiment.
        // Je dois donc faire un UPDATE de l'enregistrement dans la table Bail pour ne pas violer la contrainte d'unicité OneToOne sur building_id.
        
        Bail bail = bailRepository.findById(building.getId()).orElse(new Bail());
        bail.setBuilding(building);
        
        // Mettre à jour les données
        bail.setProprietaireNom(dto.getProprietaireNom());
        bail.setProprietaireContact(dto.getProprietaireContact());
        bail.setProprietaireAdresse(dto.getProprietaireAdresse());
        bail.setNumContratBail(dto.getNumContratBail());
        bail.setDateDebutBail(dto.getDateDebutBail());
        bail.setDateFinBail(dto.getDateFinBail());
        bail.setMontantLoyer(dto.getMontantLoyer());
        bail.setPeriodicite(dto.getPeriodicite());
        bail.setStatut(StatutBail.ACTIF); // On force ACTIF sur le nouveau/renouvelé
        bail.setConditionsBail(dto.getConditionsBail());
        bail.setDocBailUrl(dto.getDocBailUrl());

        bail = bailRepository.save(bail);

        Map<String, Object> newValue = new HashMap<>();
        newValue.put("numContratBail", bail.getNumContratBail());
        newValue.put("statut", bail.getStatut().name());
        newValue.put("dateFinBail", bail.getDateFinBail().toString());

        historyEventRepository.save(new HistoryEvent(
                building, oldValue.isEmpty() ? EventType.CREATION : EventType.BAIL_RENOUVELLEMENT, oldValue, newValue));

        return bail;
    }

    public Bail resilierBail(UUID buildingId) {
        Bail bail = getBailActif(buildingId);
        
        bail.setStatut(StatutBail.RESILIE);
        bail = bailRepository.save(bail);

        Map<String, Object> oldValue = new HashMap<>();
        oldValue.put("numContratBail", bail.getNumContratBail());
        oldValue.put("statut", StatutBail.ACTIF.name());

        Map<String, Object> newValue = new HashMap<>();
        newValue.put("statut", StatutBail.RESILIE.name());

        historyEventRepository.save(new HistoryEvent(bail.getBuilding(), EventType.BAIL_RESILIATION, oldValue, newValue));

        return bail;
    }
}
