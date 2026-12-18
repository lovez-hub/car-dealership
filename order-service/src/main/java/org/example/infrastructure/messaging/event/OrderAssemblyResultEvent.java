package org.example.infrastructure.messaging.event;

import java.util.UUID;

public record OrderAssemblyResultEvent(
        UUID orderId,
        String orderType,
        boolean approved,
        String reason,
        String traceId
) {}
