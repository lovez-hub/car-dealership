package org.example.domain.model.user;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.valueobject.Email;

import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class User {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final String name;
    private final Email email;
    private Role role;

    public User(UUID id, String name, Email email, Role role) {
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Name must not be null or blank");
        }
        if (email == null) {
            throw new DomainValidationException("Email must not be null");
        }
        if (role == null) {
            throw new DomainValidationException("Role must not be null");
        }
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public void changeRole(Role role) {
        if (role == null) {
            throw new DomainValidationException("Role must not be null");
        }
        this.role = role;
    }

    public boolean hasAccess(Permission permission) {
        return role.hasPermission(permission);
    }
}
