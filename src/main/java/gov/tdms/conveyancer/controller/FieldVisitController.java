package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.visit.CreateFieldVisitRequest;
import gov.tdms.conveyancer.dto.visit.FieldVisitDto;
import gov.tdms.conveyancer.mapper.VisitMapper;
import gov.tdms.conveyancer.service.FieldVisitService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(
        name = "Field Visits",
        description = "Capture and retrieve field visit records for cases"
)
public class FieldVisitController {

    private final FieldVisitService fieldVisitService;

    public FieldVisitController(FieldVisitService fieldVisitService) {
        this.fieldVisitService = fieldVisitService;
    }

    // ----------------------------------------------------------
    // GET FIELD VISITS FOR A CASE
    // ----------------------------------------------------------
    @GetMapping("/api/cases/{id}/visits")
    @Operation(
            summary = "Get all field visits for a case",
            description = "Returns the list of visits linked to a specific case. Used in the Case Detail screen."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of visits",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = FieldVisitDto.class)),
                    examples = @ExampleObject(
                            name = "Empty Visit List Example",
                            value = """
                                    []
                                    """
                    )
            )
    )
    public ResponseEntity<List<FieldVisitDto>> getByCase(
            @Parameter(
                    description = "Case ID (UUID)",
                    example = "88888888-8888-8888-8888-888888888888"  // Thabo Mbeki case
            )
            @PathVariable UUID id) {

        List<FieldVisitDto> items = fieldVisitService.getByCase(id)
                .stream()
                .map(VisitMapper::toDto)
                .toList();

        return ResponseEntity.ok(items);
    }

    // ----------------------------------------------------------
    // CREATE FIELD VISIT
    // ----------------------------------------------------------
    @PostMapping("/api/visits")
    @Operation(
            summary = "Create a new field visit",
            description = """
                    Captures a field visit linked to a case.
                    Includes GPS (optional), outcome, and notes.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Visit created",
            content = @Content(
                    schema = @Schema(implementation = FieldVisitDto.class),
                    examples = @ExampleObject(
                            name = "Create Visit Response Example",
                            value = """
                                    {
                                      "id": "b4ad6f47-8e1f-4c33-9b39-72f9ac2f1fc7",
                                      "caseId": "88888888-8888-8888-8888-888888888888",
                                      "visitDate": "2024-12-01T10:15:00",
                                      "visitedByUserId": "d52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11",
                                      "location": "Johannesburg CBD",
                                      "notes": "Site inspected. Owner confirmed occupation.",
                                      "outcome": "VERIFIED"
                                    }
                                    """
                    )
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = CreateFieldVisitRequest.class),
                    examples = @ExampleObject(
                            name = "Create Visit Request Example",
                            value = """
                                    {
                                      "caseId": "88888888-8888-8888-8888-888888888888",
                                      "visitedByUserId": "d52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11",
                                      "location": "Johannesburg CBD",
                                      "notes": "Met with beneficiary. Confirmed residency.",
                                      "outcome": "VERIFIED"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<FieldVisitDto> create(@RequestBody CreateFieldVisitRequest req) {
        return ResponseEntity.ok(
                VisitMapper.toDto(fieldVisitService.create(req))
        );
    }
}
