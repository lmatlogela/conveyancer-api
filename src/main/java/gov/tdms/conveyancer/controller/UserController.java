package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.PageResponse;
import gov.tdms.conveyancer.dto.user.CreateUserRequest;
import gov.tdms.conveyancer.dto.user.UpdateUserRequest;
import gov.tdms.conveyancer.dto.user.UserDto;
import gov.tdms.conveyancer.mapper.UserMapper;
import gov.tdms.conveyancer.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Users",
        description = "Manage system users including creation, updates, and administration tasks"
)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ------------------------------------------------------------------------
    // GET /api/users
    // ------------------------------------------------------------------------
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "List all users",
            description = """
                    Returns a complete list of users in the system. 
                    Only administrators may access this endpoint.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of users returned successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = PageResponse.class)
            )
    )
    public ResponseEntity<PageResponse<UserDto>> list() {
        List<UserDto> users = userService.findAll().stream()
                .map(UserMapper::toUserDto)
                .toList();

        return ResponseEntity.ok(
                new PageResponse<>(users, 0, users.size(), users.size())
        );
    }

    // ------------------------------------------------------------------------
    // POST /api/users
    // ------------------------------------------------------------------------
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new user",
            description = """
                    Creates a new system user such as ADMIN, CONVEYANCER, 
                    CASE_MANAGER, or FINANCE. 
                    Only administrators may perform this action.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "User created successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDto.class),
                    examples = @ExampleObject(value = """
                        {
                          "id": "123e4567-e89b-12d3-a456-426614174000",
                          "email": "new.user@cms.gov",
                          "fullName": "New User",
                          "role": "CASE_MANAGER",
                          "active": true
                        }
                    """)
            )
    )
    public ResponseEntity<UserDto> create(
            @RequestBody CreateUserRequest req
    ) {
        return ResponseEntity.ok(
                UserMapper.toUserDto(userService.createUser(req))
        );
    }

    // ------------------------------------------------------------------------
    // PUT /api/users/{id}
    // ------------------------------------------------------------------------
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update an existing user",
            description = """
                    Allows administrators to update a user's information such 
                    as email, role, active status, and firm association.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "User updated successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDto.class)
            )
    )
    public ResponseEntity<UserDto> update(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest req
    ) {
        return ResponseEntity.ok(
                UserMapper.toUserDto(userService.updateUser(id, req))
        );
    }
}
