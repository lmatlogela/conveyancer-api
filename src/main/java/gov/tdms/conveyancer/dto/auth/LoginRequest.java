package gov.tdms.conveyancer.dto.auth;

import gov.tdms.conveyancer.domain.UserRole;
import lombok.Data;

import java.util.UUID;

@Data
public class LoginRequest {
    private String email;
    private String password;
}

