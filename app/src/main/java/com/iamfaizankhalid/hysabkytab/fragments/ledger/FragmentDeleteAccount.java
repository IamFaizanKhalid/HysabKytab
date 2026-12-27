package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;

/* Local delete-account screen. Remote account deletion was removed. */
public class FragmentDeleteAccount extends Fragment implements View.OnClickListener {
    View deleteView;
    private TextView textView;
    ImageView imageView;

    private void initializeDeleteAccountScreen() {
        ToolbarController.configureToolbar(getActivity(), "delete_account");
    }

    private void bindViews(View deleteAccountView) {
        this.textView = (TextView) deleteAccountView.findViewById(R.id.btn_action);
        this.imageView = ToolbarController.imageView;
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_action) {
            new AlertDialog.Builder(requireActivity())
                    .setTitle("Delete local data?")
                    .setMessage("Cloud sync is disabled. You can clear locally stored application data from Android settings.")
                    .setPositiveButton("OK", null)
                    .show();
        } else if (id == R.id.icon_left) {
            BaseActivity.popFragmentBackStack();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.deleteView = layoutInflater.inflate(R.layout.fragment_delete_account, viewGroup, false);
        initializeDeleteAccountScreen();
        bindViews(this.deleteView);
        setupClickListeners();
        return this.deleteView;
    }
}
