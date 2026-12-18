package org.example.application.service.user;

import org.example.domain.model.user.Role;
import org.example.domain.model.user.User;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface UserService {

    User createUser(String name, String email, Role role, UUID keycloakSub);

    @PreAuthorize("hasRole('ADMIN')")
    User getUserById(UUID id);

    @PreAuthorize("hasRole('ADMIN')")
    List<User> getAllUsers();

    @PreAuthorize("hasRole('ADMIN')")
    List<User> getUsersByRole(Role role);

    @PreAuthorize("hasRole('ADMIN')")
    void updateUserRole(UUID userId, Role newRole);

    @PreAuthorize("hasRole('ADMIN')")
    void deleteUser(UUID id);
}
