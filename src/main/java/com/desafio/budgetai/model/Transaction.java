package com.desafio.budgetai.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    private String categoria;

    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private TransactionType tipo;

    private LocalDateTime dataCriacao;

    public Transaction() {
        this.dataCriacao = LocalDateTime.now();
    }

    public Transaction(String descricao, String categoria, BigDecimal valor, TransactionType tipo) {
        this.descricao = descricao;
        this.categoria = categoria;
        this.valor = valor;
        this.tipo = tipo;
        this.dataCriacao = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public TransactionType getTipo() { return tipo; }
    public void setTipo(TransactionType tipo) { this.tipo = tipo; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
}
