package com.iamfaizankhalid.hysabkytab.helper;

import android.view.View;
import android.widget.LinearLayout;
import androidx.cardview.widget.CardView;
import com.iamfaizankhalid.hysabkytab.app.LegacyEndpointConfig;

public class SyncStatusViews {

    private final PrefManager prefManager;
    private final CardView budgetCardView;
    private final LinearLayout pendingLayout;
    private final LinearLayout inProgressLayout;
    private final LinearLayout successfulLayout;
    private final LinearLayout failedLayout;

    public SyncStatusViews(
            PrefManager prefManager,
            CardView budgetCardView,
            LinearLayout pendingLayout,
            LinearLayout inProgressLayout,
            LinearLayout successfulLayout,
            LinearLayout failedLayout) {
        this.prefManager = prefManager;
        this.budgetCardView = budgetCardView;
        this.pendingLayout = pendingLayout;
        this.inProgressLayout = inProgressLayout;
        this.successfulLayout = successfulLayout;
        this.failedLayout = failedLayout;
    }

    public void hide() {
        this.budgetCardView.setVisibility(View.GONE);
        this.pendingLayout.setVisibility(View.GONE);
        this.inProgressLayout.setVisibility(View.GONE);
        this.successfulLayout.setVisibility(View.GONE);
        this.failedLayout.setVisibility(View.GONE);
    }

    public void update(int currentBackupPopupState, int mainValueExtra, int mainValueInfo) {
        if (!LegacyEndpointConfig.backupEnabled) {
            this.prefManager.setCurrentBackupPopupState(0);
            hide();
            return;
        }
        this.prefManager.setCurrentBackupPopupState(currentBackupPopupState);
        this.budgetCardView.setVisibility(View.VISIBLE);
        if (currentBackupPopupState == 0) {
            if (mainValueExtra == 0) {
                this.pendingLayout.setVisibility(View.GONE);
                this.inProgressLayout.setVisibility(View.GONE);
                this.successfulLayout.setVisibility(View.GONE);
                this.failedLayout.setVisibility(View.GONE);
            }
            return;
        }
        if (currentBackupPopupState == 1) {
            if (mainValueExtra == 0 && mainValueInfo == 0) {
                this.pendingLayout.setVisibility(View.VISIBLE);
                this.inProgressLayout.setVisibility(View.GONE);
                this.successfulLayout.setVisibility(View.GONE);
                this.failedLayout.setVisibility(View.GONE);
            }
            return;
        }
        if (currentBackupPopupState == 2) {
            if (mainValueExtra == 0 && mainValueInfo == 0) {
                this.pendingLayout.setVisibility(View.GONE);
                this.inProgressLayout.setVisibility(View.VISIBLE);
                this.successfulLayout.setVisibility(View.GONE);
                this.failedLayout.setVisibility(View.GONE);
            }
            return;
        }
        if (currentBackupPopupState == 3) {
            if (mainValueExtra == 0 && mainValueInfo == 0) {
                this.pendingLayout.setVisibility(View.GONE);
                this.inProgressLayout.setVisibility(View.GONE);
                this.successfulLayout.setVisibility(View.VISIBLE);
                this.failedLayout.setVisibility(View.GONE);
            }
            return;
        }
        if (currentBackupPopupState == 4 && mainValueExtra == 0 && mainValueInfo == 0) {
            this.pendingLayout.setVisibility(View.GONE);
            this.inProgressLayout.setVisibility(View.GONE);
            this.successfulLayout.setVisibility(View.GONE);
            this.failedLayout.setVisibility(View.VISIBLE);
        }
    }
}
