package ml.dgabe.service;

import ml.dgabe.dto.*;
import ml.dgabe.entity.Building;
import ml.dgabe.entity.HistoryEvent;
import ml.dgabe.entity.Occupancy;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import ml.dgabe.enums.EventType;
import ml.dgabe.exception.BusinessRuleException;
import ml.dgabe.exception.NotFoundException;
import ml.dgabe.repository.BuildingRepository;
import ml.dgabe.repository.HistoryEventRepository;
import ml.dgabe.repository.OccupancyRepository;
import ml.dgabe.util.UtmConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private OccupancyRepository occupancyRepository;

    @Autowired
    private HistoryEventRepository historyEventRepository;

    @Autowired
    private IdentifiantGenerator identifiantGenerator;

    public Page<Building> findAll(Specification<Building> spec, Pageable pageable) {
        return buildingRepository.findAll(spec, pageable);
    }

    public Building findById(UUID id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bâtiment introuvable"));
    }

    public Building createBuilding(BuildingCreateDTO dto) {
        Building building = new Building();
        building.setIdentifiantSigbae(identifiantGenerator.generateIdentifiantSigbae(dto.getBuildingType()));
        building.setCode(dto.getCode());
        building.setBuildingType(dto.getBuildingType());
        building.setStatut(dto.getStatut());
        building.setRegion(dto.getRegion());
        building.setLocalisation(dto.getLocalisation());
        building.setAdresse(dto.getAdresse());
        building.setRefAffectation(dto.getRefAffectation());
        building.setNbreBatiments(dto.getNbreBatiments());
        building.setRefParcelle(dto.getRefParcelle());
        building.setObservations(dto.getObservations());
        
        building.setCoordUtmE(dto.getCoordUtmE());
        building.setCoordUtmN(dto.getCoordUtmN());
        
        // Si conversion UTM ou GPS direct
        if (dto.getLat() != null && dto.getLng() != null) {
            building.setLat(dto.getLat());
            building.setLng(dto.getLng());
        } else if (dto.getCoordUtmE() != null && dto.getCoordUtmN() != null) {
            Double[] coords = UtmConverter.convertToWgs84(dto.getCoordUtmE(), dto.getCoordUtmN());
            if (coords != null) {
                building.setLat(coords[0]);
                building.setLng(coords[1]);
            }
        }

        building = buildingRepository.save(building);

        // Enregistrer l'occupation initiale si fournie
        if (dto.getOccupantInitial() != null && dto.getUsageInitial() != null) {
            Occupancy occ = new Occupancy(building, dto.getOccupantInitial(), dto.getUsageInitial(), LocalDate.now());
            occ.setRefDocument(dto.getRefAffectation());
            occupancyRepository.save(occ);
        }

        // Enregistrer HistoryEvent CREATION
        Map<String, Object> newValue = new HashMap<>();
        newValue.put("identifiantSigbae", building.getIdentifiantSigbae());
        historyEventRepository.save(new HistoryEvent(building, EventType.CREATION, null, newValue));

        return building;
    }

    public Building changeStatut(UUID id, StatutChangeDTO dto) {
        Building building = findById(id);

        if (building.getBuildingType() == BuildingType.PUBLIC && dto.getNouveauStatut() == BuildingStatut.EXPIRE) {
            throw new BusinessRuleException("Le statut EXPIRE est INTERDIT sur un bâtiment PUBLIC");
        }

        BuildingStatut oldStatut = building.getStatut();
        building.setStatut(dto.getNouveauStatut());
        building = buildingRepository.save(building);

        Map<String, Object> oldValue = new HashMap<>();
        oldValue.put("statut", oldStatut.name());

        Map<String, Object> newValue = new HashMap<>();
        newValue.put("statut", dto.getNouveauStatut().name());
        newValue.put("motif", dto.getMotif());

        historyEventRepository.save(new HistoryEvent(building, EventType.STATUT_CHANGE, oldValue, newValue));

        return building;
    }

    public Building archiveBuilding(UUID id) {
        Building building = findById(id);
        
        BuildingStatut oldStatut = building.getStatut();
        building.setStatut(BuildingStatut.ARCHIVE);
        building.setArchived(true);
        building = buildingRepository.save(building);

        Map<String, Object> oldValue = new HashMap<>();
        oldValue.put("statut", oldStatut.name());
        oldValue.put("archived", false);

        Map<String, Object> newValue = new HashMap<>();
        newValue.put("statut", BuildingStatut.ARCHIVE.name());
        newValue.put("archived", true);

        historyEventRepository.save(new HistoryEvent(building, EventType.ARCHIVE, oldValue, newValue));

        return building;
    }

    public Occupancy changeOccupant(UUID id, OccupancyCreateDTO dto) {
        Building building = findById(id);
        LocalDate today = LocalDate.now();

        Map<String, Object> oldValue = new HashMap<>();
        
        occupancyRepository.findByBuildingIdAndEndDateIsNull(id).ifPresent(o -> {
            o.setEndDate(today);
            occupancyRepository.save(o);
            oldValue.put("occupant", o.getOccupant());
            oldValue.put("usage", o.getUsage());
        });

        Occupancy newOccupancy = new Occupancy(building, dto.getOccupant(), dto.getUsage(), today);
        newOccupancy.setRefDocument(dto.getRefDocument());
        newOccupancy.setNotes(dto.getNotes());
        newOccupancy = occupancyRepository.save(newOccupancy);

        Map<String, Object> newValue = new HashMap<>();
        newValue.put("occupant", newOccupancy.getOccupant());
        newValue.put("usage", newOccupancy.getUsage());
        newValue.put("refDocument", newOccupancy.getRefDocument());

        historyEventRepository.save(new HistoryEvent(building, EventType.OCCUPANT_CHANGE, oldValue, newValue));

        return newOccupancy;
    }

    public List<HistoryEvent> getHistory(UUID id) {
        // Valide l'existence
        findById(id);
        return historyEventRepository.findByBuildingIdOrderByCreatedAtDesc(id);
    }
    
    public List<BuildingMapDTO> getBuildingsForMap() {
        return buildingRepository.findAllForMap().stream().map(b -> {
            BuildingMapDTO dto = new BuildingMapDTO();
            dto.setId(b.getId());
            dto.setLat(b.getLat());
            dto.setLng(b.getLng());
            dto.setIdentifiantSigbae(b.getIdentifiantSigbae());
            dto.setRegion(b.getRegion());
            dto.setBuildingType(b.getBuildingType());
            dto.setStatut(b.getStatut());
            
            if (b.getOccupancies() != null) {
                b.getOccupancies().stream()
                 .filter(o -> o.getEndDate() == null)
                 .findFirst()
                 .ifPresent(o -> dto.setUsage(o.getUsage()));
            }
            
            if (b.getBuildingType() == BuildingType.BAILLER && b.getBail() != null) {
                dto.setStatutBail(b.getBail().getStatut());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
}
