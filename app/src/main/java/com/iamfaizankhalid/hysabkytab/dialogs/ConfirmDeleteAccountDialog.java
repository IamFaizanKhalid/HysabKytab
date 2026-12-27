package com.iamfaizankhalid.hysabkytab.dialogs;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.PasscodeActivity;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountDeleteFeedbackFormListener;
import com.iamfaizankhalid.hysabkytab.listeners.AccountRemoveProfileListener;
import com.iamfaizankhalid.hysabkytab.models.AccountDeleteFormData;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;

public class ConfirmDeleteAccountDialog extends DialogFragment {


    private TextView noTextView;
    private TextView yesTextView;
    private TextView titleTextView;
    private TextView descriptionTextView;
    private ImageView imageView;
    private PrefManager prefManager;
    private String confirmText;
    private String confirmDeleteAccountText;
    private String confirmValue;
    private String confirmDeleteAccountValue;
    private String confirmationAction;
    private Context confirmContext;
    private AccountDeleteFormData accountDeleteFormData;
    private AccountDeleteFeedbackFormListener accountDeleteFeedbackFormListener;
    private AccountRemoveProfileListener accountRemoveProfileListener;

    public ConfirmDeleteAccountDialog(String confirmText, String confirmDeleteAccountText, String confirmationAction, String confirmValue, String confirmDeleteAccountValue, Context context, AccountRemoveProfileListener accountRemoveProfileListener, TextView textView) {
        this.confirmText = confirmText;
        this.confirmDeleteAccountText = confirmDeleteAccountText;
        this.confirmValue = confirmValue;
        this.confirmDeleteAccountValue = confirmDeleteAccountValue;
        this.confirmationAction = confirmationAction;
        this.confirmContext = context;
        this.accountRemoveProfileListener = accountRemoveProfileListener;
    }

    private void bindConfirmationContent() {
        getDialog().setCanceledOnTouchOutside(false);
        getDialog().setCancelable(false);
        this.prefManager = new PrefManager(getActivity());
        this.titleTextView.setText(this.confirmText);
        this.descriptionTextView.setText(this.confirmDeleteAccountText);
        this.yesTextView.setText(this.confirmDeleteAccountValue);
        this.noTextView.setText(this.confirmValue);
        if (this.confirmationAction == "confirm_delete") {
            this.yesTextView.setTextColor(this.confirmContext.getResources().getColor(R.color.deleteAccount));
        } else {
            this.yesTextView.setTextColor(this.confirmContext.getResources().getColor(R.color.colorPrimaryDark));
        }
    }

    private void bindViews(View viewInflate) {
        this.noTextView = (TextView) viewInflate.findViewById(R.id.btn_no);
        this.yesTextView = (TextView) viewInflate.findViewById(R.id.btn_yes);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.titleTextView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.descriptionTextView = (TextView) viewInflate.findViewById(R.id.tv_description);
    }

    private void setupActionClickListeners() {
        this.yesTextView.setOnClickListener(clickedView -> confirmAction());
        this.noTextView.setOnClickListener(clickedView -> dismiss());
        this.imageView.setOnClickListener(clickedView -> dismiss());
    }

    private void confirmAction() {
        if (this.confirmationAction != "confirm_delete") {
            dismiss();
            this.accountDeleteFeedbackFormListener.onAccountDeletionSubmitted(this.accountDeleteFormData);
            return;
        }
        dismiss();
        if (!Utils.checkContext(getContext())) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Please check your internet connection", -1);
            return;
        }
        if (!this.prefManager.isPinSet().booleanValue()) {
            this.accountRemoveProfileListener.onAccountProfileRemoved(this.prefManager.getName().get("branch_id"));
            dismiss();
            return;
        }
        Intent intent = new Intent(getActivity(), (Class<?>) PasscodeActivity.class);
        intent.putExtra("setting", "account_delete");
        startActivity(intent);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_confirm_delete_account, viewGroup, false);
        bindViews(viewInflate);
        bindConfirmationContent();
        setupActionClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public ConfirmDeleteAccountDialog(String confirmText, String confirmDeleteAccountText, String confirmationAction, String confirmValue, String confirmDeleteAccountValue, Context context, AccountDeleteFormData accountDeleteFormData, AccountDeleteFeedbackFormListener accountDeleteFeedbackFormListener) {
        this.confirmText = confirmText;
        this.confirmDeleteAccountText = confirmDeleteAccountText;
        this.confirmValue = confirmValue;
        this.confirmDeleteAccountValue = confirmDeleteAccountValue;
        this.confirmationAction = confirmationAction;
        this.confirmContext = context;
        this.accountDeleteFormData = accountDeleteFormData;
        this.accountDeleteFeedbackFormListener = accountDeleteFeedbackFormListener;
    }

    public ConfirmDeleteAccountDialog() {
    }
}
