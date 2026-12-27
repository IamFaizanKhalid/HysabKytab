package com.iamfaizankhalid.hysabkytab.fragments;

import com.iamfaizankhalid.hysabkytab.BuildConfig;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.PasscodeActivity;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.dialogs.DialogCountry;
import com.iamfaizankhalid.hysabkytab.dialogs.WipeAllDataDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentBackupRestore;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentCurrency;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.CountryListener;
import com.iamfaizankhalid.hysabkytab.listeners.CurrencyListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.ui.DialogAction;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ExcelExporter;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.io.File;

public class FragmentSettings extends BaseFragment implements View.OnClickListener, CurrencyListener {
    private Uri uri;
    private RelativeLayout relativeLayout;
    private RelativeLayout countryRelativeLayout;
    private TextView textView;
    private ImageView imageView;
    private RelativeLayout startMonthRelativeLayout;
    private TextView startMonthTextView;

    private TextView currencyTextView;
    private TextView decimalFormatTextView;
    private TabLayout tabLayout;
    private Switch switchValue;
    private Switch passcodeSwitch;
    private PrefManager prefManager;
    private ImageView flagImageView;
    private RelativeLayout formatLimitRelativeLayout;
    private RelativeLayout securityRelativeLayout;
    private RelativeLayout notificationRelativeLayout;
    private RelativeLayout currencyRelativeLayout;
    private RelativeLayout clearTransactionsRelativeLayout;
    private RelativeLayout backupRelativeLayout;
    private RelativeLayout advanceRelativeLayout;
    private RelativeLayout exportRelativeLayout;
    private RelativeLayout restoreRelativeLayout;
    CountryListener countryListener = (countryName, countryIsoCode, countryFlagText, countryCode) -> {
        this.textView.setText(countryCode);
        ImageCompat.createRequestForContext(getActivity()).createRequestFromText(countryFlagText).loadInto(this.imageView);
        this.prefManager.setUserCountry(countryCode);
        this.prefManager.setUserCountryFlag(countryFlagText);
    };
    private String[] settingsTextArray = {"January", "July"};

    private class WipeAllDataResponseHandler implements WebServiceResponseInterface {
        private final ProgressDialog progressDialog;
        private final int resetOption;

        WipeAllDataResponseHandler(ProgressDialog progressDialog, int resetOption) {
            this.progressDialog = progressDialog;
            this.resetOption = resetOption;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            this.progressDialog.dismiss();
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            this.progressDialog.dismiss();
            DataMaintenanceUtils.resetAllData(this.resetOption, getActivity());
            return null;
        }
    }

    private class ExportExcelTask extends AsyncTask<Void, Void, File> {

        ProgressDialog asyncProgressDialog;

        private ExportExcelTask() {
        }

        @Override

        public File doInBackground(Void... voidArr) {
            return ExcelExporter.createFileFromContext(FragmentSettings.this.getActivity());
        }

        @Override

        public void onPostExecute(File file) {
            super.onPostExecute(file);
            this.asyncProgressDialog.dismiss();
            if (Build.VERSION.SDK_INT >= 30) {
                FragmentSettings.this.uri = FileProvider.getUriForFile(BaseActivity.getAppContext(), BuildConfig.APPLICATION_ID + ".provider", file);
            } else {
                FragmentSettings.this.uri = Uri.fromFile(file);
            }
            Utils.shareFileViaEmail(FragmentSettings.this.uri, FragmentSettings.this.getActivity());
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            this.asyncProgressDialog = ProgressDialog.show(FragmentSettings.this.getActivity(), "", "Please wait", true);
        }

    }

    private boolean checkState() {
        return ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.READ_EXTERNAL_STORAGE") == 0 && ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    private void loadUserSettings() {
        this.tabLayout.setVisibility(View.GONE);
        this.currencyTextView.setText(this.prefManager.getUserCurrecny());
        this.textView.setText(this.prefManager.getUserCountry());
        if (this.prefManager.getUserFlag() != null) {
            ImageCompat.createRequestForContext(getActivity()).createRequestFromText(this.prefManager.getUserFlag()).loadInto(this.flagImageView);
        }
        if (this.prefManager.getUserCountryFlag() != null) {
            ImageCompat.createRequestForContext(getActivity()).createRequestFromText(this.prefManager.getUserCountryFlag()).loadInto(this.imageView);
        }
        if (this.prefManager.isPinSet().booleanValue()) {
            this.passcodeSwitch.setChecked(true);
        } else {
            this.passcodeSwitch.setChecked(false);
        }
        if (this.prefManager.isNotificationOn().booleanValue()) {
            this.switchValue.setChecked(true);
        } else {
            this.switchValue.setChecked(false);
        }
        this.decimalFormatTextView.setText(String.valueOf(this.prefManager.getFormatLimit()));
        if (this.prefManager.getStartMonthBudget().intValue() == 6) {
            this.startMonthTextView.setText(this.settingsTextArray[1]);
        } else {
            this.startMonthTextView.setText(this.settingsTextArray[this.prefManager.getStartMonthBudget().intValue()]);
        }
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void bindViews(View viewInflate) {
        this.tabLayout = ToolbarController.getBottomTabLayout(getActivity());
        this.passcodeSwitch = (Switch) viewInflate.findViewById(R.id.passcode_switch);
        this.currencyTextView = (TextView) viewInflate.findViewById(R.id.tv_currency);
        this.flagImageView = (ImageView) viewInflate.findViewById(R.id.iv_flag);
        this.switchValue = (Switch) viewInflate.findViewById(R.id.notification_switch);
        this.decimalFormatTextView = (TextView) viewInflate.findViewById(R.id.tv_decimal_format);
        this.formatLimitRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_format_limit);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_auto_backup);
        this.securityRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_security);
        this.notificationRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_notification);
        this.currencyRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_currency);
        this.clearTransactionsRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_clear_transactions);
        this.backupRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_backup);
        this.advanceRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_advance);
        this.exportRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_export);
        this.restoreRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_restore);
        this.countryRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_country);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_country);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_country_flag);
        this.startMonthRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_start_month);
        this.startMonthTextView = (TextView) viewInflate.findViewById(R.id.tv_start_month);
    }

    private void setupClickListeners() {
        this.securityRelativeLayout.setOnClickListener(this);
        this.notificationRelativeLayout.setOnClickListener(this);
        this.currencyRelativeLayout.setOnClickListener(this);
        this.formatLimitRelativeLayout.setOnClickListener(this);
        this.clearTransactionsRelativeLayout.setOnClickListener(this);
        this.backupRelativeLayout.setOnClickListener(this);
        this.advanceRelativeLayout.setOnClickListener(this);
        this.exportRelativeLayout.setOnClickListener(this);
        this.restoreRelativeLayout.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.countryRelativeLayout.setOnClickListener(this);
        this.startMonthRelativeLayout.setOnClickListener(this);
        this.passcodeSwitch.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (!isChecked) {
                Intent intent = new Intent(getActivity(), (Class<?>) PasscodeActivity.class);
                intent.putExtra("setting", "remove");
                startActivity(intent);
            } else if (this.prefManager.getPasscode() != null) {
                this.prefManager.setPinSet(Boolean.TRUE);
                SnackBarUtils.showSuccessSnackbar(getActivity().findViewById(android.R.id.content), "Passcode turned on", -1);
            } else {
                Intent checkedIntent = new Intent(getActivity(), (Class<?>) PasscodeActivity.class);
                checkedIntent.putExtra("setting", "settings");
                startActivity(checkedIntent);
            }
        });
        this.switchValue.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (isChecked) {
                this.prefManager.setNotificationOn(Boolean.TRUE);
            } else {
                this.prefManager.setNotificationOn(Boolean.FALSE);
            }
        });
    }

    private void showDecimalPlaceDialog() {
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
        materialDialogBuilder.setTitle("Select decimal place");
        materialDialogBuilder.setLayoutRes(R.layout.dialog_year_picker, true);
        materialDialogBuilder.setPositiveText("Select");
        materialDialogBuilder.setNegativeText("Cancel");
        MaterialDialog materialDialogB = materialDialogBuilder.showDialog();
        materialDialogB.show();
        NumberPicker numberPicker = (NumberPicker) materialDialogB.findViewById(R.id.year_picker);
        numberPicker.setMaxValue(3);
        numberPicker.setMinValue(0);
        numberPicker.setValue(Integer.valueOf(this.decimalFormatTextView.getText().toString()).intValue());
        numberPicker.setWrapSelectorWheel(false);
        materialDialogB.createButtonFromDialogAction(DialogAction.POSITIVE).setOnClickListener(clickedView -> {
            materialDialogB.dismiss();
            this.decimalFormatTextView.setText(String.valueOf(numberPicker.getValue()));
            this.prefManager.setFormatLimit(numberPicker.getValue());
            if (getActivity() != null) {
                SnackBarUtils.showSuccessSnackbar(getActivity().findViewById(R.id.content_frame), "Format successfully updated", -1);
            }
        });
    }

    private void showExportDialog() {
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
        materialDialogBuilder.setContent("It will export all of your data to excel ");
        materialDialogBuilder.setTitle("Export To Excel");
        materialDialogBuilder.setPositiveText("Yes");
        materialDialogBuilder.setNegativeText("No");
        MaterialDialog materialDialogU = materialDialogBuilder.getMaterialDialog();
        materialDialogU.createButtonFromDialogAction(DialogAction.POSITIVE).setOnClickListener(clickedView -> {
            new ExportExcelTask().execute(new Void[0]);
            materialDialogU.dismiss();
        });
    }

    private void showStartMonthDialog() {
        int[] settingsValueArray = {0, 6};
        int settingsValue = this.prefManager.getStartMonthBudget().intValue() == 6 ? 1 : 0;
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
        materialDialogBuilder.setTitle("Starting Financial Month");
        materialDialogBuilder.setItems(this.settingsTextArray);
        materialDialogBuilder.setItemsRes(settingsValueArray);
        materialDialogBuilder.setSelectedItem(settingsValue, (materialDialog, materialView, which, charSequence) -> false);
        materialDialogBuilder.setPositiveCallback((materialDialog, positive) -> {
            this.prefManager.setStartMonthBudget(settingsValueArray[materialDialog.getSelectedIndex()]);
            this.startMonthTextView.setText(this.settingsTextArray[materialDialog.getSelectedIndex()]);
        });
        materialDialogBuilder.setPositiveText("Done");
        materialDialogBuilder.setNegativeText("Cancel");
        materialDialogBuilder.getMaterialDialog();
    }

    private void requestStoragePermissions() {
        requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, androidx.appcompat.R.styleable.AppCompatTheme_textAppearanceListItem);
    }

    public void applySelectedCountry(String unusedSettingsText, String unusedSettingsValue, String countryFlagText, String countryCode) {
        this.textView.setText(countryCode);
        ImageCompat.createRequestForContext(getActivity()).createRequestFromText(countryFlagText).loadInto(this.imageView);
        this.prefManager.setUserCountry(countryCode);
        this.prefManager.setUserCountryFlag(countryFlagText);
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.rl_backup:
                if (!this.prefManager.isBackupInProgress().booleanValue()) {
                    BaseActivity.replaceFragmentWithTag(new FragmentBackupRestore(), "backup");
                } else {
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Cannot Backup and Restore, backup is in progress!", -1);
                }
                break;
            case R.id.rl_clear_transactions:
                WipeAllDataDialog wipeAllDataDialog = new WipeAllDataDialog((progressValue, progressDialog) -> {
                    if (progressValue == 0) {
                        DataMaintenanceUtils.resetAllData(progressValue, getActivity());
                    } else {
                        DataSyncService.wipeAllData(this.prefManager, "", new WipeAllDataResponseHandler(progressDialog, progressValue));
                    }
                });
                wipeAllDataDialog.show(getChildFragmentManager(), "");
                break;
            case R.id.rl_country:
                new DialogCountry(this.countryListener).show(getFragmentManager(), "");
                break;
            case R.id.rl_currency:
                if (this.prefManager.getTravelMode() != null) {
                    MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
                    materialDialogBuilder.setContent("Your travel mode is turned on.In order to change currency you have to turn off your travel mode");
                    materialDialogBuilder.setTitle("Warning");
                    materialDialogBuilder.setPositiveText("OK");
                    materialDialogBuilder.setNeutralText("Turn off ");
                    materialDialogBuilder.setNeutralCallback((materialDialog, positive) -> {
                        this.prefManager.setTravelMode(null);
                        materialDialog.dismiss();
                    });
                    materialDialogBuilder.setAccentColor(getResources().getColor(R.color.darker_blue));
                    materialDialogBuilder.getMaterialDialog();
                } else {
                    BaseActivity.pushFragment(new FragmentCurrency(this));
                }
                break;
            case R.id.rl_export:
                if (!checkState()) {
                    requestStoragePermissions();
                } else {
                    showExportDialog();
                }
                break;
            case R.id.rl_format_limit:
                showDecimalPlaceDialog();
                break;
            case R.id.rl_notification:
                if (!this.switchValue.isChecked()) {
                    this.switchValue.setChecked(true);
                } else {
                    this.switchValue.setChecked(false);
                }
                break;
            case R.id.rl_security:
                Intent intent = new Intent(getActivity(), (Class<?>) PasscodeActivity.class);
                intent.putExtra("setting", "settings");
                startActivity(intent);
                break;
            case R.id.rl_start_month:
                showStartMonthDialog();
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_settings, viewGroup, false);
        initPrefManager();
        bindViews(viewInflate);
        loadUserSettings();
        ToolbarController.configureToolbar(getActivity(), "settings");
        setupClickListeners();
        return viewInflate;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length <= 0 || requestCode != 101) {
            return;
        }
        showExportDialog();
    }

    @Override
    public void onResume() {
        super.onResume();
        this.tabLayout.setVisibility(View.GONE);
        if (this.prefManager.isPinSet().booleanValue()) {
            this.passcodeSwitch.setChecked(true);
        } else {
            this.passcodeSwitch.setChecked(false);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        this.tabLayout.setVisibility(View.VISIBLE);
    }

    @Override
    public void onCurrencySelected(String currencyCode, String clickValue, String countryName, int precision, String countryCode) {
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
        materialDialogBuilder.setTitle("Warning");
        materialDialogBuilder.setContent("Changing your default currency will change all your previous transactions to the " + currencyCode + " including in travel mode");
        materialDialogBuilder.setPositiveText("set");
        materialDialogBuilder.setPositiveCallback((materialDialog, positive) -> {
            this.currencyTextView.setText(currencyCode);
            ImageCompat.createRequestForContext(getActivity()).createRequestFromText(clickValue).loadInto(this.flagImageView);
            ViewUtils.hideSoftKeyboard(getActivity());
            this.prefManager.setUserCurrecny(currencyCode);
            this.prefManager.setUserFlag(clickValue);
            this.decimalFormatTextView.setText(String.valueOf(precision));
            this.prefManager.setFormatLimit(precision);
            materialDialog.dismiss();
        });
        materialDialogBuilder.setNegativeText("Cancel");
        materialDialogBuilder.showDialog().show();
    }
}
