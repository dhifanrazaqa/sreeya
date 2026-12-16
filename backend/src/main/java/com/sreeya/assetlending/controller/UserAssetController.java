package com.sreeya.assetlending.controller;

import com.sreeya.assetlending.dto.AssetResponse;
import com.sreeya.assetlending.service.AssetService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/assets")
public class UserAssetController {

    private final AssetService assetService;

    public UserAssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public List<AssetResponse> getAvailableAssets() {
        return assetService.getAvailableAssets();
    }
}
