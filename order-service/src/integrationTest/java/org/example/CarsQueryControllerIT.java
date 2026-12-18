package org.example;

import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.StorageUnavailableException;
import org.example.infrastructure.grpc.StorageCarsGrpcClient;
import org.example.presentation.controllers.cars.CarsQueryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CarsQueryControllerIT extends BaseIT {

    @MockitoBean
    StorageCarsGrpcClient storageClient;

    @Autowired WebApplicationContext wac;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @WithMockUser(roles = "USER")
    void list_returnsCars_onHappyPath() throws Exception {
        UUID id = UUID.randomUUID();
        UUID modelId = UUID.randomUUID();
        when(storageClient.listAvailableCars()).thenReturn(List.of(
                new CarsQueryDto.CarResponse(id, modelId,
                        "Toyota", "Camry", "BLACK", "SEDAN",
                        "AUTOMATIC", "FRONT", 150, 2.0, "PETROL",
                        new BigDecimal("31000.00"), true, false)
        ));

        mockMvc.perform(get("/api/v1/cars").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].brand").value("Toyota"))
                .andExpect(jsonPath("$[0].modelName").value("Camry"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getById_returnsCar_onHappyPath() throws Exception {
        UUID id = UUID.randomUUID();
        UUID modelId = UUID.randomUUID();
        when(storageClient.getCarById(id)).thenReturn(
                new CarsQueryDto.CarResponse(id, modelId,
                        "Toyota", "Corolla", "WHITE", "SEDAN",
                        "AUTOMATIC", "FRONT", 140, 1.8, "PETROL",
                        new BigDecimal("26000.00"), true, false));

        mockMvc.perform(get("/api/v1/cars/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelName").value("Corolla"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getById_returns404_whenStorageReturnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(storageClient.getCarById(id))
                .thenThrow(new EntityNotFoundException("Car not found: " + id));

        mockMvc.perform(get("/api/v1/cars/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void list_returns503_whenStorageUnavailable() throws Exception {
        when(storageClient.listAvailableCars())
                .thenThrow(new StorageUnavailableException("Storage service is unavailable: UNAVAILABLE"));

        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    @WithMockUser(roles = "USER")
    void list_returns503_whenDeadlineExceeded() throws Exception {
        when(storageClient.listAvailableCars())
                .thenThrow(new StorageUnavailableException("Storage service is unavailable: DEADLINE_EXCEEDED"));

        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void list_managerRoleAllowed() throws Exception {
        when(storageClient.listAvailableCars()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_adminRoleAllowed() throws Exception {
        when(storageClient.listAvailableCars()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isOk());
    }

    @Test
    void list_returns401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "WAREHOUSE_ADMIN")
    void list_warehouseAdminRoleForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/cars"))
                .andExpect(status().isForbidden());
    }
}
