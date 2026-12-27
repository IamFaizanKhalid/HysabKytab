package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.NitAgreeListener;

public class NitSubmissionDialog extends DialogFragment {


    private ImageView imageView;
    private TextView textView;
    private TextView cancelTextView;
    NitAgreeListener nitAgreeListener;

    public NitSubmissionDialog(NitAgreeListener nitAgreeListener) {
        this.nitAgreeListener = nitAgreeListener;
    }

    private void configureSubmissionDialog() {
        getDialog().setCanceledOnTouchOutside(false);
        getDialog().setCancelable(false);
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_continue);
        this.cancelTextView = (TextView) viewInflate.findViewById(R.id.tv_cancel);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.cancelTextView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.textView.setOnClickListener(clickedView -> {
            this.nitAgreeListener.onAgreed();
            getDialog().dismiss();
        });
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_nit_submission, viewGroup, false);
        setImageView(viewInflate);
        configureSubmissionDialog();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }
}
