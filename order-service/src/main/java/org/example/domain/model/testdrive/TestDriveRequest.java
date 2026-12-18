package org.example.domain.model.testdrive;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.user.User;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class TestDriveRequest {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final User client;
    private final UUID carId;
    private final OffsetDateTime dateTime;

    public TestDriveRequest(UUID id, User client, UUID carId, OffsetDateTime dateTime) {
        if (client == null) throw new DomainValidationException("Client cannot be null");
        if (carId == null) throw new DomainValidationException("Car cannot be null");
        if (dateTime == null) throw new DomainValidationException("Date and time cannot be null");
        this.id = id;
        this.client = client;
        this.carId = carId;
        this.dateTime = dateTime;
    }
}
