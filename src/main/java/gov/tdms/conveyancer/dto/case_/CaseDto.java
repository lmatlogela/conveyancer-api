package gov.tdms.conveyancer.dto.case_;

import gov.tdms.conveyancer.domain.CaseStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class CaseDto {
    private UUID id;
    private String reference;
    private CaseStatus status;
    private UUID firmId;
    private UUID beneficiaryId;
    private String beneficiaryName;
    private Instant createdAt;
    private Instant updatedAt;
}

