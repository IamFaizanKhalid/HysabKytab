package com.iamfaizankhalid.hysabkytab.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentIncomeExpenseTransfer;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountCategorySelectedListener;

public class TransactionActivity extends BaseActivity implements View.OnClickListener {
    public static long transactionValue = -1;
    public static int selectedAccountPosition = -1;
    public static String transactionText = "";
    public static long selectedCategoryId = -1;
    public static int selectedCategoryPosition = -1;
    public static String selectedCategoryTitle = "";
    public static String amountText;
    public static AccountCategorySelectedListener accountCategorySelectedListener = new AccountCategorySelectedListenerHandler();
    ImageView imageView;
    private ImageView rightImageView;
    private int transactionTypeExtra;
    private String useCaseExtra;
    private String voucherExtra;
    private String voucherToExtra;
    PrefManager prefManager;

    static class AccountCategorySelectedListenerHandler implements AccountCategorySelectedListener {
        AccountCategorySelectedListenerHandler() {
        }

        @Override
        public void onAccountCategoryValueSelected(String titile, long accountCategorySelectedValue, int changedCategoryPosition) {
            TransactionActivity.selectedCategoryTitle = titile;
            TransactionActivity.selectedCategoryId = accountCategorySelectedValue;
            TransactionActivity.selectedCategoryPosition = changedCategoryPosition;
        }

        @Override
        public void onAccountCategorySelected(String title, String accountCategorySelectedText, int clickValue) {
            TransactionActivity.transactionValue = Long.parseLong(accountCategorySelectedText);
            TransactionActivity.selectedAccountPosition = clickValue;
            TransactionActivity.transactionText = title;
        }
    }

    private void resetTransactionForm() {
        transactionValue = -1L;
        selectedAccountPosition = -1;
        transactionText = "";
        selectedCategoryTitle = "";
        selectedCategoryId = -1L;
        selectedCategoryPosition = -1;
        amountText = "0";
    }

    private void getTransactionType() {
        if (getIntent() != null) {
            this.transactionTypeExtra = getIntent().getExtras().getInt("transaction_type", 1);
            this.useCaseExtra = getIntent().getExtras().getString("use_case", "pay");
            this.voucherExtra = getIntent().getExtras().getString("voucher", "");
            this.voucherToExtra = getIntent().getExtras().getString("voucherTo", "");
        }
    }

    private void bindHeaderViews() {
        this.imageView = (ImageView) findViewById(R.id.icon_left);
        this.rightImageView = (ImageView) findViewById(R.id.icon_right);
        this.prefManager = new PrefManager(this);
    }

    private void setupHeaderListeners() {
        this.imageView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        this.prefManager.clearLocationAddress();
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.icon_left) {
            this.prefManager.clearLocationAddress();
            onBackPressed();
        } else {
            if (id != R.id.icon_right) {
                return;
            }
            this.prefManager.clearLocationAddress();
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_transaction);
        getTransactionType();
        bindHeaderViews();
        setupHeaderListeners();
        Bundle transactionBundle = new Bundle();
        transactionBundle.putInt("transaction_type", this.transactionTypeExtra);
        transactionBundle.putString("use_case", this.useCaseExtra);
        transactionBundle.putString("voucher", this.voucherExtra);
        transactionBundle.putString("voucherTo", this.voucherToExtra);
        FragmentIncomeExpenseTransfer fragmentIncomeExpenseTransfer = new FragmentIncomeExpenseTransfer();
        fragmentIncomeExpenseTransfer.setArguments(transactionBundle);
        BaseActivity.replaceFragment(fragmentIncomeExpenseTransfer);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        resetTransactionForm();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BaseActivity.initializeFragmentManager(getSupportFragmentManager(), this);
    }
}
