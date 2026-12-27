package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesPagerAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.dialogs.IntervalDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import com.iamfaizankhalid.hysabkytab.utilities.BudgetUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class FragmentActivities extends BaseFragment implements View.OnClickListener {
    public static HashMap<Integer, Boolean> map = new HashMap<>();
    public static HashMap<Integer, Boolean> hashMap = new HashMap<>();
    protected static HashMap<Integer, Boolean> activitiesMap = new HashMap<>();
    private static String monthly = "";
    private String categoryJson;
    private String accountJson;
    private Boolean showMonthlyOnlyArgumentText;
    private Boolean checkHistoryArgumentText;
    private Boolean activitiesFlag;
    private Boolean checkPfmHistoryArgumentText;
    private Boolean checkPfmAccountsArgumentText;
    public String categoryId;
    private int tabPosition;
    private int initialTabPosition;
    private int accountTabPosition;
    private int budgetTabPosition;

    public TabLayout layoutActivitiesTabLayout;
    public int selectedTabPosition;
    protected ViewPager viewPager;
    protected ActivitiesPagerAdapter adapter;
    List<QuarterlyBudget> quarterlyBudgetList;
    private int activitiesValue;
    private int selectedMonthPosition;
    private RelativeLayout relativeLayout;
    private RelativeLayout activitiesRelativeLayout;
    protected List<MonthlyBudget> monthlyBudgetList;
    protected List<HalfYearlyBudget> halfYearlyBudgetList;
    protected List<String> textList;
    private BudgetUtils budgetUtils;
    private View activitiesView;
    private PrefManager prefManager;
    private TextView titleTextView;
    private String transactionType;
    private ImageView intervalImageView;
    private String accountType;

    private void handleIntervalSelected(int clickValue, String intervalText) {
        this.layoutActivitiesTabLayout.removeAllTabs();
        switch (clickValue) {
            case R.id.rb_all_time:
                FragmentActivities.monthly = "ALL_TIME";
                this.prefManager.setInterval(FragmentActivities.monthly);
                selectAllTimeTab();
                break;
            case R.id.rb_half_yearly:
                this.halfYearlyBudgetList.clear();
                FragmentActivities.monthly = "HALF_YEARLY";
                this.prefManager.setInterval(FragmentActivities.monthly);
                loadHalfYearlyBudgets();
                break;
            case R.id.rb_monthly:
                this.monthlyBudgetList.clear();
                FragmentActivities.monthly = "MONTHLY";
                this.prefManager.setInterval(FragmentActivities.monthly);
                loadMonthlyBudgets();
                break;
            case R.id.rb_quarterly:
                FragmentActivities.monthly = "QUARTERLY";
                this.prefManager.setInterval(FragmentActivities.monthly);
                this.quarterlyBudgetList.clear();
                loadQuarterlyBudgets();
                break;
            case R.id.rb_yearly:
                this.textList.clear();
                FragmentActivities.monthly = "YEARLY";
                this.prefManager.setInterval(FragmentActivities.monthly);
                addActivityTabs();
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
                if (FragmentActivities.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentActivities.this.getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
                }
                textView.setTextSize(15.0f);
                textView.setAlpha(0.7f);
            }, 250L);
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            FragmentActivities host = FragmentActivities.this;
            host.selectedTabPosition = host.layoutActivitiesTabLayout.getSelectedTabPosition();
            FragmentActivities fragmentActivities = FragmentActivities.this;
            fragmentActivities.viewPager.setCurrentItem(fragmentActivities.selectedTabPosition);
            FragmentActivities.this.relativeLayout.setVisibility(View.VISIBLE);
            FragmentActivities.this.activitiesRelativeLayout.setVisibility(View.GONE);
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_text);
            textView.postDelayed(() -> {
                if (FragmentActivities.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentActivities.this.getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
                }
                textView.setTextSize(16.0f);
                textView.setAlpha(1.0f);
            }, 250L);
        }
    }

    public FragmentActivities() {
        this.quarterlyBudgetList = new ArrayList<>();
        this.activitiesValue = 0;
        this.selectedMonthPosition = 0;
        this.monthlyBudgetList = new ArrayList<>();
        this.halfYearlyBudgetList = new ArrayList<>();
        this.textList = new ArrayList<>();
        Boolean bool = Boolean.FALSE;
        this.showMonthlyOnlyArgumentText = bool;
        this.checkHistoryArgumentText = bool;
        this.activitiesFlag = bool;
        this.checkPfmHistoryArgumentText = bool;
        this.checkPfmAccountsArgumentText = bool;
    }

    private void initializeActivitiesPager() {
        if (this.transactionType != null) {
            activitiesMap.put(1, Boolean.TRUE);
            MainActivity.mainText = this.transactionType;
        }
        if (this.categoryId != null) {
            activitiesMap.put(1, Boolean.TRUE);
            MainActivity.pendingCategoryId = this.categoryId;
        }
        ActivitiesPagerAdapter activitiesPagerAdapter = new ActivitiesPagerAdapter(getChildFragmentManager(), "ALL_TIME", 1, this.accountJson, this.categoryJson, this.accountType);
        this.adapter = activitiesPagerAdapter;
        this.viewPager.setAdapter(activitiesPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutActivitiesTabLayout));
        selectMatchingMonthTab();
    }

    private void markTabsPending(int tabCount) {
        if (this.transactionType != null) {
            for (int index = 0; index < tabCount; index++) {
                activitiesMap.put(Integer.valueOf(index), Boolean.TRUE);
                MainActivity.mainText = this.transactionType;
            }
        }
        if (this.categoryId != null) {
            for (int index = 0; index < tabCount; index++) {
                activitiesMap.put(Integer.valueOf(index), Boolean.TRUE);
                MainActivity.pendingCategoryId = this.categoryId;
            }
        }
    }

    private void populateHalfYearlyTabs() {
        markTabsPending(this.halfYearlyBudgetList.size());
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<HalfYearlyBudget> list = this.halfYearlyBudgetList;
        ActivitiesPagerAdapter activitiesPagerAdapter = new ActivitiesPagerAdapter(childFragmentManager, "HALF_YEARLY", list, list.size(), this.accountJson, this.categoryJson, this.accountType);
        this.adapter = activitiesPagerAdapter;
        this.viewPager.setAdapter(activitiesPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutActivitiesTabLayout));
        selectMatchingMonthTab();
    }

    private void populateMonthlyTabs() {
        markTabsPending(this.monthlyBudgetList.size());
        ActivitiesPagerAdapter activitiesPagerAdapter = new ActivitiesPagerAdapter(getChildFragmentManager(), this.monthlyBudgetList.size(), "MONTHLY", this.monthlyBudgetList, this.accountJson, this.categoryJson, this.accountType);
        this.adapter = activitiesPagerAdapter;
        this.viewPager.setAdapter(activitiesPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutActivitiesTabLayout));
        selectMatchingMonthTab();
    }

    private void populateQuarterlyTabs() {
        markTabsPending(this.quarterlyBudgetList.size());
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<QuarterlyBudget> list = this.quarterlyBudgetList;
        ActivitiesPagerAdapter activitiesPagerAdapter = new ActivitiesPagerAdapter(childFragmentManager, list, list.size(), "QUARTERLY", this.accountJson, this.categoryJson, this.accountType);
        this.adapter = activitiesPagerAdapter;
        this.viewPager.setAdapter(activitiesPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutActivitiesTabLayout));
        selectMatchingMonthTab();
    }

    private void loadActivities() {
        try {
            PrefManager prefManagerLocal = new PrefManager(getActivity());
            this.prefManager = prefManagerLocal;
            monthly = prefManagerLocal.getInterval();
            ToolbarController.configureToolbar(getActivity(), "history");
            if (this.accountJson != null) {
                this.titleTextView.setText("Account");
            }
            if (this.showMonthlyOnlyArgumentText.booleanValue()) {
                loadMonthlyBudgets();
                return;
            }
            switch (monthly) {
                case "MONTHLY":
                    loadMonthlyBudgets();
                    break;
                case "QUARTERLY":
                    loadQuarterlyBudgets();
                    break;
                case "HALF_YEARLY":
                    loadHalfYearlyBudgets();
                    break;
                case "YEARLY":
                    addActivityTabs();
                    break;
                case "ALL_TIME":
                    selectAllTimeTab();
                    break;
            }
            if (this.checkHistoryArgumentText.booleanValue()) {
                this.viewPager.setCurrentItem(this.selectedMonthPosition);
            }
            if (this.activitiesFlag.booleanValue()) {
                this.viewPager.setCurrentItem(this.initialTabPosition);
            }
            int bTabPosition = this.budgetTabPosition;
            if (bTabPosition != 0) {
                this.viewPager.setCurrentItem(bTabPosition);
            }
            if (this.checkPfmHistoryArgumentText.booleanValue()) {
                this.viewPager.setCurrentItem(this.tabPosition);
            }
            if (this.checkPfmAccountsArgumentText.booleanValue()) {
                int acTabPosition = this.accountTabPosition;
                if (acTabPosition != 0) {
                    this.viewPager.setCurrentItem(acTabPosition);
                }
            }
        } catch (Exception exception) {
        }
    }

    private void populateAllTimeTabs() {
        markTabsPending(this.textList.size());
        ActivitiesPagerAdapter activitiesPagerAdapter = new ActivitiesPagerAdapter(getChildFragmentManager(), "YEARLY", this.textList.size(), this.textList, this.accountJson, this.categoryJson, this.accountType);
        this.adapter = activitiesPagerAdapter;
        this.viewPager.setAdapter(activitiesPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutActivitiesTabLayout));
        selectMatchingMonthTab();
    }

    private void setViewPager(View viewInflate) {
        this.viewPager = (ViewPager) viewInflate.findViewById(R.id.view_pager);
        this.layoutActivitiesTabLayout = (TabLayout) viewInflate.findViewById(R.id.tab_layout_activities);
        this.intervalImageView = (ImageView) viewInflate.findViewById(R.id.iv_interval);
        this.relativeLayout = (RelativeLayout) getActivity().findViewById(R.id.toolbar);
        this.activitiesRelativeLayout = (RelativeLayout) getActivity().findViewById(R.id.legacy_toolbar_container);
        this.activitiesValue = Calendar.getInstance().get(1);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private void setupClickListeners() {
        this.intervalImageView.setOnClickListener(this);
    }

    public void selectAllTimeTab() {
        addMonthTabs(1, null);
        initializeActivitiesPager();
    }

    public void loadHalfYearlyBudgets() {
        this.budgetUtils.populateHalfYearlyBudgets(this.halfYearlyBudgetList);
        addMonthTabs(this.halfYearlyBudgetList.size(), null);
        populateHalfYearlyTabs();
    }

    public void loadMonthlyBudgets() {
        this.budgetUtils.populateMonthlyBudgets(this.monthlyBudgetList);
        addMonthTabs(this.monthlyBudgetList.size(), this.monthlyBudgetList);
        populateMonthlyTabs();
    }

    public void loadQuarterlyBudgets() {
        this.budgetUtils.populateQuarterlyBudgets(this.quarterlyBudgetList);
        addMonthTabs(this.quarterlyBudgetList.size(), null);
        populateQuarterlyTabs();
    }

    private int findMonthTabIndex() {
        int matchedIndex = 0;
        int index = 0;
        while (index < this.monthlyBudgetList.size()) {
            if (this.monthlyBudgetList.get(index).getText().contains(DateUtils.getMonthAbbreviation(Calendar.getInstance().get(2), "DEFAULT"))) {
                matchedIndex = index;
            }
            index++;
        }
        return matchedIndex;
    }

    private void selectMatchingMonthTab() {
        if (this.showMonthlyOnlyArgumentText.booleanValue()) {
            int monthlyMatchingIndex = findMonthTabIndex();
            this.adapter.selectPage(monthlyMatchingIndex);
            this.viewPager.setCurrentItem(monthlyMatchingIndex);
            return;
        }
        if (monthly.equals("YEARLY")) {
            this.viewPager.setCurrentItem(this.textList.indexOf(String.valueOf(Calendar.getInstance().get(1))));
            return;
        }
        if (monthly.equals("MONTHLY")) {
            int monthlyTabIndex = findMonthTabIndex();
            this.adapter.selectPage(monthlyTabIndex);
            this.viewPager.setCurrentItem(monthlyTabIndex);
            return;
        }
        if (monthly.equals("QUARTERLY")) {
            this.viewPager.setCurrentItem(2);
            return;
        }
        if (!monthly.equals("HALF_YEARLY")) {
            this.viewPager.setCurrentItem(this.selectedMonthPosition - 1);
            return;
        }
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(2) >= 5) {
            this.viewPager.setCurrentItem(1);
        } else {
            this.viewPager.setCurrentItem(0);
            this.viewPager.setCurrentItem(1);
        }
    }

    private void addMonthTabs(int addValue, List<MonthlyBudget> list) {
        for (int index = 0; index < addValue; index++) {
            TabLayout tabLayout = this.layoutActivitiesTabLayout;
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setCustomView(createViewFromValue(index, "DEFAULT", list));
            tabLayout.addTab(tab);
        }
        if (this.layoutActivitiesTabLayout.getTabCount() == 1) {
            TextView textView = (TextView) this.layoutActivitiesTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
            textView.setTextSize(16.0f);
            textView.setAlpha(1.0f);
        }
        this.layoutActivitiesTabLayout.setOnTabSelectedListener((TabLayout.BaseOnTabSelectedListener) new BaseOnTabSelectedListenerHandler());
    }

    public void addActivityTabs() {
        this.textList.add(String.valueOf(this.activitiesValue - 3));
        this.textList.add(String.valueOf(this.activitiesValue - 2));
        this.textList.add(String.valueOf(this.activitiesValue - 1));
        this.textList.add(String.valueOf(this.activitiesValue));
        this.textList.add(String.valueOf(this.activitiesValue + 1));
        addMonthTabs(this.textList.size(), null);
        populateAllTimeTabs();
    }

    public View createViewFromValue(int index, String defaultValue, List<MonthlyBudget> list) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_months, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_tab_text);
        textView.setTextColor(getActivity().getResources().getColor(R.color.white));
        textView.setAlpha(0.7f);
        if (!this.showMonthlyOnlyArgumentText.booleanValue()) {
            String activitiesText = monthly;
            switch (activitiesText) {
                case "HALF_YEARLY":
                    textView.setText(String.format("%s", this.halfYearlyBudgetList.get(index).getText()));
                    break;
                case "ALL_TIME":
                    textView.setText("ALL TIME");
                    break;
                case "YEARLY":
                    textView.setText(String.format("%s", this.textList.get(index)));
                    break;
                case "QUARTERLY":
                    textView.setText(String.format("%s", this.quarterlyBudgetList.get(index).getQuarterLabel()));
                    break;
                case "MONTHLY":
                    textView.setText(String.format("%s %s", list.get(index).getText(), String.valueOf(list.get(index).getValue())));
                    break;
            }
        } else {
            textView.setText(String.format("%s %s", list.get(index).getText(), String.valueOf(list.get(index).getValue())));
        }
        return viewInflate;
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.iv_interval) {
            return;
        }
        new IntervalDialog(this::handleIntervalSelected).show(getFragmentManager(), "");
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.categoryJson = getArguments().getString("category");
            this.selectedMonthPosition = getArguments().getInt("month1");
            this.tabPosition = getArguments().getInt("tab_position");
            this.initialTabPosition = getArguments().getInt("tabposition");
            this.accountTabPosition = getArguments().getInt("ac_tab_position");
            this.accountJson = getArguments().getString("account");
            this.transactionType = getArguments().getString("type");
            this.categoryId = getArguments().getString("category_id");
            this.accountType = getArguments().getString("account_type", "Cash");
            this.showMonthlyOnlyArgumentText = Boolean.valueOf(getArguments().getBoolean("showMonthlyOnly", false));
            this.checkHistoryArgumentText = Boolean.valueOf(getArguments().getBoolean("check_history", false));
            this.activitiesFlag = Boolean.valueOf(getArguments().getBoolean("check_history2", false));
            this.checkPfmHistoryArgumentText = Boolean.valueOf(getArguments().getBoolean("check_pfm_history", false));
            this.checkPfmAccountsArgumentText = Boolean.valueOf(getArguments().getBoolean("check_pfm_accounts", false));
            this.budgetTabPosition = getArguments().getInt("b_tab_position");
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_activities, viewGroup, false);
        this.activitiesView = viewInflate;
        this.budgetUtils = new BudgetUtils();
        setViewPager(viewInflate);
        setupClickListeners();
        this.monthlyBudgetList.clear();
        loadActivities();
        return this.activitiesView;
    }

    @Override
    public void onStop() {
        super.onStop();
        ToolbarController.configureToolbar(getActivity(), "history");
        activitiesMap.clear();
        map.clear();
        hashMap.clear();
    }
}
