package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.auth.ChangePasswordRequest;
import gov.tdms.conveyancer.dto.auth.ForgotPasswordRequest;
import gov.tdms.conveyancer.dto.auth.LoginRequest;
import gov.tdms.conveyancer.dto.auth.LoginResponse;
import gov.tdms.conveyancer.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login, password change and recovery")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // -------------------------------------------------------
    // LOGIN
    // -------------------------------------------------------
    @PostMapping("/login")
    @Operation(
            summary = "Login with email and password",
            description = "Uses seeded users such as admin@cms.gov and sarah@psl.law"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successful login",
            content = @Content(
                    schema = @Schema(implementation = LoginResponse.class),
                    examples = @ExampleObject(
                            name = "Admin Login Response",
                            value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.sample.jwt.token",
                                      "user": {
                                        "id": "3f2e1d0c-9b8a-4c7d-8e6f-5a4b3c2d1e0f",
                                        "email": "admin@cms.gov",
                                        "fullName": "System Admin",
                                        "role": "ADMIN",
                                        "firmId": null,
                                        "requiresPasswordChange": false,
                                        "isActive": true
                                      }
                                    }
                                    """
                    )
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = LoginRequest.class),
                    examples = {
                            @ExampleObject(
                                    name = "Admin Login",
                                    value = """
                                            {
                                              "email": "admin@cms.gov",
                                              "password": "Password123!"
                                            }
                                            """
                            ),
                            @ExampleObject(
                                    name = "Conveyancer Login (Sarah)",
                                    value = """
                                            {
                                              "email": "sarah@psl.law",
                                              "password": "Password123!"
                                            }
                                            """
                            )
                    }
            )
    )
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // -------------------------------------------------------
    // CHANGE PASSWORD
    // -------------------------------------------------------
    @PostMapping("/change-password")
    @Operation(
            summary = "Change password for logged-in user",
            description = "Requires JWT token. User must supply current and new password."
    )
    @ApiResponse(responseCode = "200", description = "Password changed")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = ChangePasswordRequest.class),
                    examples = @ExampleObject(
                            name = "Change Password Example",
                            value = """
                                    {
                                      "currentPassword": "Password123!",
                                      "newPassword": "NewPassword456!"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody ChangePasswordRequest request) {

        authService.changePassword(
                user.getUsername(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );
        return ResponseEntity.ok().build();
    }

    // -------------------------------------------------------
    // FORGOT PASSWORD
    // -------------------------------------------------------
    @PostMapping("/forgot-password")
    @Operation(
            summary = "Start password recovery process",
            description = "Triggers reset email or OTP flow depending on your implementation."
    )
    @ApiResponse(responseCode = "200", description = "Reset instruction sent")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = ForgotPasswordRequest.class),
                    examples = @ExampleObject(
                            name = "Forgot Password Example",
                            value = """
                                    {
                                      "email": "admin@cms.gov"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok().build();
    }
}
