package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.RestoreSkipListener;

public class ConfirmationDialog extends DialogFragment {


    private TextView textView;
    private TextView descriptionTextView;
    private TextView yesTextView;
    private TextView noTextView;
    private ImageView imageView;
    private RestoreSkipListener restoreSkipListener;
    private String confirmationText;
    private String confirmationValue;
    private boolean handled;

    public ConfirmationDialog(String confirmationText, String confirmationValue, RestoreSkipListener restoreSkipListener) {
        this.confirmationText = confirmationText;
        this.confirmationValue = confirmationValue;
        this.restoreSkipListener = restoreSkipListener;
    }

    private void bindDialogContent() {
        this.textView.setText(this.confirmationText);
        this.descriptionTextView.setText(this.confirmationValue);
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.yesTextView = (TextView) viewInflate.findViewById(R.id.btn_yes);
        this.noTextView = (TextView) viewInflate.findViewById(R.id.btn_no);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.descriptionTextView = (TextView) viewInflate.findViewById(R.id.tv_description);
    }

    private void setupActionClickListeners() {
        this.imageView.setOnClickListener(clickedView -> dismissOnce());
        this.noTextView.setOnClickListener(clickedView -> dismissOnce());
        this.yesTextView.setOnClickListener(clickedView -> {
            if (this.handled) {
                return;
            }
            this.handled = true;
            dismissAllowingStateLoss();
            if (this.restoreSkipListener != null) {
                this.restoreSkipListener.onConfirmed(1);
            }
        });
    }

    private void dismissOnce() {
        if (this.handled) {
            return;
        }
        this.handled = true;
        dismissAllowingStateLoss();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_confirmation, viewGroup, false);
        setImageView(viewInflate);
        setupActionClickListeners();
        bindDialogContent();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }
}
