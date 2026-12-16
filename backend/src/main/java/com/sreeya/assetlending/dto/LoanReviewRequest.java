package com.sreeya.assetlending.dto;

import jakarta.validation.constraints.Size;

public record LoanReviewRequest(
        @Size(max = 500, message = "Catatan admin maksimal 500 karakter")
        String adminNote
) {}
