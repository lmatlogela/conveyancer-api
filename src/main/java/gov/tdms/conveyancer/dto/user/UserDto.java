package gov.tdms.conveyancer.dto.user;

import gov.tdms.conveyancer.domain.UserRole;
import lombok.Data;

import java.util.UUID;

@Data
public class UserDto {
    private UUID id;
    private String fullName;
    private String email;
    private UserRole role;
    private UUID firmId;
    private boolean active;
    private boolean requiresPasswordChange;
}

