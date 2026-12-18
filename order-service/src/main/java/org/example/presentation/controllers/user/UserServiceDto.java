package org.example.presentation.controllers.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.model.user.Role;

import java.util.UUID;

public class UserServiceDto {

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotNull Role role,
            @NotNull UUID keycloakSub
    ) {
    }

    public record UpdateRoleRequest(
            @NotNull Role role
    ) {
    }

    public record UserResponse(UUID id, String name, String email, Role role) {
    }
}
