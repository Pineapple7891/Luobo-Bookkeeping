package com.example.aibook.model.vo;

import java.math.BigDecimal;

public class AccountVO {

    private Long id;
    private String name;
    private String type;
    private BigDecimal balance;
    private boolean isDefault;

    public AccountVO() {
    }

    public AccountVO(Long id, String name, String type, BigDecimal balance, boolean isDefault) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.balance = balance;
        this.isDefault = isDefault;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
}