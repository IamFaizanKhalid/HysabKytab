package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.AccountActivity;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.SelectedAccountActionListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.services.PfmDashboardWebServices;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.Calendar;
import java.util.List;

public class FragmentAddSavingTransaction extends BaseFragment implements SelectedAccountActionListener, View.OnClickListener {

    EditText editText;
    private RecyclerView recyclerView;
    private ImageView imageView;
    private TextView textView;
    private long goalId;
    private PrefManager prefManager;
    private AccountsAdapter adapter;
    private String addText;
    private TextView dateTextView;
    private String addSavingTransactionText;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private Long addValue = 0L;
    SelectedAccountActionListener selectedAccountActionListener = new SelectedAccountActionListenerHandler();

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentAddSavingTransaction.this.getActivity().getSupportFragmentManager().popBackStack();
            return null;
        }
    }

    class SelectedAccountActionListenerHandler implements SelectedAccountActionListener {
        SelectedAccountActionListenerHandler() {
        }

        @Override
        public void setAccTypePerson(String accText, String title, int clickValue, Boolean bool) {
            if (clickValue < 0) {
                if (bool.booleanValue()) {
                    FragmentAddSavingTransaction.this.startActivityForResult(new Intent(FragmentAddSavingTransaction.this.getActivity(), (Class<?>) AccountActivity.class), 100);
                    return;
                } else {
                    FragmentAddSavingTransaction.this.startActivityForResult(new Intent(FragmentAddSavingTransaction.this.getActivity(), (Class<?>) AccountActivity.class), 100);
                    return;
                }
            }
            FragmentAddSavingTransaction.this.addValue = Long.valueOf(accText);
            FragmentAddSavingTransaction.this.addText = title;
            ViewUtils.hideSoftKeyboard(FragmentAddSavingTransaction.this.getActivity());
        }
    }

    class AccountsLoadResponseHandler implements WebServiceResponseInterface {
        AccountsLoadResponseHandler() {
        }

        @Override
        public void onWebServiceError(String accountsLoadResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentAddSavingTransaction.this.adapter = new AccountsAdapter(FragmentAddSavingTransaction.this.getActivity(), (List) hkbCategory, FragmentAddSavingTransaction.this.selectedAccountActionListener, null, 0, null, Boolean.FALSE);
            FragmentAddSavingTransaction.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentAddSavingTransaction.this.getActivity(), 0, false));
            FragmentAddSavingTransaction.this.recyclerView.setAdapter(FragmentAddSavingTransaction.this.adapter);
            FragmentAddSavingTransaction.this.adapter.notifyDataSetChanged();
            return null;
        }
    }

    private void handleTransactionDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
        String onDateSetText = String.valueOf(monthOfYear + 1);
        String onDateSetValue = String.valueOf(dayOfMonth);
        if (onDateSetText.length() == 1) {
            onDateSetText = "0" + onDateSetText;
        }
        if (String.valueOf(dayOfMonth).length() == 1) {
            onDateSetValue = "0" + onDateSetValue;
        }
        this.addSavingTransactionText = onDateSetValue + "/" + onDateSetText + "/" + year;
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(this.addSavingTransactionText));
    }

    class AccountSaveResponseHandler implements WebServiceResponseInterface {

        final Hkb_account account;

        AccountSaveResponseHandler(Hkb_account hkb_account) {
            this.account = hkb_account;
        }

        @Override
        public void onWebServiceError(String accountSaveResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentAddSavingTransaction.this.createSavingTransfer(this.account.save());
            return null;
        }
    }

    class SavingTransactionResponseHandler implements WebServiceResponseInterface {

        final long savingValue;

        SavingTransactionResponseHandler(long savingTransactionResponseValue) {
            this.savingValue = savingTransactionResponseValue;
        }

        @Override
        public void onWebServiceError(String savingTransactionResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            Hkb_goal_trx hkb_goal_trx = new Hkb_goal_trx();
            hkb_goal_trx.setAccount_id(FragmentAddSavingTransaction.this.addValue.longValue());
            hkb_goal_trx.setAmount(FormatUtils.parseAmount(FragmentAddSavingTransaction.this.editText.getText().toString()).doubleValue());
            hkb_goal_trx.setGoalid(FragmentAddSavingTransaction.this.goalId);
            hkb_goal_trx.setId(Long.valueOf(Utils.generateRecordId()));
            hkb_goal_trx.setTrx_date(FragmentAddSavingTransaction.this.addSavingTransactionText);
            hkb_goal_trx.setTrx_month(String.valueOf(DateUtils.getMonthFromDate(FragmentAddSavingTransaction.this.addSavingTransactionText) + 1));
            hkb_goal_trx.setTrx_day(String.valueOf(DateUtils.calculateText(FragmentAddSavingTransaction.this.addSavingTransactionText)));
            hkb_goal_trx.setTrx_year(String.valueOf(DateUtils.getYearFromDate(FragmentAddSavingTransaction.this.addSavingTransactionText)));
            hkb_goal_trx.setHkbvchid(this.savingValue);
            hkb_goal_trx.setActive(1);
            DataSyncService.saveGoalTransactionLocally(hkb_goal_trx, new PrefManager(FragmentAddSavingTransaction.this.getActivity()), false, hkb_goal_trx.getSync(), FragmentAddSavingTransaction.this.webServiceResponseHandler);
            return null;
        }
    }

    private void loadArguments() {
        if (getArguments() != null) {
            this.goalId = getArguments().getLong("id", 0L);
        }
    }

    private void initializeSavingTransactionScreen() {
        ToolbarController.configureToolbar(getActivity(), "add_saving_transaction");
        String addSavingTransactionValue = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        this.addSavingTransactionText = addSavingTransactionValue;
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(addSavingTransactionValue));
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_accounts);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_transaction);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount);
        this.dateTextView = (TextView) viewInflate.findViewById(R.id.et_date);
    }

    private void loadSavingAccount() {
        List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active = 1 and title = ? Or title = ?", "Savings", "Saving");
        if (listFind.size() != 0) {
            createSavingTransfer(listFind.get(0).getId().longValue());
            return;
        }
        Hkb_account hkb_account = new Hkb_account("Savings", 0.0d, 0, "#000000", "@drawable/saving_plan", 1, 0.0d);
        hkb_account.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_account.setAcctype("Savings");
        hkb_account.setAccount_currency(new PrefManager(getActivity()).getUserCurrecny());
        hkb_account.setActive(1);
        hkb_account.setSync(0);
        DataSyncService.saveAccountLocally(hkb_account, this.prefManager, false, 1, new AccountSaveResponseHandler(hkb_account));
    }

    public void createSavingTransfer(long addSavingTransactionValue) {
        long savingValue = Utils.generateRecordId();
        double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
        long recordId = Utils.generateRecordId();
        Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", this.addSavingTransactionText, dDoubleValue * (-1.0d), "", "0", this.addValue.longValue(), DateUtils.getYearFromDate(this.addSavingTransactionText), DateUtils.calculateText(this.addSavingTransactionText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.addSavingTransactionText.substring(3, 5)).intValue());
        hkb_voucher.setFlex3("0");
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setAccountname(this.addText);
        hkb_voucher.setUse_case("Savings");
        hkb_voucher.setId(Long.valueOf(savingValue));
        long jSave = hkb_voucher.save();
        hkb_voucher.setRef_no(String.valueOf(recordId));
        hkb_voucher.save();
        Hkb_voucher voucher = new Hkb_voucher("Transfer", "1", this.addSavingTransactionText, dDoubleValue, "", String.valueOf(jSave), addSavingTransactionValue, DateUtils.getYearFromDate(this.addSavingTransactionText), DateUtils.calculateText(this.addSavingTransactionText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.addSavingTransactionText.substring(3, 5)).intValue());
        voucher.setFlex3("0");
        voucher.setVch_currency(this.prefManager.getUserCurrecny());
        voucher.setAccountname("Savings");
        voucher.setAccount_id(addSavingTransactionValue);
        voucher.setUse_case("Savings");
        voucher.setRef_no(String.valueOf(savingValue));
        voucher.setId(Long.valueOf(recordId));
        Hkb_voucher[] hkb_voucherArr = {hkb_voucher, voucher};
        int sync = hkb_voucherArr[0].getSync();
        if (QueryUtils.getAccountSyncState(this.addValue.longValue()) == 1 && QueryUtils.getAccountSyncState(addSavingTransactionValue) == 1 && QueryUtils.getGoalSyncState(this.goalId) == 1) {
            DataSyncService.saveVouchersAndNotify(this.prefManager, false, sync, new SavingTransactionResponseHandler(jSave), hkb_voucherArr);
            return;
        }
        Hkb_goal_trx hkb_goal_trx = new Hkb_goal_trx();
        hkb_goal_trx.setAccount_id(this.addValue.longValue());
        hkb_goal_trx.setAmount(FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue());
        hkb_goal_trx.setGoalid(this.goalId);
        hkb_goal_trx.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_goal_trx.setTrx_date(this.addSavingTransactionText);
        hkb_goal_trx.setTrx_month(String.valueOf(DateUtils.getMonthFromDate(this.addSavingTransactionText) + 1));
        hkb_goal_trx.setTrx_day(String.valueOf(DateUtils.calculateText(this.addSavingTransactionText)));
        hkb_goal_trx.setTrx_year(String.valueOf(DateUtils.getYearFromDate(this.addSavingTransactionText)));
        hkb_goal_trx.setHkbvchid(jSave);
        hkb_goal_trx.setActive(1);
        hkb_goal_trx.setSync(0);
        hkb_goal_trx.save();
        hkb_voucherArr[0].setSync(0);
        hkb_voucherArr[0].save();
        hkb_voucherArr[1].setSync(0);
        hkb_voucherArr[1].save();
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void loadSavingDashboardData() {
        PfmDashboardWebServices.hasValue(false, new PrefManager(getActivity()), "", "", "all_time", "", 0L, 0L, "", "Bank,Cash", new AccountsLoadResponseHandler());
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.dateTextView.setOnClickListener(this);
    }

    private void validateAndSaveSavingTransaction() {
        if (Validation.validateAmount(getActivity(), this.editText.getText().toString(), "Please enter saving amount", true) && Validation.validateSelectedId(getActivity(), this.addValue.longValue(), "Please Select account")) {
            loadSavingAccount();
        }
    }

    @Override
    public void setAccTypePerson(String accText, String title, int clickValue, Boolean bool) {
        this.addValue = Long.valueOf(accText);
        this.addText = title;
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_add_transaction) {
            validateAndSaveSavingTransaction();
            return;
        }
        if (id == R.id.et_date) {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(getActivity(), R.style.DialogTheme, this::handleTransactionDateSet, calendar.get(1), calendar.get(2), calendar.get(5)).show();
        } else if (id == R.id.icon_right && getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_saving_transaction, viewGroup, false);
        loadArguments();
        this.prefManager = new PrefManager(getActivity());
        setRecyclerView(viewInflate);
        initializeSavingTransactionScreen();
        loadSavingDashboardData();
        setupClickListeners();
        this.editText.requestFocus();
        return viewInflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavingDashboardData();
    }
}
