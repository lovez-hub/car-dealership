package org.example;

import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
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
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CarRepository;
import org.example.storage.grpc.CarMessage;
import org.example.storage.grpc.GetCarByIdRequest;
import org.example.storage.grpc.ListAvailableCarsRequest;
import org.example.storage.grpc.ListAvailableCarsResponse;
import org.example.storage.grpc.StorageCarServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageCarGrpcServiceIT extends BaseIT {

    private static final String IN_PROCESS_NAME =
            "storage-test-" + UUID.randomUUID();

    @DynamicPropertySource
    static void grpcProps(DynamicPropertyRegistry registry) {
        registry.add("grpc.server.in-process-name", () -> IN_PROCESS_NAME);
    }

    @Autowired CarRepository carRepository;
    @Autowired CarModelRepository carModelRepository;

    private ManagedChannel channel;
    private StorageCarServiceGrpc.StorageCarServiceBlockingStub stub;

    @BeforeEach
    void openChannel() {
        channel = InProcessChannelBuilder.forName(IN_PROCESS_NAME).usePlaintext().build();
        stub = StorageCarServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void closeChannel() {
        channel.shutdownNow();
    }

    @Test
    void listAvailableCars_returnsOnlyAvailable() {
        CarModel model = new CarModel(UUID.randomUUID(), "Toyota", "Camry",
                new Money(new BigDecimal("30000")), Set.of(NodeType.TRANSMISSION));
        carModelRepository.save(model);

        Car carA = new Car(UUID.randomUUID(), model, Color.BLACK, BodyType.SEDAN,
                TransmissionType.AUTOMATIC, DriveType.FRONT,
                new EngineSpec(150, 2.0, FuelType.PETROL),
                new Money(new BigDecimal("31000")));
        Car carB = new Car(UUID.randomUUID(), model, Color.WHITE, BodyType.SEDAN,
                TransmissionType.AUTOMATIC, DriveType.FRONT,
                new EngineSpec(150, 2.0, FuelType.PETROL),
                new Money(new BigDecimal("31000")));
        carB.markAsReserved();
        carRepository.save(carA);
        carRepository.save(carB);

        ListAvailableCarsResponse response = stub.listAvailableCars(
                ListAvailableCarsRequest.newBuilder().build());

        var returnedIds = response.getCarsList().stream()
                .map(CarMessage::getId).toList();
        org.junit.jupiter.api.Assertions.assertTrue(
                returnedIds.contains(carA.getId().toString()),
                "available car should be in response");
        org.junit.jupiter.api.Assertions.assertFalse(
                returnedIds.contains(carB.getId().toString()),
                "reserved car must be filtered out");
    }

    @Test
    void getCarById_returnsCar_whenAvailable() {
        CarModel model = new CarModel(UUID.randomUUID(), "Toyota", "Corolla",
                new Money(new BigDecimal("25000")), Set.of(NodeType.TRANSMISSION));
        carModelRepository.save(model);
        Car car = new Car(UUID.randomUUID(), model, Color.BLACK, BodyType.SEDAN,
                TransmissionType.AUTOMATIC, DriveType.FRONT,
                new EngineSpec(140, 1.8, FuelType.PETROL),
                new Money(new BigDecimal("26000")));
        carRepository.save(car);

        CarMessage msg = stub.getCarById(GetCarByIdRequest.newBuilder()
                .setId(car.getId().toString()).build());

        assertEquals(car.getId().toString(), msg.getId());
        assertEquals("Corolla", msg.getModelName());
    }

    @Test
    void getCarById_returnsNotFound_whenMissing() {
        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class,
                () -> stub.getCarById(GetCarByIdRequest.newBuilder()
                        .setId(UUID.randomUUID().toString()).build()));
        assertEquals(Status.Code.NOT_FOUND, ex.getStatus().getCode());
    }

    @Test
    void getCarById_returnsNotFound_whenCarReserved() {
        CarModel model = new CarModel(UUID.randomUUID(), "Toyota", "Yaris",
                new Money(new BigDecimal("20000")), Set.of(NodeType.TRANSMISSION));
        carModelRepository.save(model);
        Car car = new Car(UUID.randomUUID(), model, Color.RED, BodyType.HATCHBACK,
                TransmissionType.MANUAL, DriveType.FRONT,
                new EngineSpec(110, 1.5, FuelType.PETROL),
                new Money(new BigDecimal("21000")));
        car.markAsReserved();
        carRepository.save(car);

        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class,
                () -> stub.getCarById(GetCarByIdRequest.newBuilder()
                        .setId(car.getId().toString()).build()));
        assertEquals(Status.Code.NOT_FOUND, ex.getStatus().getCode());
    }

    @Test
    void getCarById_returnsInvalidArgument_whenIdMalformed() {
        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class,
                () -> stub.getCarById(GetCarByIdRequest.newBuilder()
                        .setId("not-a-uuid").build()));
        assertEquals(Status.Code.INVALID_ARGUMENT, ex.getStatus().getCode());
    }
}
