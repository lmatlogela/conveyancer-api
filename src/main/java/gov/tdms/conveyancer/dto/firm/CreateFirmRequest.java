package gov.tdms.conveyancer.dto.firm;

import lombok.Data;

@Data
public class CreateFirmRequest {
    private String name;
    private String practiceNumber;
    private String address;
    private String phone;
    private String email;
}
