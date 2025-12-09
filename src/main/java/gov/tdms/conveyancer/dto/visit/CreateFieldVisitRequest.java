package gov.tdms.conveyancer.dto.visit;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateFieldVisitRequest {
    private UUID assignmentId;
    private Double lat;
    private Double lng;
    private Double accuracy;
    private String notes;
    private String photoUrl;
}
