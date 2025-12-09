package gov.tdms.conveyancer.dto.payment;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreatePaymentRequest {
    private UUID caseId;
    private BigDecimal amount;
}
