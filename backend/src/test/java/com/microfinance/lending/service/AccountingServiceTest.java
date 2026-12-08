package com.microfinance.lending.service;

import com.microfinance.lending.entity.accounting.Account;
import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.entity.accounting.JournalEntryLine;
import com.microfinance.lending.enums.AccountType;
import com.microfinance.lending.enums.ReferenceType;
import com.microfinance.lending.repository.accounting.JournalEntryRepository;
import com.microfinance.lending.service.impl.AccountingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountingServiceTest {

    @Mock
    private JournalEntryRepository journalEntryRepository;

    @InjectMocks
    private AccountingServiceImpl accountingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void postJournalEntry_Balanced_ShouldSave() {
        Account cash = new Account("1000", "Cash", AccountType.ASSET);
        Account portfolio = new Account("1200", "Portfolio", AccountType.ASSET);

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.now());
        entry.setReferenceType(ReferenceType.DISBURSEMENT);
        entry.setReferenceId(UUID.randomUUID());

        List<JournalEntryLine> lines = Arrays.asList(
                new JournalEntryLine(portfolio, new BigDecimal("1000.00"), BigDecimal.ZERO),
                new JournalEntryLine(cash, BigDecimal.ZERO, new BigDecimal("1000.00"))
        );

        when(journalEntryRepository.existsByReferenceIdAndReferenceType(any(), any())).thenReturn(false);
        when(journalEntryRepository.save(any(JournalEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntry saved = accountingService.postJournalEntry(entry, lines);

        assertNotNull(saved);
        assertEquals(2, saved.getLines().size());
        verify(journalEntryRepository, times(1)).save(entry);
    }

    @Test
    void postJournalEntry_Unbalanced_ShouldThrowException() {
        Account cash = new Account("1000", "Cash", AccountType.ASSET);
        Account portfolio = new Account("1200", "Portfolio", AccountType.ASSET);

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.now());

        List<JournalEntryLine> lines = Arrays.asList(
                new JournalEntryLine(portfolio, new BigDecimal("1000.00"), BigDecimal.ZERO),
                new JournalEntryLine(cash, BigDecimal.ZERO, new BigDecimal("999.00"))
        );

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            accountingService.postJournalEntry(entry, lines);
        });

        assertTrue(exception.getMessage().contains("Unbalanced journal entry"));
        verify(journalEntryRepository, never()).save(any());
    }

    @Test
    void postJournalEntry_Idempotency_ShouldIgnoreDuplicate() {
        Account cash = new Account("1000", "Cash", AccountType.ASSET);
        Account portfolio = new Account("1200", "Portfolio", AccountType.ASSET);

        UUID refId = UUID.randomUUID();
        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.now());
        entry.setReferenceType(ReferenceType.DISBURSEMENT);
        entry.setReferenceId(refId);

        List<JournalEntryLine> lines = Arrays.asList(
                new JournalEntryLine(portfolio, new BigDecimal("1000.00"), BigDecimal.ZERO),
                new JournalEntryLine(cash, BigDecimal.ZERO, new BigDecimal("1000.00"))
        );

        JournalEntry existingEntry = new JournalEntry();
        existingEntry.setEntryId(UUID.randomUUID());

        when(journalEntryRepository.existsByReferenceIdAndReferenceType(refId, ReferenceType.DISBURSEMENT)).thenReturn(true);
        when(journalEntryRepository.findByReferenceIdAndReferenceType(refId, ReferenceType.DISBURSEMENT)).thenReturn(Optional.of(existingEntry));

        JournalEntry result = accountingService.postJournalEntry(entry, lines);

        assertNotNull(result);
        assertEquals(existingEntry.getEntryId(), result.getEntryId());
        verify(journalEntryRepository, never()).save(any());
    }
}
