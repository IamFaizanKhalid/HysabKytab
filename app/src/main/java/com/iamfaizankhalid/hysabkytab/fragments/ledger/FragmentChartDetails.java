package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ChartDetailLegendsAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.ChartLegendsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.chart.ChartViewModel;
import com.iamfaizankhalid.hysabkytab.chart.CircleChartView;
import com.iamfaizankhalid.hysabkytab.components.CustomScrollView;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.DashboardQueryUtils;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.listeners.PieChartHighlightListener;
import com.iamfaizankhalid.hysabkytab.models.PieChartDataModel;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FragmentChartDetails extends BaseFragment implements View.OnClickListener, CustomScrollView.Callback, AccountSelectionListener, PieChartHighlightListener {
    private double chartAmount;
    private LinearLayout linearLayout;
    private ImageView imageView;
    private CircleChartView circleChartView;
    private RecyclerView recyclerView;
    private ImageView noIncomeImageView;
    private LinearLayout incomeChartLinearLayout;
    private double chartDetailsAmount;
    private List<Hkb_category> categoryList;
    private List<Float> amountList;
    private ChartDetailLegendsAdapter adapter;
    private HorizontalBarChart horizontalBarChart;
    private RecyclerView legendsExpenseRecyclerView;
    private TextView textView;
    private TextView incomeTextView;
    private TextView expenseTextView;
    private int[] chartValueArray;
    private TextView incomTextView;
    private TextView expensTextView;
    private CardView cardView;
    private CardView viewIncomeBreakdownCardView;
    private View indicatorView;
    private int chartValue;
    private TabLayout layoutTabLayout;
    private TextView incomeDetailTextView;
    private TextView expenseDetailTextView;

    private View chartView;
    private FragmentActivities fragmentActivities;
    private LinearLayout placeholderActivityLinearLayout;
    private LinearLayout chartLinearLayout;
    private ImageView rightImageView;
    private TextView chartTextView;
    private RelativeLayout relativeLayout;
    private PrefManager prefManager;
    private CircleChartView pieChartView;
    private RecyclerView chartRecyclerView;
    private ChartDetailLegendsAdapter chartDetailLegendsAdapter;
    private List<Hkb_category> chartCategoryList;
    private int selectedPosition = 0;
    private List<Hkb_category> chartDetailsCategoryList = new ArrayList<>();
    private String budgetInterval = "";
    private String yearlyMonth = "";
    private String monthlyMonth = "";
    private String monthlyYear = "";
    private String halfYearlyRange = "";
    private String halfYearlyYear = "";
    private String quarterlyRange = "";
    private String quarterlyYear = "";
    private List<Float> chartAmountList = new ArrayList<>();
    private List<Float> chartDetailsAmountList = new ArrayList<>();
    private List<PieEntry> chartPieEntryList = new ArrayList<>();


    class BaseOnTabSelectedListenerHandler implements TabLayout.BaseOnTabSelectedListener {


        BaseOnTabSelectedListenerHandler() {
        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {
        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            if (tab.getPosition() != 1) {
                if (tab.getPosition() == 0) {
                    new Handler().post(() -> {
                        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentChartDetails.this.indicatorView.getLayoutParams();
                        layoutParams.rightMargin = FragmentChartDetails.this.chartValue;
                        FragmentChartDetails.this.indicatorView.setLayoutParams(layoutParams);
                    });
                }
            } else {
                FragmentChartDetails host = FragmentChartDetails.this;
                host.chartValue = host.layoutTabLayout.getWidth() / FragmentChartDetails.this.layoutTabLayout.getTabCount();
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentChartDetails.this.indicatorView.getLayoutParams();
                layoutParams.leftMargin = FragmentChartDetails.this.chartValue;
                FragmentChartDetails.this.indicatorView.setLayoutParams(layoutParams);
            }
        }
    }

    class ChartValueLabelFormatter extends com.github.mikephil.charting.formatter.ValueFormatter {
        ChartValueLabelFormatter(FragmentChartDetails fragmentChartDetails) {
        }

        @Override
        public String getFormattedValue(float chartValueLabelFormatterAmount, Entry entry, int chartValueLabelFormatterValue, com.github.mikephil.charting.utils.ViewPortHandler viewPortHandler) {
            if (chartValueLabelFormatterAmount <= 0.0f) {
                return "";
            }
            return Float.toString(chartValueLabelFormatterAmount);
        }
    }

    class CategoryAxisLabelFormatter extends com.github.mikephil.charting.formatter.ValueFormatter {

        final ArrayList<String> list;

        CategoryAxisLabelFormatter(FragmentChartDetails fragmentChartDetails, ArrayList<String> arrayList) {
            this.list = arrayList;
        }

        @Override
        public String getFormattedValue(float categoryAxisLabelFormatterAmount, com.github.mikephil.charting.components.AxisBase axisBase) {
            return this.list.get((int) categoryAxisLabelFormatterAmount);
        }
    }



    private class LoadChartDataTask extends AsyncTask<String, Void, ArrayList<ChartViewModel>> {


        private LoadChartDataTask() {
        }

        @Override

        public ArrayList<ChartViewModel> doInBackground(String... unusedParams) {
            return FragmentChartDetails.this.getTextList("1");
        }

        @Override

        public void onPostExecute(ArrayList<ChartViewModel> arrayList) {
            super.onPostExecute(arrayList);
            if (FragmentChartDetails.this.chartView != null) {
                FragmentChartDetails.this.displayCategoryBalances();
                if (arrayList.size() > 0) {
                    FragmentChartDetails.this.pieChartView.setChartData(arrayList, FragmentChartDetails.this.chartCategoryList);
                    FragmentChartDetails.this.pieChartView.startChartAnimationOnce();
                    FragmentChartDetails.this.pieChartView.setStartAnimationOnLoad(true);
                }
                FragmentChartDetails.this.chartTextView.setText("Expense: " + FormatUtils.formatAmount(FragmentChartDetails.this.chartAmount, FragmentChartDetails.this.prefManager.getFormatLimit().intValue(), true));
                if (FragmentChartDetails.this.chartAmount == 0.0d) {
                    FragmentChartDetails.this.placeholderActivityLinearLayout.setVisibility(View.VISIBLE);
                    FragmentChartDetails.this.imageView.setVisibility(View.VISIBLE);
                    FragmentChartDetails.this.chartRecyclerView.setVisibility(View.GONE);
                    FragmentChartDetails.this.linearLayout.setVisibility(View.GONE);
                }
            }
        }
    }

    private class ChartDataLoaderTask extends AsyncTask<String, Void, ArrayList<ChartViewModel>> {


        private ChartDataLoaderTask() {
        }

        @Override

        public ArrayList<ChartViewModel> doInBackground(String... chartDataLoaderTaskTextArray) {
            return FragmentChartDetails.this.queryChartViewModels("0");
        }

        @Override

        public void onPostExecute(ArrayList<ChartViewModel> arrayList) {
            super.onPostExecute(arrayList);
            if (FragmentChartDetails.this.chartView != null) {
                FragmentChartDetails.this.displayCategoryLegends();
                if (arrayList.size() > 0) {
                    FragmentChartDetails.this.circleChartView.setChartData(arrayList, FragmentChartDetails.this.categoryList);
                    FragmentChartDetails.this.circleChartView.startChartAnimationOnce();
                    FragmentChartDetails.this.circleChartView.setStartAnimationOnLoad(true);
                }
                FragmentChartDetails.this.displayChartEntries();
                FragmentChartDetails.this.textView.setText("Income: " + FormatUtils.formatAmount(FragmentChartDetails.this.chartDetailsAmount, FragmentChartDetails.this.prefManager.getFormatLimit().intValue(), true));
                if (FragmentChartDetails.this.chartDetailsAmount == 0.0d) {
                    FragmentChartDetails.this.noIncomeImageView.setVisibility(View.VISIBLE);
                    FragmentChartDetails.this.chartLinearLayout.setVisibility(View.VISIBLE);
                    FragmentChartDetails.this.recyclerView.setVisibility(View.GONE);
                    FragmentChartDetails.this.incomeChartLinearLayout.setVisibility(View.GONE);
                }
            }
        }
    }

    private void initChartDetails() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void bindViews(View linearView) {
        this.placeholderActivityLinearLayout = (LinearLayout) linearView.findViewById(R.id.ll_placeholder_activity);
        this.chartLinearLayout = (LinearLayout) linearView.findViewById(R.id.income_placeholder_container);
        this.chartTextView = (TextView) linearView.findViewById(R.id.tv_expense);
        this.relativeLayout = (RelativeLayout) getActivity().findViewById(R.id.ll_no_budget);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.imageView = (ImageView) linearView.findViewById(R.id.tv_no_activity_charts);
        this.pieChartView = (CircleChartView) linearView.findViewById(R.id.pie_chart);
        this.chartRecyclerView = (RecyclerView) linearView.findViewById(R.id.chart_category_recycler);
        this.linearLayout = (LinearLayout) linearView.findViewById(R.id.rl_chart);
        this.circleChartView = (CircleChartView) linearView.findViewById(R.id.pie_chart_income);
        this.recyclerView = (RecyclerView) linearView.findViewById(R.id.recycler_view_income);
        this.noIncomeImageView = (ImageView) linearView.findViewById(R.id.tv_no_income);
        this.incomeChartLinearLayout = (LinearLayout) linearView.findViewById(R.id.rl_income_chart);
        this.horizontalBarChart = (HorizontalBarChart) linearView.findViewById(R.id.bar_chart);
        this.legendsExpenseRecyclerView = (RecyclerView) linearView.findViewById(R.id.rv_legends_expense);
        this.textView = (TextView) linearView.findViewById(R.id.tv_income);
        this.incomeTextView = (TextView) linearView.findViewById(R.id.btn_income);
        this.expenseTextView = (TextView) linearView.findViewById(R.id.btn_expense);
        this.cardView = (CardView) linearView.findViewById(R.id.card_view_pie_chart);
        this.viewIncomeBreakdownCardView = (CardView) linearView.findViewById(R.id.card_view_income_breakdown);
        this.layoutTabLayout = (TabLayout) this.chartView.findViewById(R.id.tab_layout);
        this.indicatorView = this.chartView.findViewById(R.id.indicator);
        this.incomeDetailTextView = (TextView) linearView.findViewById(R.id.tv_income_detail);
        this.expenseDetailTextView = (TextView) linearView.findViewById(R.id.tv_expense_detail);
        this.incomTextView = (TextView) linearView.findViewById(R.id.btn_incom);
        this.expensTextView = (TextView) linearView.findViewById(R.id.btn_expens);
    }

    private void setupClickListeners() {
        this.rightImageView.setOnClickListener(this);
        this.expenseTextView.setOnClickListener(this);
        this.incomeTextView.setOnClickListener(this);
        this.expenseDetailTextView.setOnClickListener(this);
        this.incomeDetailTextView.setOnClickListener(this);
        this.incomTextView.setOnClickListener(this);
        this.expensTextView.setOnClickListener(this);
    }

    public void displayChartEntries() {
        ArrayList<BarEntry> arrayList = new ArrayList<>();
        arrayList.add(new BarEntry(2.0f, (float) Math.abs(this.chartAmount), "In"));
        arrayList.add(new BarEntry(1.0f, (float) Math.abs(this.chartDetailsAmount), "Out"));
        com.github.mikephil.charting.data.BarDataSet barDataSet = new com.github.mikephil.charting.data.BarDataSet(arrayList, "Calls");
        ArrayList<String> list = new ArrayList<>();
        list.add("");
        list.add("In");
        list.add("Out");
        barDataSet.setColors(Color.parseColor("#FF8282"), Color.parseColor("#9FE8D7"));
        com.github.mikephil.charting.data.BarData barData = new com.github.mikephil.charting.data.BarData(barDataSet);
        barData.setValueFormatter(new ChartValueLabelFormatter(this));
        barData.setBarWidth(0.2f);
        this.horizontalBarChart.setData(barData);
        this.horizontalBarChart.getDescription().setEnabled(false);
        this.horizontalBarChart.setDrawValueAboveBar(true);
        this.horizontalBarChart.getLegend().setEnabled(false);
        this.horizontalBarChart.getXAxis().setDrawGridLines(false);
        this.horizontalBarChart.getAxisLeft().setDrawGridLines(false);
        this.horizontalBarChart.getAxisRight().setDrawGridLines(false);
        this.horizontalBarChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        this.horizontalBarChart.getXAxis().setValueFormatter(new CategoryAxisLabelFormatter(this, list));
        this.horizontalBarChart.getXAxis().setLabelCount(2);
        this.horizontalBarChart.getAxisRight().setDrawLabels(false);
        this.horizontalBarChart.getAxisLeft().setLabelCount(4);
        this.horizontalBarChart.setDrawGridBackground(false);
        this.horizontalBarChart.notifyDataSetChanged();
        this.horizontalBarChart.invalidate();
        this.horizontalBarChart.getAxisLeft().setAxisMinimum(0.0f);
        this.horizontalBarChart.setPinchZoom(false);
        this.horizontalBarChart.setDoubleTapToZoomEnabled(false);
        this.horizontalBarChart.setScaleEnabled(false);
        this.horizontalBarChart.setTouchEnabled(false);
        ArrayList<Hkb_category> arrayListCategoryList = new ArrayList<>();
        Hkb_category hkb_category = new Hkb_category();
        hkb_category.setTitile("Expense");
        hkb_category.setBalance_amount(this.chartAmount);
        arrayListCategoryList.add(hkb_category);
        Hkb_category category = new Hkb_category();
        category.setTitile("Income");
        category.setBalance_amount(this.chartDetailsAmount);
        arrayListCategoryList.add(category);
        showChartLegendEntries(arrayListCategoryList);
    }

    public void displayCategoryBalances() {
        Collections.sort(this.chartCategoryList, (hkb_category, secondItem) -> Float.valueOf(Math.abs((float) secondItem.getBalance_amount())).compareTo(Float.valueOf(Math.abs((float) hkb_category.getBalance_amount()))));
        this.chartRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 1));
        this.chartRecyclerView.setNestedScrollingEnabled(true);
        this.chartDetailLegendsAdapter = new ChartDetailLegendsAdapter(getActivity(), this.chartCategoryList, this.selectedPosition, this.chartAmountList, this, this.monthlyMonth, this.monthlyYear, this.quarterlyYear, this.quarterlyRange, this.budgetInterval, this.yearlyMonth, this.halfYearlyYear, this.halfYearlyRange, this.chartValueArray);
        this.chartRecyclerView.setNestedScrollingEnabled(false);
        this.chartRecyclerView.setAdapter(this.chartDetailLegendsAdapter);
    }

    public void displayCategoryLegends() {
        Collections.sort(this.categoryList, (hkb_category, secondItem) -> Float.valueOf((float) secondItem.getBalance_amount()).compareTo(Float.valueOf((float) hkb_category.getBalance_amount())));
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setNestedScrollingEnabled(true);
        this.adapter = new ChartDetailLegendsAdapter(getActivity(), this.categoryList, this.selectedPosition, this.amountList, this, this.monthlyMonth, this.monthlyYear, this.quarterlyYear, this.quarterlyRange, this.budgetInterval, this.yearlyMonth, this.halfYearlyYear, this.halfYearlyRange, this.chartValueArray);
        this.recyclerView.setNestedScrollingEnabled(false);
        this.recyclerView.setAdapter(this.adapter);
    }

    private void showChartLegendEntries(ArrayList<Hkb_category> arrayList) {
        Collections.sort(arrayList, (hkb_category, secondItem) -> Float.valueOf(Math.abs((float) secondItem.getBalance_amount())).compareTo(Float.valueOf(Math.abs((float) hkb_category.getBalance_amount()))));
        ChartLegendsAdapter chartLegendsAdapter = new ChartLegendsAdapter(getActivity(), arrayList, this.chartDetailsAmountList, com.github.mikephil.charting.utils.ColorTemplate.COLORFUL_COLORS, new ArrayList<>());
        this.legendsExpenseRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.legendsExpenseRecyclerView.setAdapter(chartLegendsAdapter);
    }

    @Override
    public void onAccountSelected(String chartDetailsText, String chartDetailsValue, int accountValue) {
    }

    protected ArrayList<ChartViewModel> getTextList(String chartDetailsText) {
        double chartDetailsValue = DashboardQueryUtils.calculateText(chartDetailsText, this.budgetInterval, this.yearlyMonth, this.monthlyMonth, this.monthlyYear, this.halfYearlyRange, this.halfYearlyYear, this.quarterlyRange, this.quarterlyYear);
        this.chartAmount = chartDetailsValue;
        if (chartDetailsValue != 0.0d) {
            PieChartDataModel pieChartDataModel = DashboardQueryUtils.createPieChartDataModelFromText(chartDetailsText, chartDetailsValue, this.budgetInterval, this.yearlyMonth, this.monthlyMonth, this.monthlyYear, this.halfYearlyRange, this.halfYearlyYear, this.quarterlyRange, this.quarterlyYear);
            this.chartPieEntryList = pieChartDataModel.getPieEntryList();
            this.chartCategoryList = pieChartDataModel.getCategoryList();
            this.chartAmountList = pieChartDataModel.getAmountList();
        } else {
            this.chartPieEntryList = new ArrayList<>();
            this.chartCategoryList = new ArrayList<>();
            this.chartAmountList = new ArrayList<>();
        }
        return buildChartViewModels(this.chartCategoryList);
    }

    protected ArrayList<ChartViewModel> queryChartViewModels(String chartDetailsText) {
        double chartDetailsValue = DashboardQueryUtils.calculateText(chartDetailsText, this.budgetInterval, this.yearlyMonth, this.monthlyMonth, this.monthlyYear, this.halfYearlyRange, this.halfYearlyYear, this.quarterlyRange, this.quarterlyYear);
        this.chartDetailsAmount = chartDetailsValue;
        if (chartDetailsValue != 0.0d) {
            PieChartDataModel pieChartDataModel = DashboardQueryUtils.createPieChartDataModelFromText(chartDetailsText, chartDetailsValue, this.budgetInterval, this.yearlyMonth, this.monthlyMonth, this.monthlyYear, this.halfYearlyRange, this.halfYearlyYear, this.quarterlyRange, this.quarterlyYear);
            this.categoryList = pieChartDataModel.getCategoryList();
            this.amountList = pieChartDataModel.getAmountList();
        } else {
            this.categoryList = new ArrayList<>();
            this.amountList = new ArrayList<>();
        }
        return buildChartViewModels(this.categoryList);
    }

    private ArrayList<ChartViewModel> buildChartViewModels(List<Hkb_category> categories) {
        ArrayList<ChartViewModel> arrayList = new ArrayList<>();
        for (int index = 0; index < categories.size(); index++) {
            try {
                arrayList.add(new ChartViewModel("testing", (float) Math.abs(categories.get(index).getBalance_amount()), BitmapFactory.decodeResource(getResources(), Utils.hasDrawable(categories.get(index).getBox_icon(), BaseActivity.getAppContext()))));
            } catch (Exception unused) {
            }
        }
        return arrayList;
    }

    @Override
    public void onCustomScrollChanged(CustomScrollView customScrollView, int scrollX, int chartDetailsValue, int scrollY, int oldScrollX) {
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_expens:
                this.cardView.setVisibility(View.GONE);
                this.viewIncomeBreakdownCardView.setVisibility(View.VISIBLE);
                ViewUtils.tintTextViewBackground(this.expensTextView, ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                ViewUtils.tintTextViewBackground(this.incomTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.expensTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.white));
                this.incomTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                this.prefManager.setAllTime("income");
                break;
            case R.id.btn_incom:
                this.cardView.setVisibility(View.VISIBLE);
                this.viewIncomeBreakdownCardView.setVisibility(View.GONE);
                ViewUtils.tintTextViewBackground(this.expensTextView, ContextCompat.getColor(getActivity(), R.color.white));
                ViewUtils.tintTextViewBackground(this.incomTextView, ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                this.expensTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                this.incomTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.white));
                this.prefManager.setAllTime("expense");
                break;
            case R.id.tv_expense_detail:
                this.fragmentActivities = new FragmentActivities();
                Bundle clickBundle = new Bundle();
                clickBundle.putString("type", "2");
                clickBundle.putInt("tabposition", this.selectedPosition);
                clickBundle.putBoolean("check_history2", true);
                this.fragmentActivities.setArguments(clickBundle);
                BaseActivity.pushFragment(this.fragmentActivities);
                break;
            case R.id.tv_income_detail:
                this.fragmentActivities = new FragmentActivities();
                Bundle chartDetailsBundle = new Bundle();
                chartDetailsBundle.putString("type", "1");
                chartDetailsBundle.putInt("tabposition", this.selectedPosition);
                chartDetailsBundle.putBoolean("check_history2", true);
                this.fragmentActivities.setArguments(chartDetailsBundle);
                BaseActivity.pushFragment(this.fragmentActivities);
                break;
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            this.selectedPosition = getArguments().getInt("position");
            this.budgetInterval = getArguments().getString("budget_interval");
            this.yearlyMonth = getArguments().getString("YEARLY_MONTH");
            this.monthlyMonth = getArguments().getString("MONTHLY_MONTH");
            this.monthlyYear = getArguments().getString("MONTHLY_YEAR");
            this.halfYearlyRange = getArguments().getString("HALF_YEARLY_RANGE");
            this.halfYearlyYear = getArguments().getString("HALF_YEARLY_YEAR");
            this.quarterlyRange = getArguments().getString("QUARTERLY_RANGE");
            this.quarterlyYear = getArguments().getString("QUARTERLY_YEAR");
        } catch (Exception unused) {
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View chartDetailsView = this.chartView;
        try {
            if (chartDetailsView == null) {
                this.chartView = layoutInflater.inflate(R.layout.fragment_chart_details, viewGroup, false);
                try {
                    this.chartPieEntryList.clear();
                    initChartDetails();
                    bindViews(this.chartView);
                    setupClickListeners();
                    this.chartValueArray = getResources().getIntArray(R.array.mdcolor_700);
                    new LoadChartDataTask().execute("Load Pie Chart");
                    this.prefManager.setAllTime("expense");
                    new ChartDataLoaderTask().execute(new String[0]);
                } catch (Exception unused) {
                }
                TabLayout tabLayout = this.layoutTabLayout;
                TabLayout.Tab tab = tabLayout.newTab();
                tab.setText("Expenese");
                tabLayout.addTab(tab);
                TabLayout chartDetailsTabLayout = this.layoutTabLayout;
                TabLayout.Tab zTab = chartDetailsTabLayout.newTab();
                zTab.setText("Income");
                chartDetailsTabLayout.addTab(zTab);
                this.layoutTabLayout.post(() -> {
                    FragmentChartDetails.this.chartValue = FragmentChartDetails.this.layoutTabLayout.getWidth() / FragmentChartDetails.this.layoutTabLayout.getTabCount();
                    FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentChartDetails.this.indicatorView.getLayoutParams();
                    layoutParams.width = FragmentChartDetails.this.chartValue;
                    FragmentChartDetails.this.indicatorView.setLayoutParams(layoutParams);
                    ViewUtils.applyTabTypeface(FragmentChartDetails.this.layoutTabLayout);
                });
                this.layoutTabLayout.addOnTabSelectedListener(new BaseOnTabSelectedListenerHandler());
            } else {
                ((ViewGroup) chartDetailsView.getParent()).removeView(this.chartView);
            }
        } catch (Exception unusedException) {
        }
        return this.chartView;
    }

    @Override
    public void onStop() {
        super.onStop();
        if (this.chartDetailsCategoryList.isEmpty()) {
            this.relativeLayout.setVisibility(View.GONE);
        }
    }
}
