package org.example.application.service.auth;

import org.example.domain.model.user.Role;

import java.util.List;
import java.util.UUID;

public interface AuthService {

    IdentityProvider.TokenResponse register(String name, String email, String password);

    IdentityProvider.TokenResponse login(String username, String password);

    IdentityProvider.TokenResponse refresh(String refreshToken);

    void logout(String refreshToken);

    void assignRole(UUID keycloakSub, Role role);

    List<IdentityProvider.UserInfo> listUsers();
}
