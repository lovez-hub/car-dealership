package org.example.presentation.mapper.order;

import org.example.domain.model.order.CustomOrder;
import org.example.domain.model.order.StockOrder;
import org.example.presentation.controllers.order.CustomOrderServiceDto;
import org.example.presentation.controllers.order.StockOrderServiceDto;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class OrderApiMapper {

    private final ModelMapper modelMapper;

    public OrderApiMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        Converter<StockOrder, StockOrderServiceDto.StockOrderResponse> stockOrderConverter = ctx -> {
            StockOrder s = ctx.getSource();
            return new StockOrderServiceDto.StockOrderResponse(
                    s.getId(), s.getClient().getId(), s.getClient().getName(),
                    s.getManager().getId(), s.getManager().getName(),
                    s.getCarId(),
                    s.getCreatedAt(), s.getStatus()
            );
        };

        Converter<CustomOrder, CustomOrderServiceDto.CustomOrderResponse> customOrderConverter = ctx -> {
            CustomOrder s = ctx.getSource();
            return new CustomOrderServiceDto.CustomOrderResponse(
                    s.getId(), s.getClient().getId(), s.getClient().getName(),
                    s.getManager().getId(), s.getManager().getName(),
                    s.getCarModel().getId(), s.getCarModel().getBrand(), s.getCarModel().getName(),
                    s.getConfiguration().getId(), s.getConfiguration().getTotalPrice().value(),
                    s.getCreatedAt(), s.getStatus()
            );
        };

        modelMapper.addConverter(stockOrderConverter, StockOrder.class, StockOrderServiceDto.StockOrderResponse.class);
        modelMapper.addConverter(customOrderConverter, CustomOrder.class, CustomOrderServiceDto.CustomOrderResponse.class);
    }

    public StockOrderServiceDto.StockOrderResponse toResponse(StockOrder order) {
        return modelMapper.map(order, StockOrderServiceDto.StockOrderResponse.class);
    }

    public CustomOrderServiceDto.CustomOrderResponse toResponse(CustomOrder order) {
        return modelMapper.map(order, CustomOrderServiceDto.CustomOrderResponse.class);
    }
}
