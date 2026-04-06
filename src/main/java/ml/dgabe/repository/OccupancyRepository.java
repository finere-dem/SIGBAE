package ml.dgabe.repository;

import ml.dgabe.entity.Building;
import ml.dgabe.entity.Occupancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OccupancyRepository extends JpaRepository<Occupancy, UUID> {

    List<Occupancy> findByBuildingIdOrderByStartDateDesc(UUID buildingId);

    // Trouve l'occupation active (end_date est null)
    Optional<Occupancy> findByBuildingIdAndEndDateIsNull(UUID buildingId);
}
