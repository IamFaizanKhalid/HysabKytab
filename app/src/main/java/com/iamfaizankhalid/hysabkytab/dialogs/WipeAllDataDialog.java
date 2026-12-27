package com.iamfaizankhalid.hysabkytab.dialogs;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.WipeAllDataListener;
import com.iamfaizankhalid.hysabkytab.utilities.NetworkUtility;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;

public class WipeAllDataDialog extends DialogFragment {


    private TextView textView;
    private TextView wipeServerTextView;
    private TextView cancelTextView;
    private ImageView imageView;
    private WipeAllDataListener wipeAllDataListener;
    private ProgressDialog dialog;

    public WipeAllDataDialog(WipeAllDataListener wipeAllDataListener) {
        this.wipeAllDataListener = wipeAllDataListener;
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_wipe_local);
        this.wipeServerTextView = (TextView) viewInflate.findViewById(R.id.tv_wipe_server);
        this.cancelTextView = (TextView) viewInflate.findViewById(R.id.tv_cancel);
    }

    private void setupDialogListeners() {
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.cancelTextView.setOnClickListener(clickedView -> getDialog().dismiss());
        this.textView.setOnClickListener(clickedView -> this.wipeAllDataListener.onWipeProgress(0, this.dialog));
        this.wipeServerTextView.setOnClickListener(clickedView -> wipeFromServer());
    }

    private void wipeFromServer() {
        if (!NetworkUtility.hasNetworkConnection(getContext())) {
            SnackBarUtils.showWarningSnackbar(getView(), "Check your internet connection.", 2000);
            return;
        }
        getDialog().dismiss();
        ProgressDialog progressDialogShow = ProgressDialog.show(getContext(), "", "Wiping data..");
        this.dialog = progressDialogShow;
        progressDialogShow.show();
        this.wipeAllDataListener.onWipeProgress(1, this.dialog);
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
