package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.*;
import gov.tdms.conveyancer.dto.payment.CreatePaymentRequest;
import gov.tdms.conveyancer.dto.payment.UpdatePaymentStatusRequest;
import gov.tdms.conveyancer.repository.CaseRepository;
import gov.tdms.conveyancer.repository.PaymentRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CaseRepository caseRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          CaseRepository caseRepository) {
        this.paymentRepository = paymentRepository;
        this.caseRepository = caseRepository;
    }

    @Transactional(readOnly = true)
    public Page<PaymentEntity> list(PaymentStatus status, UUID caseId, Pageable pageable) {
        if (status != null) {
            return paymentRepository.findByStatus(status, pageable);
        }
        if (caseId != null) {
            CaseEntity c = caseRepository.findById(caseId)
                    .orElseThrow(() -> new IllegalArgumentException("Case not found"));
            return paymentRepository.findByCaseEntity(c, pageable);
        }
        return paymentRepository.findAll(pageable);
    }

    @Transactional
    public PaymentEntity create(CreatePaymentRequest req) {
        CaseEntity c = caseRepository.findById(req.getCaseId())
                .orElseThrow(() -> new IllegalArgumentException("Case not found"));
        PaymentEntity p = new PaymentEntity();
        p.setCaseEntity(c);
        p.setAmount(req.getAmount());
        p.setStatus(PaymentStatus.PENDING);
        return paymentRepository.save(p);
    }

    @Transactional
    public PaymentEntity updateStatus(UUID id, UpdatePaymentStatusRequest req) {
        PaymentEntity p = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        p.setStatus(req.getStatus());
        return p;
    }
}
