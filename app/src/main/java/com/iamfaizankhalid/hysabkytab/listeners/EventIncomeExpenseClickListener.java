package com.iamfaizankhalid.hysabkytab.listeners;

public interface EventIncomeExpenseClickListener {
    void onAddNewEventRequested();

    void onEventSelected(String clickCheckBoxText, long eventValue);
}
