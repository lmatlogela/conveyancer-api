package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.FirmEntity;
import gov.tdms.conveyancer.dto.firm.CreateFirmRequest;
import gov.tdms.conveyancer.dto.firm.UpdateFirmStatusRequest;
import gov.tdms.conveyancer.repository.FirmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FirmService {

    private final FirmRepository firmRepository;

    public FirmService(FirmRepository firmRepository) {
        this.firmRepository = firmRepository;
    }

    @Transactional(readOnly = true)
    public List<FirmEntity> getAll() {
        return firmRepository.findAll();
    }

    @Transactional
    public FirmEntity create(CreateFirmRequest req) {
        FirmEntity firm = new FirmEntity();
        firm.setName(req.getName());
        firm.setPracticeNumber(req.getPracticeNumber());
        firm.setAddress(req.getAddress());
        firm.setPhone(req.getPhone());
        firm.setEmail(req.getEmail());
        return firmRepository.save(firm);
    }

    @Transactional
    public FirmEntity updateStatus(UUID id, UpdateFirmStatusRequest req) {
        FirmEntity firm = firmRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Firm not found"));
        firm.setStatus(req.getStatus());
        return firm;
    }
}
