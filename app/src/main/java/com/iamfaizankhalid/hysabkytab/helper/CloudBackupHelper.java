package com.iamfaizankhalid.hysabkytab.helper;

import android.app.Activity;
import android.content.Intent;

/**
 * Cloud (Google Drive) backup/restore has been removed. Only the legacy
 * activity-result entry points remain as local no-ops so existing callers
 * continue to work without any account or network dependency.
 */
public class CloudBackupHelper {

    public static class LegacyBackupLauncher {
        public static void launchBackupPicker(Activity activity, int legacyBackupLauncherValue) {
        }

        public static void onBackupActivityResult(int requestCode, Intent intent) {
        }
    }
}
