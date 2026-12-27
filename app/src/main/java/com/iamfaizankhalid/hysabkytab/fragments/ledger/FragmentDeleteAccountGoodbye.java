package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.OnBoardActivity;
import com.iamfaizankhalid.hysabkytab.dialogs.CloseAppDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class FragmentDeleteAccountGoodbye extends Fragment implements View.OnClickListener {

    View deleteView;
    TextView textView;
    PrefManager prefManager;

    private void showCloseAppDialog() {
        this.prefManager = new PrefManager(getActivity());
        new CloseAppDialog().show(getFragmentManager(), "");
    }

    private void bindViews(View deleteAccountGoodbyeView) {
        this.textView = (TextView) deleteAccountGoodbyeView.findViewById(R.id.btn_exit);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_exit) {
            return;
        }
        DataMaintenanceUtils.deleteAllRecords(getContext());
        this.prefManager.clearPreferences();
        startActivity(new Intent(getContext(), (Class<?>) OnBoardActivity.class));
        getActivity().finish();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.deleteView = layoutInflater.inflate(R.layout.fragment_delete_account_good_bye, viewGroup, false);
        showCloseAppDialog();
        bindViews(this.deleteView);
        setupClickListeners();
        return this.deleteView;
    }

}
