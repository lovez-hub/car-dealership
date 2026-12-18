package org.example.domain.exceptions;

public class UserIdentityNotSyncedException extends DomainException {
    public UserIdentityNotSyncedException(String message) {
        super(message);
    }
}
