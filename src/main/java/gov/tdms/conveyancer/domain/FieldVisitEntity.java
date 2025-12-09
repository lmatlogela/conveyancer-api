package gov.tdms.conveyancer.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "field_visits")
public class FieldVisitEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assignment_id")
    private CaseAssignmentEntity assignment;

    private Double lat;
    private Double lng;
    private Double accuracy;

    @Column(length = 2000)
    private String notes;

    private String photoUrl;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
