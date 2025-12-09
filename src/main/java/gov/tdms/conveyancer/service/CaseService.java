package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.*;
import gov.tdms.conveyancer.dto.case_.CaseAssignmentRequest;
import gov.tdms.conveyancer.dto.case_.UpdateCaseStatusRequest;
import gov.tdms.conveyancer.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CaseService {

    private final CaseRepository caseRepository;
    private final FirmRepository firmRepository;
    private final UserRepository userRepository;
    private final CaseAssignmentRepository assignmentRepository;

    public CaseService(CaseRepository caseRepository,
                       FirmRepository firmRepository,
                       UserRepository userRepository,
                       CaseAssignmentRepository assignmentRepository) {
        this.caseRepository = caseRepository;
        this.firmRepository = firmRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public Page<CaseEntity> listCases(CaseStatus status, FirmEntity firmFilter, Pageable pageable) {
        if (status != null && firmFilter != null) {
            // simple filtering: by status first, then firm via in-memory filter
            Page<CaseEntity> page = caseRepository.findByStatus(status, pageable);
            List<CaseEntity> filtered = page.getContent().stream()
                    .filter(c -> firmFilter.equals(c.getFirm()))
                    .toList();
            return new PageImpl<>(filtered, pageable, filtered.size());
        } else if (status != null) {
            return caseRepository.findByStatus(status, pageable);
        } else if (firmFilter != null) {
            return caseRepository.findByFirm(firmFilter, pageable);
        } else {
            return caseRepository.findAll(pageable);
        }
    }

    @Transactional(readOnly = true)
    public CaseEntity getCase(UUID id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Case not found"));
    }

    @Transactional
    public CaseEntity updateStatus(UUID id, UpdateCaseStatusRequest req) {
        CaseEntity entity = getCase(id);
        entity.setStatus(req.getStatus());
        return entity;
    }

    @Transactional
    public CaseAssignmentEntity assignCase(UUID caseId, CaseAssignmentRequest req, UUID currentFirmId) {
        CaseEntity caseEntity = getCase(caseId);
        FirmEntity toFirm = firmRepository.findById(req.getToFirmId())
                .orElseThrow(() -> new IllegalArgumentException("Target firm not found"));
        FirmEntity fromFirm = null;
        if (currentFirmId != null) {
            fromFirm = firmRepository.findById(currentFirmId)
                    .orElse(null);
        }
        UserEntity assignedUser = null;
        if (req.getAssignedUserId() != null) {
            assignedUser = userRepository.findById(req.getAssignedUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Assigned user not found"));
        }
        CaseAssignmentEntity assignment = new CaseAssignmentEntity();
        assignment.setCaseEntity(caseEntity);
        assignment.setFromFirm(fromFirm);
        assignment.setToFirm(toFirm);
        assignment.setAssignedUser(assignedUser);
        assignment.setReason(req.getReason());
        caseEntity.setFirm(toFirm);
        caseEntity.setStatus(CaseStatus.ASSIGNED);
        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<CaseAssignmentEntity> getAssignments(UUID caseId) {
        CaseEntity caseEntity = getCase(caseId);
        return assignmentRepository.findByCaseEntityOrderByCreatedAtAsc(caseEntity);
    }
}
