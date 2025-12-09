package gov.tdms.conveyancer.dto.auth;

import gov.tdms.conveyancer.domain.UserRole;
import lombok.Data;

import java.util.UUID;

@Data
public class AuthUserDto {
    private UUID id;
    private String fullName;
    private String email;
    private UserRole role;
    private UUID firmId;
    private boolean requiresPasswordChange;
    private boolean active;
}
