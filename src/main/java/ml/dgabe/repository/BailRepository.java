package ml.dgabe.repository;

import ml.dgabe.entity.Bail;
import ml.dgabe.enums.StatutBail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BailRepository extends JpaRepository<Bail, UUID> {

    Optional<Bail> findByBuildingIdAndStatut(UUID buildingId, StatutBail statut);
    
    // Pour vérifier qu'il n'y a qu'un seul bail actif
    boolean existsByBuildingIdAndStatut(UUID buildingId, StatutBail statut);

    // Pour le scheduler - trouver les baux expirés non mis à jour
    List<Bail> findByStatutAndDateFinBailBefore(StatutBail statut, LocalDate date);

    // Pour le scheduler - trouver les échéances à venir (alertes)
    List<Bail> findByStatutAndDateFinBailBetween(StatutBail statut, LocalDate start, LocalDate end);
    
    List<Bail> findAllByStatut(StatutBail statut);
}
