package com.microfinance.lending.repository;

import com.microfinance.lending.entity.ShgProfitDistribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShgProfitDistributionRepository extends JpaRepository<ShgProfitDistribution, UUID> {
    List<ShgProfitDistribution> findByGroup_GroupId(UUID groupId);
}
