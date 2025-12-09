package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.BeneficiaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, UUID> {
}
