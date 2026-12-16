package com.sreeya.assetlending.controller;

import com.sreeya.assetlending.dto.CreateLoanRequest;
import com.sreeya.assetlending.dto.LoanResponse;
import com.sreeya.assetlending.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/loans")
public class UserLoanController {

    private final LoanService loanService;

    public UserLoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<LoanResponse> getMyLoans(Authentication authentication) {
        return loanService.getUserLoans(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<LoanResponse> createLoan(
            Authentication authentication,
            @Valid @RequestBody CreateLoanRequest req
    ) {
        LoanResponse created = loanService.createLoan(authentication.getName(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
