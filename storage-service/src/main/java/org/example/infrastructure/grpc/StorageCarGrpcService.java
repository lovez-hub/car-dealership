package org.example.infrastructure.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.application.service.car.CarService;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.car.Car;
import org.example.storage.grpc.CarMessage;
import org.example.storage.grpc.GetCarByIdRequest;
import org.example.storage.grpc.ListAvailableCarsRequest;
import org.example.storage.grpc.ListAvailableCarsResponse;
import org.example.storage.grpc.StorageCarServiceGrpc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class StorageCarGrpcService extends StorageCarServiceGrpc.StorageCarServiceImplBase {

    private final CarService carService;
    private final CarGrpcMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public void listAvailableCars(ListAvailableCarsRequest request,
                                  StreamObserver<ListAvailableCarsResponse> responseObserver) {
        log.info("gRPC ListAvailableCars: received");
        List<Car> cars = carService.getAvailableCarsInternal();
        ListAvailableCarsResponse.Builder b = ListAvailableCarsResponse.newBuilder();
        cars.forEach(c -> b.addCars(mapper.toProto(c)));
        responseObserver.onNext(b.build());
        responseObserver.onCompleted();
        log.info("gRPC ListAvailableCars: returned {} cars", cars.size());
    }

    @Override
    @Transactional(readOnly = true)
    public void getCarById(GetCarByIdRequest request,
                           StreamObserver<CarMessage> responseObserver) {
        log.info("gRPC GetCarById: received id={}", request.getId());
        UUID id;
        try {
            id = UUID.fromString(request.getId());
        } catch (IllegalArgumentException ex) {
            log.warn("gRPC GetCarById: invalid UUID {}", request.getId());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid UUID: " + request.getId())
                    .asRuntimeException());
            return;
        }
        try {
            Car car = carService.getCarByIdInternal(id);
            if (!car.isAvailable()) {
                log.info("gRPC GetCarById: car {} exists but not available", id);
                responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Car not available: " + id)
                        .asRuntimeException());
                return;
            }
            responseObserver.onNext(mapper.toProto(car));
            responseObserver.onCompleted();
            log.info("gRPC GetCarById: returned car {}", id);
        } catch (EntityNotFoundException ex) {
            log.info("gRPC GetCarById: car {} not found", id);
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        }
    }
}
