package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.AllAccountsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarDb;
import com.orm.SugarRecord;
import java.util.List;

public class FragmentAllAccounts extends BaseFragment {

    private RecyclerView recyclerView;
    private TextView textView;
    private TextView inflowAmountTextView;
    private TextView outflowAmountTextView;
    private PrefManager prefManager;

    private double calculateAccountBalance(long allAccountsValue) {
        Cursor cursorRawQuery = new SugarDb(getActivity()).getDB().rawQuery("Select Sum(vchamount) as s from hkbvoucher where accountid=? and active = 1 or active = null", new String[]{String.valueOf(allAccountsValue)}, null);
        double allAccountsAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
        cursorRawQuery.close();
        return allAccountsAmount;
    }

    private void applyAllAccountsToolbar() {
        ToolbarController.configureToolbar(getActivity(), "all_accounts");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_accounts);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_total_balance);
        this.inflowAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_inflow_amount);
        this.outflowAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_outflow_amount);
    }

    private void recalculateAccountBalances() {
        List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active!= 2 order by active desc", new String[0]);
        double openingbalance = 0.0d;
        for (Hkb_account account : listFind) {
            account.setBalance_amount(calculateAccountBalance(account.getId().longValue()));
            openingbalance = openingbalance + account.getOpeningbalance() + account.getBalance_amount();
        }
        AllAccountsAdapter allAccountsAdapter = new AllAccountsAdapter(getActivity(), listFind);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(allAccountsAdapter);
        bindAccountSummary(openingbalance);
    }

    private void bindAccountSummary(double openingbalance) {
        this.textView.setText(FormatUtils.formatAmount(openingbalance, this.prefManager.getFormatLimit().intValue(), true));
        if (openingbalance < 0.0d) {
            this.textView.setTextColor(ContextCompat.getColor(getContext(), R.color.softRed));
        }
        this.inflowAmountTextView.setText(FormatUtils.formatAmount(QueryUtils.calculateIncomeForPeriod(0L, 0L, 0, "ALL_TIME", "", "", "", "", "", "", ""), this.prefManager.getFormatLimit().intValue(), true));
        this.outflowAmountTextView.setText(FormatUtils.formatAmount(QueryUtils.calculateExpenseForPeriod(0L, 0L, 0, "ALL_TIME", "", "", "", "", "", "", ""), this.prefManager.getFormatLimit().intValue(), true));
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_all_accounts, viewGroup, false);
        setRecyclerView(viewInflate);
        this.prefManager = new PrefManager(getActivity());
        applyAllAccountsToolbar();
        recalculateAccountBalances();
        return viewInflate;
    }
}
