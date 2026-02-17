package com.awebsys.expensetracker.ui.model;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.domain.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.event.TableModelEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.awebsys.expensetracker.domain.TransactionType.EXPENSE;
import static com.awebsys.expensetracker.domain.TransactionType.INCOME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTableModelTest {

    private TransactionTableModel model;



    @BeforeEach
    void setUp() {
        model = new TransactionTableModel();
    }

    @Test
    void initialState_shouldHaveZeroRows_andFixedColumns() {
        assertThat(model.getRowCount()).isZero();
        assertThat(model.getColumnCount()).isEqualTo(5);

        assertThat(model.getColumnName(0)).isEqualTo("Date");
        assertThat(model.getColumnName(1)).isEqualTo("Type");
        assertThat(model.getColumnName(2)).isEqualTo("Amount");
        assertThat(model.getColumnName(3)).isEqualTo("Currency");
        assertThat(model.getColumnName(4)).isEqualTo("Note");
    }

    @Test
    void setRows_shouldReplaceRows_defensivelyCopy_andFireSingleDataChangedEvent() {
        AtomicInteger events = new AtomicInteger(0);
        AtomicReference<TableModelEvent> last = new AtomicReference<>();

        model.addTableModelListener(e -> {
            events.incrementAndGet();
            last.set(e);
        });

        Transaction transaction1 =
                getTransaction(1L, "2026-02-01", 12345L, "EUR", INCOME, "salary");
        Transaction transaction2 =
                getTransaction(2L, "2026-02-02", -50L, "EUR", EXPENSE, "fee");

        List<Transaction> input = new ArrayList<>(List.of(transaction1, transaction2));

        model.setRows(input);

        assertThat(model.getRowCount()).isEqualTo(2);

        Transaction at0 = model.getAt(0);
        Transaction at1 = model.getAt(1);

        assertTransaction(at0, transaction1);

        assertTransaction(at1, transaction2);

        assertThat(events.get()).isEqualTo(1);
        assertThat(last.get()).isNotNull();
        assertThat(last.get().getColumn()).isEqualTo(TableModelEvent.ALL_COLUMNS);

        input.clear();

        assertThat(model.getRowCount()).isEqualTo(2);
        Transaction stillAt0 = model.getAt(0);

        assertTransaction(stillAt0, transaction1);
    }

    @Test
    void getValueAt_shouldReturnCorrectValuesPerColumn() {
        Transaction transaction1 =
                getTransaction(10L, "2026-02-10", 105L, "EUR", EXPENSE, "coffee");
        model.setRows(List.of(transaction1));

        Object dateValue = model.getValueAt(0, 0);
        Object typeValue = model.getValueAt(0, 1);
        Object amountValue = model.getValueAt(0, 2);
        Object currencyValue = model.getValueAt(0, 3);
        Object noteValue = model.getValueAt(0, 4);

        assertThat(dateValue).isEqualTo(transaction1.date());
        assertThat(typeValue).isEqualTo(transaction1.type());
        assertThat(amountValue).isEqualTo("1.05");
        assertThat(currencyValue).isEqualTo(transaction1.currency());
        assertThat(noteValue).isEqualTo(transaction1.note());
    }

    @Test
    void getValueAt_amountFormatting_shouldHandleZero_positive_negative_andLeadingZeros() {
        Transaction transaction1 =
                getTransaction(1L, "2026-01-01", 0L, "EUR", INCOME, "");
        Transaction transaction2 =
                getTransaction(2L, "2026-01-02", 1L, "EUR", INCOME, "");
        Transaction transaction3 =
                getTransaction(3L, "2026-01-03", 10L, "EUR", INCOME, "");
        Transaction transaction4 =
                getTransaction(4L, "2026-01-04", 100L, "EUR", INCOME, "");
        Transaction transaction5 =
                getTransaction(5L, "2026-01-05", 123456789L, "EUR", INCOME, "");
        Transaction transaction6 =
                getTransaction(6L, "2026-01-06", -5L, "EUR", EXPENSE, "");

        model.setRows(List.of(transaction1, transaction2, transaction3, transaction4,
                transaction5, transaction6));

        assertThat(model.getValueAt(0, 2)).isEqualTo("0.00");
        assertThat(model.getValueAt(1, 2)).isEqualTo("0.01");
        assertThat(model.getValueAt(2, 2)).isEqualTo("0.10");
        assertThat(model.getValueAt(3, 2)).isEqualTo("1.00");
        assertThat(model.getValueAt(4, 2)).isEqualTo("1234567.89");
        assertThat(model.getValueAt(5, 2)).isEqualTo("-0.05");
    }

    @Test
    void getValueAt_unknownColumn_shouldReturnEmptyString() {
        Transaction transaction1 =
                getTransaction(1L, "2026-02-10", 100L, "EUR", INCOME, "x");
        model.setRows(List.of(transaction1));

        assertThat(model.getValueAt(0, 99)).isEqualTo("");
        assertThat(model.getValueAt(0, -1)).isEqualTo("");
    }

    @Test
    void getAt_outOfBounds_shouldThrow() {
        Transaction transaction1 =
                getTransaction(1L, "2026-02-10", 100L, "EUR", INCOME, "x");
        model.setRows(List.of(transaction1));

        assertThatThrownBy(() -> model.getAt(1)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> model.getAt(-1)).isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    void setRows_calledMultipleTimes_shouldReplaceDataCompletely() {
        Transaction transaction1 =
                getTransaction(1L, "2026-02-01", 100L, "EUR", INCOME, "A");
        Transaction transaction2 =
                getTransaction(2L, "2026-02-02", 200L, "EUR", EXPENSE, "B");

        model.setRows(List.of(transaction1));

        assertThat(model.getRowCount()).isEqualTo(1);
        Transaction first = model.getAt(0);

        assertTransaction(first, transaction1);

        model.setRows(List.of(transaction2));

        assertThat(model.getRowCount()).isEqualTo(1);
        Transaction replaced = model.getAt(0);

        assertTransaction(replaced, transaction2);

        assertThat(model.getValueAt(0, 2)).isEqualTo("2.00");
        assertThat(model.getValueAt(0, 1)).isEqualTo(EXPENSE);
    }

    private static void assertTransaction(Transaction first, Transaction second) {
        assertThat(first.id()).isEqualTo(second.id());
        assertThat(first.date()).isEqualTo(second.date());
        assertThat(first.amount()).isEqualTo(second.amount());
        assertThat(first.currency()).isEqualTo(second.currency());
        assertThat(first.type()).isEqualTo(second.type());
        assertThat(first.note()).isEqualTo(second.note());
    }

    private static Transaction getTransaction(Long id, String dateIso, long amount, String currency,
            TransactionType type, String note) {
        return new Transaction(id, LocalDate.parse(dateIso), amount, currency, type, note);
    }
}
