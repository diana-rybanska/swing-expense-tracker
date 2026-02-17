package com.awebsys.expensetracker.presenter;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.service.TransactionService;
import com.awebsys.expensetracker.ui.MainView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MainPresenter {

    private final TransactionService service;
    private MainView view;

    public void bind(MainView view) {
        this.view = view;
        refresh();
    }

    public void onAdd(Transaction t) {
        try {
            service.add(t);
            refresh();
            view.showInfo("Saved");
        } catch (Exception e) {
            view.showError("Failed to save transaction", e);
        }
    }

    public void onDeleteSelected() {
        Long id = view.getSelectedTransactionId();
        if (id == null) return;

        try {
            service.delete(id);
            refresh();
            view.showInfo("Deleted");
        } catch (Exception e) {
            view.showError("Failed to delete transaction", e);
        }
    }

    public void onEdit(Transaction t) {
        try {
            service.update(t);
            refresh();
            view.showInfo("Updated");
        } catch (Exception e) {
            view.showError("Failed to update transaction", e);
        }
    }

    public void refresh() {
        try {
            List<Transaction> items = service.list();
            view.showTransactions(items);
        } catch (Exception e) {
            view.showError("Failed to load transactions", e);
        }
    }
}

