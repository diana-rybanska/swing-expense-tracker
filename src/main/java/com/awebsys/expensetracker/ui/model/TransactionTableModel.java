package com.awebsys.expensetracker.ui.model;

import com.awebsys.expensetracker.domain.Transaction;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TransactionTableModel extends AbstractTableModel {

    private final String[] columns = {"Date", "Type", "Amount", "Currency", "Note"};
    private List<Transaction> rows = new ArrayList<>();

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int col) {
        return columns[col];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Transaction t = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> t.date();
            case 1 -> t.type();
            case 2 -> formatAmount(t.amount());
            case 3 -> t.currency();
            case 4 -> t.note();
            default -> "";
        };
    }

    private String formatAmount(long cents) {
        long abs = Math.abs(cents);
        long major = abs / 100;
        long minor = abs % 100;
        String sign = cents < 0 ? "-" : "";
        return sign + major + "." + (minor < 10 ? "0" + minor : minor);
    }

    public void setRows(List<Transaction> items) {
        this.rows = new ArrayList<>(items);
        fireTableDataChanged();
    }

    public Transaction getAt(int row) {
        return rows.get(row);
    }
}

