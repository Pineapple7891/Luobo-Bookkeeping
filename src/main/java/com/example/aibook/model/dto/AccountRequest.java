package com.example.aibook.model.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

public class AccountRequest {

    @NotBlank(message = "账户名称不能为空")
    @Size(max = 20, message = "账户名称最多 20 个字")
    private String name;

    @NotBlank(message = "账户类型不能为空")
    @Pattern(regexp = "cash|bank|credit|alipay|wechat|other", message = "账户类型不合法")
    private String type;

    @DecimalMin(value = "0", message = "初始余额不能为负数")
    private BigDecimal balance;

    @Size(max = 8, message = "图标最多 8 个字符")
    private String icon;

    @Size(max = 20, message = "颜色最多 20 个字符")
    private String color;

    private Boolean isDefault;

    public AccountRequest() {
    }

    public AccountRequest(String name, String type, BigDecimal balance, String icon,
                          String color, Boolean isDefault) {
        this.name = name;
        this.type = type;
        this.balance = balance;
        this.icon = icon;
        this.color = color;
        this.isDefault = isDefault;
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

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
}