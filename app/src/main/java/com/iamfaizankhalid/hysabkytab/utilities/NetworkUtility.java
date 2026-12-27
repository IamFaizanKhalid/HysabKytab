package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.Context;

public class NetworkUtility {
    /* Offline build: remote sync/backup checks are disabled. */
    public static boolean checkContext(Context context) {
        return false;
    }

    public static boolean hasNetworkConnection(Context context) {
        return false;
    }
}
