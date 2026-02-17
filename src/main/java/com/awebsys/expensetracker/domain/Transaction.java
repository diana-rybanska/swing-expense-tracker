package com.awebsys.expensetracker.domain;

import java.time.LocalDate;

public record Transaction(
        Long id,
        LocalDate date,
        long amount,
        String currency,
        TransactionType type,
        String note
) {}
