package com.iamfaizankhalid.hysabkytab.adapters;

import android.os.Bundle;
import android.os.Parcelable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentActivityDetails;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import java.util.ArrayList;
import java.util.List;

public class ActivitiesPagerAdapter extends FragmentStatePagerAdapter {
    private String accountTypeFilter;
    private String categoryFilter;
    private int selectedMonth;
    private String accountFilter;
    private int count;
    private String intervalType;
    private List<String> textList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;
    int currentPosition;

    public ActivitiesPagerAdapter(FragmentManager fragmentManager, List<QuarterlyBudget> quarterlyBudgets, int pageCount, String intervalType, String accountFilter, String categoryFilter, String accountTypeFilter) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = pageCount;
        this.intervalType = intervalType;
        this.quarterlyBudgetList = quarterlyBudgets;
        this.accountFilter = accountFilter;
        this.categoryFilter = categoryFilter;
        this.accountTypeFilter = accountTypeFilter;
    }

    @Override
    public int getCount() {
        return this.count;
    }

    @Override
    public int getItemPosition(Object pagerObject) {
        return -2;
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    @Override
    public Fragment getItem(int position) {
        this.currentPosition = position;
        FragmentActivityDetails fragmentActivityDetails = new FragmentActivityDetails();
        Bundle bundle = new Bundle();
        if (this.intervalType.equals("YEARLY")) {
            bundle.putString("MONTHLY_YEAR", this.textList.get(position));
        } else if (this.intervalType.equals("MONTHLY")) {
            bundle.putString("MONTHLY_MONTH", this.monthlyBudgetList.get(this.currentPosition).getMonthValue());
            bundle.putString("MONTHLY_YEAR", String.valueOf(this.monthlyBudgetList.get(this.currentPosition).getValue()));
        } else if (this.intervalType.equals("HALF_YEARLY")) {
            bundle.putString("MONTHLY_MONTH", this.halfYearlyBudgetList.get(position).getHalfRange());
            bundle.putString("MONTHLY_YEAR", this.halfYearlyBudgetList.get(position).getYearValue());
        } else if (this.intervalType.equals("QUARTERLY")) {
            bundle.putString("MONTHLY_YEAR", this.quarterlyBudgetList.get(position).getYearValue());
            bundle.putString("MONTHLY_MONTH", this.quarterlyBudgetList.get(position).getText());
        }
        bundle.putInt("position", this.currentPosition);
        bundle.putString("category", this.categoryFilter);
        bundle.putInt("month", this.selectedMonth);
        bundle.putString("account", this.accountFilter);
        bundle.putString("budget_interval", this.intervalType);
        bundle.putString("account_type", this.accountTypeFilter);
        fragmentActivityDetails.setArguments(bundle);
        return fragmentActivityDetails;
    }

    public void notifyPagesChanged() {
        notifyDataSetChanged();
    }

    public void refreshPager() {
        notifyPagesChanged();
    }

    public void selectPage(int pageIndex) {
    }

    public ActivitiesPagerAdapter(FragmentManager fragmentManager, String intervalType, int pageCount, String accountFilter, String categoryFilter, String accountTypeFilter) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.intervalType = intervalType;
        this.count = pageCount;
        this.accountFilter = accountFilter;
        this.categoryFilter = categoryFilter;
        this.accountTypeFilter = accountTypeFilter;
    }

    public ActivitiesPagerAdapter(FragmentManager fragmentManager, String intervalType, int pageCount, List<String> textItems, String accountFilter, String categoryFilter, String unusedFilterText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.intervalType = intervalType;
        this.count = pageCount;
        this.accountFilter = accountFilter;
        this.categoryFilter = categoryFilter;
        this.textList = textItems;
        this.categoryFilter = categoryFilter;
    }

    public ActivitiesPagerAdapter(FragmentManager fragmentManager, int pageCount, String intervalType, List<MonthlyBudget> monthlyBudgets, String accountFilter, String categoryFilter, String accountTypeFilter) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = pageCount;
        this.intervalType = intervalType;
        this.accountFilter = accountFilter;
        this.categoryFilter = categoryFilter;
        this.monthlyBudgetList = monthlyBudgets;
        this.accountTypeFilter = accountTypeFilter;
    }

    public ActivitiesPagerAdapter(FragmentManager fragmentManager, String intervalType, List<HalfYearlyBudget> halfYearlyBudgets, int pageCount, String accountFilter, String categoryFilter, String unusedFilterText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = pageCount;
        this.intervalType = intervalType;
        this.accountFilter = accountFilter;
        this.categoryFilter = categoryFilter;
        this.halfYearlyBudgetList = halfYearlyBudgets;
        this.categoryFilter = categoryFilter;
    }
}
