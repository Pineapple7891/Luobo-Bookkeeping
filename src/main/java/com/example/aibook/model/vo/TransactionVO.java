package com.example.aibook.model.vo;

import java.math.BigDecimal;

public class TransactionVO {

    private Long id;
    private String type;
    private BigDecimal amount;
    private String accountName;
    private String categoryName;
    private String occurredAt;
    private String note;
    private String source;

    public TransactionVO() {
    }

    public TransactionVO(Long id, String type, BigDecimal amount, String accountName,
                         String categoryName, String occurredAt, String note, String source) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.accountName = accountName;
        this.categoryName = categoryName;
        this.occurredAt = occurredAt;
        this.note = note;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(String occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}