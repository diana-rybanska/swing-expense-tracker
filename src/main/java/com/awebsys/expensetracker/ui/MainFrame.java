package com.awebsys.expensetracker.ui;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.presenter.MainPresenter;
import com.awebsys.expensetracker.ui.model.TransactionTableModel;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MainFrame extends JFrame implements MainView {

    private final MainPresenter presenter;

    private final TransactionTableModel model = new TransactionTableModel();
    private final JTable table = new JTable(model);

    @PostConstruct
    void initUi() {
        setTitle("ExpenseTracker");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        table.setAutoCreateRowSorter(true);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    openEditDialog();
                }
            }
        });

        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        add.addActionListener(e -> openAddDialog());
        edit.addActionListener(e -> openEditDialog());
        delete.addActionListener(e -> presenter.onDeleteSelected());
        refresh.addActionListener(e -> presenter.refresh());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(refresh);

        setLayout(new BorderLayout(12, 12));
        add(actions, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        presenter.bind(this);
    }

    @Override
    public void showTransactions(List<Transaction> items) {
        model.setRows(items);
    }

    @Override
    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String message, Throwable t) {
        String details = (t == null || t.getMessage() == null) ? "" : ("\n" + t.getMessage());
        JOptionPane.showMessageDialog(this, message + details, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public Long getSelectedTransactionId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;

        int modelRow = table.convertRowIndexToModel(viewRow);
        return model.getAt(modelRow).id();
    }

    private void openAddDialog() {
        TransactionDialog d = new TransactionDialog(this, null);
        d.setVisible(true);

        Transaction t = d.getResult();
        if (t != null) {
            presenter.onAdd(t);
        }
    }

    private void openEditDialog() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            showInfo("Select a row first");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Transaction existing = model.getAt(modelRow);

        TransactionDialog d = new TransactionDialog(this, existing);
        d.setVisible(true);

        Transaction updated = d.getResult();
        if (updated != null) {
            presenter.onEdit(updated);
        }
    }
}
