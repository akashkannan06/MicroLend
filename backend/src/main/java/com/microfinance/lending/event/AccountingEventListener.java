package com.microfinance.lending.event;

import com.microfinance.lending.entity.accounting.Account;
import com.microfinance.lending.entity.accounting.JournalEntry;
import com.microfinance.lending.entity.accounting.JournalEntryLine;
import com.microfinance.lending.enums.ReferenceType;
import com.microfinance.lending.repository.accounting.AccountRepository;
import com.microfinance.lending.service.AccountingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class AccountingEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccountingEventListener.class);

    private final AccountingService accountingService;
    private final AccountRepository accountRepository;

    public AccountingEventListener(AccountingService accountingService, AccountRepository accountRepository) {
        this.accountingService = accountingService;
        this.accountRepository = accountRepository;
    }

    @EventListener
    public void handleDisbursementCompleted(DisbursementCompletedEvent event) {
        log.info("Processing Disbursement GL Mapping for TXN: {}", event.getTransaction().getDisbursementId());

        Account cashAccount = getAccountByCode("1000");
        Account portfolioAccount = getAccountByCode("1200");

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(event.getTransaction().getDisbursedAt() != null ? event.getTransaction().getDisbursedAt().toLocalDate() : LocalDate.now());
        entry.setReferenceType(ReferenceType.DISBURSEMENT);
        entry.setReferenceId(event.getTransaction().getDisbursementId());
        entry.setDescription("Loan Disbursement for Loan " + event.getTransaction().getLoan().getLoanNumber());

        List<JournalEntryLine> lines = new ArrayList<>();
        // Debit Loan Portfolio (Asset increases)
        lines.add(new JournalEntryLine(portfolioAccount, event.getTransaction().getAmount(), BigDecimal.ZERO));
        // Credit Cash (Asset decreases)
        lines.add(new JournalEntryLine(cashAccount, BigDecimal.ZERO, event.getTransaction().getAmount()));

        try {
            accountingService.postJournalEntry(entry, lines);
        } catch (Exception e) {
            log.error("Failed to post GL for Disbursement {}: {}", event.getTransaction().getDisbursementId(), e.getMessage());
        }
    }

    @EventListener
    public void handleRepaymentCompleted(RepaymentCompletedEvent event) {
        log.info("Processing Repayment GL Mapping for TXN: {}", event.getTransaction().getTransactionId());

        Account cashAccount = getAccountByCode("1000");
        Account portfolioAccount = getAccountByCode("1200");
        Account interestIncomeAccount = getAccountByCode("4000");

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(event.getTransaction().getPaymentDate());
        entry.setReferenceType(ReferenceType.REPAYMENT);
        entry.setReferenceId(event.getTransaction().getTransactionId());
        entry.setDescription("Loan Repayment for Loan " + event.getTransaction().getLoan().getLoanNumber());

        List<JournalEntryLine> lines = new ArrayList<>();
        
        // Debit Cash (Asset increases) for total amount
        lines.add(new JournalEntryLine(cashAccount, event.getTransaction().getPaymentAmount(), BigDecimal.ZERO));

        // Credit Loan Portfolio (Asset decreases) for principal
        if (event.getTransaction().getPrincipalComponent().compareTo(BigDecimal.ZERO) > 0) {
            lines.add(new JournalEntryLine(portfolioAccount, BigDecimal.ZERO, event.getTransaction().getPrincipalComponent()));
        }

        // Credit Interest Income (Revenue increases) for interest
        if (event.getTransaction().getInterestComponent().compareTo(BigDecimal.ZERO) > 0) {
            lines.add(new JournalEntryLine(interestIncomeAccount, BigDecimal.ZERO, event.getTransaction().getInterestComponent()));
        }

        try {
            accountingService.postJournalEntry(entry, lines);
        } catch (Exception e) {
            log.error("Failed to post GL for Repayment {}: {}", event.getTransaction().getTransactionId(), e.getMessage());
        }
    }

    @EventListener
    public void handleOperatingExpenseCreated(OperatingExpenseCreatedEvent event) {
        log.info("Processing Operating Expense GL Mapping for TXN: {}", event.getExpense().getExpenseId());

        Account expenseAccount = getAccountByCode("5000");
        Account cashAccount = getAccountByCode("1000");

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(event.getExpense().getExpenseDate());
        entry.setReferenceType(ReferenceType.OPERATING_EXPENSE);
        entry.setReferenceId(event.getExpense().getExpenseId());
        entry.setDescription("Operating Expense: " + event.getExpense().getCategory().name());

        List<JournalEntryLine> lines = new ArrayList<>();
        // Debit Expense (Expense increases)
        lines.add(new JournalEntryLine(expenseAccount, event.getExpense().getAmount(), BigDecimal.ZERO));
        // Credit Cash (Asset decreases)
        lines.add(new JournalEntryLine(cashAccount, BigDecimal.ZERO, event.getExpense().getAmount()));

        try {
            accountingService.postJournalEntry(entry, lines);
        } catch (Exception e) {
            log.error("Failed to post GL for Operating Expense {}: {}", event.getExpense().getExpenseId(), e.getMessage());
        }
    }

    private Account getAccountByCode(String code) {
        return accountRepository.findByAccountCode(code)
                .orElseThrow(() -> new IllegalStateException("Required GL account code " + code + " is missing. Please initialize COA."));
    }
}
