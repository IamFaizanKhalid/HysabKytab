package com.iamfaizankhalid.hysabkytab.fragments;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import com.iamfaizankhalid.hysabkytab.BuildConfig;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.UpdateManager;

public class FragmentAbout extends BaseFragment {

    private static final int REQUEST_NOTIFICATIONS = 101;

    private TextView versionTextView;
    private ImageView imageView;
    private TextView productTextView;
    private TextView updateSummaryTextView;
    private TextView updateStatusTextView;
    private Switch autoUpdateSwitch;
    private View checkUpdatesRow;
    private AlertDialog activeUpdateDialog;
    private String promptedReadyVersion;
    private boolean pendingInstall;
    private final Handler updateHandler = new Handler(Looper.getMainLooper());
    private final Runnable updatePoller = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || getActivity() == null) {
                return;
            }
            refreshUpdateUi();
            maybePromptReadyUpdate();
            updateHandler.postDelayed(this, 750L);
        }
    };

    private void bindAboutScreen() {
        Activity activity = getActivity();
        ToolbarController.configureToolbar(activity, "about");
        this.imageView.setVisibility(View.GONE);
        this.versionTextView.setText(BuildConfig.VERSION_NAME);
        this.productTextView.setText(Html.fromHtml(getResources().getString(R.string.product)));
        this.updateSummaryTextView.setText("Current version v" + BuildConfig.VERSION_NAME);
        this.autoUpdateSwitch.setChecked(UpdateManager.isAutoUpdateEnabled(activity));
        this.autoUpdateSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Activity host = getActivity();
            if (host == null) {
                return;
            }
            UpdateManager.setAutoUpdateEnabled(host, isChecked);
            if (isChecked) {
                requestNotificationPermissionIfNeeded(host);
                UpdateManager.maybeAutoCheck(host, true);
            }
            refreshUpdateUi();
        });
        this.checkUpdatesRow.setOnClickListener(view -> onCheckUpdatesClicked());
        refreshUpdateUi();
    }

    private void bindViews(View viewInflate) {
        this.versionTextView = (TextView) viewInflate.findViewById(R.id.tv_version_no);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.productTextView = (TextView) viewInflate.findViewById(R.id.tv_product);
        this.updateSummaryTextView = (TextView) viewInflate.findViewById(R.id.tv_check_updates_summary);
        this.updateStatusTextView = (TextView) viewInflate.findViewById(R.id.tv_update_status);
        this.autoUpdateSwitch = (Switch) viewInflate.findViewById(R.id.sw_auto_updates);
        this.checkUpdatesRow = viewInflate.findViewById(R.id.rl_check_updates);
    }

    private void requestNotificationPermissionIfNeeded(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    private void refreshUpdateUi() {
        if (this.updateStatusTextView == null || getActivity() == null) {
            return;
        }
        UpdateManager.loadReadyIfNeeded(getActivity());
        String label;
        switch (UpdateManager.getPhase()) {
            case CHECKING:
                label = "Checking…";
                break;
            case AVAILABLE:
                label = "Available";
                break;
            case DOWNLOADING:
                label = "Downloading…";
                break;
            case READY:
                label = "Install";
                break;
            case UP_TO_DATE:
                label = "Up to date";
                break;
            case ERROR:
                label = "Retry";
                break;
            case IDLE:
            default:
                label = "Check";
                break;
        }
        this.updateStatusTextView.setText(label);
        boolean highlighted = UpdateManager.getPhase() == UpdateManager.Phase.READY
                || UpdateManager.getPhase() == UpdateManager.Phase.AVAILABLE;
        this.updateStatusTextView.setTextColor(ContextCompat.getColor(getActivity(),
                highlighted ? R.color.colorPrimary : R.color.hk_grey));
    }

    private void maybePromptReadyUpdate() {
        if (UpdateManager.getPhase() != UpdateManager.Phase.READY) {
            return;
        }
        if (this.activeUpdateDialog != null && this.activeUpdateDialog.isShowing()) {
            return;
        }
        String version = UpdateManager.getPhaseVersion();
        if (version == null || version.equals(this.promptedReadyVersion)) {
            return;
        }
        if (version.equals(UpdateManager.postponedVersion(getActivity()))) {
            return;
        }
        this.promptedReadyVersion = version;
        showReadyDialog(version);
    }

    private void onCheckUpdatesClicked() {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        UpdateManager.loadReadyIfNeeded(activity);
        if (UpdateManager.getPhase() == UpdateManager.Phase.READY) {
            String version = UpdateManager.getPhaseVersion();
            if (version != null) {
                this.promptedReadyVersion = version;
                showReadyDialog(version);
            }
            return;
        }
        if (UpdateManager.isBusy()) {
            Toast.makeText(activity, "Already checking for updates.", Toast.LENGTH_SHORT).show();
            return;
        }
        UpdateManager.checkForUpdates(activity, result -> {
            if (!isAdded() || getActivity() == null) {
                return;
            }
            switch (result.type) {
                case AVAILABLE:
                    showAvailableDialog(result.release);
                    break;
                case READY:
                    this.promptedReadyVersion = result.release.versionName;
                    showReadyDialog(result.release.versionName);
                    break;
                case UP_TO_DATE:
                    refreshUpdateUi();
                    break;
                case ERROR:
                    showInfoDialog("Couldn't check for updates", result.message);
                    break;
                case BUSY:
                default:
                    Toast.makeText(getActivity(), "Already checking for updates.", Toast.LENGTH_SHORT).show();
                    break;
            }
        });
        refreshUpdateUi();
    }

    private void showAvailableDialog(UpdateManager.Release release) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Update available")
                .setMessage("A newer version v" + release.versionName + " is available.")
                .setPositiveButton("Download", (d, which) -> startUpdateDownload(release))
                .setNegativeButton("Later", null)
                .setNeutralButton("Skip this version", (d, which) -> skipUpdate(release.versionName))
                .create();
        showUpdateDialog(dialog);
    }

    private void startUpdateDownload(UpdateManager.Release release) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        UpdateManager.downloadRelease(activity, release, result -> {
            if (!isAdded() || getActivity() == null) {
                return;
            }
            switch (result.type) {
                case READY:
                    this.promptedReadyVersion = result.release.versionName;
                    showReadyDialog(result.release.versionName);
                    break;
                case ERROR:
                    showInfoDialog("Update download failed", result.message);
                    break;
                case BUSY:
                    Toast.makeText(getActivity(), "An update is already downloading.", Toast.LENGTH_SHORT).show();
                    break;
                default:
                    break;
            }
        });
        refreshUpdateUi();
    }

    private void showReadyDialog(String version) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Update ready")
                .setMessage("A newer version v" + version + " is available.")
                .setPositiveButton("Install", (d, which) -> installDownloadedUpdate())
                .setNegativeButton("Later", (d, which) -> postponeUpdate(version))
                .setNeutralButton("Skip this version", (d, which) -> skipUpdate(version))
                .setOnCancelListener(d -> postponeUpdate(version))
                .create();
        showUpdateDialog(dialog);
    }

    private void showInfoDialog(String title, String message) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .create();
        showUpdateDialog(dialog);
    }

    private void showUpdateDialog(AlertDialog dialog) {
        if (this.activeUpdateDialog != null) {
            this.activeUpdateDialog.dismiss();
        }
        dialog.setOnDismissListener(d -> {
            if (this.activeUpdateDialog == dialog) {
                this.activeUpdateDialog = null;
            }
        });
        this.activeUpdateDialog = dialog;
        dialog.show();
    }

    private void postponeUpdate(String version) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        UpdateManager.postponeUpdate(activity, version);
        Toast.makeText(activity, "You can install v" + version + " later from Check for updates.",
                Toast.LENGTH_SHORT).show();
        refreshUpdateUi();
    }

    private void skipUpdate(String version) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        UpdateManager.skipVersion(activity, version);
        refreshUpdateUi();
    }

    private void installDownloadedUpdate() {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        UpdateManager.loadReadyIfNeeded(activity);
        if (UpdateManager.getPhase() != UpdateManager.Phase.READY
                || !UpdateManager.updateFile(activity).exists()) {
            this.pendingInstall = false;
            Toast.makeText(activity, "The update is no longer available.", Toast.LENGTH_SHORT).show();
            refreshUpdateUi();
            return;
        }
        if (!UpdateManager.canInstallPackages(activity)) {
            this.pendingInstall = true;
            Toast.makeText(activity,
                    "Allow “Install unknown apps” for Hysab Kytab, then come back to finish.",
                    Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName())));
            } catch (Exception exception) {
                this.pendingInstall = false;
                Toast.makeText(activity, "Open Settings → Apps → Hysab Kytab → Install unknown apps.",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        this.pendingInstall = false;
        UpdateManager.cancelNotification(activity);
        if (UpdateManager.getPhaseVersion() != null) {
            this.promptedReadyVersion = UpdateManager.getPhaseVersion();
        }
        try {
            startActivity(UpdateManager.installIntent(activity));
        } catch (Exception exception) {
            Toast.makeText(activity, "Could not open the installer: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_about, viewGroup, false);
        bindViews(viewInflate);
        bindAboutScreen();
        return viewInflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUpdateUi();
        Activity activity = getActivity();
        if (activity != null && this.pendingInstall) {
            if (UpdateManager.canInstallPackages(activity)) {
                installDownloadedUpdate();
            } else {
                this.pendingInstall = false;
                Toast.makeText(activity,
                        "Install permission was not granted. You can install the update later.",
                        Toast.LENGTH_LONG).show();
            }
        }
        this.updateHandler.removeCallbacks(this.updatePoller);
        this.updateHandler.post(this.updatePoller);
    }

    @Override
    public void onPause() {
        this.updateHandler.removeCallbacks(this.updatePoller);
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        this.updateHandler.removeCallbacks(this.updatePoller);
        if (this.activeUpdateDialog != null) {
            this.activeUpdateDialog.dismiss();
            this.activeUpdateDialog = null;
        }
        super.onDestroyView();
    }
}
