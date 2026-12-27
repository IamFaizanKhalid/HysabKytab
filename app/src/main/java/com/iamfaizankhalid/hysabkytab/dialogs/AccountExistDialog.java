package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;

public class AccountExistDialog extends DialogFragment {


    private TextView textView;
    private TextView okayTextView;
    private String accountText;

    public AccountExistDialog(String accountExistText) {
        this.accountText = accountExistText;
    }

    private void bindDialogMessage() {
        this.textView.setText(this.accountText);
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_description);
        this.okayTextView = (TextView) viewInflate.findViewById(R.id.tv_okay);
    }

    private void setupClickListeners() {
        this.okayTextView.setOnClickListener(clickedView -> dismiss());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_account_exist, viewGroup, false);
        bindViews(viewInflate);
        setupClickListeners();
        bindDialogMessage();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }
}
