package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;

public class ReminderIntervalDialog extends DialogFragment {


    private IntervalListener intervalListener;
    private RadioGroup intervalRadioGroup;
    private ImageView imageView;
    private ImageView closeImageView;


    @SuppressLint({"ValidFragment"})
    public ReminderIntervalDialog(IntervalListener intervalListener) {
        this.intervalListener = intervalListener;
    }

    private void bindViews(View viewInflate) {
        this.intervalRadioGroup = (RadioGroup) viewInflate.findViewById(R.id.rg_interval);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_back);
        this.closeImageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
    }

    private void setupDialogListeners() {
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.closeImageView.setOnClickListener(clickedView -> getDialog().dismiss());
    }

    private void setupIntervalListener() {
        this.intervalRadioGroup.setOnCheckedChangeListener((radioGroup, isChecked) -> {
            this.intervalListener.onIntervalSelected(isChecked, ((RadioButton) radioGroup.findViewById(isChecked)).getText().toString());
            getDialog().dismiss();
        });
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_interval_reminder, viewGroup, false);
        bindViews(viewInflate);
        setupIntervalListener();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        setupDialogListeners();
        return viewInflate;
    }

    public ReminderIntervalDialog() {
    }
}
