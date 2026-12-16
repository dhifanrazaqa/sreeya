package com.sreeya.assetlending.service;

import com.sreeya.assetlending.dto.CreateLoanRequest;
import com.sreeya.assetlending.dto.LoanResponse;
import com.sreeya.assetlending.dto.PageResponse;
import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.LoanRequest;
import com.sreeya.assetlending.entity.LoanStatus;
import com.sreeya.assetlending.entity.User;
import com.sreeya.assetlending.exception.BadRequestException;
import com.sreeya.assetlending.exception.ResourceNotFoundException;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.LoanRequestRepository;
import com.sreeya.assetlending.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private final LoanRequestRepository loanRequestRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    public LoanService(
            LoanRequestRepository loanRequestRepository,
            AssetRepository assetRepository,
            UserRepository userRepository
    ) {
        this.loanRequestRepository = loanRequestRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public LoanResponse createLoan(String username, CreateLoanRequest req) {
        if (req.returnDate().isBefore(req.borrowDate())) {
            throw new BadRequestException("Tanggal kembali tidak boleh lebih awal dari tanggal pinjam");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        Asset asset = assetRepository.findById(req.assetId())
                .orElseThrow(() -> new ResourceNotFoundException("Aset tidak ditemukan"));

        if (asset.getStatus() != AssetStatus.AVAILABLE) {
            throw new BadRequestException("Aset sedang tidak tersedia untuk dipinjam");
        }

        boolean conflict = loanRequestRepository.existsOverlappingLoan(
                asset.getId(),
                LoanStatus.APPROVED,
                req.borrowDate(),
                req.returnDate(),
                null
        );
        if (conflict) {
            throw new BadRequestException("Aset sedang dipinjam pada rentang tanggal yang bentrok");
        }

        LoanRequest loan = new LoanRequest();
        loan.setUser(user);
        loan.setAsset(asset);
        loan.setBorrowDate(req.borrowDate());
        loan.setReturnDate(req.returnDate());
        loan.setPurpose(req.purpose().trim());
        loan.setStatus(LoanStatus.PENDING);

        return toResponse(loanRequestRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> getUserLoans(String username, LoanStatus status, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size));
        Page<LoanResponse> result = loanRequestRepository.searchUserLoans(user.getId(), status, pageable)
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> getAllLoans(LoanStatus status, String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size));
        Page<LoanResponse> result = loanRequestRepository.searchAllLoans(status, normalizeSearch(search), pageable)
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    public LoanResponse approveLoan(Long loanId, String adminNote) {
        LoanRequest loan = loanRequestRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengajuan peminjaman tidak ditemukan"));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Hanya pengajuan berstatus Menunggu yang dapat disetujui");
        }

        boolean conflict = loanRequestRepository.existsOverlappingLoan(
                loan.getAsset().getId(),
                LoanStatus.APPROVED,
                loan.getBorrowDate(),
                loan.getReturnDate(),
                loan.getId()
        );
        if (conflict) {
            throw new BadRequestException("Aset sudah disetujui untuk peminjaman lain pada rentang tanggal yang bentrok");
        }

        loan.setStatus(LoanStatus.APPROVED);
        loan.setAdminNote(normalizeNote(adminNote));
        return toResponse(loanRequestRepository.save(loan));
    }

    @Transactional
    public LoanResponse rejectLoan(Long loanId, String adminNote) {
        LoanRequest loan = loanRequestRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengajuan peminjaman tidak ditemukan"));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Hanya pengajuan berstatus Menunggu yang dapat ditolak");
        }

        loan.setStatus(LoanStatus.REJECTED);
        loan.setAdminNote(normalizeNote(adminNote));
        return toResponse(loanRequestRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnLoan(Long loanId) {
        LoanRequest loan = loanRequestRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengajuan peminjaman tidak ditemukan"));

        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException("Hanya peminjaman berstatus Disetujui yang dapat ditandai dikembalikan");
        }

        loan.setStatus(LoanStatus.RETURNED);
        return toResponse(loanRequestRepository.save(loan));
    }

    private String normalizeSearch(String search) {
        return (search == null || search.isBlank()) ? null : search.trim();
    }

    private int clampSize(int size) {
        return Math.min(Math.max(1, size), 100);
    }

    private String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }
        return note.trim();
    }

    private LoanResponse toResponse(LoanRequest loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getAsset().getId(),
                loan.getAsset().getName(),
                loan.getAsset().getAssetCode(),
                loan.getAsset().getCategory(),
                loan.getUser().getId(),
                loan.getUser().getFullName(),
                loan.getUser().getUsername(),
                loan.getBorrowDate(),
                loan.getReturnDate(),
                loan.getPurpose(),
                loan.getStatus(),
                loan.getAdminNote(),
                loan.getCreatedAt()
        );
    }
}
