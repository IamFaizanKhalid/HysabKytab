package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.List;

public class FragmentReceiveablePayable extends BaseFragment implements View.OnClickListener {

    private LinearLayout linearLayout;
    private LinearLayout negativeLinearLayout;
    private TextView textView;
    private EditText editText;
    private TextView addTextView;
    private EditText personNameEditText;
    private ProgressDialog dialog;
    private Hkb_account account;
    private String openingBalance;
    private String accountId;
    private TextView titleTextView;
    private ImageView imageView;
    private PrefManager prefManager;
    private boolean receiveableFlag = false;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private boolean receiveablePayableFlag = true;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            SnackBarUtils.showWarningSnackbar(FragmentReceiveablePayable.this.getActivity().findViewById(android.R.id.content), errorMessage, -1);
            if (FragmentReceiveablePayable.this.dialog != null) {
                FragmentReceiveablePayable.this.dialog.dismiss();
            }
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (!FragmentReceiveablePayable.this.receiveableFlag) {
                Intent intent = new Intent();
                intent.putExtra("refresh", true);
                FragmentReceiveablePayable.this.getActivity().setResult(-1, intent);
                FragmentReceiveablePayable.this.getActivity().finish();
            } else if (FragmentReceiveablePayable.this.getActivity() != null) {
                FragmentReceiveablePayable.this.popToPreviousFragment();
            }
            BaseActivity.pushFragment(new FragmentDashboard());
            return null;
        }
    }


    class PersonAccountSaveResponseHandler implements WebServiceResponseInterface {
        PersonAccountSaveResponseHandler() {
        }

        @Override
        public void onWebServiceError(String personAccountSaveResponseText) {
            if (personAccountSaveResponseText != null || !personAccountSaveResponseText.isEmpty()) {
                SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), personAccountSaveResponseText, -1);
            }
            FragmentReceiveablePayable.this.dialog.dismiss();
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentReceiveablePayable.this.dialog.dismiss();
            Intent intent = new Intent();
            intent.putExtra("refresh", true);
            FragmentReceiveablePayable.this.getActivity().setResult(-1, intent);
            FragmentReceiveablePayable.this.getActivity().finish();
            return null;
        }
    }

    public void popToPreviousFragment() {
        FragmentManager supportFragmentManager = getActivity().getSupportFragmentManager();
        if (supportFragmentManager.getBackStackEntryCount() > 0) {
            supportFragmentManager.popBackStack(supportFragmentManager.getBackStackEntryAt(1).getId(), 1);
        }
    }

    private void loadReceiveablePayableData() {
        try {
            this.editText.setText(this.openingBalance);
            if (this.prefManager.formatText(this.account.getId().toString()).equals("")) {
                this.personNameEditText.setText(this.account.getTitle());
            } else {
                this.personNameEditText.setText(this.prefManager.formatText(this.account.getId().toString()));
            }
            if (Double.valueOf(Double.parseDouble(this.openingBalance.replace(",", ""))).doubleValue() > 0.0d) {
                this.linearLayout.performClick();
            } else {
                this.negativeLinearLayout.performClick();
            }
            this.receiveableFlag = true;
            this.addTextView.setText("Save Changes");
            this.titleTextView.setText("Edit Person");
            setupClickListeners();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void getAccount() {
        if (getArguments() != null) {
            this.account = (Hkb_account) new Gson().fromJson(getArguments().getString("account", ""), Hkb_account.class);
            this.accountId = getArguments().getString("account_Id", "");
            this.openingBalance = getArguments().getString("opening_balance", "0");
        }
    }

    private void initReceiveablePayableScreen() {
        ToolbarController.configureToolbar(getActivity(), "add_person");
        this.prefManager = new PrefManager(getActivity());
    }

    private void setEditText(View viewInflate) {
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount);
        this.personNameEditText = (EditText) viewInflate.findViewById(R.id.et_person_name);
        this.addTextView = (TextView) viewInflate.findViewById(R.id.btn_add);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_change_currency);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_positive);
        this.negativeLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_negative);
    }

    private void setDialog(String receiveablePayableText) {
        this.dialog = ProgressDialog.show(getContext(), "", "Please wait..");
        double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
        if (!this.receiveablePayableFlag) {
            dDoubleValue *= -1.0d;
        }
        Hkb_account hkb_account = new Hkb_account(receiveablePayableText, 0.0d, 0, "#000", "@drawable/bt_1", 1, dDoubleValue);
        int sync = hkb_account.getSync();
        hkb_account.setSync(0);
        hkb_account.setAcctype("Person");
        hkb_account.setAccount_currency(new PrefManager(getActivity()).getUserCurrecny());
        DataSyncService.saveAccountLocally(hkb_account, new PrefManager(getActivity()), false, sync, new PersonAccountSaveResponseHandler());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.addTextView.setOnClickListener(this);
        this.linearLayout.setOnClickListener(this);
        this.negativeLinearLayout.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    private void updateReceiveablePayableAmount(String receiveablePayableText) {
        double dDoubleValue = FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue();
        this.prefManager.putString(this.accountId, receiveablePayableText);
        double receiveablePayableAmount = (!this.receiveablePayableFlag ? dDoubleValue < 0.0d : dDoubleValue > 0.0d) ? dDoubleValue * (-1.0d) : dDoubleValue * 1.0d;
        int sync = this.account.getSync();
        this.account.setTitle(receiveablePayableText);
        this.account.setOpeningbalance(receiveablePayableAmount);
        this.account.setActive(1);
        this.account.setSync(0);
        this.account.setAccount_currency(new PrefManager(getActivity()).getUserCurrecny());
        DataSyncService.saveAccountLocally(this.account, new PrefManager(getActivity()), this.receiveableFlag, sync, this.webServiceResponseHandler);
        getFragmentManager().popBackStack();
    }

    private void hasValue() {
        String personNameText = FormatUtils.trimTrailingSpaces(this.personNameEditText.getText().toString());
        if (personNameText.contains(".")) {
            personNameText = personNameText.replace(".", "");
        }
        if (Validation.validateAmount(getActivity(), this.editText.getText().toString(), "Please Enter Opening Balance", false) && Validation.validateName(getActivity(), this.personNameEditText.getText().toString(), "Please enter account name")) {
            if (this.receiveableFlag) {
                if (SugarRecord.count(Hkb_account.class, "UPPER(title) = ? and id != ?", new String[]{personNameText.toUpperCase(), String.valueOf(this.account.getId())}) != 0) {
                    this.webServiceResponseHandler.onWebServiceError("Account Already Exist");
                    return;
                } else {
                    updateReceiveablePayableAmount(personNameText);
                    return;
                }
            }
            List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "UPPER(title) = ?", personNameText.toUpperCase());
            if (listFind.size() == 0) {
                setDialog(personNameText);
            } else if (listFind.get(0).getActive() == 1) {
                this.webServiceResponseHandler.onWebServiceError("Account Already Exist");
            } else {
                setDialog(personNameText);
            }
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add:
                if (TextUtils.isEmpty(this.personNameEditText.getText().toString())) {
                    ViewUtils.hideSoftKeyboard(getContext());
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Invalid person name", -1);
                } else if (this.personNameEditText.getText().toString().length() < 3) {
                    ViewUtils.hideSoftKeyboard(getContext());
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Invalid person name", -1);
                } else if (this.personNameEditText.getText().toString().substring(0, 1).contains(" ") || this.personNameEditText.getText().toString().substring(0, 2).contains(" ")) {
                    ViewUtils.hideSoftKeyboard(getContext());
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Invalid person name", -1);
                } else {
                    hasValue();
                }
                break;
            case R.id.btn_change_currency:
                BaseActivity.pushFragment(new FragmentCurrency());
                break;
            case R.id.icon_right:
                if (!this.receiveableFlag) {
                    getActivity().finish();
                } else {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                break;
            case R.id.ll_negative:
                this.receiveablePayableFlag = false;
                ViewUtils.tintLinearLayoutBackground(this.linearLayout, ContextCompat.getColor(getContext(), R.color.white));
                ViewUtils.tintLinearLayoutBackground(this.negativeLinearLayout, ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                break;
            case R.id.ll_positive:
                this.receiveablePayableFlag = true;
                ViewUtils.tintLinearLayoutBackground(this.linearLayout, ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                ViewUtils.tintLinearLayoutBackground(this.negativeLinearLayout, ContextCompat.getColor(getContext(), R.color.white));
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_receveable_payable, viewGroup, false);
        getAccount();
        setEditText(viewInflate);
        initReceiveablePayableScreen();
        this.personNameEditText.requestFocus();
        setupClickListeners();
        if (this.account != null) {
            loadReceiveablePayableData();
        }
        return viewInflate;
    }
}
