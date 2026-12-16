package com.sreeya.assetlending.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sreeya.assetlending.entity.LoanRequest;
import com.sreeya.assetlending.entity.LoanStatus;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {

    @EntityGraph(attributePaths = {"user", "asset"})
    @Query("""
        SELECT l FROM LoanRequest l
        WHERE l.user.id = :userId
          AND (:status IS NULL OR l.status = :status)
        ORDER BY l.createdAt DESC
    """)
    Page<LoanRequest> searchUserLoans(
            @Param("userId") Long userId,
            @Param("status") LoanStatus status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"user", "asset"})
    @Query("""
        SELECT l FROM LoanRequest l
        WHERE (:status IS NULL OR l.status = :status)
          AND (
              :search IS NULL
              OR LOWER(l.user.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
              OR LOWER(l.asset.name) LIKE LOWER(CONCAT('%', :search, '%'))
              OR LOWER(l.asset.assetCode) LIKE LOWER(CONCAT('%', :search, '%'))
          )
        ORDER BY l.createdAt DESC
    """)
    Page<LoanRequest> searchAllLoans(
            @Param("status") LoanStatus status,
            @Param("search") String search,
            Pageable pageable
    );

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
