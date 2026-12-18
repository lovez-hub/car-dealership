package org.example.presentation.mapper.car;

import org.example.domain.model.car.Car;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.example.presentation.controllers.car.CarServiceDto;
import org.example.presentation.controllers.carmodel.CarModelServiceDto;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CarApiMapper {

    private final ModelMapper modelMapper;

    public CarApiMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        Converter<Car, CarServiceDto.CarResponse> carConverter = ctx -> {
            Car s = ctx.getSource();
            return new CarServiceDto.CarResponse(
                    s.getId(), s.getModel().getId(), s.getModel().getBrand(), s.getModel().getName(),
                    s.getColor(), s.getBodyType(), s.getTransmissionType(), s.getDriveType(),
                    s.getEngineSpec().power(), s.getEngineSpec().volume(), s.getEngineSpec().fuelType(),
                    s.getPrice().value(), s.isAvailable(), s.isForTestDrive()
            );
        };

        Converter<CarModel, CarModelServiceDto.CarModelResponse> carModelConverter = ctx -> {
            CarModel s = ctx.getSource();
            return new CarModelServiceDto.CarModelResponse(
                    s.getId(), s.getBrand(), s.getName(), s.getPrice().value(), s.getRequiredNodes()
            );
        };

        modelMapper.addConverter(carConverter, Car.class, CarServiceDto.CarResponse.class);
        modelMapper.addConverter(carModelConverter, CarModel.class, CarModelServiceDto.CarModelResponse.class);
    }

    public CarServiceDto.CarResponse toResponse(Car car) {
        return modelMapper.map(car, CarServiceDto.CarResponse.class);
    }

    public CarModelServiceDto.CarModelResponse toResponse(CarModel model) {
        return modelMapper.map(model, CarModelServiceDto.CarModelResponse.class);
    }

    public EngineSpec toEngineSpec(CarServiceDto.CreateCarRequest request) {
        return new EngineSpec(request.power(), request.volume(), request.fuelType());
    }

    public EngineSpec toEngineSpec(CarServiceDto.UpdateEngineSpecRequest request) {
        return new EngineSpec(request.power(), request.volume(), request.fuelType());
    }

    public Money toMoney(CarServiceDto.CreateCarRequest request) {
        return new Money(request.price());
    }

    public Money toMoney(CarServiceDto.UpdatePriceRequest request) {
        return new Money(request.price());
    }

    public Money toMoney(BigDecimal value) {
        return new Money(value);
    }
}
