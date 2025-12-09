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
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cases")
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

    @GetMapping
    public ResponseEntity<PageResponse<CaseDto>> list(@AuthenticationPrincipal UserDetails userDetails,
                                                      @RequestParam(required = false) CaseStatus status,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        FirmEntity firmFilter = null;

        UserEntity user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user != null && user.getRole().name().equals("CONVEYANCER")) {
            firmFilter = user.getFirm();
        }

        Page<CaseEntity> result = caseService.listCases(status, firmFilter, pageable);
        List<CaseDto> items = result.getContent().stream().map(CaseMapper::toDto).toList();
        return ResponseEntity.ok(new PageResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaseDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(CaseMapper.toDto(caseService.getCase(id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CaseDto> updateStatus(@PathVariable UUID id,
                                                @RequestBody UpdateCaseStatusRequest req) {
        return ResponseEntity.ok(CaseMapper.toDto(caseService.updateStatus(id, req)));
    }

    @PostMapping("/{id}/assignments")
    public ResponseEntity<CaseAssignmentDto> assign(@PathVariable UUID id,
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

    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<CaseAssignmentDto>> assignments(@PathVariable UUID id) {
        List<CaseAssignmentDto> items = caseService.getAssignments(id).stream()
                .map(CaseMapper::toAssignmentDto)
                .toList();
        return ResponseEntity.ok(items);
    }
}
