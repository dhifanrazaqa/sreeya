package com.sreeya.assetlending.controller;

import com.sreeya.assetlending.dto.LoanResponse;
import com.sreeya.assetlending.dto.LoanReviewRequest;
import com.sreeya.assetlending.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/loans")
public class AdminLoanController {

    private final LoanService loanService;

    public AdminLoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<LoanResponse> getAllLoans() {
        return loanService.getAllLoans();
    }

    @PatchMapping("/{id}/approve")
    public LoanResponse approveLoan(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) LoanReviewRequest req
    ) {
        return loanService.approveLoan(id, req != null ? req.adminNote() : null);
    }

    @PatchMapping("/{id}/reject")
    public LoanResponse rejectLoan(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) LoanReviewRequest req
    ) {
        return loanService.rejectLoan(id, req != null ? req.adminNote() : null);
    }

    @PatchMapping("/{id}/return")
    public LoanResponse returnLoan(@PathVariable Long id) {
        return loanService.returnLoan(id);
    }
}
