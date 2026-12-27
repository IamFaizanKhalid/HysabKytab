package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentActivities;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.List;

public class DashboardExpensesAdapter extends RecyclerView.Adapter<DashboardExpensesAdapter.ViewHolder> {


    private List<Hkb_category> categoryList;


    private Context dashboardContext;


    public class ViewHolder extends RecyclerView.ViewHolder {


        public TextView textView;


        public TextView budgetAmountTextView;


        public TextView budgetSpentTextView;


        public TextView leftAmountTextView;


        public TextView budgetSpentPercentageTextView;


        public TextView leftTextView;
        public TextView budgetConsumedTextView;
        public ProgressBar progressBar;
        private ImageView imageView;

        public ViewHolder(DashboardExpensesAdapter dashboardExpensesAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_category_name);
            this.budgetAmountTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_amount);
            this.leftAmountTextView = (TextView) viewHolderView.findViewById(R.id.tv_left_amount);
            this.budgetSpentTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_spent);
            this.progressBar = (ProgressBar) viewHolderView.findViewById(R.id.progressBar);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_category_image);
            this.budgetSpentPercentageTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_spent_percentage);
            this.leftTextView = (TextView) viewHolderView.findViewById(R.id.tv_left);
            this.budgetConsumedTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_consumed);
        }
    }

    public DashboardExpensesAdapter(List<Hkb_category> list, Context context) {
        this.categoryList = list;
        this.dashboardContext = context;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        PrefManager prefManager = new PrefManager(this.dashboardContext);
        Hkb_category hkb_category = this.categoryList.get(bindValue);
        viewHolder.itemView.setOnClickListener(clickedView -> {
            Bundle bundle = new Bundle();
            bundle.putLong("account_id", 0L);
            bundle.putString("category", new Gson().toJson(hkb_category));
            bundle.putBoolean("showMonthlyOnly", true);
            FragmentActivities fragmentActivities = new FragmentActivities();
            fragmentActivities.setArguments(bundle);
            BaseActivity.pushFragment(fragmentActivities);
        });
        viewHolder.imageView.setImageResource(Utils.hasDrawable(hkb_category.getBox_icon(), this.dashboardContext));
        viewHolder.textView.setText(hkb_category.getTitile());
        viewHolder.budgetAmountTextView.setText("/" + FormatUtils.formatAmount(hkb_category.getBudget_amount(), prefManager.getFormatLimit().intValue(), false));
        viewHolder.budgetSpentTextView.setText(FormatUtils.formatAmount(hkb_category.getBalance_amount(), prefManager.getFormatLimit().intValue(), true));
        viewHolder.budgetSpentPercentageTextView.setText(String.format("%s%%", String.valueOf((hkb_category.getBalance_amount() / hkb_category.getBudget_amount()) * 100.0d)));
        viewHolder.leftAmountTextView.setText(FormatUtils.formatAmount(hkb_category.getBudget_amount() - hkb_category.getBalance_amount(), prefManager.getFormatLimit().intValue(), false));
        int balance_amount = (int) ((hkb_category.getBalance_amount() / hkb_category.getBudget_amount()) * 100.0d);
        if (balance_amount >= 100) {
            viewHolder.leftAmountTextView.setVisibility(View.GONE);
            viewHolder.leftTextView.setVisibility(View.GONE);
            viewHolder.budgetConsumedTextView.setVisibility(View.VISIBLE);
        }
        ViewUtils.updateBalanceProgress(this.dashboardContext, balance_amount, viewHolder.progressBar, viewHolder.budgetSpentPercentageTextView);
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int dashboardExpensesValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_dashboard, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }
}
