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
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;

public class IntervalDialog extends DialogFragment implements View.OnClickListener {


    private IntervalListener intervalListener;
    private RadioButton button;
    private RadioGroup intervalRadioGroup;
    private ImageView imageView;


    @SuppressLint({"ValidFragment"})
    public IntervalDialog(IntervalListener intervalListener) {
        this.intervalListener = intervalListener;
    }

    private void bindSelectedInterval() {
        String interval = new PrefManager(getActivity()).getInterval();
        switch (interval) {
            case "HALF_YEARLY":
                this.intervalRadioGroup.check(R.id.rb_half_yearly);
                break;
            case "ALL_TIME":
                this.intervalRadioGroup.check(R.id.rb_all_time);
                break;
            case "YEARLY":
                this.intervalRadioGroup.check(R.id.rb_yearly);
                break;
            case "QUARTERLY":
                this.intervalRadioGroup.check(R.id.rb_quarterly);
                break;
            case "MONTHLY":
                this.intervalRadioGroup.check(R.id.rb_monthly);
                break;
        }
    }

    private void setButton(View viewInflate) {
        this.button = (RadioButton) viewInflate.findViewById(R.id.tv_custom_interval);
        this.intervalRadioGroup = (RadioGroup) viewInflate.findViewById(R.id.rg_interval);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
    }

    private void setupClickListeners() {
        this.button.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    private void setupIntervalRadioListener() {
        this.intervalRadioGroup.setOnCheckedChangeListener((radioGroup, isChecked) -> {
            this.intervalListener.onIntervalSelected(isChecked, "");
            getDialog().dismiss();
        });
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.iv_close) {
            getDialog().dismiss();
        } else {
            if (id != R.id.tv_custom_interval) {
                return;
            }
            new DateIntervalDialog().show(getFragmentManager(), "");
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_interval, viewGroup, false);
        setButton(viewInflate);
        bindSelectedInterval();
        setupClickListeners();
        setupIntervalRadioListener();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public IntervalDialog() {
    }
}
