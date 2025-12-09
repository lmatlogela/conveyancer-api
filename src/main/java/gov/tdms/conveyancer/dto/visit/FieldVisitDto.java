package gov.tdms.conveyancer.dto.visit;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class FieldVisitDto {
    private UUID id;
    private UUID assignmentId;
    private Double lat;
    private Double lng;
    private Double accuracy;
    private String notes;
    private String photoUrl;
    private Instant createdAt;
}

