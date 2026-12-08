package com.microfinance.lending.event;

import com.microfinance.lending.entity.OperatingExpense;

public class OperatingExpenseCreatedEvent extends AccountingEvent {
    private final OperatingExpense expense;

    public OperatingExpenseCreatedEvent(Object source, OperatingExpense expense) {
        super(source);
        this.expense = expense;
    }

    public OperatingExpense getExpense() {
        return expense;
    }
}
