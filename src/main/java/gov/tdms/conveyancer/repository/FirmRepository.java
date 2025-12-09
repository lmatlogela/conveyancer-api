package gov.tdms.conveyancer.repository;

import gov.tdms.conveyancer.domain.FirmEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FirmRepository extends JpaRepository<FirmEntity, UUID> {
}
