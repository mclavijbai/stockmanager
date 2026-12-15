package com.stockmanager.dto.warehouse;

public record WarehouseResponse(
        Long id,
        String name,
        String location
) {}