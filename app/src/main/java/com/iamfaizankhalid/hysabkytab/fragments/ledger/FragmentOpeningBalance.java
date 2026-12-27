package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.dialogs.AccountExistDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.List;

public class FragmentOpeningBalance extends BaseFragment implements View.OnClickListener {
    private View openingView;

    private LinearLayout linearLayout;
    private LinearLayout negativeLinearLayout;
    private EditText editText;
    private String openingBalance;
    private String accountId;
    private TextView textView;
    private String accountType;
    private TextView addTextView;
    private EditText accountNameEditText;
    private String bankName;
    private String boxIcon;
    private ProgressDialog dialog;
    private Hkb_account account;
    private double openingAmount;
    private TextView titleTextView;
    private ImageView imageView;
    private PrefManager prefManager;
    private int openingValue = 0;
    private Boolean trueValue = Boolean.FALSE;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private boolean openingFlag = true;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            if (!errorMessage.isEmpty()) {
                new AccountExistDialog("Oops, looks like you had already created account with this title before. Use unique name to create a new account or simply add e.g. " + FragmentOpeningBalance.this.accountNameEditText.getText().toString() + " 1 or " + FragmentOpeningBalance.this.accountNameEditText.getText().toString() + " ABC").show(FragmentOpeningBalance.this.getChildFragmentManager(), "");
            }
            if (FragmentOpeningBalance.this.dialog != null) {
                FragmentOpeningBalance.this.dialog.dismiss();
            }
            ViewUtils.hideSoftKeyboard(FragmentOpeningBalance.this.getActivity());
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (FragmentOpeningBalance.this.dialog != null) {
                FragmentOpeningBalance.this.dialog.dismiss();
            }
            if (!FragmentOpeningBalance.this.trueValue.booleanValue()) {
                FragmentOpeningBalance.this.getActivity().finish();
                return null;
            }
            if (FragmentOpeningBalance.this.openingValue == 1) {
                FragmentOpeningBalance.this.getActivity().finish();
                return null;
            }
            FragmentOpeningBalance.this.popToPreviousFragment();
            BaseActivity.pushFragment(new FragmentDashboard());
            return null;
        }
    }

    class OpeningBalanceTextWatcher implements TextWatcher {
        OpeningBalanceTextWatcher(FragmentOpeningBalance textWatcherImplFragmentOpeningBalance) {
        }

        @Override
        public void afterTextChanged(Editable editable) {
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            if (charSequence.toString().contains(".")) {
                charSequence.toString().replace(".", "");
            }
        }
    }


    public void popToPreviousFragment() {
        FragmentManager supportFragmentManager = getActivity().getSupportFragmentManager();
        if (supportFragmentManager.getBackStackEntryCount() > 0) {
            supportFragmentManager.popBackStack(supportFragmentManager.getBackStackEntryAt(1).getId(), 1);
        }
    }

    private void loadOpeningBalance() {
        String openingBalanceText = this.openingBalance.replace(",", "");
        if (openingBalanceText != "") {
            double openingBalanceAmount = Double.parseDouble(openingBalanceText);
            this.openingAmount = openingBalanceAmount;
        } else {
            this.openingAmount = 0.0d;
        }
        String openingBalanceValue = String.valueOf(this.openingAmount);
        if (openingBalanceValue.endsWith(".0")) {
            this.editText.setText(openingBalanceValue.replace(".0", ""));
        } else if (openingBalanceValue.endsWith(".00")) {
            this.editText.setText(openingBalanceValue.replace(".00", ""));
        } else {
            this.editText.setText(FormatUtils.formatAmount(Math.abs(this.openingAmount), this.prefManager.getFormatLimit().intValue(), false));
        }
        if (this.prefManager.formatText(this.account.getId().toString()).equals("")) {
            this.accountNameEditText.setText(this.account.getTitle());
        } else {
            this.accountNameEditText.setText(this.prefManager.formatText(this.account.getId().toString()));
        }
        if (this.openingAmount >= 0.0d) {
            this.linearLayout.performClick();
        } else {
            this.negativeLinearLayout.performClick();
        }
        this.bankName = this.account.getBank_name();
        this.trueValue = Boolean.TRUE;
        this.addTextView.setText("Save Changes");
        setupClickListeners();
    }

    private void getAccType() {
        if (getArguments() != null) {
            this.accountType = getArguments().getString("acc_type", "Cash");
            this.bankName = getArguments().getString("bank_name", "");
            this.boxIcon = getArguments().getString("box_icon", "bt_1");
            this.account = (Hkb_account) new Gson().fromJson(getArguments().getString("account", ""), Hkb_account.class);
            this.openingBalance = getArguments().getString("opening_balance", "0");
            this.accountId = getArguments().getString("account_Id", "");
        }
    }

    public static void hideSoftKeyboard(Activity activity) {
        ((InputMethodManager) activity.getSystemService("input_method")).hideSoftInputFromWindow(activity.getWindow().getDecorView().getRootView().getWindowToken(), 0);
    }

    private void initOpeningBalanceScreen() {
        this.editText.setText("0");
        ToolbarController.configureToolbar(getActivity(), "opening_balance");
        if (this.accountType.equals("Bank")) {
            this.addTextView.setText("ADD BANK");
            this.accountNameEditText.setText(this.bankName);
        } else {
            this.addTextView.setText("ADD CASH ACCOUNT");
            this.negativeLinearLayout.setVisibility(View.VISIBLE);
            this.linearLayout.setVisibility(View.VISIBLE);
            this.openingFlag = true;
        }
        this.prefManager = new PrefManager(getActivity());
    }

    private void setEditText(View editView) {
        this.editText = (EditText) editView.findViewById(R.id.et_amount);
        this.accountNameEditText = (EditText) editView.findViewById(R.id.et_account_name);
        this.textView = (TextView) editView.findViewById(R.id.btn_change_currency);
        this.addTextView = (TextView) editView.findViewById(R.id.btn_add);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
        this.linearLayout = (LinearLayout) editView.findViewById(R.id.ll_positive);
        this.negativeLinearLayout = (LinearLayout) editView.findViewById(R.id.ll_negative);
    }

    private void setDialog(String openingBalanceText) {
        this.dialog = ProgressDialog.show(getActivity(), "", "Please wait");
        double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
        if (!this.openingFlag) {
            dDoubleValue *= -1.0d;
        }
        Hkb_account hkb_account = new Hkb_account(openingBalanceText, 0.0d, 0, "#000000", this.boxIcon, 1, dDoubleValue);
        int sync = hkb_account.getSync();
        hkb_account.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_account.setAcctype(this.accountType);
        hkb_account.setBank_name(this.bankName);
        hkb_account.setAccount_currency(new PrefManager(getActivity()).getUserCurrecny());
        hkb_account.setSync(0);
        hkb_account.setActive(1);
        DataSyncService.saveAccountLocally(hkb_account, new PrefManager(getActivity()), this.trueValue.booleanValue(), sync, this.webServiceResponseHandler);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.addTextView.setOnClickListener(this);
        this.negativeLinearLayout.setOnClickListener(this);
        this.linearLayout.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    private void updateBankNameDisplay() {
        if (this.bankName.equals("")) {
            return;
        }
        this.titleTextView.setText(this.bankName);
    }

    private void onOpeningBalanceChanged(String openingBalanceText) {
        double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
        this.prefManager.putString(this.accountId, this.accountNameEditText.getText().toString().trim());
        double openingBalanceAmount = (!this.openingFlag ? dDoubleValue < 0.0d : dDoubleValue > 0.0d) ? dDoubleValue * (-1.0d) : dDoubleValue * 1.0d;
        int sync = this.account.getSync();
        this.account.setTitle(openingBalanceText);
        this.account.setOpeningbalance(openingBalanceAmount);
        this.account.setActive(1);
        this.account.setSync(0);
        this.account.setAccount_currency(new PrefManager(getActivity()).getUserCurrecny());
        if (SugarRecord.count(Hkb_account.class, "UPPER(title) = ? and id != ?", new String[]{this.account.getTitle().toUpperCase(), String.valueOf(this.account.getId())}) != 0) {
            this.webServiceResponseHandler.onWebServiceError("Account Already Exist");
            return;
        }
        if (getFragmentManager().getBackStackEntryCount() != 0) {
            DataSyncService.saveAccountLocally(this.account, new PrefManager(getActivity()), this.trueValue.booleanValue(), sync, this.webServiceResponseHandler);
            getFragmentManager().popBackStack();
        }
    }

    private void hasValue() {
        String accountNameText = FormatUtils.trimTrailingSpaces(this.accountNameEditText.getText().toString());
        if (accountNameText.contains(".")) {
            accountNameText = accountNameText.replace(".", "");
        }
        if (Validation.validateAmount(getActivity(), this.editText.getText().toString(), "Please Enter Opening Balance", false) && Validation.validateName(getActivity(), this.accountNameEditText.getText().toString(), "Please enter account name")) {
            if (this.trueValue.booleanValue()) {
                if (SugarRecord.count(Hkb_account.class, "UPPER(title) = ? and id != ?", new String[]{accountNameText.toUpperCase(), String.valueOf(this.account.getId())}) != 0) {
                    this.webServiceResponseHandler.onWebServiceError("Account Already Exist");
                    return;
                } else {
                    onOpeningBalanceChanged(accountNameText);
                    return;
                }
            }
            List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "UPPER(title) = ?", accountNameText.toUpperCase());
            if (listFind.size() == 0) {
                setDialog(accountNameText);
            } else if (listFind.get(0).getActive() == 1) {
                this.webServiceResponseHandler.onWebServiceError("Account Already Exist");
            } else {
                setDialog(accountNameText);
            }
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add:
                try {
                    if (TextUtils.isEmpty(this.accountNameEditText.getText().toString())) {
                        ViewUtils.hideSoftKeyboard(getContext());
                        SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Invalid account name", -1);
                    } else if (this.accountNameEditText.getText().toString().length() < 3) {
                        ViewUtils.hideSoftKeyboard(getContext());
                        SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Invalid account name", -1);
                    } else {
                        hasValue();
                    }
                    return;
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                break;
            case R.id.btn_change_currency:
                BaseActivity.pushFragment(new FragmentCurrency());
                return;
            case R.id.icon_right:
                break;
            case R.id.ll_negative:
                this.editText.setHint("Rs -5000");
                this.openingFlag = false;
                ViewUtils.tintLinearLayoutBackground(this.linearLayout, ContextCompat.getColor(getContext(), R.color.white));
                ViewUtils.tintLinearLayoutBackground(this.negativeLinearLayout, ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                return;
            case R.id.ll_positive:
                this.editText.setHint("Rs 5000");
                this.openingFlag = true;
                ViewUtils.tintLinearLayoutBackground(this.linearLayout, ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                ViewUtils.tintLinearLayoutBackground(this.negativeLinearLayout, ContextCompat.getColor(getContext(), R.color.white));
                return;
            default:
                return;
        }
        if (this.trueValue.booleanValue()) {
            getActivity().getSupportFragmentManager().popBackStack();
        } else {
            getActivity().finish();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        try {
            this.openingView = layoutInflater.inflate(R.layout.fragment_opening_balance, viewGroup, false);
            getAccType();
            setEditText(this.openingView);
            setupClickListeners();
            initOpeningBalanceScreen();
            updateBankNameDisplay();
            this.accountNameEditText.requestFocus();
            this.accountNameEditText.addTextChangedListener(new OpeningBalanceTextWatcher(this));
            if (this.account != null) {
                loadOpeningBalance();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return this.openingView;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        hideSoftKeyboard(getActivity());
    }
}
