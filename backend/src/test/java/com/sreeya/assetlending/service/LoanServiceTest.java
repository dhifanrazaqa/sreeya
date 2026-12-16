package com.sreeya.assetlending.service;

import com.sreeya.assetlending.dto.CreateLoanRequest;
import com.sreeya.assetlending.dto.LoanResponse;
import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.LoanRequest;
import com.sreeya.assetlending.entity.LoanStatus;
import com.sreeya.assetlending.entity.Role;
import com.sreeya.assetlending.entity.User;
import com.sreeya.assetlending.exception.BadRequestException;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.LoanRequestRepository;
import com.sreeya.assetlending.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRequestRepository loanRequestRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    private User user;
    private Asset asset;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("user");
        user.setFullName("Karyawan Demo");
        user.setRole(Role.USER);

        asset = new Asset();
        asset.setId(10L);
        asset.setName("MacBook Pro 14\"");
        asset.setAssetCode("LPT-001");
        asset.setCategory("Laptop");
        asset.setStatus(AssetStatus.AVAILABLE);
    }

    @Test
    void createLoan_rejectsWhenReturnDateBeforeBorrowDate() {
        CreateLoanRequest req = new CreateLoanRequest(
                10L,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 18),
                "Presentasi klien"
        );

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> loanService.createLoan("user", req)
        );
        assertTrue(ex.getMessage().contains("Tanggal kembali"));
        verifyNoInteractions(loanRequestRepository);
    }

    @Test
    void createLoan_rejectsWhenAssetUnavailable() {
        asset.setStatus(AssetStatus.UNAVAILABLE);
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(assetRepository.findById(10L)).thenReturn(Optional.of(asset));

        CreateLoanRequest req = new CreateLoanRequest(
                10L,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22),
                "Meeting luar kantor"
        );

        assertThrows(BadRequestException.class, () -> loanService.createLoan("user", req));
    }

    @Test
    void createLoan_rejectsWhenDateRangeOverlapsApprovedLoan() {
        LocalDate borrow = LocalDate.of(2026, 12, 20);
        LocalDate ret = LocalDate.of(2026, 12, 22);

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(assetRepository.findById(10L)).thenReturn(Optional.of(asset));
        when(loanRequestRepository.existsOverlappingLoan(10L, LoanStatus.APPROVED, borrow, ret, null))
                .thenReturn(true);

        CreateLoanRequest req = new CreateLoanRequest(10L, borrow, ret, "Demo produk");

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> loanService.createLoan("user", req)
        );
        assertTrue(ex.getMessage().contains("bentrok"));
        verify(loanRequestRepository, never()).save(any());
    }

    @Test
    void createLoan_succeedsWhenValidAndNoOverlap() {
        LocalDate borrow = LocalDate.of(2026, 12, 20);
        LocalDate ret = LocalDate.of(2026, 12, 22);

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(assetRepository.findById(10L)).thenReturn(Optional.of(asset));
        when(loanRequestRepository.existsOverlappingLoan(10L, LoanStatus.APPROVED, borrow, ret, null))
                .thenReturn(false);
        when(loanRequestRepository.save(any(LoanRequest.class))).thenAnswer(inv -> {
            LoanRequest saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        CreateLoanRequest req = new CreateLoanRequest(10L, borrow, ret, "Demo produk");
        LoanResponse res = loanService.createLoan("user", req);

        assertEquals(100L, res.id());
        assertEquals(LoanStatus.PENDING, res.status());
        assertEquals("LPT-001", res.assetCode());
        assertEquals("user", res.borrowerUsername());
    }

    @Test
    void approveLoan_rejectsWhenOverlappingWithAnotherApprovedLoan() {
        LoanRequest loan = buildLoan(5L, LoanStatus.PENDING);
        when(loanRequestRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(loanRequestRepository.existsOverlappingLoan(
                10L, LoanStatus.APPROVED, loan.getBorrowDate(), loan.getReturnDate(), 5L
        )).thenReturn(true);

        assertThrows(BadRequestException.class, () -> loanService.approveLoan(5L, "OK"));
        verify(loanRequestRepository, never()).save(any());
    }

    @Test
    void approveLoan_succeedsAndSavesAdminNote() {
        LoanRequest loan = buildLoan(5L, LoanStatus.PENDING);
        when(loanRequestRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(loanRequestRepository.existsOverlappingLoan(
                10L, LoanStatus.APPROVED, loan.getBorrowDate(), loan.getReturnDate(), 5L
        )).thenReturn(false);
        when(loanRequestRepository.save(any(LoanRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse res = loanService.approveLoan(5L, "Ambil di ruang IT");

        assertEquals(LoanStatus.APPROVED, res.status());
        assertEquals("Ambil di ruang IT", res.adminNote());
    }

    @Test
    void rejectLoan_succeedsAndSavesAdminNote() {
        LoanRequest loan = buildLoan(6L, LoanStatus.PENDING);
        when(loanRequestRepository.findById(6L)).thenReturn(Optional.of(loan));
        when(loanRequestRepository.save(any(LoanRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse res = loanService.rejectLoan(6L, "Sedang maintenance");

        assertEquals(LoanStatus.REJECTED, res.status());
        assertEquals("Sedang maintenance", res.adminNote());
    }

    @Test
    void returnLoan_rejectsWhenStatusIsNotApproved() {
        LoanRequest loan = buildLoan(7L, LoanStatus.PENDING);
        when(loanRequestRepository.findById(7L)).thenReturn(Optional.of(loan));

        assertThrows(BadRequestException.class, () -> loanService.returnLoan(7L));
    }

    @Test
    void returnLoan_succeedsWhenApproved() {
        LoanRequest loan = buildLoan(8L, LoanStatus.APPROVED);
        when(loanRequestRepository.findById(8L)).thenReturn(Optional.of(loan));
        when(loanRequestRepository.save(any(LoanRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse res = loanService.returnLoan(8L);

        assertEquals(LoanStatus.RETURNED, res.status());
    }

    private LoanRequest buildLoan(Long id, LoanStatus status) {
        LoanRequest loan = new LoanRequest();
        loan.setId(id);
        loan.setUser(user);
        loan.setAsset(asset);
        loan.setBorrowDate(LocalDate.of(2026, 12, 20));
        loan.setReturnDate(LocalDate.of(2026, 12, 22));
        loan.setPurpose("Keperluan kerja");
        loan.setStatus(status);
        return loan;
    }
}
