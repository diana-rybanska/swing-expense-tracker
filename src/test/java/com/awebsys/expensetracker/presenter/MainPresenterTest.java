package com.awebsys.expensetracker.presenter;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.service.TransactionService;
import com.awebsys.expensetracker.ui.MainView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MainPresenterTest {

    @Mock
    TransactionService service;
    @Mock
    MainView view;

    MainPresenter presenter;

    @BeforeEach
    void setUp() {
        presenter = new MainPresenter(service);
    }

    @Test
    void bind_shouldSetViewAndRefresh() {
        var items = List.<Transaction>of();
        when(service.list()).thenReturn(items);

        presenter.bind(view);

        verify(service).list();
        verify(view).showTransactions(items);
        verify(view, never()).showError(anyString(), any());
    }

    @Test
    void onAdd_success_shouldAddRefreshAndShowInfo() {
        var t = mock(Transaction.class);
        var items = List.<Transaction>of();
        when(service.list()).thenReturn(items);

        presenter.bind(view);
        clearInvocations(service, view);

        presenter.onAdd(t);

        InOrder inOrder = inOrder(service, view);
        inOrder.verify(service).add(t);
        inOrder.verify(service).list();
        inOrder.verify(view).showTransactions(items);
        inOrder.verify(view).showInfo("Saved");

        verify(view, never()).showError(anyString(), any());
    }

    @Test
    void onAdd_failure_shouldShowError() {
        var t = mock(Transaction.class);
        var ex = new RuntimeException("boom");
        doThrow(ex).when(service).add(t);

        presenter.bind(view);
        clearInvocations(service, view);

        presenter.onAdd(t);

        verify(service).add(t);
        verify(view).showError(eq("Failed to save transaction"), eq(ex));
        verify(view, never()).showInfo(anyString());
        verify(service, never()).list();
        verify(view, never()).showTransactions(anyList());
    }

    @Test
    void onDeleteSelected_whenNullId_shouldDoNothing() {
        when(view.getSelectedTransactionId()).thenReturn(null);

        presenter.bind(view);
        clearInvocations(service, view);

        presenter.onDeleteSelected();

        verify(view).getSelectedTransactionId();
        verifyNoInteractions(service);
        verify(view, never()).showInfo(anyString());
        verify(view, never()).showError(anyString(), any());
    }

    @Test
    void onDeleteSelected_success_shouldDeleteRefreshAndShowInfo() {
        when(view.getSelectedTransactionId()).thenReturn(10L);
        var items = List.<Transaction>of();
        when(service.list()).thenReturn(items);

        presenter.bind(view);
        clearInvocations(service, view);

        presenter.onDeleteSelected();

        InOrder inOrder = inOrder(view, service);
        inOrder.verify(view).getSelectedTransactionId();
        inOrder.verify(service).delete(10L);
        inOrder.verify(service).list();
        inOrder.verify(view).showTransactions(items);
        inOrder.verify(view).showInfo("Deleted");

        verify(view, never()).showError(anyString(), any());
    }

    @Test
    void onEdit_success_shouldUpdateRefreshAndShowInfo() {
        var t = mock(Transaction.class);
        var items = List.<Transaction>of();
        when(service.list()).thenReturn(items);

        presenter.bind(view);
        clearInvocations(service, view);

        presenter.onEdit(t);

        InOrder inOrder = inOrder(service, view);
        inOrder.verify(service).update(t);
        inOrder.verify(service).list();
        inOrder.verify(view).showTransactions(items);
        inOrder.verify(view).showInfo("Updated");

        verify(view, never()).showError(anyString(), any());
    }
}
