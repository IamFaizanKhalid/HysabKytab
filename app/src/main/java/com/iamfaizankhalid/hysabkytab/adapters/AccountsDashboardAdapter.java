package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.AccountActivity;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentActivities;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAllAccounts;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.ArrayList;
import java.util.List;

public class AccountsDashboardAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private static int accountsValue = 4;


    private final Context accountsContext;


    private final List<Hkb_account> accountList;


    private final AccountSelectionListener accountSelectionListener;


    private PrefManager prefManager;


    private List<View> viewList = new ArrayList<>();


    private void openAccountActivities(int index, boolean includeAccountType) {
        this.accountSelectionListener.onAccountSelected("", "", 0);
        Hkb_account account = this.accountList.get(index);
        Bundle bundle = new Bundle();
        bundle.putString("account", new Gson().toJson(account));
        bundle.putString("account_name", account.getTitle());
        if (includeAccountType) {
            bundle.putString("account_type", account.getAcctype());
        }
        bundle.putDouble("closing_balance", account.getBalance_amount());
        bundle.putLong("category_id", 0L);
        FragmentActivities fragmentActivities = new FragmentActivities();
        fragmentActivities.setArguments(bundle);
        BaseActivity.pushFragment(fragmentActivities);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {


        TextView textView;

        public ViewHolder(AccountsDashboardAdapter accountsDashboardAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_account_amount);
        }
    }


    public class DashboardAccountViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        TextView accountNameTextView;


        TextView accountAmountTextView;

        public DashboardAccountViewHolder(AccountsDashboardAdapter accountsDashboardAdapter, View dashboardAccountView) {
            super(dashboardAccountView);
            this.accountAmountTextView = (TextView) dashboardAccountView.findViewById(R.id.tv_account_amount);
            this.accountNameTextView = (TextView) dashboardAccountView.findViewById(R.id.tv_account_name);
            this.imageView = (ImageView) dashboardAccountView.findViewById(R.id.iv_account_icon);
        }
    }


    public class DashboardPayeeViewHolder extends RecyclerView.ViewHolder {


        private final TextView descTextView;


        TextView dashboardTextView;


        TextView dashboardPayeeTextView;

        public DashboardPayeeViewHolder(AccountsDashboardAdapter accountsDashboardAdapter, View dashboardPayeeView) {
            super(dashboardPayeeView);
            this.dashboardPayeeTextView = (TextView) dashboardPayeeView.findViewById(R.id.tv_account_amount);
            this.dashboardTextView = (TextView) dashboardPayeeView.findViewById(R.id.tv_account_name);
            this.descTextView = (TextView) dashboardPayeeView.findViewById(R.id.tv_desc);
        }
    }

    public AccountsDashboardAdapter(Context context, List<Hkb_account> list, AccountSelectionListener accountSelectionListener) {
        this.accountsContext = context;
        this.accountList = list;
        this.accountSelectionListener = accountSelectionListener;
    }

    @Override
    public int getItemCount() {
        return this.accountList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return accountsValue;
        }
        if (position == 1) {
            return 3;
        }
        if (position > 1 && this.accountList.get(position).getAcctype() == null) {
            return 1;
        }
        if (position <= 1 || this.accountList.get(position).getAcctype() == null) {
            return 2;
        }
        return (this.accountList.get(position).getAcctype().equalsIgnoreCase("BANK") || this.accountList.get(position).getAcctype().equalsIgnoreCase("cash")) ? 1 : 2;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        this.prefManager = new PrefManager(this.accountsContext);
        this.viewList.add(bindViewHolder.itemView);
        if (bindViewHolder instanceof DashboardAccountViewHolder) {
            if (bindValue == 0) {
                ((DashboardAccountViewHolder) bindViewHolder).itemView.setOnClickListener(clickedView -> ((MainActivity) this.accountsContext).startActivityForResult(new Intent(this.accountsContext, (Class<?>) AccountActivity.class), 100));
                return;
            }
            DashboardAccountViewHolder dashboardAccountViewHolder = (DashboardAccountViewHolder) bindViewHolder;
            dashboardAccountViewHolder.itemView.setOnClickListener(clickedView -> openAccountActivities(bindValue, false));
            dashboardAccountViewHolder.accountNameTextView.setText(this.accountList.get(bindValue).getTitle());
            if (this.accountList.get(bindValue).getActive() == 0) {
                dashboardAccountViewHolder.accountNameTextView.setText(Html.fromHtml(this.accountList.get(bindValue).getTitle() + "<br> <font color=red>Deactivated</font>"));
            }
            dashboardAccountViewHolder.accountAmountTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.accountList.get(bindValue).getBalance_amount(), this.prefManager.getFormatLimit().intValue(), false)));
            if (this.accountList.get(bindValue).getAcctype() == null || this.accountList.get(bindValue).getAcctype().equalsIgnoreCase("cash")) {
                dashboardAccountViewHolder.imageView.setImageResource(R.drawable.cash_account);
                return;
            } else {
                dashboardAccountViewHolder.imageView.setImageResource(Utils.hasDrawable(this.accountList.get(bindValue).getBoxicon(), this.accountsContext));
                return;
            }
        }
        if (!(bindViewHolder instanceof DashboardPayeeViewHolder)) {
            ViewHolder viewHolder = (ViewHolder) bindViewHolder;
            viewHolder.textView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.accountList.get(bindValue).getBalance_amount(), this.prefManager.getFormatLimit().intValue(), false)));
            viewHolder.itemView.setOnClickListener(clickedView -> BaseActivity.pushFragment(new FragmentAllAccounts()));
            return;
        }
        DashboardPayeeViewHolder dashboardPayeeViewHolder = (DashboardPayeeViewHolder) bindViewHolder;
        dashboardPayeeViewHolder.dashboardTextView.setText(this.accountList.get(bindValue).getTitle());
        if (this.accountList.get(bindValue).getActive() == 0) {
            dashboardPayeeViewHolder.dashboardTextView.setText(Html.fromHtml(this.accountList.get(bindValue).getTitle() + "<br> <font color=red>Deactivated</font>"));
        }
        dashboardPayeeViewHolder.dashboardPayeeTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.accountList.get(bindValue).getBalance_amount(), this.prefManager.getFormatLimit().intValue(), false)));
        if (this.accountList.get(bindValue).getBalance_amount() >= 0.0d) {
            dashboardPayeeViewHolder.descTextView.setText(String.format("%s owes you", this.accountList.get(bindValue).getTitle()));
        }
        if (this.accountList.get(bindValue).getBalance_amount() < 0.0d) {
            dashboardPayeeViewHolder.descTextView.setText(String.format("you owes %s", this.accountList.get(bindValue).getTitle()));
            dashboardPayeeViewHolder.dashboardPayeeTextView.setTextColor(-65536);
        }
        dashboardPayeeViewHolder.itemView.setOnClickListener(clickedView -> openAccountActivities(bindValue, true));
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int accountsDashboardValue) {
        if (accountsDashboardValue == 1) {
            return new DashboardAccountViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_dashboard_account, viewGroup, false));
        }
        if (accountsDashboardValue == 3) {
            return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_dashboard_account_all, viewGroup, false));
        }
        return accountsDashboardValue == 2 ? new DashboardPayeeViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_dashboard_payee, viewGroup, false)) : new DashboardAccountViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_dashboard_add_account, viewGroup, false));
    }
}
