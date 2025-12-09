package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.PaymentEntity;
import gov.tdms.conveyancer.domain.PaymentStatus;
import gov.tdms.conveyancer.domain.CaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    Page<PaymentEntity> findByStatus(PaymentStatus status, Pageable pageable);

    Page<PaymentEntity> findByCaseEntity(CaseEntity caseEntity, Pageable pageable);
}
