package com.awebsys.expensetracker.ui;

import com.awebsys.expensetracker.domain.Transaction;

import java.util.List;

public interface MainView {
    void showTransactions(List<Transaction> items);

    void showInfo(String message);

    void showError(String message, Throwable t);

    Long getSelectedTransactionId();
}
