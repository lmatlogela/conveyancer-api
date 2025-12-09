package gov.tdms.conveyancer.dto.payment;

import gov.tdms.conveyancer.domain.PaymentStatus;
import lombok.Data;

@Data
public class UpdatePaymentStatusRequest {
    private PaymentStatus status;
}
