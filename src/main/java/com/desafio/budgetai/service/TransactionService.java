package com.desafio.budgetai.service;

import com.desafio.budgetai.model.Transaction;
import com.desafio.budgetai.model.TransactionType;
import com.desafio.budgetai.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction registrar(String descricao, String categoria, BigDecimal valor, TransactionType tipo) {
        Transaction transaction = new Transaction(descricao, categoria, valor, tipo);
        return repository.save(transaction);
    }

    public List<Transaction> listarTodas() {
        return repository.findAll();
    }

    public BigDecimal calcularSaldo() {
        return repository.findAll().stream()
                .map(t -> t.getTipo() == TransactionType.RECEITA ? t.getValor() : t.getValor().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
