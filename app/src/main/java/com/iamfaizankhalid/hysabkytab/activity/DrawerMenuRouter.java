package com.iamfaizankhalid.hysabkytab.activity;

import android.content.Intent;
import android.view.Gravity;
import android.view.MenuItem;
import androidx.drawerlayout.widget.DrawerLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.FragmentAbout;
import com.iamfaizankhalid.hysabkytab.fragments.FragmentSettings;
import com.iamfaizankhalid.hysabkytab.fragments.deals.FragmentDealDetail;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyer;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAllAccounts;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentCategory;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentReminder;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentTravelMode;

/** Routes drawer menu selections to the matching screen. */
final class DrawerMenuRouter {
    private DrawerMenuRouter() {
    }

    static void route(MainActivity activity, DrawerLayout drawerLayout, MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case R.id.about:
                BaseActivity.openFragmentWithBackStack(new FragmentAbout());
                closeDrawer(drawerLayout);
                break;
            case R.id.account_reports:
                BaseActivity.openFragmentWithBackStack(new FragmentAllAccounts());
                closeDrawer(drawerLayout);
                break;
            case R.id.category:
                BaseActivity.openFragmentWithBackStack(new FragmentCategory());
                closeDrawer(drawerLayout);
                break;
            case R.id.deal:
                BaseActivity.openFragmentWithBackStack(new FragmentDealDetail());
                closeDrawer(drawerLayout);
                break;
            case R.id.flyer:
                BaseActivity.openFragmentWithBackStack(new FragmentFlyer());
                closeDrawer(drawerLayout);
                break;
            case R.id.help:
                // Help link is disabled until a new URL is configured.
                closeDrawer(drawerLayout);
                break;
            case R.id.investment:
                closeDrawer(drawerLayout);
                break;
            case R.id.menu_privacy_policy:
                // Privacy policy link is disabled until a new URL is configured.
                closeDrawer(drawerLayout);
                break;
            case R.id.notifications:
                try {
                    BaseActivity.openFragmentWithBackStack(new FragmentFlyer());
                } catch (Exception exception) {
                }
                closeDrawer(drawerLayout);
                break;
            case R.id.reminder:
                BaseActivity.openFragmentWithBackStack(new FragmentReminder());
                closeDrawer(drawerLayout);
                break;
            case R.id.settings:
                BaseActivity.openFragmentAllowingStateLoss(new FragmentSettings());
                closeDrawer(drawerLayout);
                break;
            case R.id.share:
                Intent shareIntent = new Intent();
                shareIntent.setAction("android.intent.action.SEND");
                shareIntent.putExtra("android.intent.extra.TEXT", "I’m using Hysab Kytab and it’s helping me a lot in managing my finances. Check it out on GitHub:\nhttps://github.com/IamFaizanKhalid/HysabKytab");
                shareIntent.setType("text/plain");
                activity.startActivity(shareIntent);
                closeDrawer(drawerLayout);
                break;
            case R.id.travel:
                BaseActivity.openFragmentWithBackStack(new FragmentTravelMode());
                closeDrawer(drawerLayout);
                break;
        }
    }

    private static void closeDrawer(DrawerLayout drawerLayout) {
        drawerLayout.closeDrawer(Gravity.START);
    }
}
