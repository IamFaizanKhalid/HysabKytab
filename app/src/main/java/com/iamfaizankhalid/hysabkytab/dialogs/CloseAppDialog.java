package com.iamfaizankhalid.hysabkytab.dialogs;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.OnBoardActivity;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class CloseAppDialog extends DialogFragment {


    TextView textView;
    ImageView imageView;
    PrefManager prefManager;

    private void initializeCloseAppDialog() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_action);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(clickedView -> {
            DataMaintenanceUtils.deleteAllRecords(getContext());
            this.prefManager.clearPreferences();
            startActivity(new Intent(getContext(), (Class<?>) OnBoardActivity.class));
            getActivity().finish();
        });
        this.imageView.setOnClickListener(clickedView -> dismiss());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.close_app_dialog, viewGroup, false);
        bindViews(viewInflate);
        initializeCloseAppDialog();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        getDialog().setCanceledOnTouchOutside(false);
        setCancelable(false);
        return viewInflate;
    }
}
