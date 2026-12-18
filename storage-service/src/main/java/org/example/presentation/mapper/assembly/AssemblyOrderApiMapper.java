package org.example.presentation.mapper.assembly;

import org.example.domain.model.assembly.AssemblyOrder;
import org.example.presentation.controllers.assembly.AssemblyOrderServiceDto;
import org.springframework.stereotype.Component;

@Component
public class AssemblyOrderApiMapper {

    public AssemblyOrderServiceDto.AssemblyOrderResponse toResponse(AssemblyOrder order) {
        return new AssemblyOrderServiceDto.AssemblyOrderResponse(
                order.getId(),
                order.getSourceOrderId(),
                order.getOrderType(),
                order.getCarId(),
                order.getCarModelId(),
                order.getRequiredPartIds(),
                order.getAssigneeId(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
