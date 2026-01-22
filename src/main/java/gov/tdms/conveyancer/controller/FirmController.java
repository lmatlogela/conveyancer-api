package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.firm.CreateFirmRequest;
import gov.tdms.conveyancer.dto.firm.FirmDto;
import gov.tdms.conveyancer.dto.firm.UpdateFirmStatusRequest;
import gov.tdms.conveyancer.mapper.FirmMapper;
import gov.tdms.conveyancer.service.FirmService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/firms")
@Tag(
        name = "Conveyancer Firms",
        description = "Management of registered conveyancer firms (Directory module)"
)
public class FirmController {

    private final FirmService firmService;

    public FirmController(FirmService firmService) {
        this.firmService = firmService;
    }

    // ------------------------------------------------------------
    // LIST ALL FIRMS
    // ------------------------------------------------------------
    @GetMapping
    @Operation(
            summary = "List all conveyancer firms",
            description = "Used by the Directory screen and dropdowns in User Management."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of firms",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = FirmDto.class)),
                    examples = @ExampleObject(
                            name = "Directory Example",
                            value = """
                                    [
                                      {
                                        "id": "11111111-1111-1111-1111-111111111111",
                                        "name": "Pearson Specter Litt",
                                        "practiceNumber": "PN001",
                                        "phone": "+27 11 123 4567",
                                        "email": "contact@psl.co.za",
                                        "isActive": true,
                                        "maxOpenCases": 20,
                                        "activeCases": 12,
                                        "riskScore": 15
                                      },
                                      {
                                        "id": "22222222-2222-2222-2222-222222222222",
                                        "name": "Hamlin Hamlin McGill",
                                        "practiceNumber": "PN002",
                                        "phone": "+27 11 234 5678",
                                        "email": "info@hhm.co.za",
                                        "isActive": true,
                                        "maxOpenCases": 15,
                                        "activeCases": 8,
                                        "riskScore": 8
                                      }
                                    ]
                                    """
                    )
            )
    )
    public ResponseEntity<List<FirmDto>> list() {
        List<FirmDto> items = firmService.getAll()
                .stream()
                .map(FirmMapper::toDto)
                .toList();
        return ResponseEntity.ok(items);
    }

    // ------------------------------------------------------------
    // CREATE FIRM (ADMIN ONLY)
    // ------------------------------------------------------------
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new conveyancer firm",
            description = "Admin-only operation. Registers the firm into the directory."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Firm created",
            content = @Content(
                    schema = @Schema(implementation = FirmDto.class),
                    examples = @ExampleObject(
                            name = "Create Firm Example",
                            value = """
                                    {
                                      "name": "New Conveyancers Inc",
                                      "practiceNumber": "PN123",
                                      "email": "admin@newfirm.co.za",
                                      "phone": "+27 11 555 0101",
                                      "maxOpenCases": 10
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<FirmDto> create(
            @RequestBody CreateFirmRequest req) {
        return ResponseEntity.ok(FirmMapper.toDto(firmService.create(req)));
    }

    // ------------------------------------------------------------
    // UPDATE STATUS (ADMIN ONLY)
    // ------------------------------------------------------------
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update a firm's status",
            description = """
                    Admin-only. Used to Activate / Suspend a firm.
                    This drives access control for conveyancers linked to that firm.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Firm status updated",
            content = @Content(
                    schema = @Schema(implementation = FirmDto.class),
                    examples = @ExampleObject(
                            name = "Update Status Request Example",
                            value = """
                                    {
                                      "isActive": false
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<FirmDto> updateStatus(
            @PathVariable UUID id,
            @RequestBody UpdateFirmStatusRequest req) {

        return ResponseEntity.ok(
                FirmMapper.toDto(firmService.updateStatus(id, req))
        );
    }
}
