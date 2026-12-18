package org.example.presentation.controllers.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.user.UserService;
import org.example.domain.model.user.Role;
import org.example.presentation.mapper.user.UserApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserServiceDto.UserResponse create(@Valid @RequestBody UserServiceDto.CreateUserRequest request) {
        return mapper.toResponse(userService.createUser(request.name(), request.email(), request.role(), request.keycloakSub()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserServiceDto.UserResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(userService.getUserById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserServiceDto.UserResponse> getAll(@RequestParam(required = false) Role role) {
        if (role != null) {
            return userService.getUsersByRole(role).stream().map(mapper::toResponse).toList();
        }
        return userService.getAllUsers().stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void updateRole(@PathVariable UUID id, @Valid @RequestBody UserServiceDto.UpdateRoleRequest request) {
        userService.updateUserRole(id, request.role());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        userService.deleteUser(id);
    }
}
