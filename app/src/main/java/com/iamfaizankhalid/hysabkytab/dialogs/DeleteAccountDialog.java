package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class DeleteAccountDialog extends DialogFragment implements View.OnClickListener {

    private AccountSelectionListener accountSelectionListener;
    private Spinner spinner;
    private Long deleteValue;
    private TextView actionTextView;
    private double accountBalance;
    private TextView descTextView;
    private Hkb_account account;
    private PrefManager prefManager;
    private ImageView imageView;
    private TextView deleteTextView;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private String deleteText = "";

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            DeleteAccountDialog.this.getDialog().dismiss();
            DeleteAccountDialog.this.accountSelectionListener.onAccountSelected("", "", 0);
            return null;
        }
    }

    class ItemSelectedListener implements AdapterView.OnItemSelectedListener {

        final AccountSpinnerAdapter selectedAccountSpinnerAdapter;

        ItemSelectedListener(AccountSpinnerAdapter accountSpinnerAdapter) {
            this.selectedAccountSpinnerAdapter = accountSpinnerAdapter;
        }

        @Override
        public void onItemSelected(AdapterView<?> adapterView, View selectedView, int position, long itemId) {
            DeleteAccountDialog.this.deleteValue = this.selectedAccountSpinnerAdapter.getItem(position).getId();
            DeleteAccountDialog.this.deleteText = this.selectedAccountSpinnerAdapter.getItem(position).getTitle();
            if (DeleteAccountDialog.this.deleteValue.longValue() == 0) {
                DeleteAccountDialog.this.actionTextView.setEnabled(false);
                return;
            }
            DeleteAccountDialog.this.actionTextView.setEnabled(true);
            DeleteAccountDialog.this.actionTextView.setBackgroundColor(Color.parseColor("#FFFDD1D1"));
            DeleteAccountDialog.this.actionTextView.setTextColor(Color.parseColor("#FF9D5252"));
        }

        @Override
        public void onNothingSelected(AdapterView<?> adapterView) {
        }
    }

    class DeleteAccountResponseHandler implements WebServiceResponseInterface {
        DeleteAccountResponseHandler() {
        }

        @Override
        public void onWebServiceError(String deleteAccountResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            DeleteAccountDialog.this.deleteAccountOrSync();
            return null;
        }
    }

    class DeleteAccountSyncResponseHandler implements WebServiceResponseInterface {
        DeleteAccountSyncResponseHandler() {
        }

        @Override
        public void onWebServiceError(String deleteAccountSyncResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            DeleteAccountDialog.this.deleteAccountOrSync();
            return null;
        }
    }

    public class AccountSpinnerAdapter extends ArrayAdapter<Hkb_account> {

        private Context accountContext;
        private List<Hkb_account> accountList;
        private CheckBox checkBox;



        public AccountSpinnerAdapter(Context context, ArrayList<Hkb_account> arrayList) {
            super(context, R.layout.list_item_filter, R.id.tv_name, arrayList);
            this.accountList = new ArrayList<>();
            this.accountContext = context;
            this.accountList = arrayList;
        }

        @Override
        public View getDropDownView(int dropValue, View dropView, ViewGroup viewGroup) {
            if (dropView == null) {
                dropView = LayoutInflater.from(this.accountContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            ((TextView) dropView.findViewById(R.id.tv_name)).setText(this.accountList.get(dropValue).getTitle());
            dropView.setOnClickListener(clickedView -> {
                DeleteAccountDialog.this.spinner.setSelection(dropValue);
                try {
                    Method declaredMethod = Spinner.class.getDeclaredMethod("onDetachedFromWindow", new Class[0]);
                    declaredMethod.setAccessible(true);
                    declaredMethod.invoke(DeleteAccountDialog.this.spinner, new Object[0]);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            });
            return dropView;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup viewGroup) {
            if (convertView == null) {
                convertView = LayoutInflater.from(this.accountContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.tv_name);
            textView.setTextSize(13.0f);
            this.checkBox = (CheckBox) convertView.findViewById(R.id.checkbox);
            View viewFindViewById = convertView.findViewById(R.id.view);
            textView.setText(this.accountList.get(position).getTitle());
            this.checkBox.setVisibility(View.GONE);
            viewFindViewById.setVisibility(View.GONE);
            return convertView;
        }
    }

    @SuppressLint({"ValidFragment"})
    public DeleteAccountDialog(AccountSelectionListener accountSelectionListener) {
        this.accountSelectionListener = accountSelectionListener;
    }

    private void deleteAccount() {
        double deleteAccountAmount = this.accountBalance;
        if (deleteAccountAmount != 0.0d) {
            if (deleteAccountAmount <= 0.0d) {
                setAmount();
                return;
            } else {
                createDeletionTransferVoucher();
                return;
            }
        }
        int sync = this.account.getSync();
        this.account.setActive(2);
        this.account.setSync(0);
        if (QueryUtils.getAccountSyncState(this.account.getId().longValue()) == 1) {
            DataSyncService.saveAccountLocally(this.account, this.prefManager, true, sync, this.webServiceResponseHandler);
            return;
        }
        this.account.setSync(0);
        this.account.save();
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    public void deleteAccountOrSync() {
        this.account.getSync();
        this.account.setActive(2);
        if (QueryUtils.getAccountSyncState(this.account.getId().longValue()) == 1) {
            DataSyncService.saveAccountLocally(this.account, this.prefManager, true, 1, this.webServiceResponseHandler);
            return;
        }
        this.account.setSync(0);
        this.account.save();
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void getAccount() {
        if (getArguments() != null) {
            this.accountBalance = getArguments().getDouble("amount", 0.0d);
            Hkb_account hkb_account = (Hkb_account) new Gson().fromJson(getArguments().getString("account", ""), Hkb_account.class);
            this.account = hkb_account;
            hkb_account.setSync(0);
        }
    }

    private void configureDeletionStatus() {
        this.actionTextView.setEnabled(false);
        this.prefManager = new PrefManager(getContext());
        ViewUtils.tintTextViewBackground(this.actionTextView, ContextCompat.getColor(getContext(), R.color.hk_grey));
        double deleteAccountAmount = this.accountBalance;
        if (deleteAccountAmount == 0.0d) {
            this.actionTextView.setEnabled(true);
            this.actionTextView.setBackgroundColor(Color.parseColor("#FFFDD1D1"));
            this.actionTextView.setTextColor(Color.parseColor("#FF9D5252"));
            this.spinner.setVisibility(View.GONE);
            this.deleteTextView.setVisibility(View.GONE);
            this.descTextView.setText("This will permanently delete the account, all transactions made from this account will remain visible in history.");
            return;
        }
        if (deleteAccountAmount > 0.0d) {
            this.deleteTextView.setText("Account To");
            this.descTextView.setText("Since your current balance is not 0, please transfer your positive balance to any active account before you can permanently delete it.");
        } else {
            this.deleteTextView.setText("Account From");
            this.descTextView.setText("Since your current balance is not 0, please transfer the required amount from any active account before you can permanently delete it.");
        }
    }

    private void setSpinner(View viewInflate) {
        this.spinner = (Spinner) viewInflate.findViewById(R.id.sp_account);
        this.actionTextView = (TextView) viewInflate.findViewById(R.id.btn_action);
        this.descTextView = (TextView) viewInflate.findViewById(R.id.tv_desc);
        this.deleteTextView = (TextView) viewInflate.findViewById(R.id.delete_account_dialog_title);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
    }

    private void setAmount() {
        String deleteAccountText = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        double dAbs = Math.abs(this.accountBalance);
        long deleteAccountValue = DateUtils.currentTimeMillis();
        Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", deleteAccountText, dAbs, "Transfer for Account Deletion", "0", this.account.getId().longValue(), DateUtils.getYearFromDate(deleteAccountText), DateUtils.calculateText(deleteAccountText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(deleteAccountText.substring(3, 5)).intValue());
        hkb_voucher.setFlex3("0");
        hkb_voucher.setFlex4("1");
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setAccountname(this.account.getTitle());
        hkb_voucher.setUse_case("Transfer");
        long deleteTimestamp = DateUtils.currentTimeMillis();
        hkb_voucher.setId(Long.valueOf(deleteAccountValue));
        hkb_voucher.setRef_no(String.valueOf(deleteTimestamp));
        Hkb_voucher voucher = new Hkb_voucher("Transfer", "1", deleteAccountText, dAbs * (-1.0d), "Transfer for Account Deletion", String.valueOf(deleteAccountValue), this.deleteValue.longValue(), DateUtils.getYearFromDate(deleteAccountText), DateUtils.calculateText(deleteAccountText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(deleteAccountText.substring(3, 5)).intValue());
        voucher.setFlex3("0");
        voucher.setFlex4("1");
        voucher.setVch_currency(this.prefManager.getUserCurrecny());
        voucher.setAccountname(this.deleteText);
        voucher.setId(Long.valueOf(deleteTimestamp));
        voucher.setUse_case("Transfer");
        voucher.setRef_no(String.valueOf(deleteAccountValue));
        Hkb_voucher[] hkb_voucherArr = {hkb_voucher, voucher};
        int sync = hkb_voucherArr[0].getSync();
        if (QueryUtils.getAccountSyncState(this.deleteValue.longValue()) != 1 || QueryUtils.getAccountSyncState(this.account.getId().longValue()) != 1) {
            hkb_voucherArr[0].setSync(0);
            hkb_voucherArr[0].save();
            hkb_voucherArr[1].setSync(0);
            hkb_voucherArr[1].save();
            deleteAccountOrSync();
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
            return;
        }
        DataSyncService.saveVouchersAndNotify(this.prefManager, false, sync, new DeleteAccountSyncResponseHandler(), hkb_voucherArr);
    }

    private void createDeletionTransferVoucher() {
        String deleteAccountText = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        double dAbs = Math.abs(this.accountBalance);
        long deleteAccountValue = DateUtils.currentTimeMillis();
        Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", deleteAccountText, dAbs, "Transfer for Account Deletion", "0", this.deleteValue.longValue(), DateUtils.getYearFromDate(deleteAccountText), DateUtils.calculateText(deleteAccountText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(deleteAccountText.substring(3, 5)).intValue());
        hkb_voucher.setFlex3("0");
        hkb_voucher.setFlex4("1");
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setAccountname(this.deleteText);
        hkb_voucher.setUse_case("Transfer");
        long deletionValue = DateUtils.currentTimeMillis() + 1;
        hkb_voucher.setId(Long.valueOf(deleteAccountValue));
        hkb_voucher.setRef_no(String.valueOf(deletionValue));
        Hkb_voucher voucher = new Hkb_voucher("Transfer", "1", deleteAccountText, dAbs * (-1.0d), "Transfer for Account Deletion", String.valueOf(deleteAccountValue), this.account.getId().longValue(), DateUtils.getYearFromDate(deleteAccountText), DateUtils.calculateText(deleteAccountText), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(deleteAccountText.substring(3, 5)).intValue());
        voucher.setFlex3("0");
        voucher.setFlex4("1");
        voucher.setVch_currency(this.prefManager.getUserCurrecny());
        voucher.setAccountname(this.account.getTitle());
        voucher.setId(Long.valueOf(deletionValue));
        voucher.setUse_case("Transfer");
        voucher.setRef_no(String.valueOf(deleteAccountValue));
        Hkb_voucher[] hkb_voucherArr = {hkb_voucher, voucher};
        int sync = hkb_voucherArr[0].getSync();
        if (QueryUtils.getAccountSyncState(this.deleteValue.longValue()) != 1 || QueryUtils.getAccountSyncState(this.account.getId().longValue()) != 1) {
            hkb_voucherArr[0].setSync(0);
            hkb_voucherArr[0].save();
            hkb_voucherArr[1].setSync(0);
            hkb_voucherArr[1].save();
            deleteAccountOrSync();
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
            return;
        }
        DataSyncService.saveVouchersAndNotify(this.prefManager, false, sync, new DeleteAccountResponseHandler(), hkb_voucherArr);
    }

    @SuppressWarnings("unchecked")
    private void setupActiveAccountSpinner() {
        Hkb_account hkb_account = new Hkb_account();
        hkb_account.setId(0L);
        hkb_account.setTitle("Select active account");
        List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active=1 and id != ?", String.valueOf(this.account.getId()));
        listFind.add(0, hkb_account);
        AccountSpinnerAdapter accountSpinnerAdapter = new AccountSpinnerAdapter(getActivity(), (ArrayList<Hkb_account>) listFind);
        this.spinner.setAdapter((SpinnerAdapter) accountSpinnerAdapter);
        this.spinner.setOnItemSelectedListener(new ItemSelectedListener(accountSpinnerAdapter));
    }

    private void setupActionClickListeners() {
        this.actionTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_action) {
            deleteAccount();
        } else {
            if (id != R.id.iv_close) {
                return;
            }
            getDialog().dismiss();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_delete_account, viewGroup, false);
        getAccount();
        setSpinner(viewInflate);
        configureDeletionStatus();
        setupActiveAccountSpinner();
        setupActionClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public DeleteAccountDialog() {
    }
}
