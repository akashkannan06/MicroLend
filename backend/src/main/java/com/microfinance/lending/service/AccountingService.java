package com.microfinance.lending.service;

import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.entity.accounting.JournalEntryLine;

import java.util.List;

public interface AccountingService {
    JournalEntry postJournalEntry(JournalEntry entry, List<JournalEntryLine> lines);
}
