package com.microfinance.lending.event;

import org.springframework.context.ApplicationEvent;

public abstract class AccountingEvent extends ApplicationEvent {
    public AccountingEvent(Object source) {
        super(source);
    }
}
