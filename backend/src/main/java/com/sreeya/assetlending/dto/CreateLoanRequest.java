package com.sreeya.assetlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateLoanRequest(
        @NotNull(message = "Aset wajib dipilih")
        Long assetId,

        @NotNull(message = "Tanggal pinjam wajib diisi")
        LocalDate borrowDate,

        @NotNull(message = "Tanggal kembali wajib diisi")
        LocalDate returnDate,

        @NotBlank(message = "Keperluan wajib diisi")
        @Size(max = 500, message = "Keperluan maksimal 500 karakter")
        String purpose
) {}
