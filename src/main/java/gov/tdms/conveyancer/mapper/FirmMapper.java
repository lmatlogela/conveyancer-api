package gov.tdms.conveyancer.mapper;

import gov.tdms.conveyancer.domain.FirmEntity;
import gov.tdms.conveyancer.dto.firm.FirmDto;

public class FirmMapper {

    public static FirmDto toDto(FirmEntity entity) {
        if (entity == null) return null;
        FirmDto dto = new FirmDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setPracticeNumber(entity.getPracticeNumber());
        dto.setAddress(entity.getAddress());
        dto.setPhone(entity.getPhone());
        dto.setEmail(entity.getEmail());
        dto.setActiveCases(entity.getActiveCases());
        dto.setRiskScore(entity.getRiskScore());
        dto.setStatus(entity.getStatus());
        return dto;
    }
}
