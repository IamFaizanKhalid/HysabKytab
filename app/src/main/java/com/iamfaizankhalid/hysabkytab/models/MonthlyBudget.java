package com.iamfaizankhalid.hysabkytab.models;

public class MonthlyBudget {


    String monthLabel;


    int yearValue;


    String monthValue;

    public MonthlyBudget(String monthlyBudgetText, int monthlyBudgetValue) {
        this.monthLabel = monthlyBudgetText;
        this.yearValue = monthlyBudgetValue;
    }

    public String getText() {
        return this.monthLabel;
    }

    public String getMonthValue() {
        return this.monthValue;
    }

    public int getValue() {
        return this.yearValue;
    }

    public void setText(String monthlyBudgetText) {
        this.monthLabel = monthlyBudgetText;
    }

    public void setMonthValue(String monthlyBudgetText) {
        this.monthValue = monthlyBudgetText;
    }

    public void setValue(int monthlyBudgetValue) {
        this.yearValue = monthlyBudgetValue;
    }

    public MonthlyBudget() {
    }
}
