package com.sreeya.assetlending.service;

import com.sreeya.assetlending.dto.AssetRequest;
import com.sreeya.assetlending.dto.AssetResponse;
import com.sreeya.assetlending.dto.PageResponse;
import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.LoanStatus;
import com.sreeya.assetlending.exception.BadRequestException;
import com.sreeya.assetlending.exception.ResourceNotFoundException;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.LoanRequestRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    @Cacheable(
            value = "assets",
            key = "'all:' + (#search == null ? '' : #search.trim().toLowerCase()) + ':' + (#status == null ? 'ALL' : #status.name()) + ':' + #page + ':' + #size"
    )
    public PageResponse<AssetResponse> getAllAssets(String search, AssetStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size), Sort.by(Sort.Direction.ASC, "id"));
        Page<AssetResponse> result = assetRepository.searchAssets(normalizeSearch(search), status, pageable)
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = "assets",
            key = "'avail:' + (#search == null ? '' : #search.trim().toLowerCase()) + ':' + #page + ':' + #size"
    )
    public PageResponse<AssetResponse> getAvailableAssets(String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size), Sort.by(Sort.Direction.ASC, "id"));
        Page<AssetResponse> result = assetRepository.searchAssets(normalizeSearch(search), AssetStatus.AVAILABLE, pageable)
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    @CacheEvict(value = "assets", allEntries = true)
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
    @CacheEvict(value = "assets", allEntries = true)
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
    @CacheEvict(value = "assets", allEntries = true)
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

    private String normalizeSearch(String search) {
        return (search == null || search.isBlank()) ? null : search.trim();
    }

    private int clampSize(int size) {
        return Math.min(Math.max(1, size), 100);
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
