package gov.tdms.conveyancer.mapper;

import gov.tdms.conveyancer.domain.FieldVisitEntity;
import gov.tdms.conveyancer.dto.visit.FieldVisitDto;

public class VisitMapper {

    public static FieldVisitDto toDto(FieldVisitEntity entity) {
        if (entity == null) return null;
        FieldVisitDto dto = new FieldVisitDto();
        dto.setId(entity.getId());
        dto.setAssignmentId(entity.getAssignment() != null ? entity.getAssignment().getId() : null);
        dto.setLat(entity.getLat());
        dto.setLng(entity.getLng());
        dto.setAccuracy(entity.getAccuracy());
        dto.setNotes(entity.getNotes());
        dto.setPhotoUrl(entity.getPhotoUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
