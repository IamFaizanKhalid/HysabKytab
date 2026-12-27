package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.orm.SugarDb;
import com.orm.SugarRecord;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FragmentCategoryExpenseDetail extends BaseFragment implements ActivityLongPressListener {
    private TextView balanceTextView;
    private long categoryValue;
    private TextView intervalTextView;
    TextView avgExpenseTextView;
    private int categoryExpenseDetailValue;
    ScrollView scrollView;

    private BarChart barChart;
    private TabLayout tabLayout;
    private TextView transactionCountTextView;
    private long categoryId;
    private TextView categoryTitleTextView;
    private RelativeLayout relativeLayout;
    private ImageView imageView;
    private TextView biggestTransactionAmountTextView;
    private PrefManager prefManager;
    private TextView busiestDayAmountTextView;
    private TextView balanceAmountTextView;
    private Calendar calendar;
    private String budgetInterval = "";
    private String yearlyBudgetYear = "";
    private String monthlyBudgetMonth = "";
    private String monthlyBudgetYear = "";
    private String halfYearlyRange = "";
    private String halfYearlyYear = "";
    private String quarterlyBudgetRange = "";
    private String quarterlyBudgetYear = "";
    private TextView avgExpenseAmountTextView;


    class ExpenseAxisValueFormatter extends com.github.mikephil.charting.formatter.ValueFormatter {
        ExpenseAxisValueFormatter() {
        }

        @Override
        public String getFormattedValue(float expenseAxisValueFormatterAmount, com.github.mikephil.charting.components.AxisBase axisBase) {
            if (FragmentCategoryExpenseDetail.this.budgetInterval.equals("YEARLY")) {
                return DateUtils.getMonthAbbreviation(((int) expenseAxisValueFormatterAmount) - 1, "DEFAULT") + FragmentCategoryExpenseDetail.this.yearlyBudgetYear.substring(2, 4);
            }
            if (FragmentCategoryExpenseDetail.this.budgetInterval.equals("HALF_YEARLY")) {
                return DateUtils.getMonthAbbreviation(((int) expenseAxisValueFormatterAmount) - 1, "DEFAULT") + FragmentCategoryExpenseDetail.this.halfYearlyYear.substring(2, 4);
            }
            if (!FragmentCategoryExpenseDetail.this.budgetInterval.equals("QUARTERLY")) {
                return String.valueOf(new DecimalFormat("####").format(expenseAxisValueFormatterAmount));
            }
            return DateUtils.getMonthAbbreviation(((int) expenseAxisValueFormatterAmount) - 1, "DEFAULT") + FragmentCategoryExpenseDetail.this.quarterlyBudgetYear.substring(2, 4);
        }
    }

    private void getCatId() {
        if (getArguments() != null) {
            this.categoryId = getArguments().getLong("cat_id");
            int monthValue = getArguments().getInt("monthvalue");
            this.categoryExpenseDetailValue = monthValue;
            this.budgetInterval = getArguments().getString("budget_interval");
            this.monthlyBudgetMonth = getArguments().getString("monthlyBudgetMonth");
            this.monthlyBudgetYear = getArguments().getString("monthlyBudgetYear");
            this.yearlyBudgetYear = getArguments().getString("yearlyBudgetYear");
            this.halfYearlyRange = getArguments().getString("halfYearlyRange");
            this.halfYearlyYear = getArguments().getString("halfYearlyYear");
            this.quarterlyBudgetRange = getArguments().getString("quarterlyBudgetRange");
            this.quarterlyBudgetYear = getArguments().getString("quarterlyBudgetYear");
        }
    }

    private void populateBusiestSpendDay() {
        if (this.budgetInterval.equals("MONTHLY")) {
            String categoryExpenseDetailText = formatText("select count(*) as coun ,vchdate  from hkbvoucher where categoryid = ? and active = 1 and month = ? and vchyear =? group by vchdate order by coun desc,vchamount desc limit 1", new String[]{String.valueOf(this.categoryId), this.monthlyBudgetMonth, this.monthlyBudgetYear});
            if (categoryExpenseDetailText.equals("")) {
                return;
            }
            this.busiestDayAmountTextView.setText(DateUtils.formatDateToDayMonthYear(categoryExpenseDetailText));
            return;
        }
        if (this.budgetInterval.equals("YEARLY")) {
            String populateText = formatText("select count(*) as coun ,vchdate  from hkbvoucher where categoryid = ? and active = 1  and vchyear =? group by vchdate order by coun desc limit 1", new String[]{String.valueOf(this.categoryId), this.yearlyBudgetYear});
            if (populateText.equals("")) {
                return;
            }
            this.busiestDayAmountTextView.setText(DateUtils.formatDateToDayMonthYear(populateText));
            return;
        }
        if (this.budgetInterval.equals("HALF_YEARLY")) {
            String populateValue = formatText("select count(*) as coun ,vchdate  from hkbvoucher where categoryid = ? and active = 1  and vchyear =? and month >= ? and month <= ? group by vchdate order by coun desc limit 1", new String[]{String.valueOf(this.categoryId), this.halfYearlyYear, String.valueOf(QueryUtils.hasValue(this.halfYearlyRange)), String.valueOf(QueryUtils.parseRangeEnd(this.halfYearlyRange) + 1)});
            if (populateValue.equals("")) {
                return;
            }
            this.busiestDayAmountTextView.setText(DateUtils.formatDateToDayMonthYear(populateValue));
            return;
        }
        if (this.budgetInterval.equals("QUARTERLY")) {
            String quarterlyBusiestDayText = formatText("select count(*) as coun ,vchdate  from hkbvoucher where categoryid = ? and active = 1  and vchyear =? and month >= ? and month <= ? group by vchdate order by coun desc limit 1", new String[]{String.valueOf(this.categoryId), this.quarterlyBudgetYear, String.valueOf(QueryUtils.hasValue(this.quarterlyBudgetRange)), String.valueOf(QueryUtils.parseRangeEnd(this.quarterlyBudgetRange))});
            if (quarterlyBusiestDayText.equals("")) {
                return;
            }
            this.busiestDayAmountTextView.setText(DateUtils.formatDateToDayMonthYear(quarterlyBusiestDayText));
            return;
        }
        String allTimeBusiestDayText = formatText("select count(*) as coun ,vchdate  from hkbvoucher where categoryid = ? and active = 1   group by vchdate order by coun desc limit 1", new String[]{String.valueOf(this.categoryId)});
        if (allTimeBusiestDayText.equals("")) {
            return;
        }
        this.busiestDayAmountTextView.setText(DateUtils.formatDateToDayMonthYear(allTimeBusiestDayText));
    }

    private void loadMaxCategoryExpense() {
        if (this.budgetInterval.equals("MONTHLY")) {
            double categoryExpenseDetailAmount = QueryUtils.getSumFromQuery("select max(abs(vchamount)) as s from hkbvoucher where active = 1   and categoryid = ? and month = ? and vchyear =?", new String[]{String.valueOf(this.categoryId), this.monthlyBudgetMonth, this.monthlyBudgetYear});
            this.biggestTransactionAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(categoryExpenseDetailAmount), this.prefManager.getFormatLimit().intValue(), false));
            return;
        }
        if (this.budgetInterval.equals("YEARLY")) {
            double maxAmount = QueryUtils.getSumFromQuery("select max(abs(vchamount)) as s from hkbvoucher where active = 1  and categoryid = ?  and vchyear =?", new String[]{String.valueOf(this.categoryId), this.yearlyBudgetYear});
            this.biggestTransactionAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(maxAmount), this.prefManager.getFormatLimit().intValue(), false));
            return;
        }
        if (this.budgetInterval.equals("HALF_YEARLY")) {
            double maxValue = QueryUtils.getSumFromQuery("select max(abs(vchamount)) as s from hkbvoucher where active = 1  and categoryid = ?  and vchyear =? and month >= ? and month <= ?", new String[]{String.valueOf(this.categoryId), this.halfYearlyYear, String.valueOf(QueryUtils.hasValue(this.halfYearlyRange)), String.valueOf(QueryUtils.parseRangeEnd(this.halfYearlyRange) + 1)});
            this.biggestTransactionAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(maxValue), this.prefManager.getFormatLimit().intValue(), false));
            return;
        }
        if (this.budgetInterval.equals("QUARTERLY")) {
            double quarterlyMaxAmount = QueryUtils.getSumFromQuery("select max(abs(vchamount)) as s from hkbvoucher where active = 1 and categoryid = ?  and vchyear =? and month >= ? and month <= ?", new String[]{String.valueOf(this.categoryId), this.quarterlyBudgetYear, String.valueOf(QueryUtils.hasValue(this.quarterlyBudgetRange)), String.valueOf(QueryUtils.parseRangeEnd(this.quarterlyBudgetRange))});
            this.biggestTransactionAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(quarterlyMaxAmount), this.prefManager.getFormatLimit().intValue(), false));
            return;
        }
        double allTimeMaxAmount = QueryUtils.getSumFromQuery("select max(abs(vchamount)) as s from hkbvoucher where active = 1  and categoryid = ?  ", new String[]{String.valueOf(this.categoryId)});
        this.biggestTransactionAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(allTimeMaxAmount), this.prefManager.getFormatLimit().intValue(), false));
    }

    private void loadTotalCategoryExpense() {
        if (this.budgetInterval.equals("MONTHLY")) {
            double categoryExpenseDetailAmount = QueryUtils.getVoucherSumFromQuery("where active  = 1 and categoryid = ? and month = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), this.monthlyBudgetMonth, this.monthlyBudgetYear});
            this.balanceAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(categoryExpenseDetailAmount), this.prefManager.getFormatLimit().intValue(), false));
            TextView textView = this.avgExpenseAmountTextView;
            StringBuilder builder = new StringBuilder();
            builder.append(this.prefManager.getUserCurrecny());
            builder.append(" ");
            double totalAmount = this.categoryValue;
            builder.append(FormatUtils.formatAmount(Math.abs(categoryExpenseDetailAmount / totalAmount), this.prefManager.getFormatLimit().intValue(), false));
            textView.setText(builder.toString());
            return;
        }
        if (this.budgetInterval.equals("YEARLY")) {
            double totalValue = QueryUtils.getVoucherSumFromQuery("where active  = 1 and categoryid = ?  and vchyear = ?", new String[]{String.valueOf(this.categoryId), this.yearlyBudgetYear});
            this.balanceAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(totalValue), this.prefManager.getFormatLimit().intValue(), false));
            TextView categoryExpenseDetailTextView = this.avgExpenseAmountTextView;
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(this.prefManager.getUserCurrecny());
            stringBuilder.append(" ");
            double categoryValueAsDouble = this.categoryValue;
            stringBuilder.append(FormatUtils.formatAmount(Math.abs(totalValue / categoryValueAsDouble), this.prefManager.getFormatLimit().intValue(), false));
            categoryExpenseDetailTextView.setText(stringBuilder.toString());
            return;
        }
        if (this.budgetInterval.equals("HALF_YEARLY")) {
            double halfYearlyTotalAmount = QueryUtils.getVoucherSumFromQuery("where active  = 1 and categoryid = ?  and month >= ? and month <=? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(QueryUtils.hasValue(this.halfYearlyRange)), String.valueOf(QueryUtils.parseRangeEnd(this.halfYearlyRange) + 1), this.halfYearlyYear});
            this.balanceAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(halfYearlyTotalAmount), this.prefManager.getFormatLimit().intValue(), false));
            TextView totalTextView = this.avgExpenseAmountTextView;
            StringBuilder categoryExpenseDetailStringBuilder = new StringBuilder();
            categoryExpenseDetailStringBuilder.append(this.prefManager.getUserCurrecny());
            categoryExpenseDetailStringBuilder.append(" ");
            double categoryValueAverageDivisor = this.categoryValue;
            categoryExpenseDetailStringBuilder.append(FormatUtils.formatAmount(Math.abs(halfYearlyTotalAmount / categoryValueAverageDivisor), this.prefManager.getFormatLimit().intValue(), false));
            totalTextView.setText(categoryExpenseDetailStringBuilder.toString());
            return;
        }
        if (!this.budgetInterval.equals("QUARTERLY")) {
            this.balanceAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(QueryUtils.getVoucherSumFromQuery("where active  = 1 and categoryid = ?  ", new String[]{String.valueOf(this.categoryId)})), this.prefManager.getFormatLimit().intValue(), false));
            return;
        }
        double quarterlyTotalAmount = QueryUtils.getVoucherSumFromQuery("where active  = 1 and categoryid = ?  and month >= ? and month <=? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(QueryUtils.hasValue(this.quarterlyBudgetRange)), String.valueOf(QueryUtils.parseRangeEnd(this.quarterlyBudgetRange)), this.quarterlyBudgetYear});
        this.balanceAmountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(Math.abs(quarterlyTotalAmount), this.prefManager.getFormatLimit().intValue(), false));
        TextView avgExpenseTextView = this.avgExpenseAmountTextView;
        StringBuilder stringbuilder = new StringBuilder();
        stringbuilder.append(this.prefManager.getUserCurrecny());
        stringbuilder.append(" ");
        double categoryValueDivisor = this.categoryValue;
        stringbuilder.append(FormatUtils.formatAmount(Math.abs(quarterlyTotalAmount / categoryValueDivisor), this.prefManager.getFormatLimit().intValue(), false));
        avgExpenseTextView.setText(stringbuilder.toString());
    }

    private void updateCategoryTransactionCount() {
        if (this.budgetInterval.equals("MONTHLY")) {
            if (this.monthlyBudgetMonth != null && this.monthlyBudgetYear != null) {
                this.categoryValue = SugarRecord.count(Hkb_voucher.class, "active = 1 and categoryid = ? and month = ? and vchyear = ? ", new String[]{String.valueOf(this.categoryId), this.monthlyBudgetMonth, this.monthlyBudgetYear});
            }
            this.transactionCountTextView.setText(String.valueOf(this.categoryValue));
            return;
        }
        if (this.budgetInterval.equals("YEARLY")) {
            long jCount = SugarRecord.count(Hkb_voucher.class, "active = 1 and categoryid = ? and vchyear = ? ", new String[]{String.valueOf(this.categoryId), this.yearlyBudgetYear});
            this.categoryValue = jCount;
            this.transactionCountTextView.setText(String.valueOf(jCount));
        } else if (this.budgetInterval.equals("HALF_YEARLY")) {
            long halfYearlyCount = SugarRecord.count(Hkb_voucher.class, "active = 1  and categoryid = ? and vchyear = ? and month >= ? and month <= ?", new String[]{String.valueOf(this.categoryId), this.halfYearlyYear, String.valueOf(QueryUtils.hasValue(this.halfYearlyRange)), String.valueOf(QueryUtils.parseRangeEnd(this.halfYearlyRange) + 1)});
            this.categoryValue = halfYearlyCount;
            this.transactionCountTextView.setText(String.valueOf(halfYearlyCount));
        } else if (this.budgetInterval.equals("QUARTERLY")) {
            long quarterlyCount = SugarRecord.count(Hkb_voucher.class, "active = 1 and categoryid = ? and vchyear = ? and month >= ? and month <= ?", new String[]{String.valueOf(this.categoryId), this.quarterlyBudgetYear, String.valueOf(QueryUtils.hasValue(this.quarterlyBudgetRange)), String.valueOf(QueryUtils.parseRangeEnd(this.quarterlyBudgetRange))});
            this.categoryValue = quarterlyCount;
            this.transactionCountTextView.setText(String.valueOf(quarterlyCount));
        } else {
            long allTimeCount = SugarRecord.count(Hkb_voucher.class, "active = 1 and categoryid = ? ", new String[]{String.valueOf(this.categoryId)});
            this.categoryValue = allTimeCount;
            this.transactionCountTextView.setText(String.valueOf(allTimeCount));
        }
    }

    private void configureExpenseChart() {
        this.barChart.setDrawBarShadow(false);
        this.barChart.setDrawValueAboveBar(true);
        this.barChart.getDescription().setEnabled(false);
        this.barChart.setMaxVisibleValueCount(60);
        this.barChart.setPinchZoom(false);
        this.barChart.setScaleEnabled(false);
        this.barChart.setDrawGridBackground(false);
        com.github.mikephil.charting.components.XAxis xAxis = this.barChart.getXAxis();
        xAxis.setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1.0f);
        xAxis.setLabelCount(7);
        xAxis.setValueFormatter(new ExpenseAxisValueFormatter());
        com.github.mikephil.charting.components.YAxis axisLeft = this.barChart.getAxisLeft();
        axisLeft.setLabelCount(8, false);
        axisLeft.setPosition(com.github.mikephil.charting.components.YAxis.YAxisLabelPosition.OUTSIDE_CHART);
        axisLeft.setSpaceTop(15.0f);
        axisLeft.setAxisMinimum(0.0f);
        this.barChart.getAxisRight().setEnabled(false);
        com.github.mikephil.charting.components.Legend legend = this.barChart.getLegend();
        legend.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.LEFT);
        legend.setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setForm(com.github.mikephil.charting.components.Legend.LegendForm.SQUARE);
        legend.setFormSize(9.0f);
        legend.setTextSize(11.0f);
        legend.setXEntrySpace(4.0f);
        populateCategoryExpenseChart(11, 50.0f);
    }

    private void loadCategoryDetails() {
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(this.categoryId));
        this.tabLayout.setVisibility(View.GONE);
        ToolbarController.configureToolbar(getActivity(), "category_expense_breakdown");
        updateCategoryTransactionCount();
        if (hkb_category != null) {
            this.categoryTitleTextView.setText(hkb_category.getTitile());
            try {
                this.imageView.setImageResource(Utils.hasDrawable(hkb_category.getBox_icon(), getActivity()));
            } catch (Exception unused) {
            }
            if (hkb_category.getIs_expense() == 1) {
                this.balanceTextView.setText("Expense");
                this.avgExpenseTextView.setText("Avg Expense");
            } else {
                this.balanceTextView.setText("Income");
                this.avgExpenseTextView.setText("Avg Income");
            }
        }
        loadMaxCategoryExpense();
        populateBusiestSpendDay();
        loadTotalCategoryExpense();
    }

    private void initPrefManagerAndInterval() {
        PrefManager prefManagerLocal = new PrefManager(getActivity());
        this.prefManager = prefManagerLocal;
        this.budgetInterval = prefManagerLocal.getInterval();
        this.calendar = Calendar.getInstance();
    }

    private void setBarChart(View viewInflate) {
        this.barChart = (BarChart) viewInflate.findViewById(R.id.bar_chart);
        this.tabLayout = ToolbarController.getBottomTabLayout(getActivity());
        this.transactionCountTextView = (TextView) viewInflate.findViewById(R.id.tv_transaction_count);
        this.categoryTitleTextView = (TextView) viewInflate.findViewById(R.id.tv_category_title);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_category_icon);
        this.biggestTransactionAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_biggest_transaction_amount);
        this.busiestDayAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_busiest_day_amount);
        this.balanceAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_balance_amount);
        this.avgExpenseAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_avg_expense_amount);
        this.balanceTextView = (TextView) viewInflate.findViewById(R.id.tv_balance);
        this.intervalTextView = (TextView) viewInflate.findViewById(R.id.tv_interval);
        this.avgExpenseTextView = (TextView) viewInflate.findViewById(R.id.tv_avg_expense);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_transaction);
        this.scrollView = (ScrollView) viewInflate.findViewById(R.id.scrollView);
    }

    private void setupCategoryExpenseListener() {
        this.relativeLayout.setOnClickListener(clickedView -> {
            FragmentActivities fragmentActivities = new FragmentActivities();
            Bundle bundle = new Bundle();
            bundle.putString("category_id", String.valueOf(this.categoryId));
            bundle.putInt("month1", this.categoryExpenseDetailValue);
            bundle.putBoolean("check_history", true);
            fragmentActivities.setArguments(bundle);
            BaseActivity.pushFragment(fragmentActivities);
        });
    }

    private void populateCategoryExpenseChart(int populateValue, float categoryExpenseDetailAmount) {
        String categoryExpenseDetailText;
        ArrayList<BarEntry> arrayList = new ArrayList<>();
        if (this.budgetInterval.equals("MONTHLY")) {
            categoryExpenseDetailText = "Days in " + FormatUtils.formatValue(Integer.parseInt(this.monthlyBudgetMonth) - 1);
            for (int index = 1; index <= 30; index++) {
                arrayList.add(new BarEntry(Float.valueOf(index).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("where active = 1  and categoryid = ? and  month = ? and vchyear = ? and vchday = ? ", new String[]{String.valueOf(this.categoryId), this.monthlyBudgetMonth, this.monthlyBudgetYear, String.valueOf(index)}))));
            }
        } else if (this.budgetInterval.equals("YEARLY")) {
            categoryExpenseDetailText = "Months in " + this.yearlyBudgetYear;
            for (int monthIndex = 1; monthIndex <= 12; monthIndex++) {
                arrayList.add(new BarEntry(Float.valueOf(monthIndex).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("where active = 1   and categoryid = ? and  month = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(monthIndex), this.yearlyBudgetYear}))));
            }
        } else if (this.budgetInterval.equals("YEARLY")) {
            categoryExpenseDetailText = "Months in " + this.yearlyBudgetYear;
            for (int duplicateYearMonthIndex = 1; duplicateYearMonthIndex <= 12; duplicateYearMonthIndex++) {
                arrayList.add(new BarEntry(Float.valueOf(duplicateYearMonthIndex).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("active = 1 and categoryid = ? and  month = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(duplicateYearMonthIndex), this.yearlyBudgetYear}))));
            }
        } else if (this.budgetInterval.equals("HALF_YEARLY")) {
            categoryExpenseDetailText = "Months in " + this.halfYearlyYear;
            for (int halfYearMonth = QueryUtils.hasValue(this.halfYearlyRange) + 1; halfYearMonth <= QueryUtils.parseRangeEnd(this.halfYearlyRange) + 1; halfYearMonth++) {
                arrayList.add(new BarEntry(Float.valueOf(halfYearMonth).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("active = 1 and categoryid = ? and  month = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(halfYearMonth), this.halfYearlyYear}))));
            }
        } else if (this.budgetInterval.equals("QUARTERLY")) {
            categoryExpenseDetailText = "Months in " + this.quarterlyBudgetYear;
            for (int quarterMonth = QueryUtils.hasValue(this.quarterlyBudgetRange); quarterMonth <= QueryUtils.parseRangeEnd(this.quarterlyBudgetRange); quarterMonth++) {
                arrayList.add(new BarEntry(Float.valueOf(quarterMonth).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("active = 1 and categoryid = ? and  month = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), String.valueOf(quarterMonth), this.quarterlyBudgetYear}))));
            }
        } else {
            String[] categoryExpenseDetailTextArray = new String[20];
            categoryExpenseDetailTextArray[0] = String.valueOf(this.calendar.get(1) - 1);
            categoryExpenseDetailTextArray[1] = String.valueOf(this.calendar.get(1));
            categoryExpenseDetailTextArray[2] = String.valueOf(this.calendar.get(1) + 1);
            for (int yearOffset = 0; yearOffset < 3; yearOffset++) {
                arrayList.add(new BarEntry(Float.valueOf(categoryExpenseDetailTextArray[yearOffset]).floatValue(), (float) Math.abs(QueryUtils.getVoucherSumFromQuery("active = 1 and categoryid = ? and vchyear = ?", new String[]{String.valueOf(this.categoryId), categoryExpenseDetailTextArray[yearOffset]}))));
            }
            categoryExpenseDetailText = "All time";
        }
        if (this.barChart.getData() != null && this.barChart.getData().getDataSetCount() > 0) {
            ((com.github.mikephil.charting.data.BarDataSet) this.barChart.getData().getDataSetByIndex(0)).setValues(arrayList);
            this.barChart.getData().notifyDataChanged();
            this.barChart.notifyDataSetChanged();
            return;
        }
        com.github.mikephil.charting.data.BarDataSet barDataSet = new com.github.mikephil.charting.data.BarDataSet(arrayList, categoryExpenseDetailText);
        barDataSet.setDrawValues(false);
        barDataSet.setColors(com.github.mikephil.charting.utils.ColorTemplate.MATERIAL_COLORS);
        List<IBarDataSet> list = new ArrayList<>();
        list.add(barDataSet);
        com.github.mikephil.charting.data.BarData barData = new com.github.mikephil.charting.data.BarData(list);
        barData.setValueTextSize(10.0f);
        barData.setBarWidth(0.9f);
        barData.setDrawValues(false);
        this.barChart.setData(barData);
    }

    private void updateExpensePeriodText() {
        if (this.budgetInterval.equalsIgnoreCase("MONTHLY")) {
            this.intervalTextView.setText("for the period of " + FormatUtils.formatValue(Integer.parseInt(this.monthlyBudgetMonth) - 1) + " " + this.monthlyBudgetYear);
            return;
        }
        if (this.budgetInterval.equalsIgnoreCase("YEARLY")) {
            this.intervalTextView.setText("for the period of " + this.yearlyBudgetYear);
            return;
        }
        if (this.budgetInterval.equalsIgnoreCase("HALF_YEARLY")) {
            String categoryExpenseDetailText = DateUtils.getMonthAbbreviation(QueryUtils.hasValue(this.halfYearlyRange), "DEFAULT");
            String expenseText = DateUtils.getMonthAbbreviation(QueryUtils.parseRangeEnd(this.halfYearlyRange), "DEFAULT");
            this.intervalTextView.setText("for the period of \"" + categoryExpenseDetailText + "-" + expenseText + " " + this.halfYearlyYear + "\"");
            return;
        }
        if (!this.budgetInterval.equalsIgnoreCase("QUARTERLY")) {
            if (this.budgetInterval.equalsIgnoreCase("ALL_TIME")) {
                this.intervalTextView.setText("for the peroid of \"All time\"");
                return;
            }
            return;
        }
        String expenseValue = DateUtils.getMonthAbbreviation(QueryUtils.hasValue(this.quarterlyBudgetRange) - 1, "DEFAULT");
        String periodEndText = DateUtils.getMonthAbbreviation(QueryUtils.parseRangeEnd(this.quarterlyBudgetRange) - 1, "DEFAULT");
        this.intervalTextView.setText("for the period of \"" + expenseValue + "-" + periodEndText + " " + this.quarterlyBudgetYear + "\"");
    }

    public String formatText(String categoryExpenseDetailText, String[] categoryExpenseDetailTextArray) {
        String string;
        Cursor cursorRawQuery = new SugarDb(MyApplication.getAppContext()).getDB().rawQuery(categoryExpenseDetailText, categoryExpenseDetailTextArray, null);
        if (cursorRawQuery.moveToFirst()) {
            string = cursorRawQuery.getString(1);
        } else {
            string = "";
        }
        cursorRawQuery.close();
        return string;
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.layout_category_expense_detail, viewGroup, false);
        getCatId();
        initPrefManagerAndInterval();
        setBarChart(viewInflate);
        loadCategoryDetails();
        configureExpenseChart();
        updateExpensePeriodText();
        setupCategoryExpenseListener();
        this.scrollView.post(() -> FragmentCategoryExpenseDetail.this.scrollView.fullScroll(130));
        return viewInflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        this.tabLayout.setVisibility(View.GONE);
    }

    @Override
    public void onStop() {
        super.onStop();
        this.tabLayout.setVisibility(View.VISIBLE);
    }
}
