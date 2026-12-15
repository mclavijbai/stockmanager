package com.stockmanager.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Size(max = 100, message = "El nombre no puede ser de más de 100 caracteres")
    String name,
    @Size(max = 255, message = "La descripción no puede ser de más de 255 caracteres")
    String descripcion
) {}
