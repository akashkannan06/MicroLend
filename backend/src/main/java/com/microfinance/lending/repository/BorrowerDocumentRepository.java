package com.microfinance.lending.repository;

import com.microfinance.lending.entity.BorrowerDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BorrowerDocumentRepository extends JpaRepository<BorrowerDocument, UUID> {
}
