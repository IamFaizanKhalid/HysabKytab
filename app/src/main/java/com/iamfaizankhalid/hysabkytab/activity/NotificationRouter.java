package com.iamfaizankhalid.hysabkytab.activity;

import android.content.Intent;
import android.os.Bundle;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddBudget;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddCategory;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddSaving;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentBudget;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentChart;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentPfmDashboard;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentSavingDetail;
import java.util.Calendar;
import java.util.HashMap;

/** Routes notification payload actions to the matching app screen. */
final class NotificationRouter {
    private NotificationRouter() {
    }

    @SuppressWarnings("unchecked")
    static void route(MainActivity activity, Intent intent) {
        if (intent == null || intent.getExtras() == null) {
            return;
        }
        HashMap<?, ?> map = new Gson().fromJson(
                intent.getExtras().getString("notification_data", null),
                HashMap.class);
        if (map == null) {
            return;
        }

        String actionType = (String) map.get("action_type");
        if (actionType.equalsIgnoreCase("c0")) {
            return;
        }
        if (actionType.equalsIgnoreCase("c1")) {
            BaseActivity.replaceFragment(new FragmentPfmDashboard());
            activity.layoutTabLayout.getTabAt(1).select();
            return;
        }
        if (actionType.equalsIgnoreCase("c2")) {
            Intent notificationIntent = new Intent(activity.getBaseContext(), TransactionActivity.class);
            notificationIntent.putExtra("transaction_type", 1);
            notificationIntent.putExtra("use_case", "pay");
            activity.startActivityForResult(notificationIntent, 100);
            return;
        }
        if (actionType.equalsIgnoreCase("c3")) {
            BaseActivity.replaceFragment(new FragmentChart());
            activity.layoutTabLayout.getTabAt(4).select();
            return;
        }
        if (actionType.equalsIgnoreCase("c4")) {
            BaseActivity.pushFragment(new FragmentSavingDetail());
            activity.layoutTabLayout.getTabAt(3).select();
            return;
        }
        if (actionType.equalsIgnoreCase("c5")) {
            Bundle bundle = new Bundle();
            bundle.putLong("is_expense", 1L);
            FragmentAddCategory fragmentAddCategory = new FragmentAddCategory();
            fragmentAddCategory.setArguments(bundle);
            BaseActivity.openFragmentWithBackStack(fragmentAddCategory);
            return;
        }
        if (actionType.equalsIgnoreCase("c6")) {
            openAddBudget();
            return;
        }
        if (actionType.equalsIgnoreCase("c7")) {
            BaseActivity.pushFragment(new FragmentAddSaving());
            return;
        }
        if (actionType.equalsIgnoreCase("c8")) {
            BaseActivity.pushFragment(new FragmentBudget());
        }
    }

    private static void openAddBudget() {
        Bundle notificationBundle = new Bundle();
        Calendar calendar = Calendar.getInstance();
        int notificationValue = calendar.get(1);
        notificationBundle.putString("month", String.valueOf(calendar.get(2)));
        notificationBundle.putString("year", String.valueOf(notificationValue));
        FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
        fragmentAddBudget.setArguments(notificationBundle);
        BaseActivity.pushFragment(fragmentAddBudget);
    }
}
