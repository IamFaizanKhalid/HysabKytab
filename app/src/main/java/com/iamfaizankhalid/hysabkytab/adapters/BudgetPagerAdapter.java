package com.iamfaizankhalid.hysabkytab.adapters;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentBudgetDetails;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import java.util.ArrayList;
import java.util.List;

public class BudgetPagerAdapter extends FragmentStatePagerAdapter {
    private int budgetValue;
    private String budgetText;
    public String budgetPagerText;
    private int count;
    private List<String> textList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;

    public BudgetPagerAdapter(FragmentManager fragmentManager, List<QuarterlyBudget> list, int budgetPagerValue, String budgetText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = budgetPagerValue;
        this.budgetText = budgetText;
        this.quarterlyBudgetList = list;
    }

    @Override
    public int getCount() {
        return this.count;
    }

    @Override
    public int getItemPosition(Object budgetPagerObject) {
        return -2;
    }

    @Override
    public Fragment getItem(int position) {
        FragmentBudgetDetails fragmentBudgetDetails = new FragmentBudgetDetails();
        Bundle bundle = new Bundle();
        if (this.budgetText.equals("YEARLY")) {
            bundle.putString("MONTHLY_YEAR", this.textList.get(position));
        } else if (this.budgetText.equals("MONTHLY")) {
            bundle.putString("MONTHLY_MONTH", this.monthlyBudgetList.get(position).getMonthValue());
            bundle.putString("MONTHLY_YEAR", String.valueOf(this.monthlyBudgetList.get(position).getValue()));
        } else if (this.budgetText.equals("HALF_YEARLY")) {
            bundle.putString("MONTHLY_MONTH", this.halfYearlyBudgetList.get(position).getHalfRange());
            bundle.putString("MONTHLY_YEAR", this.halfYearlyBudgetList.get(position).getYearValue());
        } else if (this.budgetText.equals("QUARTERLY")) {
            bundle.putString("MONTHLY_YEAR", this.quarterlyBudgetList.get(position).getYearValue());
            bundle.putString("MONTHLY_MONTH", this.quarterlyBudgetList.get(position).getText());
        }
        bundle.putInt("position", position);
        bundle.putString("budget_interval", this.budgetText);
        bundle.putInt("position", position);
        bundle.putInt("tab_position", this.budgetValue);
        bundle.putInt("year", 2017);
        bundle.putString("b_tab_position", this.budgetPagerText);
        fragmentBudgetDetails.setArguments(bundle);
        return fragmentBudgetDetails;
    }

    public void refreshBudgetPages() {
    }

    public BudgetPagerAdapter(FragmentManager fragmentManager, String budgetPagerValue, int count) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.budgetText = budgetPagerValue;
        this.count = count;
    }

    public BudgetPagerAdapter(FragmentManager fragmentManager, String budgetPagerValue, int count, List<String> list) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.budgetText = budgetPagerValue;
        this.count = count;
        this.textList = list;
    }

    public BudgetPagerAdapter(FragmentManager fragmentManager, int budgetPagerValue, String budgetText, List<MonthlyBudget> list, String budgetPagerText) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = budgetPagerValue;
        this.budgetText = budgetText;
        this.monthlyBudgetList = list;
        this.budgetPagerText = budgetPagerText;
    }

    public BudgetPagerAdapter(FragmentManager fragmentManager, String budgetPagerValue, List<HalfYearlyBudget> list, int count) {
        super(fragmentManager);
        this.textList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.count = count;
        this.budgetText = budgetPagerValue;
        this.halfYearlyBudgetList = list;
    }
}
