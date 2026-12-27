package com.iamfaizankhalid.hysabkytab.listeners;

public interface FilterListener {
    void onFilterChanged(String accountId, String positionText, String selectedItem, String filterAccountId, String categoryId, String eventId, String detailText);

    void onClearFilter();
}
