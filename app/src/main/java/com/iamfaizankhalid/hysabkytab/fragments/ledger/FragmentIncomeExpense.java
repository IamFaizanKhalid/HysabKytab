package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.AccountActivity;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.CategoriesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.ValueInputEditText;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.dialogs.DialogCalculator;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.CalculatorValueListener;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.listeners.SelectedAccountActionListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.TravelModel;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.services.PfmDashboardWebServices;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.GradientUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ProgressBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.List;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;

public class FragmentIncomeExpense extends BaseFragment implements CategoriesAdapterNotifyOnClick, SelectedAccountActionListener, View.OnClickListener, CalculatorValueListener {
    public static String isExpense = "isExpense";
    private String cash;
    private String useCase;
    private ProgressBar progressBar;
    private ProgressBar progressBarAccountProgressBar;
    private Hkb_voucher voucher;
    private AccountsAdapter adapter;
    private RelativeLayout relativeLayout;
    private Hkb_voucher incomeVoucher;
    private CardView cardView;
    private TextView textView;
    private PrefManager prefManager;
    private TravelModel travelModel;
    private TextView currencyTextView;
    private TextView titleTextView;
    private ImageView imageView;
    private TextView finishTextView;
    private String incomeText;
    private Double incomeAmount;
    RadioButton button;
    RadioButton receiveMoneyButton;
    RadioButton lendMoneyButton;
    RadioButton borrowMoneyButton;
    private RecyclerView recyclerView;
    private RecyclerView accountsRecyclerView;
    private TextView nextTextView;
    private TextView titleAccountTextView;
    private TextView titleCategoryTextView;
    private long categoryId;
    private long incomeValue;
    private ValueInputEditText editText;
    private CategoriesAdapter categoriesAdapter;
    private String accountname;
    private View incomeView;
    private String categroryname;
    private String isPersonEdit;
    private RadioGroup receivePayRadioGroup;
    private String all;

    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private int incomeExpenseValue = 0;
    private String accountIdText = "0";
    private int categoryTabSelected = 0;
    private int accountTabSelected = 0;
    private Boolean trueValue = Boolean.FALSE;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (hkbCategory.toString().equalsIgnoreCase("backup")) {
                return null;
            }
            Intent intent = new Intent();
            intent.putExtra("refresh", true);
            FragmentIncomeExpense.this.getActivity().setResult(-1, intent);
            FragmentIncomeExpense.this.getActivity().finish();
            return null;
        }
    }


    class IncomeExpenseTextWatcher implements TextWatcher {
        IncomeExpenseTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            if (FragmentIncomeExpense.this.incomeExpenseValue < 2) {
                if (FragmentIncomeExpense.this.voucher == null) {
                    if (FragmentIncomeExpense.this.travelModel == null || charSequence.length() <= 0) {
                        return;
                    }
                    double dDoubleValue = FormatUtils.parseAmount(charSequence.toString()).doubleValue();
                    FragmentIncomeExpense.this.textView.setText(String.format("%s %s = %s %s", FormatUtils.formatAmount(dDoubleValue, FragmentIncomeExpense.this.prefManager.getFormatLimit().intValue(), true), FragmentIncomeExpense.this.travelModel.getToCurrency(), FormatUtils.formatAmount(FragmentIncomeExpense.this.travelModel.getAmount() * dDoubleValue, FragmentIncomeExpense.this.prefManager.getFormatLimit().intValue(), true), FragmentIncomeExpense.this.travelModel.getFromCurrency()));
                    return;
                }
                if (charSequence.length() <= 0 || FragmentIncomeExpense.this.voucher.getTravelmode() != 1) {
                    return;
                }
                double changedAmount = FormatUtils.parseAmount(charSequence.toString()).doubleValue();
                FragmentIncomeExpense.this.textView.setText(String.format("%s %s = %s %s", FormatUtils.formatAmount(changedAmount, FragmentIncomeExpense.this.prefManager.getFormatLimit().intValue(), true), FragmentIncomeExpense.this.voucher.getFccurrency(), FormatUtils.formatAmount(Double.parseDouble(FragmentIncomeExpense.this.voucher.getFcrate()) * changedAmount, FragmentIncomeExpense.this.prefManager.getFormatLimit().intValue(), true), FragmentIncomeExpense.this.prefManager.getUserCurrecny()));
            }
        }
    }



    class AccountListResponseHandler implements WebServiceResponseInterface {
        AccountListResponseHandler() {
        }

        @Override
        public void onWebServiceError(String accountListResponseText) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBarAccountProgressBar, FragmentIncomeExpense.this.getActivity());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBarAccountProgressBar, FragmentIncomeExpense.this.getActivity());
            FragmentIncomeExpense host = FragmentIncomeExpense.this;
            FragmentActivity activity = FragmentIncomeExpense.this.getActivity();
            List<Hkb_account> list = (List<Hkb_account>) hkbCategory;
            final FragmentIncomeExpense searchFragmentIncomeExpense = FragmentIncomeExpense.this;
            host.adapter = new AccountsAdapter(activity, list, searchFragmentIncomeExpense::setAccTypePerson, null, 0, null, searchFragmentIncomeExpense.trueValue);
            FragmentIncomeExpense.this.accountsRecyclerView.setLayoutManager(new LinearLayoutManager(FragmentIncomeExpense.this.getActivity(), 0, false));
            FragmentIncomeExpense.this.accountsRecyclerView.setAdapter(FragmentIncomeExpense.this.adapter);
            if (FragmentIncomeExpense.this.incomeVoucher != null) {
                FragmentIncomeExpense.this.adapter.setSelectedAccountId(FragmentIncomeExpense.this.incomeVoucher.getAccount_id());
                FragmentIncomeExpense accountListResponseFragmentIncomeExpense = FragmentIncomeExpense.this;
                accountListResponseFragmentIncomeExpense.accountIdText = String.valueOf(accountListResponseFragmentIncomeExpense.incomeVoucher.getAccount_id());
                FragmentIncomeExpense fragmentincomeexpense = FragmentIncomeExpense.this;
                fragmentincomeexpense.accountname = fragmentincomeexpense.incomeVoucher.getAccountname();
                FragmentIncomeExpense.this.accountsRecyclerView.scrollToPosition(FragmentIncomeExpense.this.adapter.findSelectedAccountPosition());
                return null;
            }
            if (FragmentIncomeExpense.this.voucher != null) {
                FragmentIncomeExpense.this.adapter.setSelectedAccountId(FragmentIncomeExpense.this.voucher.getAccount_id());
                FragmentIncomeExpense searchValue = FragmentIncomeExpense.this;
                searchValue.accountIdText = String.valueOf(searchValue.voucher.getAccount_id());
                FragmentIncomeExpense accountListResponseValue = FragmentIncomeExpense.this;
                accountListResponseValue.accountname = accountListResponseValue.voucher.getAccountname();
                FragmentIncomeExpense.this.accountsRecyclerView.scrollToPosition(FragmentIncomeExpense.this.adapter.findSelectedAccountPosition());
                return null;
            }
            if (TransactionActivity.transactionValue == -1 || TransactionActivity.selectedAccountPosition == -1) {
                return null;
            }
            FragmentIncomeExpense.this.adapter.setSelectedAccountId(TransactionActivity.transactionValue);
            FragmentIncomeExpense.this.accountIdText = String.valueOf(TransactionActivity.transactionValue);
            FragmentIncomeExpense.this.accountname = TransactionActivity.transactionText;
            FragmentIncomeExpense.this.accountsRecyclerView.scrollToPosition(TransactionActivity.selectedAccountPosition);
            FragmentIncomeExpense.this.editText.setText(TransactionActivity.amountText);
            return null;
        }
    }

    class CategoryListResponseHandler implements WebServiceResponseInterface {



        CategoryListResponseHandler() {
        }

        @Override
        public void onWebServiceError(String categoryListResponseText) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBar, FragmentIncomeExpense.this.getActivity());
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBar, FragmentIncomeExpense.this.getActivity());
            FragmentIncomeExpense host = FragmentIncomeExpense.this;
            host.categoriesAdapter = new CategoriesAdapter(host.getActivity(), (List) hkbCategory, FragmentIncomeExpense.this, false);
            FragmentIncomeExpense.this.recyclerView.setLayoutManager(new GridLayoutManager((Context) FragmentIncomeExpense.this.getActivity(), 2, 0, false));
            FragmentIncomeExpense.this.recyclerView.setAdapter(FragmentIncomeExpense.this.categoriesAdapter);
            if (FragmentIncomeExpense.this.voucher != null) {
                FragmentIncomeExpense.this.categoriesAdapter.setValue(FragmentIncomeExpense.this.voucher.getCategory_id());
                FragmentIncomeExpense searchFragmentIncomeExpense = FragmentIncomeExpense.this;
                searchFragmentIncomeExpense.categoryId = searchFragmentIncomeExpense.voucher.getCategory_id();
                FragmentIncomeExpense categoryListResponseFragmentIncomeExpense = FragmentIncomeExpense.this;
                categoryListResponseFragmentIncomeExpense.categroryname = categoryListResponseFragmentIncomeExpense.voucher.getCategroryname();
                new Handler().postDelayed(() -> FragmentIncomeExpense.this.recyclerView.scrollToPosition(FragmentIncomeExpense.this.categoriesAdapter.findSelectedCategoryPosition()), 200L);
                return null;
            }
            if (TransactionActivity.selectedCategoryPosition == -1 || TransactionActivity.selectedCategoryId == -1) {
                return null;
            }
            FragmentIncomeExpense.this.categoriesAdapter.setValue(TransactionActivity.selectedCategoryId);
            FragmentIncomeExpense.this.categoryId = TransactionActivity.selectedCategoryId;
            FragmentIncomeExpense.this.categroryname = TransactionActivity.selectedCategoryTitle;
            FragmentIncomeExpense.this.editText.setText(TransactionActivity.amountText);
            new Handler().postDelayed(() -> FragmentIncomeExpense.this.recyclerView.scrollToPosition(TransactionActivity.selectedCategoryPosition), 200L);
            return null;
        }
    }

    class TransactionAccountListResponseHandler implements WebServiceResponseInterface {
        TransactionAccountListResponseHandler() {
        }

        @Override
        public void onWebServiceError(String transactionAccountListResponseText) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBar, FragmentIncomeExpense.this.getActivity());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentIncomeExpense.this.progressBar, FragmentIncomeExpense.this.getActivity());
            FragmentActivity activity = FragmentIncomeExpense.this.getActivity();
            List<Hkb_account> list = (List<Hkb_account>) hkbCategory;
            FragmentIncomeExpense host = FragmentIncomeExpense.this;
            AccountsAdapter accountsAdapter = new AccountsAdapter(activity, list, host::setTransferSourceAccount, null, 0, null, host.trueValue);
            FragmentIncomeExpense.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentIncomeExpense.this.getActivity(), 0, false));
            FragmentIncomeExpense.this.recyclerView.setAdapter(accountsAdapter);
            if (FragmentIncomeExpense.this.voucher == null) {
                return null;
            }
            accountsAdapter.setSelectedAccountId(FragmentIncomeExpense.this.voucher.getAccount_id());
            FragmentIncomeExpense searchFragmentIncomeExpense = FragmentIncomeExpense.this;
            searchFragmentIncomeExpense.categoryId = searchFragmentIncomeExpense.voucher.getAccount_id();
            FragmentIncomeExpense transactionAccountListResponseFragmentIncomeExpense = FragmentIncomeExpense.this;
            transactionAccountListResponseFragmentIncomeExpense.categroryname = transactionAccountListResponseFragmentIncomeExpense.voucher.getAccountname();
            FragmentIncomeExpense.this.recyclerView.scrollToPosition(accountsAdapter.findSelectedAccountPosition());
            return null;
        }
    }

    private boolean checkState() {
        return this.incomeExpenseValue <= 1 || Long.parseLong(this.accountIdText) != this.categoryId;
    }

    private Hkb_voucher createVoucherFromVoucher(Hkb_voucher hkb_voucher) {
        if (this.voucher == null) {
            if (this.prefManager.getTravelMode() != null) {
                if (DateUtils.checkDate(DateUtils.createDateFromText(this.incomeText), DateUtils.createDateFromText(this.travelModel.getText()), DateUtils.createDateFromText(this.travelModel.getEndDate()))) {
                    hkb_voucher.setFcamount(this.incomeAmount.doubleValue());
                    hkb_voucher.setFccurrency(this.travelModel.getToCurrency());
                    hkb_voucher.setFcrate(String.valueOf(this.travelModel.getAmount()));
                    hkb_voucher.setVch_amount(hkb_voucher.getVch_amount() * this.travelModel.getAmount());
                    hkb_voucher.setTravelmode(1);
                    hkb_voucher.setTravelmodeplace(this.travelModel.getPlace());
                    hkb_voucher.setTravelmodelocation(this.travelModel.getText() + "~" + this.travelModel.getEndDate());
                }
            }
        } else if (hkb_voucher.getTravelmode() == 1) {
            hkb_voucher.setFcamount(this.incomeAmount.doubleValue());
            hkb_voucher.setVch_amount(hkb_voucher.getVch_amount() * Double.parseDouble(hkb_voucher.getFcrate()));
        }
        return hkb_voucher;
    }

    private void bindVoucherAmountDetails() {
        this.editText.setText(FormatUtils.formatAmount(Math.abs(this.voucher.getVch_amount()), new PrefManager(getActivity()).getFormatLimit().intValue(), false));
        if (this.voucher.getVch_type().equalsIgnoreCase("Transfer")) {
            this.incomeVoucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(this.voucher.getRef_no()));
        }
        if (this.voucher.getTravelmode() == 1) {
            this.editText.setText(FormatUtils.formatAmount(Math.abs(this.voucher.getFcamount()), this.prefManager.getFormatLimit().intValue(), false));
            this.currencyTextView.setText(this.voucher.getFccurrency());
            this.cardView.setVisibility(View.VISIBLE);
        }
    }

    private void isPersonEdit() {
        if (getArguments() != null) {
            this.isPersonEdit = getArguments().getString("is_person_edit", "");
            this.incomeExpenseValue = getArguments().getInt(isExpense, 0);
            this.useCase = getArguments().getString("use_case", "pay");
            this.voucher = (Hkb_voucher) new Gson().fromJson(getArguments().getString("voucher", ""), Hkb_voucher.class);
        }
    }

    private void updateTransactionMode() {
        if (this.titleTextView.getText().equals("Edit Transaction")) {
            setReceivePayRadioEnabled(false);
        } else {
            setReceivePayRadioEnabled(true);
        }
        this.incomeText = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        if (this.incomeExpenseValue >= 3) {
            this.receivePayRadioGroup.setVisibility(View.VISIBLE);
            if (this.isPersonEdit != "editperson") {
                this.receivePayRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> configureTransferMode());
                RadioButton radioButton = (RadioButton) this.receivePayRadioGroup.findViewById(QueryUtils.getTransactionTypeRadioId(this.useCase));
                if (radioButton != null) {
                    radioButton.setChecked(true);
                }
                return;
            }
            this.receiveMoneyButton.setClickable(false);
            this.lendMoneyButton.setClickable(false);
            this.borrowMoneyButton.setClickable(false);
            this.button.setClickable(false);
            this.receivePayRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> configureTransferMode());
            RadioButton incomeExpenseRadioButton = (RadioButton) this.receivePayRadioGroup.findViewById(QueryUtils.getTransactionTypeRadioId(this.useCase));
            if (incomeExpenseRadioButton != null) {
                incomeExpenseRadioButton.setChecked(true);
            }
        }
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void setRecyclerView(View incomeExpenseView) {
        this.recyclerView = (RecyclerView) incomeExpenseView.findViewById(R.id.rv_category);
        this.accountsRecyclerView = (RecyclerView) incomeExpenseView.findViewById(R.id.rv_accounts);
        this.nextTextView = (TextView) incomeExpenseView.findViewById(R.id.tv_next);
        this.titleAccountTextView = (TextView) incomeExpenseView.findViewById(R.id.tv_title_account);
        this.titleCategoryTextView = (TextView) incomeExpenseView.findViewById(R.id.tv_title_category);
        this.editText = (ValueInputEditText) incomeExpenseView.findViewById(R.id.et_amount);
        this.receivePayRadioGroup = (RadioGroup) incomeExpenseView.findViewById(R.id.rg_receive_pay);
        this.progressBar = (ProgressBar) incomeExpenseView.findViewById(R.id.progress_bar_category);
        this.progressBarAccountProgressBar = (ProgressBar) incomeExpenseView.findViewById(R.id.progress_bar_account);
        this.relativeLayout = (RelativeLayout) incomeExpenseView.findViewById(R.id.ll_top);
        this.cardView = (CardView) incomeExpenseView.findViewById(R.id.card_view_travel);
        this.textView = (TextView) incomeExpenseView.findViewById(R.id.tv_conversion_rate);
        this.currencyTextView = (TextView) incomeExpenseView.findViewById(R.id.tv_currency);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
        this.imageView = (ImageView) incomeExpenseView.findViewById(R.id.iv_calculator);
        this.finishTextView = (TextView) incomeExpenseView.findViewById(R.id.btn_finish);
        this.button = (RadioButton) incomeExpenseView.findViewById(R.id.rb_pay_money);
        this.borrowMoneyButton = (RadioButton) incomeExpenseView.findViewById(R.id.rb_borrow_money);
        this.lendMoneyButton = (RadioButton) incomeExpenseView.findViewById(R.id.rb_lend_money);
        this.receiveMoneyButton = (RadioButton) incomeExpenseView.findViewById(R.id.rb_receive_money);
        float recyclerAmount = ViewUtils.getGridSpanForScreenSize(getContext().getResources().getConfiguration().screenLayout & 15);
        this.currencyTextView.setTextSize(2, recyclerAmount);
        this.editText.setTextSize(2, recyclerAmount);
    }

    private void setAmount() {
        Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", this.incomeText, this.incomeAmount.doubleValue(), "", "0", Long.parseLong(this.accountIdText), DateUtils.getYearFromDate(this.incomeText), DateUtils.calculateText(this.incomeText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.incomeText.substring(3, 5)).intValue());
        hkb_voucher.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_voucher.setFlex3("0");
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setAccountname(this.accountname);
        hkb_voucher.setUse_case(this.useCase);
        long jSave = hkb_voucher.save();
        Hkb_voucher hkbVoucher = new Hkb_voucher("Transfer", "1", this.incomeText, this.incomeAmount.doubleValue() * (-1.0d), "", String.valueOf(jSave), this.categoryId, DateUtils.getYearFromDate(this.incomeText), DateUtils.calculateText(this.incomeText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.incomeText.substring(3, 5)).intValue());
        hkbVoucher.setId(Long.valueOf(Utils.generateRecordId()));
        hkbVoucher.setFlex3("0");
        hkbVoucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkbVoucher.setAccountname(this.categroryname);
        hkbVoucher.setUse_case(this.useCase);
        hkbVoucher.setRef_no(String.valueOf(jSave));
        hkb_voucher.setRef_no(String.valueOf(hkbVoucher.save()));
        Hkb_voucher[] hkb_voucherArr = {hkb_voucher, hkbVoucher};
        if (QueryUtils.getAccountSyncState(hkb_voucher.getAccount_id()) == 1 && QueryUtils.getCategorySyncState(hkb_voucher.getCategory_id()) == 1 && QueryUtils.getEventSyncState(hkb_voucher.getEventid()) == 1 && QueryUtils.getAccountSyncState(hkbVoucher.getAccount_id()) == 1 && QueryUtils.getCategorySyncState(hkbVoucher.getCategory_id()) == 1 && QueryUtils.getEventSyncState(hkbVoucher.getEventid()) == 1) {
            DataSyncService.saveVouchersAndNotify(this.prefManager, false, 1, this.webServiceResponseHandler, hkb_voucherArr);
        } else {
            hkb_voucherArr[0].setSync(0);
            hkb_voucherArr[0].save();
            hkb_voucherArr[1].setSync(0);
            hkb_voucherArr[1].save();
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
    }

    private void createIncomeExpenseVoucher() {
        String incomeExpenseText = Utils.getTransactionModeLabel(this.incomeExpenseValue);
        if (this.incomeExpenseValue >= 2) {
            setAmount();
            return;
        }
        Hkb_voucher hkb_voucher = new Hkb_voucher(incomeExpenseText, "1", 1, this.incomeText, this.incomeAmount.doubleValue(), "", "1", this.categoryId, Long.parseLong(this.accountIdText), 0, "", 1, DateUtils.formatDate(DateUtils.getDate()), 0, Integer.valueOf(this.incomeText.substring(3, 5)).intValue(), DateUtils.getYearFromDate(this.incomeText), DateUtils.calculateText(this.incomeText), "", this.incomeValue);
        hkb_voucher.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_voucher.setCategroryname(this.categroryname);
        hkb_voucher.setAccountname(this.accountname);
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setUse_case(incomeExpenseText);
        hkb_voucher.setSync(0);
        hkb_voucher.setActive(1);
        createVoucherFromVoucher(hkb_voucher);
        if (QueryUtils.getAccountSyncState(Long.valueOf(this.accountIdText).longValue()) == 1 && QueryUtils.getCategorySyncState(this.categoryId) == 1 && QueryUtils.getEventSyncState(hkb_voucher.getEventid()) == 1) {
            DataSyncService.saveVouchersAndNotify(new PrefManager(getContext()), false, 1, this.webServiceResponseHandler, hkb_voucher);
        } else {
            hkb_voucher.setSync(0);
            hkb_voucher.save();
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
    }

    private void loadAccountsForTransaction() {
        ProgressBarUtils.showProgressBar(this.progressBarAccountProgressBar, getActivity());
        PfmDashboardWebServices.hasValue(false, new PrefManager(getActivity()), "", "", "all_time", "", 0L, 0L, "", this.cash, new AccountListResponseHandler());
    }

    private void addAmountTextWatcher() {
        this.editText.addTextChangedListener(new IncomeExpenseTextWatcher());
    }

    private void loadTransactionData() {
        ProgressBarUtils.showProgressBar(this.progressBar, getActivity());
        int transactionValue = this.incomeExpenseValue;
        if (transactionValue == 1 || transactionValue == 0) {
            DataSyncService.loadCategoriesByType(new PrefManager(getActivity()), this.incomeExpenseValue, new CategoryListResponseHandler());
        } else {
            PfmDashboardWebServices.hasValue(false, new PrefManager(getActivity()), "", "", "all_time", "", 0L, 0L, "", this.all, new TransactionAccountListResponseHandler());
        }
    }

    private void applyFinishButtonGradient() {
        GradientUtils.applyHorizontalGradient(getActivity(), this.finishTextView, 3);
    }

    private void setupClickListeners() {
        this.nextTextView.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.finishTextView.setOnClickListener(this);
    }

    public void configureTransferMode() {
        int configureValue = this.incomeExpenseValue;
        if (configureValue == 0 || configureValue == 1) {
            this.all = "all";
            this.cash = "Cash,Bank";
            this.useCase = Utils.getTransactionModeLabel(configureValue);
        }
        if (this.incomeExpenseValue == 2 && this.useCase.equalsIgnoreCase("atm")) {
            this.titleCategoryTextView.setText("Pay From");
            this.titleAccountTextView.setText("Pay To");
            this.all = "Bank";
            this.cash = "Cash";
        } else if (this.incomeExpenseValue == 2 && !this.useCase.equalsIgnoreCase("atm")) {
            this.titleCategoryTextView.setText("Pay From");
            this.titleAccountTextView.setText("Pay To");
            this.all = "all";
            this.cash = "all";
            this.useCase = Utils.getTransactionModeLabel(this.incomeExpenseValue);
        } else if (this.incomeExpenseValue == 3) {
            RadioGroup radioGroup = this.receivePayRadioGroup;
            this.useCase = ((RadioButton) radioGroup.findViewById(radioGroup.getCheckedRadioButtonId())).getText().toString();
            if (this.receivePayRadioGroup.getCheckedRadioButtonId() == R.id.rb_pay_money) {
                this.titleCategoryTextView.setText("Pay From");
                this.titleAccountTextView.setText("Pay To");
                this.all = "Bank,Cash";
                this.cash = "Person";
                this.categoryTabSelected = 0;
                this.accountTabSelected = 1;
            } else if (this.receivePayRadioGroup.getCheckedRadioButtonId() == R.id.rb_lend_money) {
                this.titleCategoryTextView.setText("From Account ");
                this.titleAccountTextView.setText("Lend to ");
                this.all = "Bank,Cash";
                this.cash = "Person";
                this.categoryTabSelected = 0;
                this.accountTabSelected = 1;
            } else if (this.receivePayRadioGroup.getCheckedRadioButtonId() == R.id.rb_receive_money) {
                this.titleCategoryTextView.setText("Receive From");
                this.titleAccountTextView.setText("To Account");
                this.all = "Person";
                this.cash = "Bank,Cash";
                this.categoryTabSelected = 1;
                this.accountTabSelected = 0;
            } else if (this.receivePayRadioGroup.getCheckedRadioButtonId() == R.id.rb_borrow_money) {
                this.titleCategoryTextView.setText("Borrow From");
                this.titleAccountTextView.setText("To Account ");
                this.all = "Person";
                this.cash = "Bank,Cash";
                this.categoryTabSelected = 1;
                this.accountTabSelected = 0;
            }
        }
        if (this.accountTabSelected == 1) {
            this.trueValue = Boolean.TRUE;
            loadAccountsForTransaction();
            if (this.categoryTabSelected == 0) {
                this.trueValue = Boolean.FALSE;
                loadTransactionData();
                return;
            }
            return;
        }
        if (this.categoryTabSelected != 1) {
            loadAccountsForTransaction();
            loadTransactionData();
            return;
        }
        this.trueValue = Boolean.TRUE;
        loadTransactionData();
        if (this.accountTabSelected == 0) {
            this.trueValue = Boolean.FALSE;
            loadAccountsForTransaction();
        }
    }

    private void setReceivePayRadioEnabled(boolean incomeExpenseFlag) {
        for (int index = 0; index < this.receivePayRadioGroup.getChildCount(); index++) {
            ((RadioButton) this.receivePayRadioGroup.getChildAt(index)).setEnabled(incomeExpenseFlag);
        }
    }

    private void updateExistingVoucher() {
        Hkb_voucher[] hkb_voucherArr = new Hkb_voucher[2];
        Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(this.voucher.getRef_no()));
        int sync = hkb_voucher.getSync();
        this.voucher.setVch_amount(this.incomeAmount.doubleValue() * (-1.0d));
        try {
            this.voucher.setAccount_id(this.categoryId);
        } catch (Exception unused) {
        }
        this.voucher.setMonth(Integer.parseInt(this.incomeText.substring(3, 5)));
        this.voucher.setVch_date(this.incomeText);
        this.voucher.setVchday(DateUtils.calculateText(this.incomeText));
        this.voucher.setVchyear(DateUtils.getYearFromDate(this.incomeText));
        this.voucher.setVch_image("");
        this.voucher.setAccountname(this.categroryname);
        this.voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        this.voucher.setSync(0);
        this.voucher.setFlex3("0");
        this.voucher.setUse_case(this.useCase);
        hkb_voucherArr[0] = this.voucher;
        hkb_voucher.setVch_amount(this.incomeAmount.doubleValue());
        hkb_voucher.setAccount_id(Long.parseLong(this.accountIdText));
        hkb_voucher.setUse_case(this.useCase);
        hkb_voucher.setMonth(Integer.parseInt(this.incomeText.substring(3, 5)));
        hkb_voucher.setVch_date(this.incomeText);
        hkb_voucher.setVchday(DateUtils.calculateText(this.incomeText));
        hkb_voucher.setVchyear(DateUtils.getYearFromDate(this.incomeText));
        hkb_voucher.setVch_image("");
        hkb_voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        hkb_voucher.setSync(0);
        hkb_voucher.setFlex3("0");
        hkb_voucher.setAccountname(this.accountname);
        hkb_voucherArr[1] = hkb_voucher;
        if (QueryUtils.getAccountSyncState(this.voucher.getAccount_id()) == 1 && QueryUtils.getCategorySyncState(this.voucher.getCategory_id()) == 1 && QueryUtils.getEventSyncState(this.voucher.getEventid()) == 1 && QueryUtils.getAccountSyncState(hkb_voucher.getAccount_id()) == 1 && QueryUtils.getCategorySyncState(hkb_voucher.getCategory_id()) == 1 && QueryUtils.getEventSyncState(hkb_voucher.getEventid()) == 1) {
            DataSyncService.saveVouchersAndNotify(this.prefManager, true, sync, this.webServiceResponseHandler, hkb_voucherArr);
            return;
        }
        hkb_voucherArr[0].setSync(0);
        hkb_voucherArr[0].save();
        hkb_voucherArr[1].setSync(0);
        hkb_voucherArr[1].save();
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void saveVoucher() {
        if (this.incomeExpenseValue >= 2) {
            updateExistingVoucher();
            return;
        }
        int sync = this.voucher.getSync();
        this.voucher.setVch_amount(this.incomeAmount.doubleValue());
        this.voucher.setAccount_id(Long.parseLong(this.accountIdText));
        long voucherValue = this.incomeValue;
        if (voucherValue == 0) {
            this.voucher.setCategory_id((int) this.categoryId);
        } else {
            this.voucher.setCategory_id((int) voucherValue);
        }
        this.voucher.setMonth(Integer.parseInt(this.incomeText.substring(3, 5)));
        this.voucher.setVch_date(this.incomeText);
        this.voucher.setVchday(DateUtils.calculateText(this.incomeText));
        this.voucher.setVchyear(DateUtils.getYearFromDate(this.incomeText));
        this.voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        this.voucher.setFlex3("0");
        this.voucher.setCategroryname(this.categroryname);
        this.voucher.setAccountname(this.accountname);
        this.voucher.setSync(0);
        createVoucherFromVoucher(this.voucher);
        if (QueryUtils.getAccountSyncState(Long.valueOf(this.accountIdText).longValue()) == 1 && QueryUtils.getCategorySyncState(this.categoryId) == 1 && QueryUtils.getEventSyncState(this.voucher.getEventid()) == 1) {
            DataSyncService.saveVouchersAndNotify(this.prefManager, true, sync, this.webServiceResponseHandler, this.voucher);
            return;
        }
        this.voucher.setSync(0);
        this.voucher.save();
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void setAccountName(boolean accountFlag) {
        String accountText = this.incomeExpenseValue > 1 ? "Please select account" : "Please select category";
        ViewUtils.hideSoftKeyboard(getActivity());
        if (Validation.validateAmount(getActivity(), this.editText.getText().toString(), "Please Enter amount", true) && Validation.validateSelectedId(getActivity(), Long.valueOf(this.accountIdText).longValue(), "Please select account") && Validation.validateSelectedId(getActivity(), this.categoryId, accountText)) {
            if (!checkState()) {
                SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Transfer must be made in two different accounts", -1);
                return;
            }
            if (accountFlag) {
                Double accountAmount = FormatUtils.parseAmount(this.editText.getText().toString());
                this.incomeAmount = accountAmount;
                if (this.incomeExpenseValue == 1) {
                    this.incomeAmount = Double.valueOf(accountAmount.doubleValue() * (-1.0d));
                }
                if (this.voucher == null) {
                    createIncomeExpenseVoucher();
                    return;
                } else {
                    saveVoucher();
                    return;
                }
            }
            double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
            if (this.incomeExpenseValue == 1) {
                dDoubleValue *= -1.0d;
            }
            Bundle bundle = new Bundle();
            bundle.putDouble("account_id", Double.parseDouble(this.accountIdText));
            bundle.putDouble("category_id", this.categoryId);
            bundle.putString("account_name", this.accountname);
            bundle.putString("category_name", this.categroryname);
            bundle.putDouble("amount", dDoubleValue);
            bundle.putInt("is_expense", this.incomeExpenseValue);
            bundle.putString("use_case", this.useCase);
            bundle.putString("voucher", new Gson().toJson(this.voucher));
            bundle.putBoolean("is_edit", true);
            bundle.putString("travel_mode", new Gson().toJson(this.travelModel));
            bundle.putLong("parent_category_id", this.incomeValue);
            FragmentTransactionDetail fragmentTransactionDetail = new FragmentTransactionDetail();
            fragmentTransactionDetail.setArguments(bundle);
            TransactionActivity.amountText = this.editText.getText().toString();
            BaseActivity.pushFragment(fragmentTransactionDetail);
        }
    }

    private void setTransferSourceAccount(String accText, String title, int clickValue, Boolean bool) {
        if (clickValue >= 0) {
            this.categoryId = Long.parseLong(accText);
            this.categroryname = title;
            ViewUtils.hideSoftKeyboard(getActivity());
            return;
        }
        setAccTypePerson(accText, title, clickValue, bool);
    }

    @Override
    public void setAccTypePerson(String accText, String title, int clickValue, Boolean bool) {
        if (clickValue >= 0) {
            this.accountIdText = accText;
            this.accountname = title;
            ViewUtils.hideSoftKeyboard(getActivity());
            return;
        }
        if (!bool.booleanValue()) {
            startActivityForResult(new Intent(getActivity(), (Class<?>) AccountActivity.class), 100);
            return;
        }
        if (this.incomeExpenseValue != 3) {
            startActivityForResult(new Intent(getActivity(), (Class<?>) AccountActivity.class), 100);
            return;
        }
        Intent intent = new Intent(getActivity(), (Class<?>) AccountActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt("accTypePerson", 3);
        bundle.putInt("is_category", this.categoryTabSelected);
        bundle.putInt("is_account", this.accountTabSelected);
        intent.putExtras(bundle);
        startActivityForResult(intent, 100);
    }

    public void refreshAfterSync() {
        if (this.accountTabSelected == 1) {
            this.trueValue = Boolean.TRUE;
            loadAccountsForTransaction();
            if (this.categoryTabSelected == 0) {
                this.trueValue = Boolean.FALSE;
                loadTransactionData();
                return;
            }
            return;
        }
        if (this.categoryTabSelected != 1) {
            return;
        }
        this.trueValue = Boolean.TRUE;
        loadTransactionData();
        if (this.accountTabSelected == 0) {
            this.trueValue = Boolean.FALSE;
            loadAccountsForTransaction();
        }
    }

    @Override
    public void onCalculatorResult(String calculatorValueText) {
        this.editText.setText(calculatorValueText);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        if (resultCode == -1 && requestCode == 100 && intent != null && intent.getExtras().getBoolean("refresh")) {
            refreshAfterSync();
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_finish:
                if (!this.editText.getText().toString().contains("-")) {
                    setAccountName(true);
                } else {
                    SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Invalid amount", -1);
                }
                break;
            case R.id.iv_calculator:
                new DialogCalculator(this).show(getFragmentManager(), "");
                break;
            case R.id.ll_top:
                this.editText.requestFocus();
                ViewUtils.showSoftKeyboard(getActivity());
                break;
            case R.id.tv_next:
                if (!this.editText.getText().toString().contains("-")) {
                    setAccountName(false);
                } else {
                    SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Invalid amount", -1);
                }
                break;
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setRetainInstance(true);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.incomeView == null) {
            this.incomeView = layoutInflater.inflate(R.layout.fragment_income_expense, viewGroup, false);
            isPersonEdit();
            initPrefManager();
            setRecyclerView(this.incomeView);
            updateTransactionMode();
            configureTransferMode();
            this.editText.requestFocus();
            this.editText.setCursorVisible(true);
            applyFinishButtonGradient();
            setupClickListeners();
            addAmountTextWatcher();
            if (this.incomeExpenseValue < 2 && this.voucher == null && this.prefManager.getTravelMode() != null) {
                TravelModel travelModelLocal = (TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class);
                this.travelModel = travelModelLocal;
                if (DateUtils.checkDate(DateUtils.createDateFromText(DateUtils.formatDateDayMonthYear(DateUtils.getDate())), DateUtils.createDateFromText(travelModelLocal.getText()), DateUtils.createDateFromText(this.travelModel.getEndDate()))) {
                    this.currencyTextView.setText(this.travelModel.getToCurrency());
                    this.cardView.setVisibility(View.VISIBLE);
                    this.textView.setText(String.format("1 %s = %s %s", this.travelModel.getToCurrency(), Double.valueOf(this.travelModel.getAmount()), this.travelModel.getFromCurrency()));
                }
            }
            if (this.voucher != null) {
                bindVoucherAmountDetails();
            }
            refreshAfterSync();
        } else {
            setupClickListeners();
        }
        return this.incomeView;
    }

    @Override
    public void onDestroyView() {
        ViewGroup viewGroup;
        super.onDestroyView();
        View destroyView = this.incomeView;
        if (destroyView == null || (viewGroup = (ViewGroup) destroyView.getParent()) == null) {
            return;
        }
        viewGroup.removeAllViews();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshAfterSync();
    }

    @Override
    public void onStop() {
        super.onStop();
        ViewUtils.hideSoftKeyboard(getActivity());
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
        ViewUtils.hideSoftKeyboard(getActivity());
        this.categoryId = monthValue;
        this.categroryname = this.categoriesAdapter.getText();
        long parentCategoryId = this.categoriesAdapter.getParentCategoryId();
        this.incomeValue = parentCategoryId;
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
