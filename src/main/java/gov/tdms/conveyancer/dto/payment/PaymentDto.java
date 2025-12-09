package gov.tdms.conveyancer.dto.payment;

import gov.tdms.conveyancer.domain.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class PaymentDto {
    private UUID id;
    private UUID caseId;
    private BigDecimal amount;
    private PaymentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}

