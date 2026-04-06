package ml.dgabe.repository;

import ml.dgabe.entity.Building;
import ml.dgabe.enums.BuildingStatut;
import ml.dgabe.enums.BuildingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
@Repository
public interface BuildingRepository extends JpaRepository<Building, UUID>, JpaSpecificationExecutor<Building> {

    Optional<Building> findByIdentifiantSigbae(String identifiantSigbae);
    
    Optional<Building> findByCode(String code);

    // Pour l'export STATS
    long countByBuildingType(BuildingType type);
    long countByStatut(BuildingStatut statut);
    long countByRegion(String region);
    
    @Query("SELECT COUNT(b) FROM Building b WHERE b.lat IS NOT NULL AND b.lng IS NOT NULL")
    long countWithGps();

    // Pour l'export EXCEL — charge tous les bâtiments + occupancies en 1 seule requête SQL
    @EntityGraph(attributePaths = {"occupancies"})
    @Query("SELECT DISTINCT b FROM Building b WHERE b.archived = false")
    List<Building> findAllForExport();

    // Léger pour la carte
    @EntityGraph(attributePaths = {"bail", "occupancies"})
    @Query("SELECT DISTINCT b FROM Building b WHERE b.archived = false AND b.lat IS NOT NULL AND b.lng IS NOT NULL")
    List<Building> findAllForMap();
}
