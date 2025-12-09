package gov.tdms.conveyancer.dto.firm;

import gov.tdms.conveyancer.domain.FirmStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class FirmDto {
    private UUID id;
    private String name;
    private String practiceNumber;
    private String address;
    private String phone;
    private String email;
    private Integer activeCases;
    private Integer riskScore;
    private FirmStatus status;
}

