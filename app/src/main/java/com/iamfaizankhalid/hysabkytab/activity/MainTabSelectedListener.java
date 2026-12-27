package com.iamfaizankhalid.hysabkytab.activity;

import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentChart;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentDashboard;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentPfmDashboard;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentSavingDetail;

class MainTabSelectedListener implements TabLayout.BaseOnTabSelectedListener {

    private final TabLayout layoutTabLayout;

    MainTabSelectedListener(TabLayout layoutTabLayout) {
        this.layoutTabLayout = layoutTabLayout;
    }

    @Override
    public void onTabReselected(TabLayout.Tab tab) {
    }

    @Override
    public void onTabUnselected(TabLayout.Tab tab) {
        if (tab.getPosition() == 0) {
            tab.setIcon(R.drawable.home_inactive);
            return;
        }
        if (tab.getPosition() == 1) {
            tab.setIcon(R.drawable.money_inactive);
        } else if (tab.getPosition() == 4) {
            tab.setIcon(R.drawable.reports_inactive);
        } else if (tab.getPosition() == 3) {
            tab.setIcon(R.drawable.goals_inactive);
        }
    }

    @Override
    public void onTabSelected(TabLayout.Tab tab) {
        int selectedPosition = this.layoutTabLayout.getSelectedTabPosition();
        if (selectedPosition == 0) {
            BaseActivity.replaceFragment(new FragmentDashboard());
            tab.setIcon(R.drawable.home_active);
            return;
        }
        if (selectedPosition == 1) {
            BaseActivity.replaceFragment(new FragmentPfmDashboard());
            tab.setIcon(R.drawable.money_active);
        } else if (selectedPosition == 4) {
            BaseActivity.replaceFragment(new FragmentChart());
            tab.setIcon(R.drawable.reports_active);
        } else if (selectedPosition == 3) {
            BaseActivity.replaceFragment(new FragmentSavingDetail());
            tab.setIcon(R.drawable.goals_active);
        }
    }
}
