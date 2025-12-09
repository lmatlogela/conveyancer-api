package gov.tdms.conveyancer.controller;

import gov.tdms.conveyancer.dto.PageResponse;
import gov.tdms.conveyancer.dto.user.CreateUserRequest;
import gov.tdms.conveyancer.dto.user.UpdateUserRequest;
import gov.tdms.conveyancer.dto.user.UserDto;
import gov.tdms.conveyancer.mapper.UserMapper;
import gov.tdms.conveyancer.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserDto>> list() {
        List<UserDto> users = userService.findAll().stream()
                .map(UserMapper::toUserDto)
                .toList();
        return ResponseEntity.ok(new PageResponse<>(users, 0, users.size(), users.size()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> create(@RequestBody CreateUserRequest req) {
        return ResponseEntity.ok(UserMapper.toUserDto(userService.createUser(req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> update(@PathVariable UUID id,
                                          @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(UserMapper.toUserDto(userService.updateUser(id, req)));
    }
}
