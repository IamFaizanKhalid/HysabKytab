package com.iamfaizankhalid.hysabkytab.adapters;

import android.os.Bundle;
import android.os.Parcelable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentPfmDashboardDetail;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import java.util.ArrayList;
import java.util.List;

public class MonthsPagerAdapter extends FragmentStatePagerAdapter {
    private double monthsAmount;
    private int monthsValue;
    private String monthsText;
    private int count;
    private List<String> textList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;

    public MonthsPagerAdapter(FragmentManager fragmentManager, List<QuarterlyBudget> list, int monthsPagerValue, String monthsPagerText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = monthsPagerValue;
        this.monthsText = monthsPagerText;
        this.quarterlyBudgetList = list;
    }

    @Override
    public int getCount() {
        return this.count;
    }

    @Override
    public int getItemPosition(Object monthsPagerObject) {
        return -2;
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    @Override
    public Fragment getItem(int position) {
        FragmentPfmDashboardDetail fragmentPfmDashboardDetail = new FragmentPfmDashboardDetail();
        Bundle bundle = new Bundle();
        if (this.monthsText.equals("YEARLY")) {
            bundle.putString("MONTHLY_YEAR", this.textList.get(position));
        } else if (this.monthsText.equals("MONTHLY")) {
            bundle.putString("MONTHLY_MONTH", this.monthlyBudgetList.get(position).getMonthValue());
            bundle.putString("MONTHLY_YEAR", String.valueOf(this.monthlyBudgetList.get(position).getValue()));
        } else if (this.monthsText.equals("HALF_YEARLY")) {
            bundle.putString("MONTHLY_MONTH", this.halfYearlyBudgetList.get(position).getHalfRange());
            bundle.putString("MONTHLY_YEAR", this.halfYearlyBudgetList.get(position).getYearValue());
        } else if (this.monthsText.equals("QUARTERLY")) {
            bundle.putString("MONTHLY_YEAR", this.quarterlyBudgetList.get(position).getYearValue());
            bundle.putString("MONTHLY_MONTH", this.quarterlyBudgetList.get(position).getText());
        }
        bundle.putInt("position", position);
        bundle.putString("budget_interval", this.monthsText);
        bundle.putDouble("current_balance", this.monthsAmount);
        bundle.putInt("position", position);
        bundle.putInt("tab_position", this.monthsValue);
        bundle.putInt("year", 2017);
        fragmentPfmDashboardDetail.setArguments(bundle);
        return fragmentPfmDashboardDetail;
    }

    public void refreshMonthPages() {
    }

    public MonthsPagerAdapter(FragmentManager fragmentManager, int monthsPagerValue, String monthsPagerText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = monthsPagerValue;
        this.monthsText = monthsPagerText;
    }

    public MonthsPagerAdapter(FragmentManager fragmentManager, String monthsPagerText, int monthsPagerValue, List<String> list) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.monthsText = monthsPagerText;
        this.count = monthsPagerValue;
        this.textList = list;
    }

    public MonthsPagerAdapter(FragmentManager fragmentManager, int monthsPagerValue, String monthsPagerText, List<MonthlyBudget> list) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = monthsPagerValue;
        this.monthsText = monthsPagerText;
        this.monthlyBudgetList = list;
    }

    public MonthsPagerAdapter(FragmentManager fragmentManager, String monthsPagerText, List<HalfYearlyBudget> list, int monthsPagerValue) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = monthsPagerValue;
        this.monthsText = monthsPagerText;
        this.halfYearlyBudgetList = list;
    }
}
