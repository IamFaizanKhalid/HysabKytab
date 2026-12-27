package com.iamfaizankhalid.hysabkytab.helper;

import android.app.Activity;
import androidx.fragment.app.FragmentActivity;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.regex.Pattern;

public class Validation {
    public static boolean checkActivity(Activity activity, String nameText, String validationText) {
        if (!Pattern.compile("[$&+,:;=\\\\?@#|/'<>.^*()%!-]").matcher(nameText).find()) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static boolean validateEmail(Activity activity, String emailText) {
        if (Pattern.compile("^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]{1}|[\\w-]{2,}))@((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])){1}|([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})?$", 2).matcher(emailText.trim()).matches()) {
            return true;
        }
        if (emailText.equals("")) {
            SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), "Invalid email, Please enter a valid email", -1);
            return false;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), "Invalid email, Please enter a valid email", -1);
        return false;
    }

    public static boolean validateNonEmpty(Activity activity, String validationText, String validationValue) {
        if (!validationText.isEmpty()) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationValue, -1);
        return false;
    }

    public static boolean checkFragmentActivity(FragmentActivity activity, String personalInactive, String validationText) {
        if (personalInactive != null) {
            return true;
        }
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static boolean validateAmount(Activity activity, String amountText, String validationText, boolean validationFlag) {
        if (!validationFlag) {
            if (amountText.length() > 0) {
                return true;
            }
            ViewUtils.hideSoftKeyboard(activity);
            SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
            return false;
        }
        if (amountText.length() > 0 && !amountText.equals("0")) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static void showValidationError(Activity activity, String validationText) {
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
    }

    public static boolean validateName(Activity activity, String nameText, String validationText) {
        if (nameText.length() > 2) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static boolean validateSelectedId(Activity activity, long categoryId, String validationText) {
        if (categoryId > 0) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static boolean validateNameLength(Activity activity, String nameText, String validationText) {
        if (nameText.length() <= 20) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), validationText, -1);
        return false;
    }

    public static boolean validateMobileNumber(Activity activity, String validationText) {
        if (validationText.length() >= 8) {
            return true;
        }
        ViewUtils.hideSoftKeyboard(activity);
        SnackBarUtils.showWarningSnackbar(activity.findViewById(android.R.id.content), "Invalid number, must be 8 digits long or more.", -1);
        return false;
    }
}
