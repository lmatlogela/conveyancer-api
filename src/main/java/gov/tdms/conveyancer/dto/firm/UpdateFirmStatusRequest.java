package gov.tdms.conveyancer.dto.firm;

import gov.tdms.conveyancer.domain.FirmStatus;
import lombok.Data;

@Data
public class UpdateFirmStatusRequest {
    private FirmStatus status;
}
