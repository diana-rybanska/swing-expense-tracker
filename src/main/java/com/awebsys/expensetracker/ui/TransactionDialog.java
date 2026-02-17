package com.awebsys.expensetracker.ui;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.domain.TransactionType;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class TransactionDialog extends JDialog {

    private final Transaction existing;
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<TransactionType> typeBox = new JComboBox<>(TransactionType.values());
    private final JTextField amountField = new JTextField("", 10);
    private final JTextField currencyField = new JTextField("EUR", 3);
    private final JTextField noteField = new JTextField("", 20);
    @Getter
    private Transaction result;

    public TransactionDialog(Window owner, Transaction existing) {
        super(
                owner, existing == null ? "Add transaction" : "Edit transaction",
                ModalityType.APPLICATION_MODAL
        );
        this.existing = existing;

        setResizable(false);

        if (existing != null) {
            dateField.setText(existing.date().toString());
            typeBox.setSelectedItem(existing.type());
            amountField.setText(formatCents(existing.amount()));
            currencyField.setText(existing.currency());
            noteField.setText(existing.note() == null ? "" : existing.note());
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.anchor = GridBagConstraints.WEST;

        int r = 0;
        addRow(form, gc, r++, "Date (yyyy-MM-dd)", dateField);
        addRow(form, gc, r++, "Type", typeBox);
        addRow(form, gc, r++, "Amount (e.g. 12.34)", amountField);
        addRow(form, gc, r++, "Currency", currencyField);
        addRow(form, gc, r++, "Note", noteField);

        JButton cancel = new JButton("Cancel");
        JButton save = new JButton("Save");

        cancel.addActionListener(e -> {
            result = null;
            dispose();
        });
        save.addActionListener(e -> onSave());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);

        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(
                e -> {
                    result = null;
                    dispose();
                }, KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void onSave() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            TransactionType type = (TransactionType) typeBox.getSelectedItem();
            if (type == null) throw new IllegalArgumentException("Type is required");

            long cents = parseToCents(amountField.getText().trim());
            if (cents <= 0) throw new IllegalArgumentException("Amount must be > 0");

            String currency = currencyField.getText().trim().toUpperCase();
            if (currency.isBlank()) throw new IllegalArgumentException("Currency is required");
            if (currency.length() != 3)
                throw new IllegalArgumentException("Currency must have 3 letters (e.g. EUR)");

            String note = noteField.getText().trim();
            if (note.length() > 500)
                throw new IllegalArgumentException("Note is too long (max 500 chars)");

            Long id = existing == null ? null : existing.id();
            result = new Transaction(id, date, cents, currency, type, note);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Validation error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private long parseToCents(String input) {
        String s = input.trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Amount is required");

        s = s.replace(" ", "").replace(",", ".");

        double v = Double.parseDouble(s);
        return Math.round(v * 100.0);
    }

    private String formatCents(long cents) {
        long abs = Math.abs(cents);
        long major = abs / 100;
        long minor = abs % 100;
        String sign = cents < 0 ? "-" : "";
        return sign + major + "." + (minor < 10 ? "0" + minor : minor);
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0;
        gc.gridy = row;
        p.add(new JLabel(label), gc);

        gc.gridx = 1;
        p.add(field, gc);
    }
}
