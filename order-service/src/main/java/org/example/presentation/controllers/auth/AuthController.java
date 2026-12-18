package org.example.presentation.controllers.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.auth.AuthService;
import org.example.presentation.mapper.auth.AuthApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthApiMapper authApiMapper;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDto.TokenResponse register(@Valid @RequestBody AuthDto.RegisterRequest request) {
        return authApiMapper.toResponse(authService.register(request.name(), request.email(), request.password()));
    }

    @PostMapping("/login")
    public AuthDto.TokenResponse login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return authApiMapper.toResponse(authService.login(request.username(), request.password()));
    }

    @PostMapping("/refresh")
    public AuthDto.TokenResponse refresh(@Valid @RequestBody AuthDto.RefreshRequest request) {
        return authApiMapper.toResponse(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody AuthDto.LogoutRequest request) {
        authService.logout(request.refreshToken());
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuthDto.UserInfoResponse> listUsers() {
        return authService.listUsers().stream()
                .map(u -> new AuthDto.UserInfoResponse(u.id(), u.username(), u.email(), u.roles()))
                .toList();
    }

    @PatchMapping("/users/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void assignRole(@Valid @RequestBody AuthDto.AssignRoleRequest request) {
        authService.assignRole(request.keycloakSub(), request.role());
    }
}
