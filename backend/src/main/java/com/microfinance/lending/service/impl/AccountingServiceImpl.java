package com.microfinance.lending.service.impl;

import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.entity.accounting.JournalEntryLine;
import com.microfinance.lending.repository.accounting.JournalEntryRepository;
import com.microfinance.lending.service.AccountingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountingServiceImpl implements AccountingService {

    private final JournalEntryRepository journalEntryRepository;

    public AccountingServiceImpl(JournalEntryRepository journalEntryRepository) {
        this.journalEntryRepository = journalEntryRepository;
    }

    @Override
    @Transactional
    public JournalEntry postJournalEntry(JournalEntry entry, List<JournalEntryLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Journal entry must have at least one line.");
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (JournalEntryLine line : lines) {
            totalDebit = totalDebit.add(line.getDebitAmount() != null ? line.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(line.getCreditAmount() != null ? line.getCreditAmount() : BigDecimal.ZERO);
            entry.addLine(line);
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new IllegalStateException("Unbalanced journal entry: Total Debit (" + totalDebit + ") != Total Credit (" + totalCredit + ")");
        }

        if (entry.getReferenceId() != null && entry.getReferenceType() != null) {
            if (journalEntryRepository.existsByReferenceIdAndReferenceType(entry.getReferenceId(), entry.getReferenceType())) {
                // Idempotency check: Ignore duplicate events
                return journalEntryRepository.findByReferenceIdAndReferenceType(entry.getReferenceId(), entry.getReferenceType()).get();
            }
        }

        return journalEntryRepository.save(entry);
    }
}
