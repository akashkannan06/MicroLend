package com.microfinance.lending.event;

import com.microfinance.lending.entity.DisbursementTransaction;

public class DisbursementCompletedEvent extends AccountingEvent {
    private final DisbursementTransaction transaction;

    public DisbursementCompletedEvent(Object source, DisbursementTransaction transaction) {
        super(source);
        this.transaction = transaction;
    }

    public DisbursementTransaction getTransaction() {
        return transaction;
    }
}
