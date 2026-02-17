package com.awebsys.expensetracker.service;

import com.awebsys.expensetracker.domain.Transaction;
import com.awebsys.expensetracker.persistence.TransactionEntity;
import com.awebsys.expensetracker.persistence.TransactionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Transaction> list() {
        return repository.findAll(
                Sort.by(Sort.Direction.DESC, "date", "id"))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    public long add(Transaction t) {
        TransactionEntity e = new TransactionEntity();
        e.setDate(t.date());
        e.setAmount(t.amount());
        e.setCurrency(t.currency());
        e.setType(t.type());
        e.setNote(t.note());
        return repository.save(e).getId();
    }

    public void delete(long id) {
        repository.deleteById(id);
    }

    public void update(Transaction t) {
        if (t.id() == null) throw new IllegalArgumentException("Transaction id is required for update");

        TransactionEntity existing = repository.findById(t.id())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + t.id()));

        existing.setDate(t.date());
        existing.setAmount(t.amount());
        existing.setCurrency(t.currency());
        existing.setType(t.type());
        existing.setNote(t.note());

        repository.save(existing);
    }

    private Transaction toDomain(TransactionEntity e) {
        return new Transaction(
                e.getId(),
                e.getDate(),
                e.getAmount(),
                e.getCurrency(),
                e.getType(),
                e.getNote());
    }
}
