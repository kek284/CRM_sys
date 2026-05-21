package com.crm.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "seller")
    private Seller seller;
    private BigDecimal amount;

    @Column(name = "paymenttype")
    private String paymentType;

    @Column(name = "transactiondate")
    private LocalDateTime transactionDate;

    public Transaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Seller getSeller() { return seller; }
    public void setSeller(Seller seller) {
        if (seller == null) {
            throw new IllegalArgumentException("Продавец не может быть null");
        }
        this.seller = seller;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Сумма не может быть null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше 0");
        }
        this.amount = amount;
    }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) {
        if (paymentType == null || paymentType.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип оплаты не может быть пустым");
        }
        this.paymentType = paymentType;
    }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) {
        if (transactionDate == null) {
            throw new IllegalArgumentException("Дата транзакции не может быть null");
        }
        this.transactionDate = transactionDate;
    }
}