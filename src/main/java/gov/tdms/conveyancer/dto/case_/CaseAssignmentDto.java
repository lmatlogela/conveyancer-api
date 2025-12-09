package gov.tdms.conveyancer.dto.case_;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class CaseAssignmentDto {
    private UUID id;
    private UUID caseId;
    private UUID fromFirmId;
    private UUID toFirmId;
    private UUID assignedUserId;
    private String reason;
    private Instant createdAt;
}
