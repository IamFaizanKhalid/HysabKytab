package com.iamfaizankhalid.hysabkytab.helper;

import android.content.Context;
import android.content.SharedPreferences;
import com.iamfaizankhalid.hysabkytab.app.LegacyEndpointConfig;
import java.util.HashMap;

public class PrefManager {

    private static String hasRegistered = "has_registered";

    private static String passcode = "passcode";
    private static String isPinSet = "is_pin_set";
    public static String userImage = "user_image";
    private static String userCurrecny = "user_currecny";
    private static String userFlag = "user_flag";
    private static String userCountry = "user_country";
    private static String userCountryFlag = "user_country_flag";
    private static String formatLimit = "format_limit";
    private static String travelMode = "travel_mode_";
    private static String inApp = "in_app";
    private static String isReminder = "is_reminder";
    private static String isNotificationOn = "is_notification_on";
    private static String locationAddress = "location_address";
    private static String userGender = "user_gender";
    private static String describe = "describe";
    private static String startMonthBudget = "start_month_budget";

    SharedPreferences preferences;

    SharedPreferences.Editor preferencesEditor;

    Context prefContext;

    int prefValue = 0;

    public PrefManager(Context context) {
        this.prefContext = context;
        SharedPreferences sharedPreferences = context.getSharedPreferences("AndroidHive", 0);
        this.preferences = sharedPreferences;
        this.preferencesEditor = sharedPreferences.edit();
    }

    public void setInterval(String monthly) {
        this.preferencesEditor.putString("interval", monthly);
        this.preferencesEditor.commit();
    }

    public String getLocationAddress() {
        return this.preferences.getString(locationAddress, "");
    }

    public String getMobile() {
        return this.preferences.getString("mobile", null);
    }

    public String getPasscode() {
        return this.preferences.getString(passcode, null);
    }

    public void setPasscode(String passcodePinText) {
        this.preferencesEditor.putString(passcode, passcodePinText);
        this.preferencesEditor.commit();
    }

    public Integer getStartMonthBudget() {
        // Default financial year starts in July (picker value 6); January is 0.
        return Integer.valueOf(this.preferences.getInt(startMonthBudget, 6));
    }

    public String getTravelMode() {
        return this.preferences.getString(travelMode, null);
    }

    public String getUserCountry() {
        return this.preferences.getString(userCountry, "PK");
    }

    public String getUserCountryFlag() {
        return this.preferences.getString(userCountryFlag, null);
    }

    public void setStartMonthBudget(int startValue) {
        this.preferencesEditor.putInt(startMonthBudget, startValue);
        this.preferencesEditor.commit();
    }

    public String getUserCurrecny() {
        return this.preferences.getString(userCurrecny, "PKR");
    }

    public void setTravelMode(String travelText) {
        if (travelText != null) {
            this.preferencesEditor.putString(travelMode, travelText);
            this.preferencesEditor.commit();
        } else {
            this.preferencesEditor.putString(travelMode, this.preferences.getString(travelMode, null));
            this.preferencesEditor.commit();
        }
    }

    public HashMap<String, String> getName() {
        HashMap<String, String> map = new HashMap<>();
        map.put("name", this.preferences.getString("name", " "));
        map.put("email", this.preferences.getString("email", null));
        map.put("mobile", this.preferences.getString("mobile", null));
        map.put("image", this.preferences.getString("image", null));
        map.put("gender", this.preferences.getString(userGender, " "));
        map.put("id", this.preferences.getString("id", null));
        map.put("branch_id", this.preferences.getString("company_id", " "));
        map.put("company_id", this.preferences.getString("branch_id", null));
        return map;
    }

    public void resetTravelMode(String travelText, String myApp) {
        if (travelText != null || !myApp.equals("FromTravelMode")) {
            return;
        }
        this.preferencesEditor.putString(travelMode, travelText);
        this.preferencesEditor.commit();
    }

    public String getUserGender() {
        return this.preferences.getString(userGender, "");
    }

    public void setUserCountry(String userText) {
        this.preferencesEditor.putString(userCountry, userText);
        this.preferencesEditor.commit();
    }

    public void setUserCountryFlag(String userText) {
        this.preferencesEditor.putString(userCountryFlag, userText);
        this.preferencesEditor.commit();
    }

    public String getUserImage() {
        return this.preferences.getString(userImage, null);
    }

    public void setUserCurrecny(String currencyText) {
        this.preferencesEditor.putString(userCurrecny, currencyText);
        this.preferencesEditor.commit();
    }

    public void setUserImage(String bitmapExtractThumbnail) {
        this.preferencesEditor.putString(userImage, bitmapExtractThumbnail);
        this.preferencesEditor.commit();
    }

    public void setWalkthrough(boolean walkthroughFlag) {
        this.preferencesEditor.putBoolean("walkthrough", walkthroughFlag);
        this.preferencesEditor.commit();
    }

    public void clearPreferences() {
        boolean hasCompletedWelcome = this.preferences.getBoolean(hasRegistered, false);
        this.preferencesEditor.clear();
        this.preferencesEditor.putBoolean(hasRegistered, hasCompletedWelcome);
        this.preferencesEditor.commit();
    }

    public void initializePreferences(Context context, SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        SharedPreferences sharedPreferences = this.prefContext.getSharedPreferences("AndroidHive", this.prefValue);
        this.preferences = sharedPreferences;
        sharedPreferences.registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    public void setName(String name, String email, String mobile, String userId, String companyId, String branchId) {
        this.preferencesEditor.putString("name", name);
        this.preferencesEditor.putString("email", email);
        this.preferencesEditor.putString("mobile", mobile);
        this.preferencesEditor.putString("id", userId);
        this.preferencesEditor.putString("company_id", companyId);
        this.preferencesEditor.putString("branch_id", branchId);
        this.preferencesEditor.putBoolean("isLoggedIn", true);
        this.preferencesEditor.putBoolean("is_updated", true);
        this.preferencesEditor.commit();
    }

    public void clearLocationAddress() {
        this.preferencesEditor.remove(locationAddress);
        this.preferencesEditor.commit();
    }

    public String formatText(String key) {
        return this.preferences.getString(key, "");
    }

    public void putString(String accountId, String prefText) {
        this.preferencesEditor.putString(accountId, prefText);
        this.preferencesEditor.commit();
    }

    public String getAllTime() {
        return this.preferences.getString("all_time", "income");
    }

    public void setAllTime(String income) {
        this.preferencesEditor.putString("all_time", income);
        this.preferencesEditor.commit();
    }

    public void registerPreferenceChangeListener(Context context, SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        SharedPreferences sharedPreferences = this.prefContext.getSharedPreferences("AndroidHive", this.prefValue);
        this.preferences = sharedPreferences;
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    public Boolean isBackupInProgress() {
        return Boolean.valueOf(this.preferences.getBoolean("is_backup_in_progress", false));
    }

    public void setBackupInProgress(Boolean bool) {
        this.preferencesEditor.putBoolean("is_backup_in_progress", bool.booleanValue());
        this.preferencesEditor.commit();
    }

    public void setUserProfile(String nameText, String prefText, String emailText, String gender) {
        this.preferencesEditor.putString("name", nameText);
        this.preferencesEditor.putString("image", prefText);
        this.preferencesEditor.putString("email", emailText);
        this.preferencesEditor.putString(userGender, gender);
        this.preferencesEditor.commit();
    }

    public Boolean isHasBackupNoteDialogDisplayed() {
        return Boolean.valueOf(this.preferences.getBoolean("has_backup_note_dialog_displayed", false));
    }

    public void setHasBackupNoteDialogDisplayed(Boolean bool) {
        this.preferencesEditor.putBoolean("has_backup_note_dialog_displayed", bool.booleanValue());
        this.preferencesEditor.commit();
    }

    public String getDeleteAccountStatus() {
        return this.preferences.getString("delete_account_status", "false");
    }

    public String getBooleanPreference(String hasUpdate) {
        return this.preferences.getString(hasUpdate, "true");
    }

    public void setBooleanPreference(String hasUpdate, boolean prefFlag) {
        this.preferencesEditor.putString(hasUpdate, Boolean.toString(prefFlag));
        this.preferencesEditor.commit();
    }

    public String getUserFlag() {
        return this.preferences.getString(userFlag, null);
    }

    public void setUserFlag(String currencySettingDialogCallbackText) {
        this.preferencesEditor.putString(userFlag, currencySettingDialogCallbackText);
        this.preferencesEditor.commit();
    }

    public int getCurrentBackupPopupState() {
        return this.preferences.getInt("current_backup_popup_state", 0);
    }

    public void setCurrentBackupPopupState(int currentBackupPopupState) {
        this.preferencesEditor.putInt("current_backup_popup_state", currentBackupPopupState);
        this.preferencesEditor.commit();
    }

    public String getDescribe() {
        return this.preferences.getString(describe, null);
    }

    public void setDescribe(String describeText) {
        this.preferencesEditor.putString(describe, describeText);
        this.preferencesEditor.commit();
    }

    public String getDob() {
        return this.preferences.getString("dob", "");
    }

    public void setDob(String dob) {
        this.preferencesEditor.putString("dob", dob);
        this.preferencesEditor.commit();
    }

    public Integer getFormatLimit() {
        return Integer.valueOf(this.preferences.getInt(formatLimit, 0));
    }

    public void setFormatLimit(int currencyValue) {
        this.preferencesEditor.putInt(formatLimit, currencyValue);
        this.preferencesEditor.commit();
    }

    public Boolean isEnteredToMainactivity() {
        return Boolean.valueOf(this.preferences.getBoolean("entered_to_mainactivity", false));
    }

    public Boolean isHasRegistered() {
        return Boolean.valueOf(this.preferences.getBoolean(hasRegistered, false));
    }

    public void setHasRegistered(boolean registered) {
        this.preferencesEditor.putBoolean(hasRegistered, registered);
        this.preferencesEditor.commit();
    }

    public boolean hasSavedPreferences() {
        return !this.preferences.getAll().isEmpty();
    }

    public String getInApp() {
        return this.preferences.getString(inApp, null);
    }

    public void setInApp(String prefText) {
        this.preferencesEditor.putString(inApp, prefText);
        this.preferencesEditor.commit();
    }

    public Boolean isNotificationOn() {
        return Boolean.valueOf(this.preferences.getBoolean(isNotificationOn, false));
    }

    public Boolean isPinSet() {
        return Boolean.valueOf(this.preferences.getBoolean(isPinSet, false));
    }

    public void setNotificationOn(Boolean bool) {
        this.preferencesEditor.putBoolean(isNotificationOn, bool.booleanValue());
        this.preferencesEditor.commit();
    }

    public void setPinSet(Boolean bool) {
        this.preferencesEditor.putBoolean(isPinSet, bool.booleanValue());
        this.preferencesEditor.commit();
    }

    public String getId() {
        return this.preferences.getString("id", null);
    }

    public void setReminder(String reminderText) {
        this.preferencesEditor.putString(isReminder, reminderText);
        this.preferencesEditor.commit();
    }

    public String getInterval() {
        return this.preferences.getString("interval", "MONTHLY");
    }
}
