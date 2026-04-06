package ml.dgabe.service;

import ml.dgabe.entity.Occupancy;
import ml.dgabe.exception.NotFoundException;
import ml.dgabe.repository.BuildingRepository;
import ml.dgabe.repository.OccupancyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OccupancyService {

    @Autowired
    private OccupancyRepository occupancyRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    public List<Occupancy> getOccupanciesByBuilding(UUID buildingId) {
        if (!buildingRepository.existsById(buildingId)) {
            throw new NotFoundException("Bâtiment introuvable");
        }
        return occupancyRepository.findByBuildingIdOrderByStartDateDesc(buildingId);
    }
}
