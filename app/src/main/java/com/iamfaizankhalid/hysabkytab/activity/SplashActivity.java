package com.iamfaizankhalid.hysabkytab.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.provider.Settings;
import android.view.Window;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.iamfaizankhalid.hysabkytab.PasscodeActivity;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.UpdateManager;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class SplashActivity extends AppCompatActivity {

    PrefManager prefManager;
    private Intent intent;
    private final Handler handler = new Handler();
    private final Runnable routeRunnable = this::route;
    private boolean waitingForInstallSettings;
    private boolean returnedFromInstallSettings;
    private boolean routed;

    private void route() {
        if (this.routed) {
            return;
        }
        this.routed = true;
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

    private void scheduleRoute() {
        if (!this.routed) {
            this.handler.postDelayed(this.routeRunnable, 1000L);
        }
    }

    private boolean handleUpdateIntent(Intent intent) {
        if (intent == null || !UpdateManager.ACTION_INSTALL_UPDATE.equals(intent.getAction())) {
            return false;
        }
        intent.setAction(null);
        this.handler.removeCallbacks(this.routeRunnable);
        UpdateManager.loadReadyIfNeeded(this);
        if (UpdateManager.getPhase() != UpdateManager.Phase.READY) {
            Toast.makeText(this, "No downloaded update is ready to install.", Toast.LENGTH_SHORT).show();
            scheduleRoute();
            return true;
        }
        installDownloadedUpdate();
        return true;
    }

    private void installDownloadedUpdate() {
        UpdateManager.loadReadyIfNeeded(this);
        if (UpdateManager.getPhase() != UpdateManager.Phase.READY
                || !UpdateManager.updateFile(this).exists()) {
            Toast.makeText(this, "The update is no longer available.", Toast.LENGTH_SHORT).show();
            scheduleRoute();
            return;
        }
        if (!UpdateManager.canInstallPackages(this)) {
            this.waitingForInstallSettings = true;
            Toast.makeText(this,
                    "Allow “Install unknown apps” for Hysab Kytab, then come back to finish.",
                    Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception exception) {
                this.waitingForInstallSettings = false;
                Toast.makeText(this, "Open Settings → Apps → Hysab Kytab → Install unknown apps.",
                        Toast.LENGTH_LONG).show();
                scheduleRoute();
            }
            return;
        }
        UpdateManager.cancelNotification(this);
        try {
            startActivity(UpdateManager.installIntent(this));
            finish();
        } catch (Exception exception) {
            Toast.makeText(this, "Could not open the installer: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
            scheduleRoute();
        }
    }

    private void migrateCompletedWelcomeFlag() {
        if (this.prefManager.isHasRegistered().booleanValue()) {
            return;
        }
        // Earlier builds never persisted the welcome-complete flag. Treat an existing install
        // with saved preferences as already onboarded so updates never replay it.
        if (this.prefManager.hasSavedPreferences()) {
            this.prefManager.setHasRegistered(true);
        }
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
        migrateCompletedWelcomeFlag();
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 21) {
            window.addFlags(Integer.MIN_VALUE);
            window.setStatusBarColor(getResources().getColor(R.color.colorPrimaryDark));
        }
        UpdateManager.cleanupAfterInstall(this);
        if (handleUpdateIntent(getIntent())) {
            return;
        }
        UpdateManager.loadReadyIfNeeded(this);
        UpdateManager.maybeAutoCheck(this);
        scheduleRoute();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleUpdateIntent(intent);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (this.waitingForInstallSettings) {
            this.waitingForInstallSettings = false;
            this.returnedFromInstallSettings = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!this.returnedFromInstallSettings) {
            return;
        }
        this.returnedFromInstallSettings = false;
        if (UpdateManager.canInstallPackages(this)) {
            installDownloadedUpdate();
        } else {
            Toast.makeText(this,
                    "Install permission was not granted. You can install the update later from About.",
                    Toast.LENGTH_LONG).show();
            this.routed = false;
            scheduleRoute();
        }
    }

    @Override
    protected void onDestroy() {
        this.handler.removeCallbacks(this.routeRunnable);
        super.onDestroy();
    }
}
