package com.sreeya.assetlending.dto;

import com.sreeya.assetlending.entity.AssetStatus;

public record AssetResponse(
        Long id,
        String name,
        String assetCode,
        String category,
        AssetStatus status
) {}
