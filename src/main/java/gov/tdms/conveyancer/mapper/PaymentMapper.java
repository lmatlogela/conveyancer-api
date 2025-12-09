package gov.tdms.conveyancer.mapper;

import gov.tdms.conveyancer.domain.PaymentEntity;
import gov.tdms.conveyancer.dto.payment.PaymentDto;

public class PaymentMapper {

    public static PaymentDto toDto(PaymentEntity entity) {
        if (entity == null) return null;
        PaymentDto dto = new PaymentDto();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseEntity() != null ? entity.getCaseEntity().getId() : null);
        dto.setAmount(entity.getAmount());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
