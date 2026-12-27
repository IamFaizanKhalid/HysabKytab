package com.iamfaizankhalid.hysabkytab.adapters;

import android.os.Bundle;
import android.os.Parcelable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentChartDetails;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import java.util.ArrayList;
import java.util.List;

public class ChartPagerAdapter extends FragmentStatePagerAdapter {
    private double chartAmount;
    private int chartValue;
    private String chartText;
    private int count;
    private List<String> textList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;

    public ChartPagerAdapter(FragmentManager fragmentManager, List<QuarterlyBudget> list, int chartPagerValue, String chartPagerText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = chartPagerValue;
        this.chartText = chartPagerText;
        this.quarterlyBudgetList = list;
    }

    @Override
    public int getCount() {
        return this.count;
    }

    @Override
    public int getItemPosition(Object chartPagerObject) {
        return -2;
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    @Override
    public Fragment getItem(int position) {
        FragmentChartDetails fragmentChartDetails = new FragmentChartDetails();
        Bundle bundle = new Bundle();
        if (this.chartText.equals("YEARLY")) {
            bundle.putString("YEARLY_MONTH", this.textList.get(position));
        } else if (this.chartText.equals("MONTHLY")) {
            bundle.putString("MONTHLY_MONTH", this.monthlyBudgetList.get(position).getMonthValue());
            bundle.putString("MONTHLY_YEAR", String.valueOf(this.monthlyBudgetList.get(position).getValue()));
        } else if (this.chartText.equals("HALF_YEARLY")) {
            bundle.putString("HALF_YEARLY_RANGE", this.halfYearlyBudgetList.get(position).getHalfRange());
            bundle.putString("HALF_YEARLY_YEAR", this.halfYearlyBudgetList.get(position).getYearValue());
        } else if (this.chartText.equals("QUARTERLY")) {
            bundle.putString("QUARTERLY_YEAR", this.quarterlyBudgetList.get(position).getYearValue());
            bundle.putString("QUARTERLY_RANGE", this.quarterlyBudgetList.get(position).getText());
        }
        bundle.putInt("position", position);
        bundle.putString("budget_interval", this.chartText);
        bundle.putDouble("current_balance", this.chartAmount);
        bundle.putInt("position", position);
        bundle.putInt("tab_position", this.chartValue);
        bundle.putInt("year", 2017);
        fragmentChartDetails.setArguments(bundle);
        return fragmentChartDetails;
    }

    public void refreshChartPages() {
    }

    public ChartPagerAdapter(FragmentManager fragmentManager, int chartPagerValue, String chartPagerText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = chartPagerValue;
        this.chartText = chartPagerText;
    }

    public ChartPagerAdapter(FragmentManager fragmentManager, String chartPagerText, int chartPagerValue, List<String> list) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.chartText = chartPagerText;
        this.count = chartPagerValue;
        this.textList = list;
    }

    public ChartPagerAdapter(FragmentManager fragmentManager, int chartPagerValue, String chartPagerText, List<MonthlyBudget> list) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = chartPagerValue;
        this.chartText = chartPagerText;
        this.monthlyBudgetList = list;
    }

    public ChartPagerAdapter(FragmentManager fragmentManager, String chartPagerText, List<HalfYearlyBudget> list, int chartPagerValue) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = chartPagerValue;
        this.chartText = chartPagerText;
        this.halfYearlyBudgetList = list;
    }
}
