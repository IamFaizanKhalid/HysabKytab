package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.OnBoardActivity;
import com.iamfaizankhalid.hysabkytab.dialogs.ConfirmDeleteAccountDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountDeleteFeedbackFormListener;
import com.iamfaizankhalid.hysabkytab.models.AccountDeleteFormData;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class FragmentDeleteAccountFeedbackForm extends Fragment implements View.OnClickListener {

    View deleteView;
    RatingBar ratingBar;
    EditText editText;
    RadioGroup reasonsRadiogroup;
    TextView textView;
    TextView exitTextView;
    PrefManager prefManager;
    String radioButtonText = "";
    public AccountDeleteFeedbackFormListener accountDeleteFeedbackFormListener = accountDeleteFormData -> {
        FragmentTransaction fragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, new FragmentDeleteAccountGoodbye());
        fragmentTransaction.addToBackStack("tag");
        fragmentTransaction.commit();
    };

    private void onReasonChanged(RadioGroup radioGroup, int isChecked) {
        int iIndexOfChild = radioGroup.indexOfChild((RadioButton) radioGroup.findViewById(isChecked));
        RadioButton radioButton = (RadioButton) this.deleteView.findViewById(radioGroup.getCheckedRadioButtonId());
        this.radioButtonText = radioButton.getText().toString();
        if (iIndexOfChild == 5) {
            this.editText.setVisibility(View.VISIBLE);
        } else {
            this.editText.setVisibility(View.GONE);
        }
    }

    private void setupReasonSelectionListener() {
        this.reasonsRadiogroup.setOnCheckedChangeListener(this::onReasonChanged);
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void setRatingBar(View ratingView) {
        this.ratingBar = (RatingBar) ratingView.findViewById(R.id.rating);
        this.editText = (EditText) ratingView.findViewById(R.id.et_otherReason);
        this.reasonsRadiogroup = (RadioGroup) ratingView.findViewById(R.id.reasons_RadioGroup);
        this.textView = (TextView) ratingView.findViewById(R.id.btn_actionSendFeedback);
        this.exitTextView = (TextView) ratingView.findViewById(R.id.btn_exit);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.exitTextView.setOnClickListener(this);
    }

    private void submitFeedback() {
        String string = this.editText.getText().toString();
        String deleteAccountFeedbackFormText = this.radioButtonText;
        Float fValueOf = Float.valueOf(this.ratingBar.getRating());
        AccountDeleteFormData accountDeleteFormData = new AccountDeleteFormData(deleteAccountFeedbackFormText, string, fValueOf.floatValue());
        if (accountDeleteFormData.getText().isEmpty() && accountDeleteFormData.getAmount() == 0.0d && accountDeleteFormData.getOtherReasonMessage().isEmpty() && accountDeleteFormData.getAmount() == 0.0d && accountDeleteFormData.getText().isEmpty()) {
            new ConfirmDeleteAccountDialog("Submit Form?", "You haven’t filled any fields. Are you sure you want to submit the form?", "submit_form", "BACK", "SUBMIT FORM", getActivity(), accountDeleteFormData, this.accountDeleteFeedbackFormListener).show(getFragmentManager(), "");
        } else {
            this.accountDeleteFeedbackFormListener.onAccountDeletionSubmitted(accountDeleteFormData);
        }
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_actionSendFeedback) {
            submitFeedback();
            return;
        }
        if (id != R.id.btn_exit) {
            return;
        }
        DataMaintenanceUtils.deleteAllRecords(getContext());
        this.prefManager.clearPreferences();
        startActivity(new Intent(getContext(), (Class<?>) OnBoardActivity.class));
        getActivity().finish();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.deleteView = layoutInflater.inflate(R.layout.fragment_delete_account_feedback_form, viewGroup, false);
        initPrefManager();
        setRatingBar(this.deleteView);
        setupReasonSelectionListener();
        setupClickListeners();
        return this.deleteView;
    }
}
