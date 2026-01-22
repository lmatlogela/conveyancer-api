package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.domain.CaseEntity;
import gov.tdms.conveyancer.domain.CaseStatus;
import gov.tdms.conveyancer.domain.FirmEntity;
import gov.tdms.conveyancer.domain.UserEntity;
import gov.tdms.conveyancer.dto.PageResponse;
import gov.tdms.conveyancer.dto.case_.CaseAssignmentDto;
import gov.tdms.conveyancer.dto.case_.CaseAssignmentRequest;
import gov.tdms.conveyancer.dto.case_.CaseDto;
import gov.tdms.conveyancer.dto.case_.UpdateCaseStatusRequest;
import gov.tdms.conveyancer.mapper.CaseMapper;
import gov.tdms.conveyancer.repository.FirmRepository;
import gov.tdms.conveyancer.repository.UserRepository;
import gov.tdms.conveyancer.service.CaseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cases")
@Tag(name = "Cases", description = "Case listing, details, assignments and status updates")
public class CaseController {

    private final CaseService caseService;
    private final UserRepository userRepository;
    private final FirmRepository firmRepository;

    public CaseController(CaseService caseService,
                          UserRepository userRepository,
                          FirmRepository firmRepository) {
        this.caseService = caseService;
        this.userRepository = userRepository;
        this.firmRepository = firmRepository;
    }

    // -------------------------------------------------------
    // LIST CASES
    // -------------------------------------------------------
    @GetMapping
    @Operation(
            summary = "List cases",
            description = """
                    Returns paginated cases. 
                    Behaviour:
                    - ADMIN / CASE_MANAGER / FINANCE: see all cases.
                    - CONVEYANCER: only cases assigned to their firm.
                    Matches Flutter dashboard list.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Page of cases",
            content = @Content(
                    schema = @Schema(implementation = PageResponse.class),
                    examples = @ExampleObject(
                            name = "List Cases Example",
                            value = """
                                    {
                                      "items": [
                                        {
                                          "id": "88888888-8888-8888-8888-888888888888",
                                          "reference": "CASE-2024-0001",
                                          "title": "Transfer for Thabo Mbeki",
                                          "status": "ASSIGNED",
                                          "beneficiaryName": "Thabo Mbeki",
                                          "beneficiaryId": "44444444-4444-4444-4444-444444444444",
                                          "firmName": "Pearson Specter Litt",
                                          "firmId": "11111111-1111-1111-1111-111111111111",
                                          "createdAt": "2024-11-01T00:00:00",
                                          "targetTransferDate": null
                                        }
                                      ],
                                      "pageNumber": 0,
                                      "pageSize": 20,
                                      "totalElements": 4
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<PageResponse<CaseDto>> list(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(
                    description = "Optional filter by status (PENDING_ASSIGNMENT, ASSIGNED, LODGED, REGISTERED)",
                    example = "ASSIGNED"
            )
            @RequestParam(required = false) CaseStatus status,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        FirmEntity firmFilter = null;

        UserEntity user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user != null && user.getRole().name().equals("CONVEYANCER")) {
            firmFilter = user.getFirm();
        }

        Page<CaseEntity> result = caseService.listCases(status, firmFilter, pageable);
        List<CaseDto> items = result.getContent().stream().map(CaseMapper::toDto).toList();
        return ResponseEntity.ok(
                new PageResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements())
        );
    }

    // -------------------------------------------------------
    // GET CASE DETAIL
    // -------------------------------------------------------
    @GetMapping("/{id}")
    @Operation(
            summary = "Get full case detail",
            description = "Returns a single case with beneficiary details for the Case Detail view."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Case found",
            content = @Content(
                    schema = @Schema(implementation = CaseDto.class),
                    examples = @ExampleObject(
                            name = "Case Detail Example",
                            value = """
                                    {
                                      "id": "99999999-9999-9999-9999-999999999999",
                                      "reference": "CASE-2024-0002",
                                      "title": "Transfer for Nelson Mandela",
                                      "status": "LODGED",
                                      "beneficiaryId": "55555555-5555-5555-5555-555555555555",
                                      "beneficiaryName": "Nelson Mandela",
                                      "firmId": "11111111-1111-1111-1111-111111111111",
                                      "firmName": "Pearson Specter Litt",
                                      "notes": "Initial case for Nelson Mandela",
                                      "propertyDescription": "Property: Stand STD-221, Erf ERF-221, City of Ekurhuleni",
                                      "createdAt": "2024-10-15T00:00:00"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CaseDto> get(
            @Parameter(
                    description = "Case ID (UUID)",
                    example = "99999999-9999-9999-9999-999999999999"
            )
            @PathVariable UUID id) {

        return ResponseEntity.ok(CaseMapper.toDto(caseService.getCase(id)));
    }

    // -------------------------------------------------------
    // UPDATE STATUS
    // -------------------------------------------------------
    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Update case status",
            description = "Valid statuses: PENDING_ASSIGNMENT, ASSIGNED, LODGED, REGISTERED."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Status updated",
            content = @Content(
                    schema = @Schema(implementation = CaseDto.class)
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = UpdateCaseStatusRequest.class),
                    examples = @ExampleObject(
                            name = "Update Status Example",
                            value = """
                                    {
                                      "status": "REGISTERED",
                                      "notes": "Deed registered at Deeds Office"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CaseDto> updateStatus(
            @Parameter(
                    description = "Case ID (UUID)",
                    example = "88888888-8888-8888-8888-888888888888"
            )
            @PathVariable UUID id,
            @RequestBody UpdateCaseStatusRequest req) {

        return ResponseEntity.ok(CaseMapper.toDto(caseService.updateStatus(id, req)));
    }

    // -------------------------------------------------------
    // ASSIGN CASE
    // -------------------------------------------------------
    @PostMapping("/{id}/assignments")
    @Operation(
            summary = "Assign a case to a firm/conveyancer",
            description = "Used by CASE_MANAGER to assign work. Also stores SLA."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Assignment created",
            content = @Content(
                    schema = @Schema(implementation = CaseAssignmentDto.class)
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = CaseAssignmentRequest.class),
                    examples = @ExampleObject(
                            name = "Assign Case Example",
                            value = """
                                    {
                                      "firmId": "11111111-1111-1111-1111-111111111111",
                                      "conveyancerUserId": "d52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11",
                                      "slaDueDate": "2024-12-15T00:00:00"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CaseAssignmentDto> assign(
            @Parameter(
                    description = "Case ID (UUID)",
                    example = "88888888-8888-8888-8888-888888888888"
            )
            @PathVariable UUID id,
            @RequestBody CaseAssignmentRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        UUID currentFirmId = null;
        if (userDetails != null) {
            UserEntity user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null && user.getFirm() != null) {
                currentFirmId = user.getFirm().getId();
            }
        }
        var assignment = caseService.assignCase(id, req, currentFirmId);
        return ResponseEntity.ok(CaseMapper.toAssignmentDto(assignment));
    }

    // -------------------------------------------------------
    // LIST ASSIGNMENTS FOR CASE
    // -------------------------------------------------------
    @GetMapping("/{id}/assignments")
    @Operation(
            summary = "Get assignment history for a case",
            description = "Used in Case Detail timeline/history."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of assignments",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = CaseAssignmentDto.class)),
                    examples = @ExampleObject(
                            name = "Assignments Example",
                            value = """
                                    [
                                      {
                                        "id": "cccccccc-cccc-cccc-cccc-cccccccccccc",
                                        "caseId": "88888888-8888-8888-8888-888888888888",
                                        "firmId": "11111111-1111-1111-1111-111111111111",
                                        "firmName": "Pearson Specter Litt",
                                        "conveyancerUserId": "d52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11",
                                        "conveyancerName": "Sarah Peterson",
                                        "status": "IN_PROGRESS",
                                        "slaDueDate": "2024-12-15T00:00:00",
                                        "assignedAt": "2024-11-01T00:00:00"
                                      }
                                    ]
                                    """
                    )
            )
    )
    public ResponseEntity<List<CaseAssignmentDto>> assignments(
            @Parameter(
                    description = "Case ID (UUID)",
                    example = "88888888-8888-8888-8888-888888888888"
            )
            @PathVariable UUID id) {

        List<CaseAssignmentDto> items = caseService.getAssignments(id).stream()
                .map(CaseMapper::toAssignmentDto)
                .toList();
        return ResponseEntity.ok(items);
    }
}
