package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.CaseAssignmentEntity;
import gov.tdms.conveyancer.domain.FieldVisitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FieldVisitRepository extends JpaRepository<FieldVisitEntity, UUID> {

    List<FieldVisitEntity> findByAssignmentOrderByCreatedAtAsc(CaseAssignmentEntity assignment);
}
