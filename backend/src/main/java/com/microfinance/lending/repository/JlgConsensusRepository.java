package com.microfinance.lending.repository;

import com.microfinance.lending.entity.JlgConsensus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JlgConsensusRepository extends JpaRepository<JlgConsensus, UUID> {
}
