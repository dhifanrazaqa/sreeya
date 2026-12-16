package com.sreeya.assetlending.controller;

import com.sreeya.assetlending.dto.AssetRequest;
import com.sreeya.assetlending.dto.AssetResponse;
import com.sreeya.assetlending.dto.PageResponse;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/assets")
public class AdminAssetController {

    private final AssetService assetService;

    public AdminAssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public PageResponse<AssetResponse> getAllAssets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return assetService.getAllAssets(search, status, page, size);
    }

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(@Valid @RequestBody AssetRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assetService.createAsset(req));
    }

    @PutMapping("/{id}")
    public AssetResponse updateAsset(@PathVariable Long id, @Valid @RequestBody AssetRequest req) {
        return assetService.updateAsset(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }
}
