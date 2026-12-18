package org.example.domain.model.assembly;

public enum AssemblyOrderStatus {
    CREATED,
    ASSEMBLED,
    FAIL;

    public boolean canTransitionTo(AssemblyOrderStatus next) {
        return switch (this) {
            case CREATED -> next == ASSEMBLED || next == FAIL;
            default -> false;
        };
    }
}
