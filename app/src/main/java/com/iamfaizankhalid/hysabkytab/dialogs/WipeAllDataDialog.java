package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.WipeAllDataListener;

public class WipeAllDataDialog extends DialogFragment {

    private TextView wipeLocalTextView;
    private TextView cancelTextView;
    private ImageView imageView;
    private WipeAllDataListener wipeAllDataListener;

    public WipeAllDataDialog(WipeAllDataListener wipeAllDataListener) {
        this.wipeAllDataListener = wipeAllDataListener;
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.wipeLocalTextView = (TextView) viewInflate.findViewById(R.id.tv_wipe_local);
        this.cancelTextView = (TextView) viewInflate.findViewById(R.id.tv_cancel);
    }

    private void setupDialogListeners() {
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.cancelTextView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.wipeLocalTextView.setOnClickListener(clickedView -> {
            getDialog().dismiss();
            this.wipeAllDataListener.onWipeLocalData();
        });
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_wipe_all_data, viewGroup, false);
        setImageView(viewInflate);
        setupDialogListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }
}
