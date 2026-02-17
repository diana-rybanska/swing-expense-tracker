package com.awebsys.expensetracker.ui;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.domain.TransactionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.lang.reflect.Field;
import java.time.LocalDate;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

@DisabledIf("java.awt.GraphicsEnvironment#isHeadless")
class TransactionDialogTest {

    private JFrame owner;

    @BeforeEach
    void setUp() throws Exception {
        invokeAndWait(() -> {
            owner = new JFrame("owner");
            owner.setSize(200, 200);
            owner.setLocationRelativeTo(null);
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        if (owner != null) {
            invokeAndWait(owner::dispose);
        }
    }

    @Test
    void withExisting_prefillsFields() throws Exception {
        Transaction existing = new Transaction(
                7L, LocalDate.parse("2026-02-10"), 12345L, "eur",
                TransactionType.EXPENSE, "note"
        );

        TransactionDialog dialog = createDialog(existing);

        JTextField dateField = getField(dialog, "dateField", JTextField.class);
        @SuppressWarnings("unchecked")
        JComboBox<TransactionType> typeBox =
                getField(dialog, "typeBox", JComboBox.class);
        JTextField amountField = getField(dialog, "amountField", JTextField.class);
        JTextField currencyField = getField(dialog, "currencyField", JTextField.class);
        JTextField noteField = getField(dialog, "noteField", JTextField.class);

        assertThat(dialog.getTitle()).isEqualTo("Edit transaction");
        assertThat(dateField.getText()).isEqualTo("2026-02-10");
        assertThat(typeBox.getSelectedItem()).isEqualTo(TransactionType.EXPENSE);
        assertThat(amountField.getText()).isEqualTo("123.45");
        assertThat(currencyField.getText()).isEqualTo("eur");
        assertThat(noteField.getText()).isEqualTo("note");

        dispose(dialog);
    }

    @Test
    void save_new_setsResult()
            throws Exception {
        TransactionDialog dialog = createDialog(null);

        JTextField dateField = getField(dialog, "dateField", JTextField.class);
        @SuppressWarnings("unchecked")
        JComboBox<TransactionType> typeBox =
                getField(dialog, "typeBox", JComboBox.class);
        JTextField amountField = getField(dialog, "amountField", JTextField.class);
        JTextField currencyField = getField(dialog, "currencyField", JTextField.class);
        JTextField noteField = getField(dialog, "noteField", JTextField.class);

        setText(dateField, "2026-03-01");
        setSelected(typeBox, TransactionType.INCOME);
        setText(amountField, "12,34");
        setText(currencyField, "eur");
        setText(noteField, "hello");

        JButton saveButton = findButton(dialog.getRootPane(), "Save");
        click(saveButton);

        Transaction result = dialog.getResult();
        assertThat(result).isNotNull();
        assertThat(result.id()).isNull();
        assertThat(result.date()).isEqualTo(LocalDate.parse("2026-03-01"));
        assertThat(result.type()).isEqualTo(TransactionType.INCOME);
        assertThat(result.amount()).isEqualTo(1234L);
        assertThat(result.currency()).isEqualTo("EUR");
        assertThat(result.note()).isEqualTo("hello");

        dispose(dialog);
    }

    @Test
    void save_existing_preservesId() throws Exception {
        Transaction existing = new Transaction(
                99L, LocalDate.parse("2026-01-01"), 100L, "EUR",
                TransactionType.EXPENSE, "old"
        );

        TransactionDialog dialog = createDialog(existing);

        JTextField dateField = getField(dialog, "dateField", JTextField.class);
        @SuppressWarnings("unchecked")
        JComboBox<TransactionType> typeBox =
                getField(dialog, "typeBox", JComboBox.class);
        JTextField amountField = getField(dialog, "amountField", JTextField.class);
        JTextField currencyField = getField(dialog, "currencyField", JTextField.class);
        JTextField noteField = getField(dialog, "noteField", JTextField.class);

        Transaction expected =
                new Transaction(
                        99L, LocalDate.parse("2026-04-10"), 2500L, "USD", TransactionType.INCOME,
                        "updated"
                );

        setText(dateField, expected.date().toString());
        setSelected(typeBox, expected.type());
        setText(amountField, "25.00");
        setText(currencyField, "usd");
        setText(noteField, expected.note());

        JButton saveButton = findButton(dialog.getRootPane(), "Save");
        click(saveButton);

        Transaction result = dialog.getResult();
        assertThat(result).isNotNull();
        assertTransaction(result, expected);

        dispose(dialog);
    }

    @Test
    void cancel_shouldSetResultNull() throws Exception {
        TransactionDialog dialog = createDialog(null);

        JTextField noteField = getField(dialog, "noteField", JTextField.class);
        setText(noteField, "something");

        JButton cancelButton = findButton(dialog.getRootPane(), "Cancel");
        click(cancelButton);

        assertThat(dialog.getResult()).isNull();

        dispose(dialog);
    }

    @Test
    void escapeKey_shouldSetResultNull() throws Exception {
        TransactionDialog dialog = createDialog(null);

        InputMap inputMap = dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Object actionKey = inputMap.get(KeyStroke.getKeyStroke("ESCAPE"));

        assertThat(actionKey).isNotNull();

        Action action = dialog.getRootPane().getActionMap().get(actionKey);
        assertThat(action).isNotNull();

        runOnEdt(() -> action.actionPerformed(
                new ActionEvent(dialog, ActionEvent.ACTION_PERFORMED, "ESCAPE")));

        assertThat(dialog.getResult()).isNull();

        dispose(dialog);
    }

    private TransactionDialog createDialog(Transaction existing)
            throws Exception {
        final TransactionDialog[] d =
                new TransactionDialog[1];
        runOnEdt(() -> d[0] = new TransactionDialog(owner, existing));
        return d[0];
    }

    private static void assertTransaction(Transaction first, Transaction second) {
        assertThat(first.id()).isEqualTo(second.id());
        assertThat(first.date()).isEqualTo(second.date());
        assertThat(first.amount()).isEqualTo(second.amount());
        assertThat(first.currency()).isEqualTo(second.currency());
        assertThat(first.type()).isEqualTo(second.type());
        assertThat(first.note()).isEqualTo(second.note());
    }

    private static void dispose(TransactionDialog dialog)
            throws Exception {
        runOnEdt(dialog::dispose);
    }

    private static void click(JButton button) throws Exception {
        runOnEdt(() -> button.doClick());
    }

    private static void setText(JTextField field, String value) throws Exception {
        runOnEdt(() -> field.setText(value));
    }

    private static <T> void setSelected(JComboBox<T> box, T value) throws Exception {
        runOnEdt(() -> box.setSelectedItem(value));
    }

    private static JButton findButton(JComponent root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) {
                return b;
            }
            if (c instanceof JComponent jc) {
                JButton found = findButton(jc, text);
                if (found != null) return found;
            }
            if (c instanceof Container ct) {
                for (Component cc : ct.getComponents()) {
                    if (cc instanceof JButton b2 && text.equals(b2.getText())) return b2;
                    if (cc instanceof JComponent jc2) {
                        JButton found = findButton(jc2, text);
                        if (found != null) return found;
                    }
                }
            }
        }
        return null;
    }

    private static <T> T getField(Object target, String name, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        Object v = f.get(target);
        assertThat(v).isNotNull();
        return type.cast(v);
    }

    private static void runOnEdt(Runnable r) throws Exception {
        if (javax.swing.SwingUtilities.isEventDispatchThread()) {
            r.run();
            return;
        }
        final Exception[] ex = new Exception[1];
        invokeAndWait(() -> {
            try {
                r.run();
            } catch (Exception e) {
                ex[0] = e;
            }
        });
        if (ex[0] != null) throw ex[0];
    }
}
