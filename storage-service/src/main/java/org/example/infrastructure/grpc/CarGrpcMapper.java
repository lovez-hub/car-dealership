package org.example.infrastructure.grpc;

import org.example.domain.model.car.Car;
import org.example.storage.grpc.CarMessage;
import org.springframework.stereotype.Component;

@Component
public class CarGrpcMapper {

    public CarMessage toProto(Car car) {
        return CarMessage.newBuilder()
                .setId(car.getId().toString())
                .setModelId(car.getModel().getId().toString())
                .setBrand(car.getModel().getBrand())
                .setModelName(car.getModel().getName())
                .setColor(car.getColor().name())
                .setBodyType(car.getBodyType().name())
                .setTransmissionType(car.getTransmissionType().name())
                .setDriveType(car.getDriveType().name())
                .setPower(car.getEngineSpec().power())
                .setVolume(car.getEngineSpec().volume())
                .setFuelType(car.getEngineSpec().fuelType().name())
                .setPrice(car.getPrice().value().toPlainString())
                .setAvailable(car.isAvailable())
                .setForTestDrive(car.isForTestDrive())
                .build();
    }
}
