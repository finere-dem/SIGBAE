package ml.dgabe.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "occupancies")
@Getter
@Setter
@NoArgsConstructor
public class Occupancy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(nullable = false)
    private String occupant;

    @Column(nullable = false)
    private String usage;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "ref_document")
    private String refDocument;

    private String notes;

    @Column(name = "changed_by")
    private String changedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
    
    public Occupancy(Building building, String occupant, String usage, LocalDate startDate) {
        this.building = building;
        this.occupant = occupant;
        this.usage = usage;
        this.startDate = startDate;
    }
}
