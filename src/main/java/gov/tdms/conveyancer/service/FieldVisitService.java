package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.CaseAssignmentEntity;
import gov.tdms.conveyancer.domain.FieldVisitEntity;
import gov.tdms.conveyancer.dto.visit.CreateFieldVisitRequest;
import gov.tdms.conveyancer.repository.CaseAssignmentRepository;
import gov.tdms.conveyancer.repository.FieldVisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FieldVisitService {

    private final FieldVisitRepository fieldVisitRepository;
    private final CaseAssignmentRepository assignmentRepository;

    public FieldVisitService(FieldVisitRepository fieldVisitRepository,
                             CaseAssignmentRepository assignmentRepository) {
        this.fieldVisitRepository = fieldVisitRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<FieldVisitEntity> getByCase(UUID caseId) {
        // Use latest assignment for now
        List<CaseAssignmentEntity> assignments = assignmentRepository.findAll(); // simplified
        return fieldVisitRepository.findAll(); // TODO: refine query as needed
    }

    @Transactional
    public FieldVisitEntity create(CreateFieldVisitRequest req) {
        CaseAssignmentEntity assignment = assignmentRepository.findById(req.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        FieldVisitEntity visit = new FieldVisitEntity();
        visit.setAssignment(assignment);
        visit.setLat(req.getLat());
        visit.setLng(req.getLng());
        visit.setAccuracy(req.getAccuracy());
        visit.setNotes(req.getNotes());
        visit.setPhotoUrl(req.getPhotoUrl());
        return fieldVisitRepository.save(visit);
    }
}
