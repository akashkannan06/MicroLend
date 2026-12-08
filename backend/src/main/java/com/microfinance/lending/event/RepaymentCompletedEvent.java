package com.microfinance.lending.event;

import com.microfinance.lending.entity.RepaymentTransaction;

public class RepaymentCompletedEvent extends AccountingEvent {
    private final RepaymentTransaction transaction;

    public RepaymentCompletedEvent(Object source, RepaymentTransaction transaction) {
        super(source);
        this.transaction = transaction;
    }

    public RepaymentTransaction getTransaction() {
        return transaction;
    }
}
