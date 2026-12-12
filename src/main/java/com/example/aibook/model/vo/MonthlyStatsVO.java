package com.example.aibook.model.vo;

import java.math.BigDecimal;
import java.util.List;

public class MonthlyStatsVO {

    private String month;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal balance;
    private List<CategorySum> expenseByCategory;

    public MonthlyStatsVO() {
    }

    public MonthlyStatsVO(String month, BigDecimal income, BigDecimal expense,
                          BigDecimal balance, List<CategorySum> expenseByCategory) {
        this.month = month;
        this.income = income;
        this.expense = expense;
        this.balance = balance;
        this.expenseByCategory = expenseByCategory;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public void setExpense(BigDecimal expense) {
        this.expense = expense;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public List<CategorySum> getExpenseByCategory() {
        return expenseByCategory;
    }

    public void setExpenseByCategory(List<CategorySum> expenseByCategory) {
        this.expenseByCategory = expenseByCategory;
    }

    public static class CategorySum {

        private String categoryName;
        private BigDecimal amount;
        private BigDecimal percent;

        public CategorySum() {
        }

        public CategorySum(String categoryName, BigDecimal amount, BigDecimal percent) {
            this.categoryName = categoryName;
            this.amount = amount;
            this.percent = percent;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public BigDecimal getPercent() {
            return percent;
        }

        public void setPercent(BigDecimal percent) {
            this.percent = percent;
        }
    }
}