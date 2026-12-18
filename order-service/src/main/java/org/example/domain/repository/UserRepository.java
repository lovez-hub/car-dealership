package org.example.domain.repository;

import org.example.domain.model.user.Role;
import org.example.domain.model.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void save(User user);

    Optional<User> findById(UUID id);

    List<User> findAll();

    List<User> findByRole(Role role);

    void deleteById(UUID id);
}
