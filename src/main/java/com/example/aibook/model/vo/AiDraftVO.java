package com.example.aibook.model.vo;

import java.math.BigDecimal;

public class AiDraftVO {

    private String type;
    private BigDecimal amount;
    private String category;
    private String account;
    private String occurredAt;
    private String note;
    private double confidence;
    private String rawText;

    public AiDraftVO() {
    }

    public AiDraftVO(String type, BigDecimal amount, String category, String account,
                     String occurredAt, String note, double confidence, String rawText) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.account = account;
        this.occurredAt = occurredAt;
        this.note = note;
        this.confidence = confidence;
        this.rawText = rawText;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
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

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }
}