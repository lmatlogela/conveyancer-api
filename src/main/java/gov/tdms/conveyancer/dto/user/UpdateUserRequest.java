package gov.tdms.conveyancer.dto.user;

import gov.tdms.conveyancer.domain.UserRole;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateUserRequest {
    private String fullName;
    private UserRole role;
    private UUID firmId;
    private Boolean active;
}
