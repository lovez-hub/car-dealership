package org.example.infrastructure.grpc;

import org.example.domain.model.car.BodyType;
import org.example.domain.model.car.Car;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.car.Color;
import org.example.domain.model.car.DriveType;
import org.example.domain.model.car.FuelType;
import org.example.domain.model.car.TransmissionType;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.example.storage.grpc.CarMessage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarGrpcMapperTest {

    @Test
    void mapsAllFieldsIncludingPriceAsPlainString() {
        UUID modelId = UUID.randomUUID();
        CarModel model = new CarModel(modelId, "Toyota", "Camry",
                new Money(new BigDecimal("30000.50")), Set.of(NodeType.TRANSMISSION));
        UUID carId = UUID.randomUUID();
        Car car = new Car(carId, model, Color.BLACK, BodyType.SEDAN,
                TransmissionType.AUTOMATIC, DriveType.FRONT,
                new EngineSpec(150, 2.0, FuelType.PETROL),
                new Money(new BigDecimal("31000.99")));

        CarMessage msg = new CarGrpcMapper().toProto(car);

        assertEquals(carId.toString(), msg.getId());
        assertEquals(modelId.toString(), msg.getModelId());
        assertEquals("Toyota", msg.getBrand());
        assertEquals("Camry", msg.getModelName());
        assertEquals("BLACK", msg.getColor());
        assertEquals("SEDAN", msg.getBodyType());
        assertEquals("AUTOMATIC", msg.getTransmissionType());
        assertEquals("FRONT", msg.getDriveType());
        assertEquals(150, msg.getPower());
        assertEquals(2.0, msg.getVolume());
        assertEquals("PETROL", msg.getFuelType());
        assertEquals("31000.99", msg.getPrice());
        assertTrue(msg.getAvailable());
        assertFalse(msg.getForTestDrive());
    }
}
