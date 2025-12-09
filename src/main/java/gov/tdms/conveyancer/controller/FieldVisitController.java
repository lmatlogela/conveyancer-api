package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.visit.CreateFieldVisitRequest;
import gov.tdms.conveyancer.dto.visit.FieldVisitDto;
import gov.tdms.conveyancer.mapper.VisitMapper;
import gov.tdms.conveyancer.service.FieldVisitService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class FieldVisitController {

    private final FieldVisitService fieldVisitService;

    public FieldVisitController(FieldVisitService fieldVisitService) {
        this.fieldVisitService = fieldVisitService;
    }

    @GetMapping("/api/cases/{id}/visits")
    public ResponseEntity<List<FieldVisitDto>> getByCase(@PathVariable UUID id) {
        List<FieldVisitDto> items = fieldVisitService.getByCase(id).stream()
                .map(VisitMapper::toDto)
                .toList();
        return ResponseEntity.ok(items);
    }

    @PostMapping("/api/visits")
    public ResponseEntity<FieldVisitDto> create(@RequestBody CreateFieldVisitRequest req) {
        return ResponseEntity.ok(VisitMapper.toDto(fieldVisitService.create(req)));
    }
}
