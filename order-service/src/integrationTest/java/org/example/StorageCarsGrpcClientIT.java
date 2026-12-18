package org.example;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.StorageUnavailableException;
import org.example.infrastructure.grpc.StorageCarsGrpcClient;
import org.example.presentation.controllers.cars.CarsQueryDto;
import org.example.storage.grpc.CarMessage;
import org.example.storage.grpc.GetCarByIdRequest;
import org.example.storage.grpc.ListAvailableCarsRequest;
import org.example.storage.grpc.ListAvailableCarsResponse;
import org.example.storage.grpc.StorageCarServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageCarsGrpcClientIT {

    private static final String SERVER_NAME = "order-client-storage-test";

    private final FakeStorageService fakeStorage = new FakeStorageService();

    private Server server;
    private ManagedChannel channel;
    private StorageCarsGrpcClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = InProcessServerBuilder.forName(SERVER_NAME)
                .directExecutor()
                .addService(fakeStorage)
                .build()
                .start();
        channel = InProcessChannelBuilder.forName(SERVER_NAME)
                .directExecutor()
                .usePlaintext()
                .build();
        client = new StorageCarsGrpcClient();
        ReflectionTestUtils.setField(client, "stub",
                StorageCarServiceGrpc.newBlockingStub(channel));
    }

    @AfterEach
    void tearDown() {
        if (channel != null) {
            channel.shutdownNow();
        }
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void listAvailableCars_mapsGrpcResponseToDto() {
        UUID carId = UUID.randomUUID();
        UUID modelId = UUID.randomUUID();
        fakeStorage.listBehavior = obs -> {
            obs.onNext(ListAvailableCarsResponse.newBuilder()
                    .addCars(carMessage(carId, modelId, "Toyota", "Camry"))
                    .build());
            obs.onCompleted();
        };

        List<CarsQueryDto.CarResponse> cars = client.listAvailableCars();

        assertEquals(1, cars.size());
        assertEquals(carId, cars.getFirst().id());
        assertEquals(modelId, cars.getFirst().modelId());
        assertEquals("Toyota", cars.getFirst().brand());
        assertEquals(new BigDecimal("31000.00"), cars.getFirst().price());
    }

    @Test
    void listAvailableCars_returnsEmptyList_whenStorageReturnsNoCars() {
        fakeStorage.listBehavior = obs -> {
            obs.onNext(ListAvailableCarsResponse.getDefaultInstance());
            obs.onCompleted();
        };

        assertEquals(List.of(), client.listAvailableCars());
    }

    @Test
    void getCarById_mapsGrpcResponseToDto() {
        UUID carId = UUID.randomUUID();
        UUID modelId = UUID.randomUUID();
        fakeStorage.getBehavior = (req, obs) -> {
            obs.onNext(carMessage(carId, modelId, "Toyota", "Corolla"));
            obs.onCompleted();
        };

        CarsQueryDto.CarResponse car = client.getCarById(carId);

        assertEquals(carId, car.id());
        assertEquals("Corolla", car.modelName());
    }

    @Test
    void getCarById_mapsNotFoundToDomainException() {
        UUID carId = UUID.randomUUID();
        fakeStorage.getBehavior = (req, obs) ->
                obs.onError(Status.NOT_FOUND.asRuntimeException());

        assertThrows(EntityNotFoundException.class, () -> client.getCarById(carId));
    }

    @Test
    void listAvailableCars_mapsUnavailableToStorageUnavailableException() {
        server.shutdownNow();

        assertThrows(StorageUnavailableException.class, () -> client.listAvailableCars());
    }

    @Test
    void listAvailableCars_mapsDeadlineExceededToStorageUnavailableException() {
        fakeStorage.listBehavior = obs -> {
        };

        assertThrows(StorageUnavailableException.class, () -> client.listAvailableCars());
    }

    private static CarMessage carMessage(UUID carId, UUID modelId, String brand, String modelName) {
        return CarMessage.newBuilder()
                .setId(carId.toString())
                .setModelId(modelId.toString())
                .setBrand(brand)
                .setModelName(modelName)
                .setColor("BLACK")
                .setBodyType("SEDAN")
                .setTransmissionType("AUTOMATIC")
                .setDriveType("FRONT")
                .setPower(150)
                .setVolume(2.0)
                .setFuelType("PETROL")
                .setPrice("31000.00")
                .setAvailable(true)
                .setForTestDrive(false)
                .build();
    }

    private static class FakeStorageService extends StorageCarServiceGrpc.StorageCarServiceImplBase {

        private Consumer<StreamObserver<ListAvailableCarsResponse>> listBehavior = obs -> {
            obs.onNext(ListAvailableCarsResponse.getDefaultInstance());
            obs.onCompleted();
        };

        private BiConsumer<GetCarByIdRequest, StreamObserver<CarMessage>> getBehavior =
                (req, obs) -> obs.onError(Status.NOT_FOUND.asRuntimeException());

        @Override
        public void listAvailableCars(ListAvailableCarsRequest request,
                                      StreamObserver<ListAvailableCarsResponse> responseObserver) {
            listBehavior.accept(responseObserver);
        }

        @Override
        public void getCarById(GetCarByIdRequest request,
                               StreamObserver<CarMessage> responseObserver) {
            getBehavior.accept(request, responseObserver);
        }
    }
}
