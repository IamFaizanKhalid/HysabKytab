package com.iamfaizankhalid.hysabkytab.app;

/**
 * Legacy configuration retained for source compatibility. All remote API hosts,
 * paths and credentials were removed together with the network layer; the
 * image base URL stays blank so the app never contacts a server.
 */
public final class LegacyEndpointConfig {
    private LegacyEndpointConfig() {
    }

    /** Former remote base URL for partner artwork; intentionally left blank. */
    public static final String partnerImageBaseUrl = "";

    /**
     * Remote backup/sync alerts require the legacy API. Keep the backup code
     * in place, but suppress its reminders while the app is local-only.
     */
    public static final boolean backupEnabled = false;

    /** Ordered names of the onboarding workflow steps. */
    public static final String[] workflowNames = {
        "ACCOUNT", "CATEGORY", "EVENT", "BUDGET", "SAVING", "SAVING_TRANSACTION", "TRANSACTION"
    };
}
