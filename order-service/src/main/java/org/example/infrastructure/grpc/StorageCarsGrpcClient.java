package org.example.infrastructure.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.StorageUnavailableException;
import org.example.presentation.controllers.cars.CarsQueryDto;
import org.example.storage.grpc.CarMessage;
import org.example.storage.grpc.GetCarByIdRequest;
import org.example.storage.grpc.ListAvailableCarsRequest;
import org.example.storage.grpc.StorageCarServiceGrpc;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class StorageCarsGrpcClient {

    private static final long DEADLINE_MS = 2000L;

    @GrpcClient("storage")
    private StorageCarServiceGrpc.StorageCarServiceBlockingStub stub;

    public List<CarsQueryDto.CarResponse> listAvailableCars() {
        log.info("gRPC -> storage-service: ListAvailableCars");
        try {
            var response = stub
                    .withDeadlineAfter(DEADLINE_MS, TimeUnit.MILLISECONDS)
                    .listAvailableCars(ListAvailableCarsRequest.newBuilder().build());
            log.info("gRPC <- storage-service: received {} cars", response.getCarsCount());
            return response.getCarsList().stream().map(this::toDto).toList();
        } catch (StatusRuntimeException ex) {
            throw translate(ex, null);
        }
    }

    public CarsQueryDto.CarResponse getCarById(UUID id) {
        log.info("gRPC -> storage-service: GetCarById id={}", id);
        try {
            CarMessage msg = stub
                    .withDeadlineAfter(DEADLINE_MS, TimeUnit.MILLISECONDS)
                    .getCarById(GetCarByIdRequest.newBuilder().setId(id.toString()).build());
            log.info("gRPC <- storage-service: car {} returned", id);
            return toDto(msg);
        } catch (StatusRuntimeException ex) {
            throw translate(ex, id);
        }
    }

    private RuntimeException translate(StatusRuntimeException ex, UUID idOrNull) {
        Status.Code code = ex.getStatus().getCode();
        log.warn("gRPC call to storage-service failed with code={} desc={}",
                code, ex.getStatus().getDescription());
        return switch (code) {
            case NOT_FOUND -> new EntityNotFoundException(
                    "Car not found" + (idOrNull == null ? "" : ": " + idOrNull));
            case UNAVAILABLE, DEADLINE_EXCEEDED -> new StorageUnavailableException(
                    "Storage service is unavailable: " + code, ex);
            default -> new StorageUnavailableException(
                    "Unexpected gRPC failure: " + code, ex);
        };
    }

    private CarsQueryDto.CarResponse toDto(CarMessage m) {
        return new CarsQueryDto.CarResponse(
                UUID.fromString(m.getId()),
                UUID.fromString(m.getModelId()),
                m.getBrand(),
                m.getModelName(),
                m.getColor(),
                m.getBodyType(),
                m.getTransmissionType(),
                m.getDriveType(),
                m.getPower(),
                m.getVolume(),
                m.getFuelType(),
                new BigDecimal(m.getPrice()),
                m.getAvailable(),
                m.getForTestDrive()
        );
    }
}
