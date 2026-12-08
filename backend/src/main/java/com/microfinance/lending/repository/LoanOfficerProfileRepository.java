package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LoanOfficerProfile;
import com.microfinance.lending.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanOfficerProfileRepository extends JpaRepository<LoanOfficerProfile, UUID> {
    Optional<LoanOfficerProfile> findByOfficer(User officer);
    Optional<LoanOfficerProfile> findByOfficer_Id(UUID officerId);
}
