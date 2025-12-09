package gov.tdms.conveyancer.dto.case_;

import gov.tdms.conveyancer.domain.CaseStatus;
import lombok.Data;

@Data
public class UpdateCaseStatusRequest {
    private CaseStatus status;
}
