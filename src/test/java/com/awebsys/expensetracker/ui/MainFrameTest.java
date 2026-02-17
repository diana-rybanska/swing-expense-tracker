package com.awebsys.expensetracker.ui;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.domain.TransactionType;
import com.awebsys.expensetracker.presenter.MainPresenter;
import com.awebsys.expensetracker.ui.model.TransactionTableModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisabledIf("java.awt.GraphicsEnvironment#isHeadless")
class MainFrameTest {

    @Mock MainPresenter presenter;

    private MainFrame frame;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> frame = new MainFrame(presenter));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(() -> frame.dispose());
        }
    }

    @Test
    void initUi_shouldBindPresenter() throws Exception {
        SwingUtilities.invokeAndWait(() -> frame.initUi());
        verify(presenter).bind(frame);
    }

    @Test
    void refreshButton_shouldCallPresenterRefresh() throws Exception {
        invokeAndWait(() -> frame.initUi());

        JButton refreshButton = (JButton) findComponent(frame.getContentPane(), JButton.class, "Refresh");
        assertThat(refreshButton).isNotNull();

        SwingUtilities.invokeAndWait(() -> refreshButton.doClick());

        verify(presenter).refresh();
    }

    @Test
    void deleteButton_shouldCallPresenterOnDeleteSelected() throws Exception {
        SwingUtilities.invokeAndWait(() -> frame.initUi());

        JButton deleteButton = (JButton) findComponent(frame.getContentPane(), JButton.class, "Delete");
        assertThat(deleteButton).isNotNull();

        SwingUtilities.invokeAndWait(() -> deleteButton.doClick());

        verify(presenter).onDeleteSelected();
    }

    @Test
    void showTransactions_shouldUpdateModelRows() throws Exception {
        Transaction transaction1 = getTransaction(1L, "2026-02-01", 12345L, "EUR", TransactionType.INCOME, "salary");
        Transaction transaction2 = getTransaction(2L, "2026-02-02", -50L, "EUR", TransactionType.EXPENSE, "fee");

        SwingUtilities.invokeAndWait(() -> frame.showTransactions(List.of(transaction1, transaction2)));

        JTable table = getTable(frame);
        assertThat(table.getModel().getRowCount()).isEqualTo(2);

        Transaction first = getModel(frame).getAt(0);
        Transaction second = getModel(frame).getAt(1);

        assertTransaction(first, transaction1);
        assertTransaction(second, transaction2);
    }

    @Test
    void getSelectedTransactionId_whenNoSelection_shouldReturnNull() throws Exception {
        Transaction transaction1 = getTransaction(1L, "2026-02-01", 100L, "EUR", TransactionType.INCOME, "x");

        SwingUtilities.invokeAndWait(() -> {
            frame.showTransactions(List.of(transaction1));
            getTable(frame).clearSelection();
        });

        Long selected = SwingUtilities.invokeAndWait(() -> frame.getSelectedTransactionId());
        assertThat(selected).isNull();
    }

    @Test
    void getSelectedTransactionId_whenSelected_shouldReturnId() throws Exception {
        Transaction transaction1 = getTransaction(1L, "2026-02-01", 100L, "EUR", TransactionType.INCOME, "A");
        Transaction transaction2 = getTransaction(2L, "2026-02-02", 200L, "EUR", TransactionType.EXPENSE, "B");

        SwingUtilities.invokeAndWait(() -> {
            frame.showTransactions(List.of(transaction1, transaction2));
            JTable table = getTable(frame);
            table.setRowSelectionInterval(1, 1);
        });

        Long selected = SwingUtilities.invokeAndWait(() -> frame.getSelectedTransactionId());
        assertThat(selected).isEqualTo(2L);
    }

    private static Transaction getTransaction(
            Long id,
            String dateIso,
            long amount,
            String currency,
            TransactionType type,
            String note
    ) {
        return new Transaction(id, LocalDate.parse(dateIso), amount, currency, type, note);
    }

    private static void assertTransaction(Transaction first, Transaction second) {
        assertThat(first.id()).isEqualTo(second.id());
        assertThat(first.date()).isEqualTo(second.date());
        assertThat(first.amount()).isEqualTo(second.amount());
        assertThat(first.currency()).isEqualTo(second.currency());
        assertThat(first.type()).isEqualTo(second.type());
        assertThat(first.note()).isEqualTo(second.note());
    }

    private static Component findComponent(Container root, Class<?> type, String buttonText) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c) && c instanceof JButton b && buttonText.equals(b.getText())) {
                return c;
            }
            if (c instanceof Container child) {
                Component found = findComponent(child, type, buttonText);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JTable getTable(MainFrame frame) throws Exception {
        Field f = MainFrame.class.getDeclaredField("table");
        f.setAccessible(true);
        return (JTable) f.get(frame);
    }

    private static TransactionTableModel getModel(MainFrame frame) throws Exception {
        Field f = MainFrame.class.getDeclaredField("model");
        f.setAccessible(true);
        return (TransactionTableModel) f.get(frame);
    }

    private static final class SwingUtilities {
        private SwingUtilities() {}

        static <T> T invokeAndWait(SupplierWithException<T> supplier) throws Exception {
            final Object[] result = new Object[1];
            final Exception[] ex = new Exception[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                try {
                    result[0] = supplier.get();
                } catch (Exception e) {
                    ex[0] = e;
                }
            });
            if (ex[0] != null) throw ex[0];
            @SuppressWarnings("unchecked")
            T cast = (T) result[0];
            return cast;
        }

        static void invokeAndWait(RunnableWithException r) throws Exception {
            final Exception[] ex = new Exception[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                try {
                    r.run();
                } catch (Exception e) {
                    ex[0] = e;
                }
            });
            if (ex[0] != null) throw ex[0];
        }

        @FunctionalInterface
        interface SupplierWithException<T> {
            T get() throws Exception;
        }

        @FunctionalInterface
        interface RunnableWithException {
            void run() throws Exception;
        }
    }
}

