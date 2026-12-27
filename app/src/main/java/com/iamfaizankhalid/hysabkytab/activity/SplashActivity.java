package com.iamfaizankhalid.hysabkytab.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.view.Window;
import androidx.appcompat.app.AppCompatActivity;
import com.iamfaizankhalid.hysabkytab.PasscodeActivity;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class SplashActivity extends AppCompatActivity {

    PrefManager prefManager;
    private Intent intent;

    private void route() {
        if (this.prefManager.getDeleteAccountStatus().equalsIgnoreCase("true")) {
            // Account deletion requested locally; reset local state and continue without any login.
            DataMaintenanceUtils.deleteAllRecords(getApplicationContext());
            this.prefManager.clearPreferences();
            startActivity(new Intent(this, OnBoardActivity.class));
            finish();
            return;
        }
        if (this.prefManager.isEnteredToMainactivity().booleanValue()) {
            if (this.prefManager.getPasscode() == null || !this.prefManager.isPinSet().booleanValue()) {
                startActivity(new Intent(this, MainActivity.class));
            } else {
                this.intent = new Intent(this, PasscodeActivity.class);
                startActivity(this.intent);
            }
            finish();
            return;
        }
        if (this.prefManager.getPasscode() != null && this.prefManager.isPinSet().booleanValue()) {
            this.intent = new Intent(this, PasscodeActivity.class);
            startActivity(this.intent);
            finish();
            return;
        }
        if (this.prefManager.isHasRegistered().booleanValue()) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            startActivity(new Intent(this, OnBoardActivity.class));
        }
        finish();
    }


    @Override
    public void onBackPressed() {
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_splash);
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
        this.prefManager = new PrefManager(getApplicationContext());
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 21) {
            window.addFlags(Integer.MIN_VALUE);
            window.setStatusBarColor(getResources().getColor(R.color.colorPrimaryDark));
        }
        new Handler().postDelayed(() -> SplashActivity.this.route(), 1000L);
    }
}
