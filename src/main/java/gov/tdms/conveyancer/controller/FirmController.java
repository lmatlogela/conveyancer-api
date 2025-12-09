package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.firm.CreateFirmRequest;
import gov.tdms.conveyancer.dto.firm.FirmDto;
import gov.tdms.conveyancer.dto.firm.UpdateFirmStatusRequest;
import gov.tdms.conveyancer.mapper.FirmMapper;
import gov.tdms.conveyancer.service.FirmService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/firms")
public class FirmController {

    private final FirmService firmService;

    public FirmController(FirmService firmService) {
        this.firmService = firmService;
    }

    @GetMapping
    public ResponseEntity<List<FirmDto>> list() {
        List<FirmDto> items = firmService.getAll().stream()
                .map(FirmMapper::toDto)
                .toList();
        return ResponseEntity.ok(items);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FirmDto> create(@RequestBody CreateFirmRequest req) {
        return ResponseEntity.ok(FirmMapper.toDto(firmService.create(req)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FirmDto> updateStatus(@PathVariable UUID id,
                                                @RequestBody UpdateFirmStatusRequest req) {
        return ResponseEntity.ok(FirmMapper.toDto(firmService.updateStatus(id, req)));
    }
}
