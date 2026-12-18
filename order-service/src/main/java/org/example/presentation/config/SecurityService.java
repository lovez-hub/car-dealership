package org.example.presentation.config;

import lombok.RequiredArgsConstructor;
import org.example.application.service.security.CurrentUserProvider;
import org.example.domain.model.user.User;
import org.example.domain.repository.CustomOrderRepository;
import org.example.domain.repository.StockOrderRepository;
import org.example.domain.repository.UserIdentityRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component("securityService")
@RequiredArgsConstructor
public class SecurityService implements CurrentUserProvider {

    private final UserIdentityRepository userIdentityRepository;
    private final CustomOrderRepository customOrderRepository;
    private final StockOrderRepository stockOrderRepository;

    @Override
    public Optional<User> getCurrentUser() {
        var auth = (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        String issuer = auth.getToken().getIssuer().toString();
        UUID sub = UUID.fromString(auth.getName());
        return userIdentityRepository.findUserByIssuerAndSub(issuer, sub);
    }

    @Override
    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        String expected = "ROLE_" + role;
        return auth.getAuthorities().stream().anyMatch(a -> expected.equals(a.getAuthority()));
    }

    public boolean isOwner(UUID localUserId) {
        return getCurrentUser()
                .map(user -> user.getId().equals(localUserId))
                .orElse(false);
    }

    public boolean isCustomOrderOwner(UUID orderId) {
        return customOrderRepository.findClientIdById(orderId)
                .map(this::isOwner)
                .orElse(false);
    }

    public boolean isStockOrderOwner(UUID orderId) {
        return stockOrderRepository.findClientIdById(orderId)
                .map(this::isOwner)
                .orElse(false);
    }
}
