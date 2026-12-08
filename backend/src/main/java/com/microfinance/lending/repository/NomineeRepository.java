package com.microfinance.lending.repository;

import com.microfinance.lending.entity.Nominee;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NomineeRepository extends JpaRepository<Nominee, UUID> {
    List<Nominee> findByBorrower_Id(UUID borrowerId);
}
