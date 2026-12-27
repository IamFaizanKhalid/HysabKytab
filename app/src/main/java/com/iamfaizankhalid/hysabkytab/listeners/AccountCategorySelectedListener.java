package com.iamfaizankhalid.hysabkytab.listeners;

public interface AccountCategorySelectedListener {
    void onAccountCategoryValueSelected(String titile, long accountCategorySelectedValue, int changedCategoryPosition);

    void onAccountCategorySelected(String title, String accountCategorySelectedText, int clickValue);
}
