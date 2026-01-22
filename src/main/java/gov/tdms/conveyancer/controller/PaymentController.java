package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.domain.PaymentEntity;
import gov.tdms.conveyancer.domain.PaymentStatus;
import gov.tdms.conveyancer.dto.PageResponse;
import gov.tdms.conveyancer.dto.payment.CreatePaymentRequest;
import gov.tdms.conveyancer.dto.payment.PaymentDto;
import gov.tdms.conveyancer.dto.payment.UpdatePaymentStatusRequest;
import gov.tdms.conveyancer.mapper.PaymentMapper;
import gov.tdms.conveyancer.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@Tag(
        name = "Payments",
        description = "Payment certificates and finance workflow"
)
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ------------------------------------------------------------
    // LIST PAYMENTS
    // ------------------------------------------------------------
    @GetMapping
    @Operation(
            summary = "List payment certificates",
            description = """
                    Finance users see all payment certificates.
                    Conveyancers see only certificates linked to their firm.
                    Optional filters by status and caseId.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Paged list of payment certificates",
            content = @Content(
                    schema = @Schema(implementation = PageResponse.class),
                    examples = @ExampleObject(
                            name = "Payment List Example",
                            value = """
                                    {
                                      "items": [
                                        {
                                          "id": "ffffffff-ffff-ffff-ffff-ffffffffffff",
                                          "certificateNumber": "PC-2024-001",
                                          "caseId": "88888888-8888-8888-8888-888888888888",
                                          "firmId": "11111111-1111-1111-1111-111111111111",
                                          "amount": 15000.00,
                                          "milestone": "Transfer Registration",
                                          "status": "PENDING",
                                          "issueDate": "2024-11-20",
                                          "paidDate": null,
                                          "notes": "Provisional payment certificate for Thabo Mbeki transfer"
                                        },
                                        {
                                          "id": "123e4567-e89b-12d3-a456-426614174000",
                                          "certificateNumber": "PC-2024-002",
                                          "caseId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                          "firmId": "22222222-2222-2222-2222-222222222222",
                                          "amount": 12000.00,
                                          "milestone": "Deed Lodgement",
                                          "status": "APPROVED",
                                          "issueDate": "2024-11-10",
                                          "paidDate": null,
                                          "notes": "Approved payment certificate for Miriam Makeba transfer"
                                        }
                                      ],
                                      "page": 0,
                                      "size": 20,
                                      "totalElements": 3
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<PageResponse<PaymentDto>> list(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) UUID caseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentEntity> result = paymentService.list(status, caseId, pageable);
        List<PaymentDto> items = result.getContent()
                .stream()
                .map(PaymentMapper::toDto)
                .toList();

        PageResponse<PaymentDto> response =
                new PageResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements());

        return ResponseEntity.ok(response);
    }

    // ------------------------------------------------------------
    // CREATE PAYMENT (CONVEYANCER)
    // ------------------------------------------------------------
    @PostMapping
    @Operation(
            summary = "Submit a payment certificate",
            description = """
                    Used by Conveyancers to submit a payment certificate/invoice
                    against a specific case and firm.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Payment certificate created",
            content = @Content(
                    schema = @Schema(implementation = PaymentDto.class),
                    examples = @ExampleObject(
                            name = "Create Payment Example",
                            value = """
                                    {
                                      "caseId": "88888888-8888-8888-8888-888888888888",
                                      "firmId": "11111111-1111-1111-1111-111111111111",
                                      "certificateNumber": "PC-2024-010",
                                      "amount": 17500.00,
                                      "milestone": "Lodgement",
                                      "notes": "First lodgement certificate for Thabo Mbeki"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<PaymentDto> create(
            @RequestBody CreatePaymentRequest req
    ) {
        PaymentEntity entity = paymentService.create(req);
        return ResponseEntity.ok(PaymentMapper.toDto(entity));
    }

    // ------------------------------------------------------------
    // UPDATE PAYMENT STATUS (FINANCE)
    // ------------------------------------------------------------
    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Update payment status",
            description = """
                    Used by Finance users to move a payment through states:
                    PENDING → APPROVED → PAID.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Payment status updated",
            content = @Content(
                    schema = @Schema(implementation = PaymentDto.class),
                    examples = @ExampleObject(
                            name = "Update Status Example",
                            value = """
                                    {
                                      "status": "APPROVED"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<PaymentDto> updateStatus(
            @PathVariable UUID id,
            @RequestBody UpdatePaymentStatusRequest req
    ) {
        PaymentEntity entity = paymentService.updateStatus(id, req);
        return ResponseEntity.ok(PaymentMapper.toDto(entity));
    }
}
