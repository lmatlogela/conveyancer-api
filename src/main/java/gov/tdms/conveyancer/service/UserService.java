package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.FirmEntity;
import gov.tdms.conveyancer.domain.UserEntity;
import gov.tdms.conveyancer.dto.user.CreateUserRequest;
import gov.tdms.conveyancer.dto.user.UpdateUserRequest;
import gov.tdms.conveyancer.repository.FirmRepository;
import gov.tdms.conveyancer.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FirmRepository firmRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       FirmRepository firmRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.firmRepository = firmRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public UserEntity createUser(CreateUserRequest req) {
        UserEntity user = new UserEntity();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setRole(req.getRole());
        if (req.getFirmId() != null) {
            FirmEntity firm = firmRepository.findById(req.getFirmId())
                    .orElseThrow(() -> new IllegalArgumentException("Firm not found"));
            user.setFirm(firm);
        }
        user.setPasswordHash(passwordEncoder.encode(req.getTempPassword()));
        user.setRequiresPasswordChange(true);
        user.setActive(true);
        return userRepository.save(user);
    }

    @Transactional
    public UserEntity updateUser(UUID id, UpdateUserRequest req) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getRole() != null) user.setRole(req.getRole());
        if (req.getFirmId() != null) {
            FirmEntity firm = firmRepository.findById(req.getFirmId())
                    .orElseThrow(() -> new IllegalArgumentException("Firm not found"));
            user.setFirm(firm);
        }
        if (req.getActive() != null) user.setActive(req.getActive());
        return user;
    }
}
