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
@Table(name = "case_assignments")
public class CaseAssignmentEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "case_id")
    private CaseEntity caseEntity;

    @ManyToOne
    @JoinColumn(name = "from_firm_id")
    private FirmEntity fromFirm;

    @ManyToOne(optional = false)
    @JoinColumn(name = "to_firm_id")
    private FirmEntity toFirm;

    @ManyToOne
    @JoinColumn(name = "assigned_user_id")
    private UserEntity assignedUser;

    private String reason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
