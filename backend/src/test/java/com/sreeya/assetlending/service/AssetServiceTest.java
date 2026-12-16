package com.sreeya.assetlending.service;

import com.sreeya.assetlending.dto.AssetRequest;
import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.LoanStatus;
import com.sreeya.assetlending.exception.BadRequestException;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.LoanRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private LoanRequestRepository loanRequestRepository;

    @InjectMocks
    private AssetService assetService;

    @Test
    void createAsset_rejectsDuplicateAssetCode() {
        when(assetRepository.existsByAssetCode("LPT-001")).thenReturn(true);

        AssetRequest req = new AssetRequest("MacBook", "LPT-001", "Laptop", AssetStatus.AVAILABLE);

        assertThrows(BadRequestException.class, () -> assetService.createAsset(req));
        verify(assetRepository, never()).save(any());
    }

    @Test
    void deleteAsset_rejectsWhenActiveLoansExist() {
        Asset asset = new Asset();
        asset.setId(1L);
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(loanRequestRepository.existsByAssetIdAndStatusIn(1L, List.of(LoanStatus.PENDING, LoanStatus.APPROVED)))
                .thenReturn(true);

        assertThrows(BadRequestException.class, () -> assetService.deleteAsset(1L));
        verify(assetRepository, never()).delete(any());
    }

    @Test
    void deleteAsset_succeedsWhenNoActiveLoans() {
        Asset asset = new Asset();
        asset.setId(1L);
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(loanRequestRepository.existsByAssetIdAndStatusIn(1L, List.of(LoanStatus.PENDING, LoanStatus.APPROVED)))
                .thenReturn(false);

        assetService.deleteAsset(1L);

        verify(assetRepository).delete(asset);
    }
}
