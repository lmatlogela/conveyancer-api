package gov.tdms.conveyancer.mapper;

import gov.tdms.conveyancer.domain.UserEntity;
import gov.tdms.conveyancer.dto.auth.AuthUserDto;
import gov.tdms.conveyancer.dto.user.UserDto;

public class UserMapper {

    public static AuthUserDto toAuthUserDto(UserEntity entity) {
        if (entity == null) return null;
        AuthUserDto dto = new AuthUserDto();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setRole(entity.getRole());
        dto.setFirmId(entity.getFirm() != null ? entity.getFirm().getId() : null);
        dto.setRequiresPasswordChange(entity.isRequiresPasswordChange());
        dto.setActive(entity.isActive());
        return dto;
    }

    public static UserDto toUserDto(UserEntity entity) {
        if (entity == null) return null;
        UserDto dto = new UserDto();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setRole(entity.getRole());
        dto.setFirmId(entity.getFirm() != null ? entity.getFirm().getId() : null);
        dto.setActive(entity.isActive());
        dto.setRequiresPasswordChange(entity.isRequiresPasswordChange());
        return dto;
    }
}
