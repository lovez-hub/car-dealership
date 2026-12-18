package org.example.presentation.controllers.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.model.user.Role;

import java.util.List;
import java.util.UUID;

public class AuthDto {

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record RefreshRequest(
            @NotBlank String refreshToken
    ) {}

    public record LogoutRequest(
            @NotBlank String refreshToken
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            long expiresIn,
            String tokenType
    ) {}

    public record AssignRoleRequest(
            @NotNull UUID keycloakSub,
            @NotNull Role role
    ) {}

    public record UserInfoResponse(
            UUID id,
            String username,
            String email,
            List<String> roles
    ) {}
}
