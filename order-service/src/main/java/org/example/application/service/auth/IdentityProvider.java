package org.example.application.service.auth;

import org.example.domain.model.user.Role;

import java.util.List;
import java.util.UUID;

public interface IdentityProvider {

    TokenResponse login(String username, String password);

    TokenResponse refresh(String refreshToken);

    void logout(String refreshToken);

    UUID createUser(String email, String password, Role role);

    void deleteUser(UUID userId);

    void assignRole(UUID keycloakSub, Role role);

    List<UserInfo> listUsers();

    String issuerUri();

    record UserInfo(UUID id, String username, String email, List<String> roles) {}

    record TokenResponse(
            String accessToken,
            String refreshToken,
            long expiresIn,
            String tokenType
    ) {}
}
