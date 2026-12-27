package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.BudgetPagerAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import com.iamfaizankhalid.hysabkytab.ui.DialogAction;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.BudgetUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FragmentBudget extends BaseFragment implements View.OnClickListener {

    int budgetValue;
    private ViewPager viewPager;
    private TabLayout layoutBudgetTabLayout;
    private BudgetPagerAdapter adapter;
    private ImageView imageView;
    private BudgetUtils budgetUtils;
    private View budgetView;
    private int checkedRadioButtonId;
    private PrefManager prefManager;
    private Context context;
    String budgetInterval;
    String yearlyBudgetYear;
    String monthlyBudgetMonth;
    String monthlyBudgetYear;
    String selectedPosition;
    private int selectedYear = 0;
    private String monthly = "";
    private List<HalfYearlyBudget> halfYearlyBudgetList = new ArrayList<>();
    private List<QuarterlyBudget> quarterlyBudgetList = new ArrayList<>();
    private List<MonthlyBudget> monthlyBudgetList = new ArrayList<>();
    private List<String> textList = new ArrayList<>();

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
                if (FragmentBudget.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentBudget.this.getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
                }
                textView.setTextSize(15.0f);
                textView.setAlpha(0.7f);
            }, 250L);
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            FragmentBudget.this.viewPager.setCurrentItem(tab.getPosition(), false);
            FragmentBudget.this.budgetValue = tab.getPosition();
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_text);
            textView.postDelayed(() -> {
                if (FragmentBudget.this.getActivity() != null) {
                    textView.setTypeface(Typeface.createFromAsset(FragmentBudget.this.getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
                }
                textView.setTextSize(16.0f);
                textView.setAlpha(1.0f);
            }, 250L);
        }
    }

    private void applyIntervalSelection(RadioGroup radioGroup, MaterialDialog dialog) {
        FragmentBudget.this.layoutBudgetTabLayout.removeAllTabs();
        switch (radioGroup.getCheckedRadioButtonId()) {
            case R.id.rb_all_time:
                FragmentBudget.this.checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                FragmentBudget.this.monthly = "ALL_TIME";
                FragmentBudget.this.prefManager.setInterval(FragmentBudget.this.monthly);
                FragmentBudget.this.selectAllTimeBudgetTab();
                break;
            case R.id.rb_half_yearly:
                FragmentBudget.this.checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                FragmentBudget.this.halfYearlyBudgetList.clear();
                FragmentBudget.this.monthly = "HALF_YEARLY";
                FragmentBudget.this.prefManager.setInterval(FragmentBudget.this.monthly);
                FragmentBudget.this.loadHalfYearlyBudgetData();
                break;
            case R.id.rb_monthly:
                FragmentBudget.this.checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                FragmentBudget.this.monthlyBudgetList.clear();
                FragmentBudget.this.monthly = "MONTHLY";
                FragmentBudget.this.prefManager.setInterval(FragmentBudget.this.monthly);
                FragmentBudget.this.loadMonthlyBudgetData();
                break;
            case R.id.rb_quarterly:
                FragmentBudget.this.checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                FragmentBudget.this.monthly = "QUARTERLY";
                FragmentBudget.this.prefManager.setInterval(FragmentBudget.this.monthly);
                FragmentBudget.this.quarterlyBudgetList.clear();
                FragmentBudget.this.loadQuarterlyBudgetData();
                break;
            case R.id.rb_yearly:
                FragmentBudget.this.checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                FragmentBudget.this.textList.clear();
                FragmentBudget.this.monthly = "YEARLY";
                FragmentBudget.this.prefManager.setInterval(FragmentBudget.this.monthly);
                FragmentBudget.this.populateMonthBudgetTabs();
                break;
        }
        dialog.dismiss();
    }

    private void showIntervalSelectionDialog() {
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
        materialDialogBuilder.setTitle("Select Interval");
        materialDialogBuilder.setLayoutRes(R.layout.dialog_filter_timespan, true);
        materialDialogBuilder.setPositiveText("OK");
        materialDialogBuilder.setNegativeText("CANCEL");
        MaterialDialog materialDialogU = materialDialogBuilder.getMaterialDialog();
        RadioGroup radioGroup = (RadioGroup) materialDialogU.findViewById(R.id.rg_time_interval);
        int intervalValue = this.checkedRadioButtonId;
        if (intervalValue != 0) {
            ((RadioButton) radioGroup.findViewById(intervalValue)).setChecked(true);
        }
        materialDialogU.createButtonFromDialogAction(DialogAction.POSITIVE).setOnClickListener(clickedView -> applyIntervalSelection(radioGroup, materialDialogU));
    }

    private void setupBudgetPager() {
        BudgetPagerAdapter budgetPagerAdapter = new BudgetPagerAdapter(getChildFragmentManager(), "ALL_TIME", 1);
        this.adapter = budgetPagerAdapter;
        this.viewPager.setAdapter(budgetPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutBudgetTabLayout));
        selectMatchingBudgetMonth();
    }

    private void refreshHalfYearlyBudgetTabs() {
        BudgetPagerAdapter budgetPagerAdapterLocal = this.adapter;
        if (budgetPagerAdapterLocal != null) {
            budgetPagerAdapterLocal.refreshBudgetPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<HalfYearlyBudget> list = this.halfYearlyBudgetList;
        BudgetPagerAdapter budgetPagerAdapter = new BudgetPagerAdapter(childFragmentManager, "HALF_YEARLY", list, list.size());
        this.adapter = budgetPagerAdapter;
        this.viewPager.setAdapter(budgetPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutBudgetTabLayout));
        selectMatchingBudgetMonth();
    }

    private void refreshMonthlyBudgetTabs() {
        BudgetPagerAdapter budgetPagerAdapterLocal = this.adapter;
        if (budgetPagerAdapterLocal != null) {
            budgetPagerAdapterLocal.refreshBudgetPages();
        }
        BudgetPagerAdapter budgetPagerAdapter = new BudgetPagerAdapter(getChildFragmentManager(), this.monthlyBudgetList.size(), "MONTHLY", this.monthlyBudgetList, this.selectedPosition);
        this.adapter = budgetPagerAdapter;
        this.viewPager.setAdapter(budgetPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutBudgetTabLayout));
        selectMatchingBudgetMonth();
    }

    private void refreshQuarterlyBudgetTabs() {
        BudgetPagerAdapter budgetPagerAdapterLocal = this.adapter;
        if (budgetPagerAdapterLocal != null) {
            budgetPagerAdapterLocal.refreshBudgetPages();
        }
        FragmentManager childFragmentManager = getChildFragmentManager();
        List<QuarterlyBudget> list = this.quarterlyBudgetList;
        BudgetPagerAdapter budgetPagerAdapter = new BudgetPagerAdapter(childFragmentManager, list, list.size(), "QUARTERLY");
        this.adapter = budgetPagerAdapter;
        this.viewPager.setAdapter(budgetPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutBudgetTabLayout));
        selectMatchingBudgetMonth();
    }

    private void initializeBudgetScreen() {
        this.context = getActivity();
        this.prefManager = new PrefManager(getActivity());
        ToolbarController.configureToolbar(getActivity(), "budget");
        this.monthly = this.prefManager.getInterval();
        loadMonthlyBudgetData();
    }

    private void initBudgetUtils() {
        this.budgetUtils = new BudgetUtils();
        Calendar.getInstance().get(2);
    }

    private void refreshMonthBudgetTabs() {
        BudgetPagerAdapter budgetPagerAdapterLocal = this.adapter;
        if (budgetPagerAdapterLocal != null) {
            budgetPagerAdapterLocal.refreshBudgetPages();
        }
        BudgetPagerAdapter budgetPagerAdapter = new BudgetPagerAdapter(getChildFragmentManager(), "YEARLY", this.textList.size(), this.textList);
        this.adapter = budgetPagerAdapter;
        this.viewPager.setAdapter(budgetPagerAdapter);
        this.viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(this.layoutBudgetTabLayout));
        selectMatchingBudgetMonth();
    }

    private void setViewPager(View pagerView) {
        this.viewPager = (ViewPager) pagerView.findViewById(R.id.view_pager);
        this.layoutBudgetTabLayout = (TabLayout) pagerView.findViewById(R.id.tab_layout_budget);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.selectedYear = Calendar.getInstance().get(1);
    }

    public void selectAllTimeBudgetTab() {
        addMonthTabs(1, null);
        setupBudgetPager();
    }

    public void loadHalfYearlyBudgetData() {
        this.budgetUtils.populateHalfYearlyBudgets(this.halfYearlyBudgetList);
        addMonthTabs(this.halfYearlyBudgetList.size(), null);
        refreshHalfYearlyBudgetTabs();
    }

    public void loadMonthlyBudgetData() {
        this.budgetUtils.populateMonthlyBudgets(this.monthlyBudgetList);
        addMonthTabs(this.monthlyBudgetList.size(), this.monthlyBudgetList);
        refreshMonthlyBudgetTabs();
    }

    public void loadQuarterlyBudgetData() {
        this.budgetUtils.populateQuarterlyBudgets(this.quarterlyBudgetList);
        addMonthTabs(this.quarterlyBudgetList.size(), null);
        refreshQuarterlyBudgetTabs();
    }

    private void selectMatchingBudgetMonth() {
        int monthIndex = 0;
        if (!this.monthly.equals("MONTHLY")) {
            int matchedMonthIndex = 0;
            while (monthIndex < this.monthlyBudgetList.size()) {
                if (this.monthlyBudgetList.get(monthIndex).getText().contains(DateUtils.getMonthAbbreviation(Calendar.getInstance().get(2), "DEFAULT"))) {
                    matchedMonthIndex = monthIndex;
                }
                monthIndex++;
            }
            this.viewPager.setCurrentItem(matchedMonthIndex);
            return;
        }
        String budgetText = this.selectedPosition;
        if (budgetText != null) {
            this.viewPager.setCurrentItem(Integer.parseInt(budgetText));
            return;
        }
        int matchedMonthIndex = 0;
        while (monthIndex < this.monthlyBudgetList.size()) {
            if (this.monthlyBudgetList.get(monthIndex).getText().contains(DateUtils.getMonthAbbreviation(Calendar.getInstance().get(2), "DEFAULT"))) {
                matchedMonthIndex = monthIndex;
            }
            monthIndex++;
        }
        this.viewPager.setCurrentItem(matchedMonthIndex);
    }

    private void addMonthTabs(int addValue, List<MonthlyBudget> list) {
        for (int index = 0; index < addValue; index++) {
            TabLayout tabLayout = this.layoutBudgetTabLayout;
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setCustomView(createViewFromValue(index, list));
            tabLayout.addTab(tab);
        }
        if (this.layoutBudgetTabLayout.getTabCount() == 1) {
            TextView textView = (TextView) this.layoutBudgetTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_text);
            textView.setTypeface(Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Bold.ttf"));
            textView.setTextSize(16.0f);
            textView.setAlpha(1.0f);
        }
        this.layoutBudgetTabLayout.setOnTabSelectedListener((TabLayout.BaseOnTabSelectedListener) new BaseOnTabSelectedListenerHandler());
    }

    public void populateMonthBudgetTabs() {
        this.textList.add(String.valueOf(this.selectedYear - 1));
        this.textList.add(String.valueOf(this.selectedYear));
        this.textList.add(String.valueOf(this.selectedYear + 1));
        addMonthTabs(this.textList.size(), null);
        refreshMonthBudgetTabs();
    }

    private void showBudgetOverflowMenu() {
        try {
            PopupMenu popupMenu = new PopupMenu(this.context, this.imageView);
            popupMenu.getMenuInflater().inflate(R.menu.menu_activity, popupMenu.getMenu());
            Menu menuA = popupMenu.getMenu();
            MenuItem menuItemFindItem = menuA.findItem(R.id.share);
            menuItemFindItem.setTitle("Set Budget");
            ViewUtils.applyTypefaceToMenuItem(menuItemFindItem, Typeface.createFromAsset(getActivity().getAssets(), "fonts/Montserrat-Regular.ttf"));
            menuA.findItem(R.id.filter).setVisible(false);
            popupMenu.show();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public View createViewFromValue(int index, List<MonthlyBudget> list) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_months, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_tab_text);
        textView.setTextColor(getActivity().getResources().getColor(R.color.white));
        textView.setAlpha(0.7f);
        textView.setText(String.format("%s %s", list.get(index).getText(), String.valueOf(list.get(index).getValue())));
        return viewInflate;
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.icon_right) {
            showBudgetOverflowMenu();
        } else {
            if (id != R.id.tv_year) {
                return;
            }
            showIntervalSelectionDialog();
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.budgetInterval = getArguments().getString("budgetInterval");
            this.yearlyBudgetYear = getArguments().getString("yearlyBudgetYear");
            this.monthlyBudgetMonth = getArguments().getString("monthlyBudgetMonth");
            this.monthlyBudgetYear = getArguments().getString("monthlyBudgetYear");
            this.selectedPosition = getArguments().getString("position");
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.budgetView = layoutInflater.inflate(R.layout.fragment_budget, viewGroup, false);
        initBudgetUtils();
        setViewPager(this.budgetView);
        initializeBudgetScreen();
        return this.budgetView;
    }


    @Override
    public void onResume() {
        super.onResume();
        ToolbarController.configureToolbar(getActivity(), "budget");
    }
}
