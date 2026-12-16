package com.sreeya.assetlending.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    boolean existsByAssetCode(String assetCode);

    boolean existsByAssetCodeAndIdNot(String assetCode, Long id);

    List<Asset> findByStatus(AssetStatus status);
}
