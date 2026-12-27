package com.iamfaizankhalid.hysabkytab.models;

public class BudgetMonthModel {


    int budgetMonth;


    long budgetId;

    public BudgetMonthModel(int budgetMonth, long budgetId, long unusedCategoryId) {
        this.budgetMonth = budgetMonth;
        this.budgetId = budgetId;
    }

    public long getBudgetId() {
        return this.budgetId;
    }

    public int getValue() {
        return this.budgetMonth;
    }
}
