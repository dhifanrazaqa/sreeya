package com.sreeya.assetlending.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sreeya.assetlending.entity.LoanRequest;
import com.sreeya.assetlending.entity.LoanStatus;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {
    @EntityGraph(attributePaths = {"user", "asset"})
    List<LoanRequest> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "asset"})
    List<LoanRequest> findAllByOrderByCreatedAtDesc();
    boolean existsByAssetIdAndStatusIn(Long assetId, List<LoanStatus> statuses);

    @Query("""
        SELECT COUNT(l) > 0 FROM LoanRequest l
        WHERE l.asset.id = :assetId
          AND l.status = :status
          AND l.borrowDate <= :returnDate
          AND l.returnDate >= :borrowDate
          AND (:excludeLoanId IS NULL OR l.id <> :excludeLoanId)
    """)
    boolean existsOverlappingLoan(
        @Param("assetId") Long assetId,
        @Param("status") LoanStatus status,
        @Param("borrowDate") LocalDate borrowDate,
        @Param("returnDate") LocalDate returnDate,
        @Param("excludeLoanId") Long excludeLoanId
    );

}
