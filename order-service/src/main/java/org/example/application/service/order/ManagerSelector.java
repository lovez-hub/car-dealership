package org.example.application.service.order;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.user.Role;
import org.example.domain.model.user.User;
import org.example.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class ManagerSelector {
    private final UserRepository userRepository;
    private final Random random = new Random();

    public User assignManager() {
        List<User> managers = userRepository.findByRole(Role.MANAGER);
        if (managers.isEmpty()) {
            throw new DomainValidationException("No managers available");
        }
        return managers.get(random.nextInt(managers.size()));
    }
}
