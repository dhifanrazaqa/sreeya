package com.sreeya.assetlending.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    boolean existsByAssetCode(String assetCode);

    boolean existsByAssetCodeAndIdNot(String assetCode, Long id);

    @Query("""
        SELECT a FROM Asset a
        WHERE (:status IS NULL OR a.status = :status)
          AND (
              :search IS NULL
              OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%'))
              OR LOWER(a.assetCode) LIKE LOWER(CONCAT('%', :search, '%'))
              OR LOWER(a.category) LIKE LOWER(CONCAT('%', :search, '%'))
          )
    """)
    Page<Asset> searchAssets(
            @Param("search") String search,
            @Param("status") AssetStatus status,
            Pageable pageable
    );
}
