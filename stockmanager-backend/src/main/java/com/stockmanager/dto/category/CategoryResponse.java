package com.stockmanager.dto.category;

import java.util.List;

public record CategoryResponse(
        Long id,
        String name,
        String fullPath,
        Long parentId,
        String parentName,
        List<CategoryResponse> subcategories
) {}