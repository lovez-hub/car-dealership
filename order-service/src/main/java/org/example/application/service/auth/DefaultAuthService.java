package org.example.application.service.auth;

import lombok.RequiredArgsConstructor;
import org.example.application.service.user.UserService;
import org.example.domain.model.user.Role;
import org.example.domain.repository.UserIdentityRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultAuthService implements AuthService {

    private final IdentityProvider identityProvider;
    private final UserService userService;
    private final UserIdentityRepository userIdentityRepository;

    @Override
    public IdentityProvider.TokenResponse register(String name, String email, String password) {
        Role role = Role.USER;
        UUID keycloakSub = identityProvider.createUser(email, password, role);
        try {
            userService.createUser(name, email, role, keycloakSub);
        } catch (RuntimeException ex) {
            try {
                identityProvider.deleteUser(keycloakSub);
            } catch (RuntimeException ignored) {
            }
            throw ex;
        }
        return identityProvider.login(email, password);
    }

    @Override
    public IdentityProvider.TokenResponse login(String username, String password) {
        return identityProvider.login(username, password);
    }

    @Override
    public IdentityProvider.TokenResponse refresh(String refreshToken) {
        return identityProvider.refresh(refreshToken);
    }

    @Override
    public void logout(String refreshToken) {
        identityProvider.logout(refreshToken);
    }

    @Override
    public void assignRole(UUID keycloakSub, Role role) {
        identityProvider.assignRole(keycloakSub, role);
        String issuer = identityProvider.issuerUri();
        userIdentityRepository.findUserByIssuerAndSub(issuer, keycloakSub).ifPresent(user -> {
            SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("system", null,
                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
            );
            try {
                userService.updateUserRole(user.getId(), role);
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    @Override
    public List<IdentityProvider.UserInfo> listUsers() {
        return identityProvider.listUsers();
    }
}
