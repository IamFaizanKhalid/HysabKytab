package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;

public class OneButtonDialog extends DialogFragment {


    private ButtonClickListener buttonClickListener;
    private ImageView imageView;
    private TextView textView;
    private TextView titleTextView;
    private TextView descTextView;
    private String action;
    private String title;
    private String description;
    private boolean isDelete;

    @SuppressLint({"ValidFragment"})
    public OneButtonDialog(ButtonClickListener buttonClickListener) {
        this.buttonClickListener = buttonClickListener;
    }

    private void getTitle() {
        if (getArguments() != null) {
            this.title = getArguments().getString("title", "");
            this.description = getArguments().getString("desc", "");
            this.action = getArguments().getString("action", "");
            this.isDelete = getArguments().getBoolean("is_delete", false);
        }
    }

    private void bindDialogContent() {
        this.descTextView.setText(this.description);
        this.titleTextView.setText(this.title);
        this.textView.setText(this.action);
        if (this.isDelete) {
            this.textView.setBackgroundColor(Color.parseColor("#FFFDD1D1"));
            this.textView.setTextColor(Color.parseColor("#FF9D5252"));
        }
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_action);
        this.titleTextView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.descTextView = (TextView) viewInflate.findViewById(R.id.tv_desc);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.textView.setOnClickListener(clickedView -> {
            this.buttonClickListener.hasSaving();
            getDialog().dismiss();
        });
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_one_button, viewGroup, false);
        getTitle();
        setImageView(viewInflate);
        bindDialogContent();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public OneButtonDialog() {
    }
}
