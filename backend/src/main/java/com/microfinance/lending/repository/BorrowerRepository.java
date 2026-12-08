package com.microfinance.lending.repository;

import com.microfinance.lending.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, UUID> {
    Optional<Borrower> findByBrn(String brn);
    boolean existsByMobile(String mobile);
    boolean existsByAadhaarHash(String aadhaarHash);
    boolean existsByPanNumber(String panNumber);

    @org.springframework.data.jpa.repository.Query("SELECT b FROM Borrower b WHERE LOWER(b.fullName) LIKE LOWER(CONCAT('%', :term, '%')) OR b.mobile LIKE CONCAT('%', :term, '%') OR LOWER(b.brn) LIKE LOWER(CONCAT('%', :term, '%'))")
    org.springframework.data.domain.Page<Borrower> searchBorrowers(@org.springframework.data.repository.query.Param("term") String term, org.springframework.data.domain.Pageable pageable);
}
