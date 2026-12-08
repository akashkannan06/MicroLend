package com.microfinance.lending.repository;

import com.microfinance.lending.entity.ShgGroupInsurance;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShgGroupInsuranceRepository extends JpaRepository<ShgGroupInsurance, UUID> {
    List<ShgGroupInsurance> findByGroup_GroupId(UUID groupId);
}
