package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.CaseEntity;
import gov.tdms.conveyancer.domain.CaseStatus;
import gov.tdms.conveyancer.domain.FirmEntity;
import gov.tdms.conveyancer.domain.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CaseRepository extends JpaRepository<CaseEntity, UUID> {

    Page<CaseEntity> findByStatus(CaseStatus status, Pageable pageable);

    Page<CaseEntity> findByFirm(FirmEntity firm, Pageable pageable);
}
