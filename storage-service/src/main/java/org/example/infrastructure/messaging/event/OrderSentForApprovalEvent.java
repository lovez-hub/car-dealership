package org.example.infrastructure.messaging.event;

import java.util.UUID;

public record OrderSentForApprovalEvent(
        UUID orderId,
        String orderType,
        UUID carId,
        UUID carModelId,
        String traceId
) {}
