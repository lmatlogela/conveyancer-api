package gov.tdms.conveyancer.mapper;

import gov.tdms.conveyancer.domain.BeneficiaryEntity;
import gov.tdms.conveyancer.domain.CaseAssignmentEntity;
import gov.tdms.conveyancer.domain.CaseEntity;
import gov.tdms.conveyancer.dto.case_.CaseAssignmentDto;
import gov.tdms.conveyancer.dto.case_.CaseDto;

public class CaseMapper {

    public static CaseDto toDto(CaseEntity entity) {
        if (entity == null) return null;
        CaseDto dto = new CaseDto();
        dto.setId(entity.getId());
        dto.setReference(entity.getReference());
        dto.setStatus(entity.getStatus());
        dto.setFirmId(entity.getFirm() != null ? entity.getFirm().getId() : null);
        BeneficiaryEntity b = entity.getBeneficiary();
        if (b != null) {
            dto.setBeneficiaryId(b.getId());
            dto.setBeneficiaryName(b.getFirstName() + " " + b.getLastName());
        }
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    public static CaseAssignmentDto toAssignmentDto(CaseAssignmentEntity entity) {
        if (entity == null) return null;
        CaseAssignmentDto dto = new CaseAssignmentDto();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseEntity() != null ? entity.getCaseEntity().getId() : null);
        dto.setFromFirmId(entity.getFromFirm() != null ? entity.getFromFirm().getId() : null);
        dto.setToFirmId(entity.getToFirm() != null ? entity.getToFirm().getId() : null);
        dto.setAssignedUserId(entity.getAssignedUser() != null ? entity.getAssignedUser().getId() : null);
        dto.setReason(entity.getReason());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
