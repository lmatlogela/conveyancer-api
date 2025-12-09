package gov.tdms.conveyancer.service;

import gov.tdms.conveyancer.domain.UserEntity;
import gov.tdms.conveyancer.dto.auth.AuthUserDto;
import gov.tdms.conveyancer.dto.auth.LoginRequest;
import gov.tdms.conveyancer.dto.auth.LoginResponse;
import gov.tdms.conveyancer.mapper.UserMapper;
import gov.tdms.conveyancer.repository.UserRepository;
import gov.tdms.conveyancer.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        String token = jwtService.generateToken(user);
        AuthUserDto userDto = UserMapper.toAuthUserDto(user);
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUser(userDto);
        return resp;
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("INVALID_CURRENT_PASSWORD");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setRequiresPasswordChange(false);
    }

    public void forgotPassword(String email) {
        // TODO: integrate with email service
        // For now, this is a no-op / log-only in dev.
    }
}
