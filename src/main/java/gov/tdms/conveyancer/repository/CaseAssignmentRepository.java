package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.CaseAssignmentEntity;
import gov.tdms.conveyancer.domain.CaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaseAssignmentRepository extends JpaRepository<CaseAssignmentEntity, UUID> {

    List<CaseAssignmentEntity> findByCaseEntityOrderByCreatedAtAsc(CaseEntity caseEntity);
}
