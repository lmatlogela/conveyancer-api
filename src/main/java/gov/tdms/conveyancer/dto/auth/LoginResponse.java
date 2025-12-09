package gov.tdms.conveyancer.dto.auth;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private AuthUserDto user;
}
