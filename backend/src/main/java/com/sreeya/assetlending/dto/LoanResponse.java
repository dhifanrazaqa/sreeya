package com.sreeya.assetlending.dto;

import com.sreeya.assetlending.entity.LoanStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        Long assetId,
        String assetName,
        String assetCode,
        String assetCategory,
        Long userId,
        String borrowerName,
        String borrowerUsername,
        LocalDate borrowDate,
        LocalDate returnDate,
        String purpose,
        LoanStatus status,
        String adminNote,
        LocalDateTime createdAt
) {}
