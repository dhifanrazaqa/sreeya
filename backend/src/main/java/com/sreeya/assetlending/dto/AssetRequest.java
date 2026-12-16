package com.sreeya.assetlending.dto;

import com.sreeya.assetlending.entity.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AssetRequest(
        @NotBlank(message = "Nama aset wajib diisi")
        @Size(max = 255, message = "Nama aset maksimal 255 karakter")
        String name,

        @NotBlank(message = "Kode aset wajib diisi")
        @Size(max = 100, message = "Kode aset maksimal 100 karakter")
        String assetCode,

        @NotBlank(message = "Kategori wajib diisi")
        @Size(max = 100, message = "Kategori maksimal 100 karakter")
        String category,

        @NotNull(message = "Status ketersediaan wajib diisi")
        AssetStatus status
) {}
