package com.microfinance.lending.controller.accounting;

import com.microfinance.lending.dto.AccountResponse;
import com.microfinance.lending.dto.JournalEntryLineResponse;
import com.microfinance.lending.dto.JournalEntryResponse;
import com.microfinance.lending.entity.accounting.Account;
import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.repository.accounting.AccountRepository;
import com.microfinance.lending.repository.accounting.JournalEntryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/accounting")
public class AccountingController {

    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;

    public AccountingController(AccountRepository accountRepository, JournalEntryRepository journalEntryRepository) {
        this.accountRepository = accountRepository;
        this.journalEntryRepository = journalEntryRepository;
    }

    @GetMapping("/accounts")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<AccountResponse> responses = accountRepository.findAll().stream().map(a -> {
            AccountResponse r = new AccountResponse();
            r.setAccountId(a.getAccountId());
            r.setAccountCode(a.getAccountCode());
            r.setAccountName(a.getAccountName());
            r.setAccountType(a.getAccountType());
            return r;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/journal-entries")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<List<JournalEntryResponse>> getAllJournalEntries() {
        List<JournalEntryResponse> responses = journalEntryRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private JournalEntryResponse mapToResponse(JournalEntry entry) {
        JournalEntryResponse r = new JournalEntryResponse();
        r.setEntryId(entry.getEntryId());
        r.setEntryDate(entry.getEntryDate());
        r.setReferenceType(entry.getReferenceType());
        r.setReferenceId(entry.getReferenceId());
        r.setDescription(entry.getDescription());
        r.setCreatedAt(entry.getCreatedAt());

        if (entry.getLines() != null) {
            r.setLines(entry.getLines().stream().map(line -> {
                JournalEntryLineResponse lr = new JournalEntryLineResponse();
                lr.setLineId(line.getLineId());
                lr.setAccountId(line.getAccount().getAccountId());
                lr.setAccountCode(line.getAccount().getAccountCode());
                lr.setAccountName(line.getAccount().getAccountName());
                lr.setDebitAmount(line.getDebitAmount());
                lr.setCreditAmount(line.getCreditAmount());
                return lr;
            }).collect(Collectors.toList()));
        }
        return r;
    }
}
