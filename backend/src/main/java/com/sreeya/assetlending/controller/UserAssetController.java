package com.sreeya.assetlending.controller;

import com.sreeya.assetlending.dto.AssetResponse;
import com.sreeya.assetlending.dto.PageResponse;
import com.sreeya.assetlending.service.AssetService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/assets")
public class UserAssetController {

    private final AssetService assetService;

    public UserAssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public PageResponse<AssetResponse> getAvailableAssets(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return assetService.getAvailableAssets(search, page, size);
    }
}
