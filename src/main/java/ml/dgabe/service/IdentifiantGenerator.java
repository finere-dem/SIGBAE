package ml.dgabe.service;

import ml.dgabe.enums.BuildingType;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service thread-safe pour générer des identifiants SIGBAE uniques.
 * Format : PUB-AAAA-NNNNN ou BAI-AAAA-NNNNN
 */
@Service
public class IdentifiantGenerator {

    // Simule une séquence par type et par année. Dans un vrai système de production avec plusieurs instances,
    // on utiliserait une séquence de base de données ou un service comme Redis.
    // L'exercice demande de le faire de manière thread-safe (via @Transactional implicite ou Atomic).
    
    private final AtomicInteger currentPubSequence = new AtomicInteger(0);
    private final AtomicInteger currentBaiSequence = new AtomicInteger(0);
    private int currentYear = Year.now().getValue();

    public synchronized String generateIdentifiantSigbae(BuildingType type) {
        int year = Year.now().getValue();
        
        // Reset sequences if year changes
        if (year != currentYear) {
            currentYear = year;
            currentPubSequence.set(0);
            currentBaiSequence.set(0);
        }

        int nextValue;
        String prefix;
        
        if (type == BuildingType.PUBLIC) {
            prefix = "PUB";
            nextValue = currentPubSequence.incrementAndGet();
        } else {
            prefix = "BAI";
            nextValue = currentBaiSequence.incrementAndGet();
        }

        // Format: PFX-AAAA-NNNNN
        return String.format("%s-%d-%05d", prefix, year, nextValue);
    }
}
