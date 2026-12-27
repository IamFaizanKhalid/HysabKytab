package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentActivities;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.List;

public class AccountsPfmDashboardAdapter extends RecyclerView.Adapter<AccountsPfmDashboardAdapter.ViewHolder> {
    private static int accountViewType = 1;
    private static int addAccountViewType = 2;

    private final Context accountsContext;

    private final List<Hkb_account> accountList;

    private PrefManager prefManager;

    private final AccountSelectionListener accountSelectionListener;

    private final boolean accountsFlag;

    private int selectedTabPosition;

    private void openPfmAccountActivities(int index) {
        Hkb_account account = this.accountList.get(index);
        Bundle bundle = new Bundle();
        bundle.putString("account", new Gson().toJson(account));
        bundle.putString("account_name", account.getTitle());
        bundle.putString("account_type", account.getAcctype());
        bundle.putDouble("closing_balance", account.getBalance_amount());
        bundle.putInt("ac_tab_position", this.selectedTabPosition);
        bundle.putBoolean("check_pfm_accounts", true);
        bundle.putLong("category_id", 0L);
        FragmentActivities fragmentActivities = new FragmentActivities();
        fragmentActivities.setArguments(bundle);
        BaseActivity.pushFragment(fragmentActivities);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        View viewHolderView;

        TextView textView;

        TextView accountAmountTextView;

        ImageView imageView;

        RelativeLayout relativeLayout;

        private View contentView;

        public ViewHolder(AccountsPfmDashboardAdapter accountsPfmDashboardAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.accountAmountTextView = (TextView) viewHolderValue.findViewById(R.id.tv_account_amount);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_account_name);
            this.relativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.ll_main);
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_add);
            this.contentView = viewHolderValue.findViewById(R.id.view);
        }
    }

    public AccountsPfmDashboardAdapter(Context context, List<Hkb_account> list, AccountSelectionListener accountSelectionListener, boolean accountsFlag) {
        this.accountsContext = context;
        this.accountList = list;
        this.accountSelectionListener = accountSelectionListener;
        this.accountsFlag = accountsFlag;
        if (context != null) {
            this.prefManager = new PrefManager(context);
        }
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        if (bindValue == this.accountList.size()) {
            viewHolder.textView.setText("Add Account");
            viewHolder.textView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.hk_black));
            viewHolder.accountAmountTextView.setVisibility(View.GONE);
            viewHolder.textView.setCompoundDrawables(ContextCompat.getDrawable(this.accountsContext, R.drawable.add_account), null, null, null);
            viewHolder.relativeLayout.setBackgroundColor(0);
            viewHolder.imageView.setVisibility(View.VISIBLE);
            viewHolder.relativeLayout.setBackgroundResource(R.drawable.card_dashboard_account);
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.accountsContext, R.color.gray));
            viewHolder.contentView.setVisibility(View.GONE);
            viewHolder.textView.setGravity(17);
            viewHolder.textView.setVisibility(View.GONE);
            viewHolder.viewHolderView.setOnClickListener(clickedView -> this.accountSelectionListener.onAccountSelected("0", "0", 0));
            return;
        }
        Hkb_account hkb_account = this.accountList.get(bindValue);
        viewHolder.relativeLayout.setBackgroundResource(R.drawable.card_dashboard_account);
        ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.accountsContext, R.color.gray));
        if (this.accountsFlag) {
            int gridSize = ViewUtils.getCompactGridSpanForScreenSize(this.accountsContext.getResources().getConfiguration().screenLayout & 15);
            viewHolder.accountAmountTextView.setTextSize(2, gridSize);
            viewHolder.accountAmountTextView.setText(FormatUtils.formatAmount(hkb_account.getBalance_amount(), this.prefManager.getFormatLimit().intValue(), true));
        } else {
            int currentGridSize = ViewUtils.getCompactGridSpanForScreenSize(this.accountsContext.getResources().getConfiguration().screenLayout & 15);
            viewHolder.accountAmountTextView.setTextSize(2, currentGridSize);
            viewHolder.accountAmountTextView.setText(FormatUtils.formatAmount(hkb_account.getBalance_amount() + hkb_account.getOpeningbalance(), this.prefManager.getFormatLimit().intValue(), true));
        }
        viewHolder.textView.setText(hkb_account.getTitle());
        viewHolder.textView.setTextColor(-16777216);
        if (hkb_account.getBalance_amount() + hkb_account.getOpeningbalance() >= 0.0d) {
            viewHolder.accountAmountTextView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.colorPrimaryDark));
        } else {
            viewHolder.accountAmountTextView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.softRed));
        }
        if (hkb_account.getBalance_amount() >= 0.0d) {
            viewHolder.accountAmountTextView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.colorPrimaryDark));
        } else {
            viewHolder.accountAmountTextView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.softRed));
        }
        viewHolder.viewHolderView.setOnClickListener(clickedView -> openPfmAccountActivities(bindValue));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        return viewType == accountViewType ? new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_pfm_dashboard_account, viewGroup, false)) : new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_pfm_dashboard_account, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.accountList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        return position == this.accountList.size() ? addAccountViewType : accountViewType;
    }

    public AccountsPfmDashboardAdapter(Context context, List<Hkb_account> list, AccountSelectionListener accountSelectionListener, boolean accountsFlag, int selectedTabPosition) {
        this.accountsContext = context;
        this.accountList = list;
        this.accountSelectionListener = accountSelectionListener;
        this.accountsFlag = accountsFlag;
        this.selectedTabPosition = selectedTabPosition;
        if (context != null) {
            this.prefManager = new PrefManager(context);
        }
    }
}
