package gov.tdms.conveyancer.dto.case_;

import lombok.Data;

import java.util.UUID;

@Data
public class CaseAssignmentRequest {
    private UUID toFirmId;
    private UUID assignedUserId;
    private String reason;
}
