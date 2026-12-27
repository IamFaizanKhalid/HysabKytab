package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.dialogs.NitSubmissionDialog;
import com.iamfaizankhalid.hysabkytab.listeners.NitAgreeListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import org.json.JSONException;

public class FragmentNitForm extends Fragment implements View.OnClickListener {
    NitAgreeListener nitAgreeListener;
    ProgressBar progressBar;
    LinearLayout linearLayout;

    Spinner spinner;
    EditText editText;
    EditText emailEditText;
    EditText phonenumberEditText;
    EditText cnicEditText;
    TextView proceedBtnTextView;
    int nitValue;
    String nameText;
    String emailText;
    String phonenumberText;
    String cnicText;
    Boolean nitFlag;
    Boolean nitFormFlag;
    View nitView;
    DataSyncService dataSyncService;

    private void handleNitAgreed() {
        Toast.makeText(this.getContext(), "Request saved locally", Toast.LENGTH_SHORT).show();
    }

    private boolean handleEditorAction(TextView textView, int editorValue, KeyEvent keyEvent) {
        ViewUtils.hideSoftKeyboard(this.getContext());
        this.cnicEditText.clearFocus();
        this.spinner.requestFocus();
        this.spinner.performClick();
        return true;
    }

    class ResponseHandler implements WebServiceResponseInterface {

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentNitForm.this.linearLayout.setVisibility(View.VISIBLE);
            FragmentNitForm.this.progressBar.setVisibility(View.GONE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentNitForm.this.linearLayout.setVisibility(View.VISIBLE);
            FragmentNitForm.this.progressBar.setVisibility(View.GONE);
            return null;
        }
    }

    public FragmentNitForm() {
        Boolean bool = Boolean.FALSE;
        this.nitFlag = bool;
        this.nitFormFlag = bool;
        this.nitAgreeListener = this::handleNitAgreed;
    }

    public void loadNitDetails(int nitFormValue) {
        this.dataSyncService.loadFlyers(nitFormValue, new ResponseHandler());
    }

    public void getNicDetailsId() {
        this.dataSyncService = new DataSyncService();
        getArguments().getLong("nicDetails_id", 0L);
        this.linearLayout.setVisibility(View.GONE);
        this.progressBar.setVisibility(View.VISIBLE);
        this.cnicEditText.setOnEditorActionListener(this::handleEditorAction);
    }

    public void setSpinner(View viewInflate) {
        this.spinner = (Spinner) viewInflate.findViewById(R.id.et_city);
        this.cnicEditText = (EditText) viewInflate.findViewById(R.id.et_cnic);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_name);
        this.emailEditText = (EditText) viewInflate.findViewById(R.id.et_email);
        this.proceedBtnTextView = (TextView) viewInflate.findViewById(R.id.proceed_btn);
        this.phonenumberEditText = (EditText) viewInflate.findViewById(R.id.et_phonenumber);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_circle);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.linearLayout_NitForm);
    }

    public void setupClickListeners() {
        this.proceedBtnTextView.setOnClickListener(this);
    }

    public void submitNitForm() throws JSONException {
    }

    public void validateNitForm() {
        this.nameText = this.editText.getText().toString();
        this.emailText = this.emailEditText.getText().toString();
        this.phonenumberText = this.phonenumberEditText.getText().toString();
        this.cnicText = this.cnicEditText.getText().toString();
        this.spinner.getSelectedItem().toString();
        if (this.nameText.equals("") || this.emailText.equals("")) {
            SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Please fill all the fields", -1);
            return;
        }
        try {
            if (!this.nitFlag.booleanValue() && !this.nitFormFlag.booleanValue()) {
                new NitSubmissionDialog(this.nitAgreeListener).show(getFragmentManager(), "");
            } else {
                if (this.phonenumberText.equals("") || this.cnicText.equals("")) {
                    SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Please fill all the fields", -1);
                    return;
                }
                if (this.phonenumberText.length() != 11 || !this.phonenumberText.matches("^0?3(?:[0-46]\\d|55)\\d{7}$")) {
                    SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Please provide valid phone number", -1);
                } else {
                    if (this.cnicText.length() != 13) {
                        SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Please provide valid cnic", -1);
                        return;
                    }
                    new NitSubmissionDialog(this.nitAgreeListener).show(getFragmentManager(), "");
                }
            }
        } catch (Exception unused) {
        }
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() == R.id.proceed_btn) {
            validateNitForm();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_nit_form, viewGroup, false);
        this.nitView = viewInflate;
        setSpinner(viewInflate);
        getNicDetailsId();
        setupClickListeners();
        return this.nitView;
    }
}
