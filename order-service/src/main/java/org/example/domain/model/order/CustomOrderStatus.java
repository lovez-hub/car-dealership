package org.example.domain.model.order;

import java.util.EnumSet;
import java.util.Set;

public enum CustomOrderStatus {
    PLACED,
    APPROVED_BY_WAREHOUSE,
    AWAITING_PAYMENT,
    PAID,
    AWAITING_DELIVERY,
    CAR_READY,
    COMPLETED,
    CANCELLED;

    private static final Set<CustomOrderStatus> CANCELLABLE = EnumSet.of(PLACED, APPROVED_BY_WAREHOUSE, AWAITING_PAYMENT);

    public boolean canTransitionTo(CustomOrderStatus next) {
        if (next == CANCELLED) {
            return CANCELLABLE.contains(this);
        }
        return switch (this) {
            case PLACED -> next == APPROVED_BY_WAREHOUSE;
            case APPROVED_BY_WAREHOUSE -> next == AWAITING_PAYMENT;
            case AWAITING_PAYMENT -> next == PAID;
            case PAID -> next == AWAITING_DELIVERY;
            case AWAITING_DELIVERY -> next == CAR_READY;
            case CAR_READY -> next == COMPLETED;
            default -> false;
        };
    }
}
