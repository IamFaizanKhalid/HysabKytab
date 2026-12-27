package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.MonthsPagerAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.dialogs.IntervalDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import com.iamfaizankhalid.hysabkytab.utilities.BudgetUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FragmentPfmDashboard extends BaseFragment implements View.OnClickListener {

    public TabLayout layoutDashboardTabLayout;
    public MonthsPagerAdapter adapter;
    public int pfmValue;
    private ViewPager viewPager;
    private int pfmDashboardValue = 0;
    private BudgetUtils budgetUtils;
    private String monthly;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<String> textList;
    private View pfmView;
    private PrefManager prefManager;
    IntervalListener intervalListener;
    private ImageView imageView;

    private void onIntervalSelected(int clickValue, String intervalText) {
        this.layoutDashboardTabLayout.removeAllTabs();
        switch (clickValue) {
            case R.id.rb_all_time:
                this.monthly = "ALL_TIME";
                this.prefManager.setInterval(this.monthly);
                this.selectAllTimePfmTab();
                break;
            case R.id.rb_half_yearly:
                this.halfYearlyBudgetList.clear();
                this.monthly = "HALF_YEARLY";
                this.prefManager.setInterval(this.monthly);
                this.loadHalfYearlyPfmData();
                break;
            case R.id.rb_monthly:
                this.monthlyBudgetList.clear();
                this.monthly = "MONTHLY";
                this.prefManager.setInterval(this.monthly);
                this.loadMonthlyPfmData();
                break;
            case R.id.rb_quarterly:
                this.monthly = "QUARTERLY";
                this.prefManager.setInterval(this.monthly);
                this.quarterlyBudgetList.clear();
                this.loadQuarterlyPfmData();
                break;
            case R.id.rb_yearly:
                this.textList.clear();
                this.monthly = "YEARLY";
                this.prefManager.setInterval(this.monthly);
                this.populatePfmTabs();
                break;
        }
    }

    class BaseOnTabSelectedListenerHandler implements TabLayout.BaseOnTabSelectedListener {


        

        BaseOnTabSelectedListenerHandler() {
        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {
        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_text);
            textView.postDelayed(() -> {
                if (FragmentPfmDashboard.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentPfmDashboard.this.getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
                }
                textView.setTextSize(15.0f);
                textView.setAlpha(0.7f);
            }, 250L);
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            FragmentPfmDashboard.this.pfmValue = tab.getPosition();
            FragmentPfmDashboard.this.viewPager.setCurrentItem(tab.getPosition(), false);
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_text);
            textView.postDelayed(() -> {
                if (FragmentPfmDashboard.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentPfmDashboard.this.getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
                }
                textView.setTextSize(16.0f);
                textView.setAlpha(1.0f);
            }, 250L);
        }
    }

    public FragmentPfmDashboard() {
        this.monthly = "";
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.textList = new ArrayList<>();
        this.intervalListener = this::onIntervalSelected;
    }

    private void showIntervalSelectionDialog() {
        new IntervalDialog(this.intervalListener).show(getFragmentManager(), "");
    }

    private void applyTabTypeface() {
        for (int index = 0; index < this.layoutDashboardTabLayout.getTabCount(); index++) {
            View viewE = this.layoutDashboardTabLayout.getTabAt(index).getCustomView();
            viewE.setSelected(true);
            TextView textView = (TextView) viewE.findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
            textView.setTextSize(15.0f);
            textView.setAlpha(0.7f);
        }
        selectMatchingPfmMonth();
    }

    private void setupMonthsPager() {
        MonthsPagerAdapter monthsPagerAdapter = new MonthsPagerAdapter(getChildFragmentManager(), 1, "ALL_TIME");
        this.adapter = monthsPagerAdapter;
        this.viewPager.setAdapter(monthsPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutDashboardTabLayout));
        applyTabTypeface();
    }

    private void refreshHalfYearlyPfmTabs() {
        MonthsPagerAdapter pfmDashboardMonthsPagerAdapter = this.adapter;
        if (pfmDashboardMonthsPagerAdapter != null) {
            pfmDashboardMonthsPagerAdapter.refreshMonthPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<HalfYearlyBudget> list = this.halfYearlyBudgetList;
        MonthsPagerAdapter monthsPagerAdapter = new MonthsPagerAdapter(childFragmentManager, "HALF_YEARLY", list, list.size());
        this.adapter = monthsPagerAdapter;
        this.viewPager.setAdapter(monthsPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutDashboardTabLayout));
        applyTabTypeface();
    }

    private void refreshMonthlyPfmTabs() {
        MonthsPagerAdapter pfmDashboardMonthsPagerAdapter = this.adapter;
        if (pfmDashboardMonthsPagerAdapter != null) {
            pfmDashboardMonthsPagerAdapter.refreshMonthPages();
        }
        MonthsPagerAdapter monthsPagerAdapter = new MonthsPagerAdapter(getChildFragmentManager(), this.monthlyBudgetList.size(), "MONTHLY", this.monthlyBudgetList);
        this.adapter = monthsPagerAdapter;
        this.viewPager.setAdapter(monthsPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutDashboardTabLayout));
        applyTabTypeface();
    }

    private void refreshQuarterlyPfmTabs() {
        MonthsPagerAdapter pfmDashboardMonthsPagerAdapter = this.adapter;
        if (pfmDashboardMonthsPagerAdapter != null) {
            pfmDashboardMonthsPagerAdapter.refreshMonthPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<QuarterlyBudget> list = this.quarterlyBudgetList;
        MonthsPagerAdapter monthsPagerAdapter = new MonthsPagerAdapter(childFragmentManager, list, list.size(), "QUARTERLY");
        this.adapter = monthsPagerAdapter;
        this.viewPager.setAdapter(monthsPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutDashboardTabLayout));
        applyTabTypeface();
    }

    private void initializePfmDashboardScreen() {
        ToolbarController.configureToolbar(getActivity(), "money_dashboard");
        PrefManager prefManagerLocal = new PrefManager(getActivity());
        this.prefManager = prefManagerLocal;
        String interval = prefManagerLocal.getInterval();
        this.monthly = interval;
        switch (interval) {
            case "HALF_YEARLY":
                loadHalfYearlyPfmData();
                break;
            case "ALL_TIME":
                selectAllTimePfmTab();
                break;
            case "YEARLY":
                populatePfmTabs();
                break;
            case "QUARTERLY":
                loadQuarterlyPfmData();
                break;
            case "MONTHLY":
                loadMonthlyPfmData();
                break;
        }
    }

    private void initBudgetUtils() {
        this.budgetUtils = new BudgetUtils();
    }

    private void refreshMonthPfmTabs() {
        MonthsPagerAdapter pfmDashboardMonthsPagerAdapter = this.adapter;
        if (pfmDashboardMonthsPagerAdapter != null) {
            pfmDashboardMonthsPagerAdapter.refreshMonthPages();
        }
        MonthsPagerAdapter monthsPagerAdapter = new MonthsPagerAdapter(getChildFragmentManager(), "YEARLY", this.textList.size(), this.textList);
        this.adapter = monthsPagerAdapter;
        this.viewPager.setAdapter(monthsPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutDashboardTabLayout));
        applyTabTypeface();
    }

    private void setViewPager(View pagerView) {
        this.viewPager = (ViewPager) pagerView.findViewById(R.id.view_pager);
        this.layoutDashboardTabLayout = (TabLayout) pagerView.findViewById(R.id.tab_layout_dashboard);
        this.imageView = (ImageView) pagerView.findViewById(R.id.iv_interval);
        this.pfmDashboardValue = Calendar.getInstance().get(1);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }

    public void selectAllTimePfmTab() {
        addMonthTabs(1, null);
        setupMonthsPager();
    }

    public void loadHalfYearlyPfmData() {
        this.budgetUtils.populateHalfYearlyBudgets(this.halfYearlyBudgetList);
        addMonthTabs(this.halfYearlyBudgetList.size(), null);
        refreshHalfYearlyPfmTabs();
    }

    public void loadMonthlyPfmData() {
        this.budgetUtils.populateMonthlyBudgets(this.monthlyBudgetList);
        this.viewPager.setOffscreenPageLimit(1);
        addMonthTabs(this.monthlyBudgetList.size(), this.monthlyBudgetList);
        refreshMonthlyPfmTabs();
    }

    public void loadQuarterlyPfmData() {
        this.budgetUtils.populateQuarterlyBudgets(this.quarterlyBudgetList);
        addMonthTabs(this.quarterlyBudgetList.size(), null);
        refreshQuarterlyPfmTabs();
    }

    private void selectMatchingPfmMonth() {
        if (this.monthly.equals("YEARLY")) {
            this.viewPager.setCurrentItem(this.textList.indexOf(String.valueOf(Calendar.getInstance().get(1))));
            return;
        }
        if (this.monthly.equals("MONTHLY")) {
            int index = 0;
            for (int selectValue = 0; selectValue < this.monthlyBudgetList.size(); selectValue++) {
                if (this.monthlyBudgetList.get(selectValue).getText().contains(DateUtils.getMonthAbbreviation(Calendar.getInstance().get(2), "DEFAULT"))) {
                    index = selectValue;
                }
            }
            this.viewPager.setCurrentItem(index);
            return;
        }
        if (this.monthly.equals("QUARTERLY")) {
            this.viewPager.setCurrentItem(2);
        } else if (this.monthly.equals("HALF_YEARLY")) {
            this.viewPager.setCurrentItem(1);
        } else if (this.monthly.equals("ALL_TIME")) {
            this.viewPager.setCurrentItem(0);
        }
    }

    private void addMonthTabs(int addValue, List<MonthlyBudget> list) {
        for (int index = 0; index < addValue; index++) {
            TabLayout tabLayout = this.layoutDashboardTabLayout;
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setCustomView(createViewFromValue(index, list));
            tabLayout.addTab(tab);
        }
        if (this.layoutDashboardTabLayout.getTabCount() == 1) {
            TextView textView = (TextView) this.layoutDashboardTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
            textView.setTextSize(16.0f);
            textView.setAlpha(1.0f);
        }
        this.layoutDashboardTabLayout.addOnTabSelectedListener(new BaseOnTabSelectedListenerHandler());
    }

    public void populatePfmTabs() {
        this.textList.clear();
        this.textList.add(String.valueOf(this.pfmDashboardValue - 3));
        this.textList.add(String.valueOf(this.pfmDashboardValue - 2));
        this.textList.add(String.valueOf(this.pfmDashboardValue - 1));
        this.textList.add(String.valueOf(this.pfmDashboardValue));
        this.textList.add(String.valueOf(this.pfmDashboardValue + 1));
        addMonthTabs(this.textList.size(), null);
        refreshMonthPfmTabs();
    }

    public View createViewFromValue(int index, List<MonthlyBudget> list) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_months, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_tab_text);
        if (getActivity() != null) {
            textView.setTextColor(getActivity().getResources().getColor(R.color.white));
        }
        textView.setAlpha(0.7f);
        String pfmDashboardText = this.monthly;
        switch (pfmDashboardText) {
            case "HALF_YEARLY":
                textView.setText(String.format("%s", this.halfYearlyBudgetList.get(index).getText()));
                return viewInflate;
            case "ALL_TIME":
                textView.setText("ALL TIME");
                return viewInflate;
            case "YEARLY":
                textView.setText(String.format("%s", this.textList.get(index)));
                return viewInflate;
            case "QUARTERLY":
                textView.setText(String.format("%s", this.quarterlyBudgetList.get(index).getQuarterLabel()));
                return viewInflate;
            case "MONTHLY":
                textView.setText(String.format("%s %s", list.get(index).getText(), String.valueOf(list.get(index).getValue())));
                return viewInflate;
            default:
                return viewInflate;
        }
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.iv_interval) {
            return;
        }
        showIntervalSelectionDialog();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.pfmView = layoutInflater.inflate(R.layout.fragment_pfm_dashboard, viewGroup, false);
        initBudgetUtils();
        setViewPager(this.pfmView);
        setupClickListeners();
        initializePfmDashboardScreen();
        return this.pfmView;
    }


    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) getActivity()).hideSyncStatusViews();
        ToolbarController.configureToolbar(getActivity(), "money_dashboard");
    }
}
