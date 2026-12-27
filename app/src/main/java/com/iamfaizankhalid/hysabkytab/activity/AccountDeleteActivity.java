package com.iamfaizankhalid.hysabkytab.activity;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentDeleteAccountSendFeedback;

public class AccountDeleteActivity extends AppCompatActivity {
    public void showFeedbackForm() {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, new FragmentDeleteAccountSendFeedback());
        fragmentTransaction.commit();
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().findFragmentById(R.id.content_frame) instanceof FragmentDeleteAccountSendFeedback) {
            Log.i("BACK PRESSED", "BACK PRESSED");
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_account_delete);
        showFeedbackForm();
    }

}
