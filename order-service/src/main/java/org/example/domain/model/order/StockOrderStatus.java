package org.example.domain.model.order;

import java.util.EnumSet;
import java.util.Set;

public enum StockOrderStatus {
    PLACED,
    APPROVED_BY_MANAGER,
    AWAITING_PAYMENT,
    PAID,
    CAR_READY,
    COMPLETED,
    CANCELLED;

    private static final Set<StockOrderStatus> CANCELLABLE = EnumSet.of(PLACED, APPROVED_BY_MANAGER, AWAITING_PAYMENT);

    public boolean canTransitionTo(StockOrderStatus next) {
        if (next == CANCELLED) {
            return CANCELLABLE.contains(this);
        }
        return switch (this) {
            case PLACED -> next == APPROVED_BY_MANAGER;
            case APPROVED_BY_MANAGER -> next == AWAITING_PAYMENT;
            case AWAITING_PAYMENT -> next == PAID;
            case PAID -> next == CAR_READY;
            case CAR_READY -> next == COMPLETED;
            default -> false;
        };
    }
}
