package com.iamfaizankhalid.hysabkytab.activity;

import android.Manifest;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.MutableLiveData;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.app.LegacyEndpointConfig;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.dialogs.BackupNoteDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.SyncedUnsyncedDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentDashboard;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentInAppNotification;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentPfmDashboard;
import com.iamfaizankhalid.hysabkytab.helper.CloudBackupHelper;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.SyncStatusViews;
import com.iamfaizankhalid.hysabkytab.helper.UpdateManager;
import com.iamfaizankhalid.hysabkytab.models.UnsyncedRecordListModel;
import com.iamfaizankhalid.hysabkytab.models.partner.PartnersResponse;
import com.iamfaizankhalid.hysabkytab.service.BackupService;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.NetworkUtility;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends BaseActivity implements View.OnClickListener, NavigationView.OnNavigationItemSelectedListener {
    public static String mainText;
    public static TextView textView;
    public static TextView userNameTextView;
    public static TextView numberTextView;
    public static TextView startBackupTextView;
    public static TextView cancelBackupTextView;
    public static TextView doneBackupTextView;
    public static TextView hideBackupTextView;
    public static TextView detailUnsyncedTextView;
    public static TextView detailSyncSuccessfulTextView;
    public static TextView tvnoofrecordsunsyncedTextView;
    public static TextView tvnoofrecordssyncedyetTextView;
    public static TextView tvnoofrecordssyncedTextView;
    public static TextView cancelSyncUnsuccessfulTextView;
    public static TextView retryUnsuccessfulTextView;
    public static int editingTransactionFlag;
    public static String pendingCategoryId;
    public static MutableLiveData<Boolean> mutableLiveData;
    UnsyncedRecordListModel unsyncedRecordListModel;
    ArrayList<String> textList;
    View drawerLayoutView;
    private List<PartnersResponse> partnersResponseList;
    public TabLayout layoutTabLayout;
    private ImageView imageView;
    private ActionBarDrawerToggle actionBarDrawerToggle;
    private DrawerLayout mainDrawerLayout;
    private NavigationView navView;
    private Toolbar mainToolbar;
    private PrefManager prefManager;
    private ImageView imageview;
    private ImageView closeSyncPopupImageView;
    private ImageView backupInfoImageView;
    private LinearLayout syncStatePendingLinearLayout;
    private LinearLayout syncStateInProgressLinearLayout;
    private LinearLayout syncStateSuccessfulLinearLayout;
    private LinearLayout syncStateFailedLinearLayout;
    private CardView cardView;
    private CardView budgetCardView;
    private static final int REQUEST_UPDATE_NOTIFICATIONS = 102;
    private static final long UPDATE_PROMPT_INTERVAL_MS = 1000L;
    public static int mainValueInfo = 0;
    public static int mainValueData = 0;
    public static String userNameText = "";
    public static MutableLiveData<Integer> mutablelivedata = new MutableLiveData<>();
    int mainValueState = 0;
    int mainValueContent = 1;
    public boolean syncInProgress = true;
    BackupNoteDialog mainBackupNoteDialog = null;
    int mainValueExtra = 0;
    private SyncStatusViews syncStatusViews;
    private AlertDialog activeUpdateDialog;
    private String promptedReadyVersion;
    private final Handler updatePromptHandler = new Handler(Looper.getMainLooper());
    private final Runnable updatePromptPoller = new Runnable() {
        @Override
        public void run() {
            maybePromptReadyUpdate();
            updatePromptHandler.postDelayed(this, UPDATE_PROMPT_INTERVAL_MS);
        }
    };

    private void maybeRequestUpdateNotificationPermission() {
        if (UpdateManager.shouldRequestNotificationPermission(this)) {
            UpdateManager.markNotificationPermissionAsked(this);
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_UPDATE_NOTIFICATIONS);
        }
    }

    private void maybePromptReadyUpdate() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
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
        if (version.equals(UpdateManager.postponedVersion(this))) {
            return;
        }
        showReadyUpdatePrompt(version);
    }

    public void showReadyUpdatePrompt(String version) {
        if (version == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (this.activeUpdateDialog != null && this.activeUpdateDialog.isShowing()) {
            return;
        }
        this.promptedReadyVersion = version;
        showReadyUpdateDialog(version);
    }

    private void showReadyUpdateDialog(final String version) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Update ready")
                .setMessage("A newer version v" + version + " is available.")
                .setPositiveButton("Install", (d, which) -> {
                    Intent intent = new Intent(MainActivity.this, SplashActivity.class)
                            .setAction(UpdateManager.ACTION_INSTALL_UPDATE)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            .putExtra(UpdateManager.EXTRA_VERSION, version);
                    startActivity(intent);
                })
                .setNegativeButton("Later", (d, which) -> UpdateManager.postponeUpdate(this, version))
                .setNeutralButton("Skip this version", (d, which) -> UpdateManager.skipVersion(this, version))
                .setOnCancelListener(d -> UpdateManager.postponeUpdate(this, version))
                .create();
        dialog.setOnDismissListener(d -> {
            if (this.activeUpdateDialog == dialog) {
                this.activeUpdateDialog = null;
            }
        });
        this.activeUpdateDialog = dialog;
        dialog.show();
    }

    private void setData() {
        if (this.prefManager.getInApp() != null) {
            FragmentInAppNotification fragmentInAppNotification = new FragmentInAppNotification();
            Bundle bundle = new Bundle();
            bundle.putString("data", this.prefManager.getInApp());
            fragmentInAppNotification.setArguments(bundle);
            BaseActivity.pushFragment(fragmentInAppNotification);
            this.prefManager.setInApp(null);
        }
    }

    private void handleBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
            this.actionBarDrawerToggle.syncState();
            this.mainDrawerLayout.openDrawer(Gravity.START);
        } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
    }

    private void bindUserProfile() {
        mainValueInfo = 0;
        HashMap<String, String> mapQ = this.prefManager.getName();
        if (mapQ != null) {
            userNameTextView.setText(mapQ.get("name"));
            if (mapQ.get("email") == null || mapQ.get("email").equals("")) {
                textView.setVisibility(View.GONE);
            } else {
                textView.setText(mapQ.get("email"));
            }
            if (mapQ.get("mobile") == null || mapQ.get("mobile").equals("") || mapQ.get("mobile").equals("0") || mapQ.get("mobile").equals("920000000000000") || mapQ.get("mobile").equals("null")) {
                numberTextView.setVisibility(View.GONE);
            } else {
                numberTextView.setText(mapQ.get("mobile"));
            }
        }
        if (this.prefManager.getUserImage() != null) {
            ImageCompat.createRequestFromContext(getApplicationContext()).createRequestFromValues(Utils.createValuesFromText(this.prefManager.getUserImage())).loadInto(this.imageview);
        }
    }

    private void bindViews() {
        this.layoutTabLayout = (TabLayout) findViewById(R.id.tab_layout);
        this.imageView = (ImageView) findViewById(R.id.icon_left);
        this.mainDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        this.navView = (NavigationView) findViewById(R.id.nav_view);
        this.cardView = (CardView) findViewById(R.id.btn_add);
        startBackupTextView = (TextView) findViewById(R.id.tv_start_backup);
        cancelBackupTextView = (TextView) findViewById(R.id.tv_cancel_backup);
        doneBackupTextView = (TextView) findViewById(R.id.tv_done_backup);
        hideBackupTextView = (TextView) findViewById(R.id.tv_hide_backup);
        detailUnsyncedTextView = (TextView) findViewById(R.id.tv_detail_unsynced);
        detailSyncSuccessfulTextView = (TextView) findViewById(R.id.tv_detail_sync_successful);
        this.syncStatePendingLinearLayout = (LinearLayout) findViewById(R.id.ll_sync_state_pending);
        this.syncStateInProgressLinearLayout = (LinearLayout) findViewById(R.id.ll_sync_state_in_progress);
        this.syncStateSuccessfulLinearLayout = (LinearLayout) findViewById(R.id.ll_sync_state_successful);
        this.syncStateFailedLinearLayout = (LinearLayout) findViewById(R.id.ll_sync_state_failed);
        tvnoofrecordsunsyncedTextView = (TextView) findViewById(R.id.tvNoOfRecordsUnsynced);
        tvnoofrecordssyncedyetTextView = (TextView) findViewById(R.id.tvNoOfRecordsSyncedYet);
        tvnoofrecordssyncedTextView = (TextView) findViewById(R.id.tvNoOfRecordsSynced);
        this.closeSyncPopupImageView = (ImageView) findViewById(R.id.iv_close_sync_popup);
        this.backupInfoImageView = (ImageView) findViewById(R.id.iv_backup_info);
        cancelSyncUnsuccessfulTextView = (TextView) findViewById(R.id.tv_cancel_sync_unsuccessful);
        retryUnsuccessfulTextView = (TextView) findViewById(R.id.tv_retry_unsuccessful);
        this.budgetCardView = (CardView) findViewById(R.id.cv_budget);
        this.syncStatusViews = new SyncStatusViews(this.prefManager, this.budgetCardView,
                this.syncStatePendingLinearLayout, this.syncStateInProgressLinearLayout,
                this.syncStateSuccessfulLinearLayout, this.syncStateFailedLinearLayout);
        if (!LegacyEndpointConfig.backupEnabled) {
            hideSyncStatusViews();
        }
    }

    private void setupNavigationTabs() {
        TabLayout tabLayout = this.layoutTabLayout;
        TabLayout.Tab navigationTab = tabLayout.newTab();
        navigationTab.setIcon(R.drawable.home_active);
        navigationTab.setText("Home");
        tabLayout.addTab(navigationTab);
        TabLayout mainTabLayout = this.layoutTabLayout;
        TabLayout.Tab zTab = mainTabLayout.newTab();
        zTab.setIcon(R.drawable.money_inactive);
        zTab.setText("Money");
        mainTabLayout.addTab(zTab);
        TabLayout navigationTabLayout = this.layoutTabLayout;
        TabLayout.Tab mainTab = navigationTabLayout.newTab();
        mainTab.setCustomView(createViewFromValue(2));
        navigationTabLayout.addTab(mainTab);
        TabLayout navigationValue = this.layoutTabLayout;
        TabLayout.Tab tab = navigationValue.newTab();
        tab.setIcon(R.drawable.goals_inactive);
        tab.setText("Savings");
        navigationValue.addTab(tab);
        TabLayout reportsTabLayout = this.layoutTabLayout;
        TabLayout.Tab insightTab = reportsTabLayout.newTab();
        insightTab.setIcon(R.drawable.reports_inactive);
        insightTab.setText("Insight");
        reportsTabLayout.addTab(insightTab);
        attachTabSelectionListener();
    }

    private void showDashboardFragment() {
        BaseActivity.replaceFragment(new FragmentDashboard());
    }

    private void setupDrawerAndNavigation() {
        this.actionBarDrawerToggle = new MainDrawerToggle(this, this.mainDrawerLayout, this.mainToolbar, this.navView, this.partnersResponseList);
        this.mainDrawerLayout.setDrawerListener(this.actionBarDrawerToggle);
        this.actionBarDrawerToggle.syncState();
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setItemIconTintList(null);
        navigationView.setNavigationItemSelectedListener(this);
        Menu menu = navigationView.getMenu();
        for (int index = 0; index < menu.size(); index++) {
            MenuItem mainMenuItem = menu.getItem(index);
            SubMenu subMenu = mainMenuItem.getSubMenu();
            if (subMenu != null && subMenu.size() > 0) {
                for (int drawerValue = 0; drawerValue < subMenu.size(); drawerValue++) {
                    ViewUtils.applyTypefaceToMenuItem(subMenu.getItem(drawerValue), Typeface.createFromAsset(getAssets(), "fonts/Montserrat-Regular.ttf"));
                }
            }
            ViewUtils.applyTypefaceToMenuItem(mainMenuItem, Typeface.createFromAsset(getAssets(), "fonts/Montserrat-Regular.ttf"));
        }
        View viewF = navigationView.getHeaderView(0);
        textView = (TextView) viewF.findViewById(R.id.tv_user_contact);
        userNameTextView = (TextView) viewF.findViewById(R.id.tv_user_name);
        numberTextView = (TextView) viewF.findViewById(R.id.tv_number);
        this.imageview = (ImageView) viewF.findViewById(R.id.imageView);
        // Keep the header space reserved with its contents hidden and profile action disabled.
    }

    private void setupActionClickListeners() {
        this.imageView.setOnClickListener(this);
        startBackupTextView.setOnClickListener(this);
        cancelBackupTextView.setOnClickListener(this);
        doneBackupTextView.setOnClickListener(this);
        hideBackupTextView.setOnClickListener(this);
        detailUnsyncedTextView.setOnClickListener(this);
        detailSyncSuccessfulTextView.setOnClickListener(this);
        this.closeSyncPopupImageView.setOnClickListener(this);
        this.backupInfoImageView.setOnClickListener(this);
        cancelSyncUnsuccessfulTextView.setOnClickListener(this);
        retryUnsuccessfulTextView.setOnClickListener(this);
    }

    public static void setDefaultUserName() {
        try {
            userNameTextView.setText(userNameText);
        } catch (Exception unused) {
        }
    }

    private void attachTabSelectionListener() {
        this.layoutTabLayout.addOnTabSelectedListener(new MainTabSelectedListener(this.layoutTabLayout));
    }

    public void loadSyncData(boolean syncFlag) {
        Observable.fromCallable(() -> Integer.valueOf(this.unsyncedRecordListModel.getPendingRecordCount()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(num -> refreshSyncStatus(Boolean.valueOf(syncFlag), Boolean.valueOf(this.syncInProgress)));
    }

    public View createViewFromValue(int mainValueSupporting) {
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.custom_tab_fab, (ViewGroup) null);
        this.cardView.bringToFront();
        ViewUtils.tintCardViewBackground(this.cardView, ContextCompat.getColor(this, R.color.colorPrimaryDark));
        this.cardView.setOnClickListener(clickedView -> {
            Intent intent = new Intent(getBaseContext(), TransactionActivity.class);
            intent.putExtra("transaction_type", 1);
            intent.putExtra("use_case", "pay");
            startActivityForResult(intent, 100);
        });
        return viewInflate;
    }

    public void refreshSyncStatus(Boolean bool, Boolean mainFlagPrimaryText) {
        if (!LegacyEndpointConfig.backupEnabled) {
            hideSyncStatusViews();
            return;
        }
        updateSyncStatusUi(0);
        int mainValueSupporting = this.unsyncedRecordListModel.getValue();
        if (!bool.booleanValue()) {
            if (mainValueSupporting > 0) {
                this.mainValueState = mainValueSupporting;
                if (mainValueData == 0) {
                    mainValueInfo = 0;
                    updateSyncStatusUi(1);
                } else {
                    mainValueData = 0;
                    updateSyncStatusUi(4);
                }
                this.prefManager.setBackupInProgress(Boolean.FALSE);
                stopSyncAndBackupServices();
            } else {
                this.syncInProgress = false;
                updateSyncStatusUi(0);
            }
            if (this.unsyncedRecordListModel.getValue() > 1) {
                tvnoofrecordsunsyncedTextView.setText(String.valueOf(this.unsyncedRecordListModel.getValue()).concat(" records unsynced"));
                return;
            } else {
                tvnoofrecordsunsyncedTextView.setText(String.valueOf(this.unsyncedRecordListModel.getValue()).concat(" record unsynced"));
                return;
            }
        }
        if (mainValueData == 0) {
            mainValueInfo = 0;
            this.mainValueState = mainValueSupporting;
            if (mainValueSupporting <= 0) {
                updateSyncStatusUi(0);
                return;
            }
            if (this.unsyncedRecordListModel.getValue() > 1) {
                tvnoofrecordsunsyncedTextView.setText(String.valueOf(this.unsyncedRecordListModel.getValue()).concat(" records unsynced"));
            } else {
                tvnoofrecordsunsyncedTextView.setText(String.valueOf(this.unsyncedRecordListModel.getValue()).concat(" record unsynced"));
            }
            updateSyncStatusUi(1);
            return;
        }
        this.mainValueContent++;
        if (mainValueSupporting == 0) {
            mainValueInfo = 0;
            mainValueData = 0;
            updateSyncStatusUi(3);
            tvnoofrecordssyncedTextView.setText("All Records Synced");
            this.prefManager.setBackupInProgress(Boolean.FALSE);
            stopSyncAndBackupServices();
            return;
        }
        updateSyncStatusUi(2);
        tvnoofrecordssyncedyetTextView.setText("Syncing Records " + this.mainValueContent + "/" + this.mainValueState);
    }

    public void hideSyncStatusViews() {
        this.syncStatusViews.hide();
    }

    public void updateUnsyncedRecordCounts() {
        this.unsyncedRecordListModel.getPendingRecordCount();
        this.textList = new ArrayList<>();
        int size = this.unsyncedRecordListModel.voucherList.size();
        if (size > 0) {
            this.textList.add(size + " Transactions");
        }
        int unsyncedValue = this.unsyncedRecordListModel.accountList.size();
        if (unsyncedValue > 0) {
            this.textList.add(unsyncedValue + " Accounts");
        }
        int eventCount = this.unsyncedRecordListModel.eventList.size();
        if (eventCount > 0) {
            this.textList.add(eventCount + " Events");
        }
        int goalCount = this.unsyncedRecordListModel.goalList.size();
        if (goalCount > 0) {
            this.textList.add(goalCount + " Goals");
        }
        int goalTransactionCount = this.unsyncedRecordListModel.goal_trxList.size();
        if (goalTransactionCount > 0) {
            this.textList.add(goalTransactionCount + " Goal transaction");
        }
        int budgetCount = this.unsyncedRecordListModel.budgetList.size();
        if (budgetCount > 0) {
            this.textList.add(budgetCount + " Budgets");
        }
        int sizeDetail = this.unsyncedRecordListModel.categoryList.size();
        if (sizeDetail > 0) {
            this.textList.add(sizeDetail + " Categories");
        }
    }

    public void showBackupNoteDialog() {
        if (!LegacyEndpointConfig.backupEnabled) {
            return;
        }
        if (this.prefManager.isHasBackupNoteDialogDisplayed().booleanValue()) {
            return;
        }
        BackupNoteDialog backupNoteDialog = new BackupNoteDialog(this.prefManager, () -> this.mainBackupNoteDialog.dismiss());
        this.mainBackupNoteDialog = backupNoteDialog;
        backupNoteDialog.show(getSupportFragmentManager(), "");
    }

    public void stopSyncAndBackupServices() {
        DataSyncService.cancelPendingRequests();
        stopService(new Intent(this, (Class<?>) BackupService.class));
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem menuItem) {
        new Handler().postDelayed(() -> DrawerMenuRouter.route(this, this.mainDrawerLayout, menuItem), 250L);
        return false;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        CloudBackupHelper.LegacyBackupLauncher.onBackupActivityResult(requestCode, intent);
        if (resultCode == -1 && requestCode == 100 && intent != null && intent.getExtras().getBoolean("refresh")) {
            this.layoutTabLayout.getTabAt(1).select();
            getSupportFragmentManager().popBackStack();
            new Handler().postDelayed(() -> BaseActivity.replaceFragment(new FragmentPfmDashboard()), 100L);
        }
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawerLayout.isDrawerOpen(Gravity.START)) {
            drawerLayout.closeDrawer(Gravity.START);
            return;
        }
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
            return;
        }
        if (this.layoutTabLayout.getSelectedTabPosition() != 0 && getSupportFragmentManager().getBackStackEntryCount() == 0) {
            BaseActivity.replaceFragment(new FragmentDashboard());
            this.layoutTabLayout.getTabAt(0).select();
        } else if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
            finish();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.icon_left:
                handleBackPressed();
                break;
            case R.id.iv_backup_info:
                new SyncedUnsyncedDialog(true).show(getSupportFragmentManager(), "");
                break;
            case R.id.iv_close_sync_popup:
                updateSyncStatusUi(0);
                break;
            case R.id.tv_cancel_backup:
                mainValueData = 0;
                stopSyncAndBackupServices();
                PrefManager prefManagerLocal = this.prefManager;
                Boolean bool = Boolean.FALSE;
                prefManagerLocal.setBackupInProgress(bool);
                mutableLiveData.setValue(bool);
                break;
            case R.id.tv_cancel_sync_unsuccessful:
                mainValueData = 0;
                mainValueInfo = 1;
                updateSyncStatusUi(0);
                break;
            case R.id.tv_detail_sync_successful:
                new SyncedUnsyncedDialog(this.unsyncedRecordListModel, 3, () -> {
                }).show(getSupportFragmentManager(), "");
                break;
            case R.id.tv_detail_unsynced:
                new SyncedUnsyncedDialog(this.unsyncedRecordListModel, 1, () -> {
                    if (!NetworkUtility.hasNetworkConnection(clickedView.getContext())) {
                        SnackBarUtils.showWarningSnackbar(clickedView, "Check your internet connection.", 2000);
                        return;
                    }
                    mainValueData = 1;
                    this.syncInProgress = false;
                    this.mainValueContent = 1;
                    tvnoofrecordssyncedyetTextView.setText("Syncing Records " + this.mainValueContent + "/" + this.mainValueState);
                    this.prefManager.setBackupInProgress(Boolean.TRUE);
                    startService(clickedView);
                }).show(getSupportFragmentManager(), "");
                break;
            case R.id.tv_done_backup:
                this.mainValueContent = 0;
                this.mainValueState = 0;
                mainValueData = 0;
                this.prefManager.setBackupInProgress(Boolean.FALSE);
                updateSyncStatusUi(0);
                break;
            case R.id.tv_hide_backup:
                mainValueData = 1;
                mainValueInfo = 1;
                updateSyncStatusUi(0);
                break;
            case R.id.tv_retry_unsuccessful:
            case R.id.tv_start_backup:
                if (!NetworkUtility.hasNetworkConnection(this)) {
                    SnackBarUtils.showWarningSnackbar(clickedView, "Check your internet connection.", 2000);
                } else {
                    mainValueData = 1;
                    if (this.textList.size() == 0) {
                        updateUnsyncedRecordCounts();
                    }
                    this.syncInProgress = false;
                    this.mainValueContent = 1;
                    tvnoofrecordssyncedyetTextView.setText("Syncing Records " + this.mainValueContent + "/" + this.mainValueState);
                    this.prefManager.setBackupInProgress(Boolean.TRUE);
                    startService(clickedView);
                }
                break;
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        this.drawerLayoutView = findViewById(R.id.drawer_layout);
        this.prefManager = new PrefManager(this);
        this.partnersResponseList = new ArrayList<>();
        bindViews();
        this.unsyncedRecordListModel = UnsyncedRecordListModel.getUnsyncedRecordListModel();
        updateUnsyncedRecordCounts();
        MutableLiveData<String> mutableLiveDataLocal = new MutableLiveData<>();
        mutableLiveDataLocal.observe(this, changedText -> {
            Toast.makeText(MainActivity.this, changedText, Toast.LENGTH_SHORT).show();
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
            stopSyncAndBackupServices();
        });
        MutableLiveData<Boolean> syncPendingLiveData = new MutableLiveData<>();
        mutableLiveData = syncPendingLiveData;
        syncPendingLiveData.observe(this, isSyncing -> {
            if (!isSyncing) {
                loadSyncData(false);
            } else {
                refreshSyncStatus(isSyncing, this.syncInProgress);
            }
        });
        if (this.prefManager.isBackupInProgress().booleanValue()) {
            mutableLiveData.setValue(Boolean.TRUE);
        } else {
            mutableLiveData.setValue(Boolean.FALSE);
        }
        setupDrawerAndNavigation();
        bindUserProfile();
        setupNavigationTabs();
        showDashboardFragment();
        setupActionClickListeners();
        mutablelivedata.observe(this, count -> {
            if (count == 0) {
                this.mainValueExtra = 0;
                updateSyncStatusUi(this.prefManager.getCurrentBackupPopupState());
                return;
            }
            this.mainValueExtra = count;
            hideSyncStatusViews();
        });
        onNewIntent(getIntent());
        setData();
        MyApplication.mutableLiveData.observe(this, isOnline -> {
            if (isOnline) {
                return;
            }
            if (this.mainValueContent > 0) {
                this.mainValueState = this.unsyncedRecordListModel.getValue();
                SnackBarUtils.showWarningSnackbar(this.drawerLayoutView, "Syncing Stopped due to bad internet connection.", 6000);
            }
        });
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getExtras() != null) {
            NotificationRouter.route(this, intent);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        BaseActivity.initializeFragmentManager(getSupportFragmentManager(), this);
        UpdateManager.clearPostponed(this);
        this.promptedReadyVersion = null;
        UpdateManager.cleanupAfterInstall(this);
        UpdateManager.loadReadyIfNeeded(this);
        maybePromptReadyUpdate();
        UpdateManager.maybeAutoCheck(this);
        maybeRequestUpdateNotificationPermission();
        this.updatePromptHandler.removeCallbacks(this.updatePromptPoller);
        this.updatePromptHandler.post(this.updatePromptPoller);
    }

    @Override
    protected void onPause() {
        this.updatePromptHandler.removeCallbacks(this.updatePromptPoller);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        this.updatePromptHandler.removeCallbacks(this.updatePromptPoller);
        if (this.activeUpdateDialog != null) {
            this.activeUpdateDialog.dismiss();
            this.activeUpdateDialog = null;
        }
        super.onDestroy();
    }


    public void startService(View syncView) {
        updateSyncStatusUi(2);
        Intent intent = new Intent(this, (Class<?>) BackupService.class);
        intent.putExtra("inputExtra", "Please wait while records are syncing.");
        startService(intent);
    }

    public void updateSyncStatusUi(int currentBackupPopupState) {
        this.syncStatusViews.update(currentBackupPopupState, this.mainValueExtra, mainValueInfo);
    }
}
