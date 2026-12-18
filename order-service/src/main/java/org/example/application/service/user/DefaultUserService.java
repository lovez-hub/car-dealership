package org.example.application.service.user;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.user.Role;
import org.example.domain.model.user.User;
import org.example.domain.model.valueobject.Email;
import org.example.application.service.auth.IdentityProvider;
import org.example.domain.repository.UserIdentityRepository;
import org.example.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class DefaultUserService implements UserService {
    private final UserRepository userRepository;
    private final UserIdentityRepository userIdentityRepository;
    private final IdentityProvider identityProvider;

    @Override
    public User createUser(String name, String email, Role role, UUID keycloakSub) {
        User user = new User(UUID.randomUUID(), name, new Email(email), role);
        userRepository.save(user);
        userIdentityRepository.save(user.getId(), identityProvider.issuerUri(), keycloakSub);
        return user;
    }

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    @Override
    public void updateUserRole(UUID userId, Role newRole) {
        User user = getUserById(userId);
        user.changeRole(newRole);
        userRepository.save(user);
    }

    @Override
    public void deleteUser(UUID id) {
        getUserById(id);
        userRepository.deleteById(id);
    }
}
