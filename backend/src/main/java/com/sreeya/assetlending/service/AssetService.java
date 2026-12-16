package com.sreeya.assetlending.service;

import com.sreeya.assetlending.dto.AssetRequest;
import com.sreeya.assetlending.dto.AssetResponse;
import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.LoanStatus;
import com.sreeya.assetlending.exception.BadRequestException;
import com.sreeya.assetlending.exception.ResourceNotFoundException;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.LoanRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final LoanRequestRepository loanRequestRepository;

    public AssetService(AssetRepository assetRepository, LoanRequestRepository loanRequestRepository) {
        this.assetRepository = assetRepository;
        this.loanRequestRepository = loanRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getAllAssets() {
        return assetRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getAvailableAssets() {
        return assetRepository.findByStatus(AssetStatus.AVAILABLE).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AssetResponse createAsset(AssetRequest req) {
        String assetCode = req.assetCode().trim();
        if (assetRepository.existsByAssetCode(assetCode)) {
            throw new BadRequestException("Kode aset sudah digunakan");
        }

        Asset asset = new Asset();
        asset.setName(req.name().trim());
        asset.setAssetCode(assetCode);
        asset.setCategory(req.category().trim());
        asset.setStatus(req.status());

        return toResponse(assetRepository.save(asset));
    }

    @Transactional
    public AssetResponse updateAsset(Long id, AssetRequest req) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aset tidak ditemukan"));

        String assetCode = req.assetCode().trim();
        if (assetRepository.existsByAssetCodeAndIdNot(assetCode, id)) {
            throw new BadRequestException("Kode aset sudah digunakan");
        }

        asset.setName(req.name().trim());
        asset.setAssetCode(assetCode);
        asset.setCategory(req.category().trim());
        asset.setStatus(req.status());

        return toResponse(assetRepository.save(asset));
    }

    @Transactional
    public void deleteAsset(Long id) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aset tidak ditemukan"));

        boolean hasActiveLoans = loanRequestRepository.existsByAssetIdAndStatusIn(
                id, List.of(LoanStatus.PENDING, LoanStatus.APPROVED)
        );
        if (hasActiveLoans) {
            throw new BadRequestException("Aset tidak dapat dihapus karena masih memiliki pengajuan atau peminjaman aktif");
        }

        assetRepository.delete(asset);
    }

    private AssetResponse toResponse(Asset asset) {
        return new AssetResponse(
                asset.getId(),
                asset.getName(),
                asset.getAssetCode(),
                asset.getCategory(),
                asset.getStatus()
        );
    }
}
