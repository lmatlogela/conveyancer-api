package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.domain.PaymentEntity;
import gov.tdms.conveyancer.domain.PaymentStatus;
import gov.tdms.conveyancer.dto.PageResponse;
import gov.tdms.conveyancer.dto.payment.CreatePaymentRequest;
import gov.tdms.conveyancer.dto.payment.PaymentDto;
import gov.tdms.conveyancer.dto.payment.UpdatePaymentStatusRequest;
import gov.tdms.conveyancer.mapper.PaymentMapper;
import gov.tdms.conveyancer.service.PaymentService;

import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<PaymentDto>> list(@RequestParam(required = false) PaymentStatus status,
                                                         @RequestParam(required = false) UUID caseId,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        var result = paymentService.list(status, caseId, pageable);
        List<PaymentDto> items = result.getContent().stream().map(PaymentMapper::toDto).toList();
        return ResponseEntity.ok(new PageResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements()));
    }

    @PostMapping
    public ResponseEntity<PaymentDto> create(@RequestBody CreatePaymentRequest req) {
        PaymentEntity entity = paymentService.create(req);
        return ResponseEntity.ok(PaymentMapper.toDto(entity));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentDto> updateStatus(@PathVariable UUID id,
                                                   @RequestBody UpdatePaymentStatusRequest req) {
        PaymentEntity entity = paymentService.updateStatus(id, req);
        return ResponseEntity.ok(PaymentMapper.toDto(entity));
    }
}
