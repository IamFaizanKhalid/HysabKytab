package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.SplashActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.dialogs.ConfirmationDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.helper.BackupRestoreHelper;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* Local device backup screen. Uses the same folder and naming as the original app:
 * Download/HysabKytab/Backup/HK Backup yyyy-M-dd HH-mm-ss.db on Android 10+,
 * and HysabKytab/HK Backup yyyy-M-dd HH-mm-ss.db on older releases. */
public class FragmentBackupRestore extends BaseFragment implements View.OnClickListener {
    private static final int REQUEST_RESTORE = 120;

    private TextView textView;
    private boolean restoring;

    private void backup() throws Exception {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        String savedPath = BackupRestoreHelper.backup(activity);
        refresh();
        Toast.makeText(activity, "Backup saved to " + savedPath, Toast.LENGTH_LONG).show();
    }

    private void refresh() {
        if (textView == null || getActivity() == null) {
            return;
        }
        Long lastBackup = BackupRestoreHelper.lastBackupTimestamp(getActivity());
        if (lastBackup != null) {
            String date = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date(lastBackup.longValue()));
            textView.setText("Last Backup : " + date);
        } else {
            textView.setText("Last Backup : No Backup");
        }
    }

    private void pickRestoreFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        if (Build.VERSION.SDK_INT >= 26) {
            Uri folder = Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload%2FHysabKytab%2FBackup");
            intent.putExtra("android.provider.extra.INITIAL_URI", folder);
        }
        startActivityForResult(intent, REQUEST_RESTORE);
    }

    private void restore(final Uri uri) {
        final Activity activity = getActivity();
        if (activity == null || uri == null || this.restoring) {
            return;
        }
        this.restoring = true;
        final ProgressDialog progressDialog = ProgressDialog.show(activity, "", "Restoring backup...", true, false);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean restored = false;
            try {
                if (!activity.isFinishing()) {
                    restored = performRestore(activity, uri);
                }
            } finally {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                FragmentBackupRestore.this.restoring = false;
            }
            if (restored) {
                showRestartDialog();
            }
        }, 150L);
    }

    private boolean performRestore(Activity activity, Uri uri) {
        try {
            BackupRestoreHelper.restore(activity, uri);
            refresh();
            return true;
        } catch (Exception exception) {
            Toast.makeText(activity, "Restore failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void showRestartDialog() {
        if (getActivity() == null || getChildFragmentManager().isStateSaved()) {
            return;
        }
        OneButtonDialog restartDialog = new OneButtonDialog(() -> {
            Activity activity = getActivity();
            if (activity == null) {
                return;
            }
            Intent intent = new Intent(activity, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            activity.finish();
        });
        Bundle arguments = new Bundle();
        arguments.putString("title", "Backup Restored");
        arguments.putString("desc", "Your backup has been restored successfully. Please restart the app to continue.");
        arguments.putString("action", "RESTART APP");
        restartDialog.setArguments(arguments);
        restartDialog.setCancelable(false);
        restartDialog.show(getChildFragmentManager(), "restart_app");
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View backupRestoreView = layoutInflater.inflate(R.layout.fragment_backup, viewGroup, false);
        ToolbarController.configureToolbar(getActivity(), "backup_restore");
        textView = (TextView) backupRestoreView.findViewById(R.id.tv_last_backup);
        refresh();
        View backup = backupRestoreView.findViewById(R.id.btn_backup_local);
        View restore = backupRestoreView.findViewById(R.id.btn_restore_local);
        if (backup != null) {
            backup.setOnClickListener(this);
        }
        if (restore != null) {
            restore.setOnClickListener(this);
        }
        return backupRestoreView;
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() == R.id.btn_backup_local) {
            try {
                backup();
            } catch (Exception exception) {
                Toast.makeText(getActivity(), "Backup failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else if (clickedView.getId() == R.id.btn_restore_local) {
            pickRestoreFile();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent resultIntent) {
        if (requestCode != REQUEST_RESTORE) {
            super.onActivityResult(requestCode, resultCode, resultIntent);
            return;
        }
        if (resultCode != Activity.RESULT_OK || resultIntent == null || resultIntent.getData() == null) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "No file selected", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        final Uri uri = resultIntent.getData();
        String name = BackupRestoreHelper.displayName(getActivity(), uri);
        if (name == null || !name.toLowerCase(Locale.US).contains(".db")) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "Please Select a valid Db file", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        new ConfirmationDialog("Are you sure?", "It will wipe all your current data from your device, all your current data will be replaced with the backup file that you are restoring. Are you sure you want to continue?", action -> {
            if (action == 1 && !restoring) {
                restore(uri);
            }
        }).show(getChildFragmentManager(), "");
    }
}
