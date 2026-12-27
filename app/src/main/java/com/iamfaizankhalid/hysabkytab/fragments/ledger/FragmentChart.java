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
import com.iamfaizankhalid.hysabkytab.adapters.ChartPagerAdapter;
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

public class FragmentChart extends BaseFragment implements View.OnClickListener {


    public TabLayout layoutTabLayout;
    public ChartPagerAdapter adapter;
    public int chartValue;
    private ViewPager viewPager;
    private ImageView imageView;
    private int selectedYear = 0;
    private BudgetUtils budgetUtils;
    private String monthly;
    private List<HalfYearlyBudget> halfYearlyBudgetList;
    private List<QuarterlyBudget> quarterlyBudgetList;
    private List<MonthlyBudget> monthlyBudgetList;
    private List<String> textList;
    private View chartView;
    private PrefManager prefManager;
    IntervalListener intervalListener;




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
                if (FragmentChart.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentChart.this.getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
                }
                textView.setTextSize(15.0f);
                textView.setAlpha(0.7f);
            }, 250L);
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            FragmentChart.this.chartValue = tab.getPosition();
            FragmentChart.this.viewPager.setCurrentItem(tab.getPosition());
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_text);
            textView.postDelayed(() -> {
                if (FragmentChart.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentChart.this.getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
                }
                textView.setTextSize(16.0f);
                textView.setAlpha(1.0f);
            }, 250L);
        }
    }


    private void handleIntervalSelected(int clickValue, String intervalText) {
        this.layoutTabLayout.removeAllTabs();
        try {
            switch (clickValue) {
                case R.id.rb_all_time:
                    this.monthly = "ALL_TIME";
                    this.prefManager.setInterval(this.monthly);
                    this.selectAllTimeChartTab();
                    break;
                case R.id.rb_half_yearly:
                    this.halfYearlyBudgetList.clear();
                    this.monthly = "HALF_YEARLY";
                    this.prefManager.setInterval(this.monthly);
                    this.loadHalfYearlyChartData();
                    break;
                case R.id.rb_monthly:
                    this.monthlyBudgetList.clear();
                    this.monthly = "MONTHLY";
                    this.prefManager.setInterval(this.monthly);
                    this.loadMonthlyChartData();
                    break;
                case R.id.rb_quarterly:
                    this.monthly = "QUARTERLY";
                    this.prefManager.setInterval(this.monthly);
                    this.quarterlyBudgetList.clear();
                    this.loadQuarterlyChartData();
                    break;
                case R.id.rb_yearly:
                    this.textList.clear();
                    this.monthly = "YEARLY";
                    this.prefManager.setInterval(this.monthly);
                    this.populateChartTabs();
                    break;
                default:
                    return;
            }
        } catch (Exception unused) {
        }
    }

    public FragmentChart() {
        this.monthly = "";
        this.halfYearlyBudgetList = new ArrayList<>();
        this.quarterlyBudgetList = new ArrayList<>();
        this.monthlyBudgetList = new ArrayList<>();
        this.textList = new ArrayList<>();
        this.intervalListener = this::handleIntervalSelected;
    }

    private void styleChartMonthTabs() {
        for (int index = 0; index < this.layoutTabLayout.getTabCount(); index++) {
            View viewE = this.layoutTabLayout.getTabAt(index).getCustomView();
            viewE.setSelected(true);
            TextView textView = (TextView) viewE.findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
            textView.setTextSize(15.0f);
            textView.setAlpha(0.7f);
        }
        selectMatchingChartMonth();
    }

    private void setupChartPager() {
        try {
            ChartPagerAdapter chartPagerAdapter = new ChartPagerAdapter(getChildFragmentManager(), 1, "ALL_TIME");
            this.adapter = chartPagerAdapter;
            this.viewPager.setAdapter(chartPagerAdapter);
            this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutTabLayout));
            styleChartMonthTabs();
        } catch (Exception unused) {
        }
    }

    private void refreshHalfYearlyChartTabs() {
        ChartPagerAdapter chartPagerAdapterLocal = this.adapter;
        if (chartPagerAdapterLocal != null) {
            chartPagerAdapterLocal.refreshChartPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<HalfYearlyBudget> list = this.halfYearlyBudgetList;
        ChartPagerAdapter chartPagerAdapter = new ChartPagerAdapter(childFragmentManager, "HALF_YEARLY", list, list.size());
        this.adapter = chartPagerAdapter;
        this.viewPager.setAdapter(chartPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutTabLayout));
        styleChartMonthTabs();
    }

    private void refreshMonthlyChartTabs() {
        ChartPagerAdapter chartPagerAdapterLocal = this.adapter;
        if (chartPagerAdapterLocal != null) {
            chartPagerAdapterLocal.refreshChartPages();
        }
        ChartPagerAdapter chartPagerAdapter = new ChartPagerAdapter(getChildFragmentManager(), this.monthlyBudgetList.size(), "MONTHLY", this.monthlyBudgetList);
        this.adapter = chartPagerAdapter;
        this.viewPager.setAdapter(chartPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutTabLayout));
        styleChartMonthTabs();
    }

    private void refreshQuarterlyChartTabs() {
        ChartPagerAdapter chartPagerAdapterLocal = this.adapter;
        if (chartPagerAdapterLocal != null) {
            chartPagerAdapterLocal.refreshChartPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<QuarterlyBudget> list = this.quarterlyBudgetList;
        ChartPagerAdapter chartPagerAdapter = new ChartPagerAdapter(childFragmentManager, list, list.size(), "QUARTERLY");
        this.adapter = chartPagerAdapter;
        this.viewPager.setAdapter(chartPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutTabLayout));
        styleChartMonthTabs();
    }

    private void initializeChartScreen() {
        ToolbarController.configureToolbar(getActivity(), "charts_and_reports");
        PrefManager prefManagerLocal = new PrefManager(getActivity());
        this.prefManager = prefManagerLocal;
        String interval = prefManagerLocal.getInterval();
        this.monthly = interval;
        switch (interval) {
            case "HALF_YEARLY":
                loadHalfYearlyChartData();
                break;
            case "ALL_TIME":
                selectAllTimeChartTab();
                break;
            case "YEARLY":
                populateChartTabs();
                break;
            case "QUARTERLY":
                loadQuarterlyChartData();
                break;
            case "MONTHLY":
                loadMonthlyChartData();
                break;
        }
    }

    private void initBudgetUtils() {
        this.budgetUtils = new BudgetUtils();
    }

    private void refreshMonthChartTabs() {
        ChartPagerAdapter chartPagerAdapterLocal = this.adapter;
        if (chartPagerAdapterLocal != null) {
            chartPagerAdapterLocal.refreshChartPages();
        }
        ChartPagerAdapter chartPagerAdapter = new ChartPagerAdapter(getChildFragmentManager(), "YEARLY", this.textList.size(), this.textList);
        this.adapter = chartPagerAdapter;
        this.viewPager.setAdapter(chartPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutTabLayout));
        styleChartMonthTabs();
    }

    private void setViewPager(View pagerView) {
        this.viewPager = (ViewPager) pagerView.findViewById(R.id.view_pager);
        this.layoutTabLayout = (TabLayout) pagerView.findViewById(R.id.tab_layout);
        this.imageView = (ImageView) pagerView.findViewById(R.id.tv_year);
        this.selectedYear = Calendar.getInstance().get(1);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }


    public void selectAllTimeChartTab() {
        try {
            addMonthTabs(1, null);
            setupChartPager();
        } catch (Exception unused) {
        }
    }


    public void loadHalfYearlyChartData() {
        this.budgetUtils.populateHalfYearlyBudgets(this.halfYearlyBudgetList);
        addMonthTabs(this.halfYearlyBudgetList.size(), null);
        refreshHalfYearlyChartTabs();
    }


    public void loadMonthlyChartData() {
        this.budgetUtils.populateMonthlyBudgets(this.monthlyBudgetList);
        addMonthTabs(this.monthlyBudgetList.size(), this.monthlyBudgetList);
        refreshMonthlyChartTabs();
    }


    public void loadQuarterlyChartData() {
        this.budgetUtils.populateQuarterlyBudgets(this.quarterlyBudgetList);
        addMonthTabs(this.quarterlyBudgetList.size(), null);
        refreshQuarterlyChartTabs();
    }

    private void selectMatchingChartMonth() {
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
            TabLayout tabLayout = this.layoutTabLayout;
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setCustomView(createViewFromValue(index, list));
            tabLayout.addTab(tab);
        }
        if (this.layoutTabLayout.getTabCount() == 1) {
            TextView textView = (TextView) this.layoutTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
            textView.setTextSize(16.0f);
            textView.setAlpha(1.0f);
        }
        this.layoutTabLayout.addOnTabSelectedListener(new BaseOnTabSelectedListenerHandler());
    }


    public void populateChartTabs() {
        this.textList.clear();
        this.textList.add(String.valueOf(this.selectedYear - 3));
        this.textList.add(String.valueOf(this.selectedYear - 2));
        this.textList.add(String.valueOf(this.selectedYear - 1));
        this.textList.add(String.valueOf(this.selectedYear));
        this.textList.add(String.valueOf(this.selectedYear + 1));
        addMonthTabs(this.textList.size(), null);
        refreshMonthChartTabs();
    }


    public View createViewFromValue(int index, List<MonthlyBudget> list) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_months, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_tab_text);
        if (getActivity() != null) {
            textView.setTextColor(getActivity().getResources().getColor(R.color.white));
        }
        textView.setAlpha(0.7f);
        String chartText = this.monthly;
        switch (chartText) {
            case "HALF_YEARLY":
                textView.setText(this.halfYearlyBudgetList.get(index).getText());
                return viewInflate;
            case "ALL_TIME":
                textView.setText("ALL TIME");
                return viewInflate;
            case "YEARLY":
                textView.setText(this.textList.get(index));
                return viewInflate;
            case "QUARTERLY":
                textView.setText(this.quarterlyBudgetList.get(index).getQuarterLabel());
                return viewInflate;
            case "MONTHLY":
                textView.setText(list.get(index).getText() + " " + String.valueOf(list.get(index).getValue()));
                return viewInflate;
            default:
                return viewInflate;
        }
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.tv_year) {
            return;
        }
        new IntervalDialog(this.intervalListener).show(getFragmentManager(), "");
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.chartView = layoutInflater.inflate(R.layout.fragment_chart, viewGroup, false);
        initBudgetUtils();
        setViewPager(this.chartView);
        setupClickListeners();
        initializeChartScreen();
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Bold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Regular.ttf");
        return this.chartView;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) getActivity()).hideSyncStatusViews();
        ToolbarController.configureToolbar(getActivity(), "charts_and_reports");
    }
}
