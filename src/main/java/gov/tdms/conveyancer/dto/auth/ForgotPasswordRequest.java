package gov.tdms.conveyancer.dto.auth;

import lombok.Data;

@Data
public class ForgotPasswordRequest {
    private String email;
}
