package com.example.aibook.model.dto;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

public class TransactionCreateRequest {

    @NotBlank(message = "收支类型不能为空")
    @Pattern(regexp = "expense|income", message = "收支类型不合法")
    private String type;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    @Digits(integer = 10, fraction = 2, message = "金额最多两位小数")
    private BigDecimal amount;

    @NotNull(message = "账户不能为空")
    private Long accountId;

    private Long categoryId;

    @NotBlank(message = "时间不能为空")
    private String occurredAt;

    @Size(max = 100, message = "备注最多 100 字")
    private String note;

    @Pattern(regexp = "manual|ai", message = "来源不合法")
    private String source;

    @DecimalMin(value = "0", message = "置信度不能小于 0")
    @DecimalMax(value = "1", message = "置信度不能大于 1")
    private Double confidence;

    @Size(max = 2000, message = "原始消息过长")
    private String rawText;

    public TransactionCreateRequest() {
    }

    public TransactionCreateRequest(String type, BigDecimal amount, Long accountId, Long categoryId,
                                    String occurredAt, String note, String source,
                                    Double confidence, String rawText) {
        this.type = type;
        this.amount = amount;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.occurredAt = occurredAt;
        this.note = note;
        this.source = source;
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

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }
}