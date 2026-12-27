package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentCategoryExpenseDetail;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.PieChartHighlightListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.List;

public class ChartDetailLegendsAdapter extends RecyclerView.Adapter<ChartDetailLegendsAdapter.ViewHolder> {


    private List<Hkb_category> categoryList;


    private Context chartContext;


    private int chartValue;






    private String chartText;
    private String chartDetailLegendsText;
    private String monthlyBudgetMonth;
    private String monthlyBudgetYear;
    private String halfYearlyRange;
    private String halfYearlyYear;
    private String quarterlyBudgetRange;
    private String quarterlyBudgetYear;


    private void openCategoryExpenseDetail(Hkb_category category) {
        Bundle bundle = new Bundle();
        bundle.putLong("cat_id", category.getId().longValue());
        bundle.putInt("monthvalue", this.chartValue);
        bundle.putString("budget_interval", this.chartText);
        bundle.putString("monthlyBudgetMonth", this.monthlyBudgetMonth);
        bundle.putString("monthlyBudgetYear", this.monthlyBudgetYear);
        bundle.putString("yearlyBudgetYear", this.chartDetailLegendsText);
        bundle.putString("halfYearlyRange", this.halfYearlyRange);
        bundle.putString("halfYearlyYear", this.halfYearlyYear);
        bundle.putString("quarterlyBudgetRange", this.quarterlyBudgetRange);
        bundle.putString("quarterlyBudgetYear", this.quarterlyBudgetYear);
        FragmentCategoryExpenseDetail fragmentCategoryExpenseDetail = new FragmentCategoryExpenseDetail();
        fragmentCategoryExpenseDetail.setArguments(bundle);
        BaseActivity.pushFragment(fragmentCategoryExpenseDetail);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {


        private View viewHolderView;


        private TextView textView;


        private TextView amountTextView;


        private ImageView imageView;

        public ViewHolder(ChartDetailLegendsAdapter chartDetailLegendsAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_color);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_legend_name);
            this.amountTextView = (TextView) viewHolderValue.findViewById(R.id.tv_amount);
        }
    }

    public ChartDetailLegendsAdapter(Context context, List<Hkb_category> list, int chartValue, List<Float> chartDetailLegendsAmountList, PieChartHighlightListener pieChartHighlightListener, String monthlyBudgetMonth, String monthlyBudgetYear, String quarterlyBudgetYear, String quarterlyBudgetRange, String chartTextDetail, String chartDetailLegendsText, String halfYearlyYear, String halfYearlyRange, int[] chartDetailLegendsValueArray) {
        this.chartText = "";
        this.chartDetailLegendsText = "";
        this.monthlyBudgetMonth = "";
        this.monthlyBudgetYear = "";
        this.halfYearlyRange = "";
        this.halfYearlyYear = "";
        this.quarterlyBudgetRange = "";
        this.quarterlyBudgetYear = "";
        this.chartContext = context;
        this.categoryList = list;
        this.chartValue = chartValue;
        this.chartText = chartTextDetail;
        this.monthlyBudgetMonth = monthlyBudgetMonth;
        this.monthlyBudgetYear = monthlyBudgetYear;
        this.quarterlyBudgetRange = quarterlyBudgetRange;
        this.quarterlyBudgetYear = quarterlyBudgetYear;
        this.chartDetailLegendsText = chartDetailLegendsText;
        this.halfYearlyRange = halfYearlyRange;
        this.halfYearlyYear = halfYearlyYear;
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        PrefManager prefManager = new PrefManager(this.chartContext);
        Hkb_category hkb_category = this.categoryList.get(bindValue);
        if (prefManager.getUserCurrecny() != null) {
            viewHolder.amountTextView.setText(FormatUtils.formatAmount(Math.abs(hkb_category.getBalance_amount()), prefManager.getFormatLimit().intValue(), true));
        }
        viewHolder.textView.setText(hkb_category.getTitile());
        viewHolder.imageView.setImageResource(Utils.hasDrawable(hkb_category.getBox_icon(), this.chartContext));
        viewHolder.viewHolderView.setOnClickListener(clickedView -> openCategoryExpenseDetail(hkb_category));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_chart_detail_legends, viewGroup, false));
    }

}
