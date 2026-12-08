package com.microfinance.lending.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BrnGenerator {

    private final AtomicInteger counter = new AtomicInteger(new SecureRandom().nextInt(1000));

    public String generateBrn() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int sequentialPart = counter.incrementAndGet() % 10000;
        int randomPart = new SecureRandom().nextInt(900) + 100;
        return String.format("BRN-%s-%04d-%03d", datePart, sequentialPart, randomPart);
    }
}
