package com.microfinance.lending.repository;

import com.microfinance.lending.entity.ShgSavings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShgSavingsRepository extends JpaRepository<ShgSavings, UUID> {
    List<ShgSavings> findByGroup_GroupId(UUID groupId);
    List<ShgSavings> findByBorrower_IdOrderByTransactionDateAsc(UUID borrowerId);
}
