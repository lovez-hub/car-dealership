package org.example.application.service.security;

import org.example.domain.model.user.User;

import java.util.Optional;

public interface CurrentUserProvider {
    Optional<User> getCurrentUser();

    boolean hasRole(String role);
}
