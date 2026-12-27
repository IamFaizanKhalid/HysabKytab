package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.iamfaizankhalid.hysabkytab.R;

public class FragmentDeleteAccountSendFeedback extends Fragment implements View.OnClickListener {

    View deleteView;
    TextView textView;
    TextView exitTextView;

    private void initializeFeedbackScreen() {
    }

    private void bindViews(View deleteAccountSendFeedbackView) {
        this.textView = (TextView) deleteAccountSendFeedbackView.findViewById(R.id.btn_actionSendFeedback);
        this.exitTextView = (TextView) deleteAccountSendFeedbackView.findViewById(R.id.btn_exit);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.exitTextView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_actionSendFeedback) {
            FragmentTransaction fragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.content_frame, new FragmentDeleteAccountFeedbackForm());
            fragmentTransaction.addToBackStack("tag");
            fragmentTransaction.commit();
            return;
        }
        if (id != R.id.btn_exit) {
            return;
        }
        FragmentTransaction jFragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        jFragmentTransaction.replace(R.id.content_frame, new FragmentDeleteAccountGoodbye());
        jFragmentTransaction.commit();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.deleteView = layoutInflater.inflate(R.layout.fragment_delete_account__send_feedback, viewGroup, false);
        initializeFeedbackScreen();
        bindViews(this.deleteView);
        setupClickListeners();
        return this.deleteView;
    }
}
