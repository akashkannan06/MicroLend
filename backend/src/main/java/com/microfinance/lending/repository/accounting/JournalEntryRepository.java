package com.microfinance.lending.repository.accounting;

import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.enums.ReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    boolean existsByReferenceIdAndReferenceType(UUID referenceId, ReferenceType referenceType);
    Optional<JournalEntry> findByReferenceIdAndReferenceType(UUID referenceId, ReferenceType referenceType);
}
