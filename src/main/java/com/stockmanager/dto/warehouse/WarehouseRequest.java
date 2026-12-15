package com.stockmanager.dto.warehouse;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WarehouseRequest(
        @NotBlank(message = "El nombre del almacén es obligatorio")
        @Size(max = 100)
        String name,

        @Size(max = 255)
        String location
) {}