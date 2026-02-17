package com.awebsys.expensetracker.service;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.persistence.TransactionEntity;
import com.awebsys.expensetracker.persistence.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.awebsys.expensetracker.domain.TransactionType.INCOME;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    TransactionRepository repository;

    TransactionService service;

    @BeforeEach
    void setUp() {
        service = new TransactionService(repository);
    }

    @Test
    void list_shouldCallFindAllWithSort_andMapToDomain() {
        TransactionEntity e1 = new TransactionEntity();
        e1.setId(2L);
        e1.setDate(LocalDate.of(2026, 2, 1));
        e1.setAmount(1050L);
        e1.setCurrency("EUR");
        e1.setType(INCOME);
        e1.setNote("pizza");

        TransactionEntity e2 = new TransactionEntity();
        e2.setId(1L);
        e2.setDate(LocalDate.of(2026, 1, 1));
        e2.setAmount(500L);
        e2.setCurrency("EUR");
        e2.setType(INCOME);
        e2.setNote("latte");

        when(repository.findAll(any(Sort.class))).thenReturn(List.of(e1, e2));

        List<Transaction> result = service.list();

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(repository).findAll(sortCaptor.capture());
        assertEquals(Sort.by(Sort.Direction.DESC, "date", "id"), sortCaptor.getValue());

        assertEquals(2, result.size());
        assertEquals(new Transaction(2L, e1.getDate(), e1.getAmount(), e1.getCurrency(), e1.getType(), e1.getNote()), result.get(0));
        assertEquals(new Transaction(1L, e2.getDate(), e2.getAmount(), e2.getCurrency(), e2.getType(), e2.getNote()), result.get(1));
    }

    @Test
    void add_shouldMapDomainToEntity_save_andReturnId() {
        Transaction t = new Transaction(
                null,
                LocalDate.of(2026, 2, 10),
                12345L,
                "EUR",
                INCOME,
                "salary"
        );

        TransactionEntity saved = new TransactionEntity();
        saved.setId(99L);
        when(repository.save(any(TransactionEntity.class))).thenReturn(saved);

        long id = service.add(t);

        assertEquals(99L, id);

        ArgumentCaptor<TransactionEntity> captor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(repository).save(captor.capture());
        TransactionEntity e = captor.getValue();

        assertNull(e.getId());
        assertEquals(t.date(), e.getDate());
        assertEquals(t.amount(), e.getAmount());
        assertEquals(t.currency(), e.getCurrency());
        assertEquals(t.type(), e.getType());
        assertEquals(t.note(), e.getNote());
    }

    @Test
    void delete_shouldCallRepositoryDeleteById() {
        service.delete(10L);
        verify(repository).deleteById(10L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void update_whenIdNull_shouldThrow() {
        Transaction t = new Transaction(
                null,
                LocalDate.of(2026, 2, 10),
                100L,
                "EUR",
                INCOME,
                "x"
        );

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> service.update(t));
        assertEquals("Transaction id is required for update", ex.getMessage());

        verifyNoInteractions(repository);
    }

    @Test
    void update_whenNotFound_shouldThrow() {
        Transaction t = new Transaction(
                123L,
                LocalDate.of(2026, 2, 10),
                100L,
                "EUR",
                INCOME,
                "x"
        );

        when(repository.findById(123L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(t));
        assertEquals("Transaction not found: 123", ex.getMessage());

        verify(repository).findById(123L);
        verify(repository, never()).save(any());
    }

    @Test
    void update_success_shouldLoadExisting_copyFields_andSave() {
        Transaction t = new Transaction(
                7L,
                LocalDate.of(2026, 2, 11),
                999L,
                "EUR",
                INCOME,
                "updated"
        );

        TransactionEntity existing = new TransactionEntity();
        existing.setId(7L);
        existing.setDate(LocalDate.of(2026, 1, 1));
        existing.setAmount(1L);
        existing.setCurrency("USD");
        existing.setType(INCOME);
        existing.setNote("old");

        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(any(TransactionEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        service.update(t);

        verify(repository).findById(7L);
        verify(repository).save(existing);

        assertEquals(7L, existing.getId());
        assertEquals(t.date(), existing.getDate());
        assertEquals(t.amount(), existing.getAmount());
        assertEquals(t.currency(), existing.getCurrency());
        assertEquals(t.type(), existing.getType());
        assertEquals(t.note(), existing.getNote());
    }
}
