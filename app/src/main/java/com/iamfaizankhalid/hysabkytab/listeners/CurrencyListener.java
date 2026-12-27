package com.iamfaizankhalid.hysabkytab.listeners;

public interface CurrencyListener {
    void onCurrencySelected(String currencyCode, String clickValue, String countryName, int precision, String countryCode);
}
