package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.Context;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.models.CurrencyModel;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public final class FormatUtils {

    private FormatUtils() {
    }

    public static String trimTrailingSpaces(String accountNameText) {
        for (int length = accountNameText.length() - 1; length >= 0; length--) {
            if (accountNameText.charAt(length) != ' ') {
                return accountNameText.substring(0, length + 1);
            }
        }
        return accountNameText;
    }

    public static String formatValue(int utilsValue) {
        return (utilsValue < 0 || utilsValue > 11) ? "" : Utils.utilsTextArray[utilsValue];
    }

    public static Double parseAmount(String amountFromText) {
        Double dValueOf = Double.valueOf(0.0d);
        try {
            return Double.valueOf(NumberFormat.getInstance(Locale.getDefault()).parse(amountFromText).doubleValue());
        } catch (Exception exception) {
            exception.printStackTrace();
            if (!amountFromText.contains(",")) {
                return dValueOf;
            }
            try {
                return Double.valueOf(amountFromText.replaceAll(",", "").trim());
            } catch (NumberFormatException exceptionNumberFormatException) {
                exceptionNumberFormatException.printStackTrace();
                return dValueOf;
            } catch (Exception utilsException) {
                utilsException.printStackTrace();
                return dValueOf;
            }
        }
    }

    public static String formatAmount(double budgetAmount, int utilsValue, boolean utilsFlag) {
        PrefManager prefManager = new PrefManager(BaseActivity.getAppContext());
        if (utilsValue == 0) {
            DecimalFormat decimalFormat = new DecimalFormat("#,###,###");
            if (!utilsFlag) {
                return decimalFormat.format(budgetAmount);
            }
            return prefManager.getUserCurrecny() + " " + decimalFormat.format(budgetAmount);
        }
        if (utilsValue == 1) {
            if (budgetAmount != 0.0d) {
                DecimalFormat utilsDecimalFormat = new DecimalFormat("#,###,###.0");
                if (!utilsFlag) {
                    return utilsDecimalFormat.format(budgetAmount);
                }
                return prefManager.getUserCurrecny() + " " + utilsDecimalFormat.format(budgetAmount);
            }
            DecimalFormat decimalformat = new DecimalFormat("#,###,###0.0");
            if (!utilsFlag) {
                return decimalformat.format(budgetAmount);
            }
            return prefManager.getUserCurrecny() + " " + decimalformat.format(budgetAmount);
        }
        if (utilsValue == 2) {
            if (budgetAmount != 0.0d) {
                DecimalFormat threeDecimalAmountFormat = new DecimalFormat("#,###,###.00");
                if (!utilsFlag) {
                    return threeDecimalAmountFormat.format(budgetAmount);
                }
                return prefManager.getUserCurrecny() + " " + threeDecimalAmountFormat.format(budgetAmount);
            }
            DecimalFormat threeDecimalWholeFormat = new DecimalFormat("#,###,###0.00");
            if (!utilsFlag) {
                return threeDecimalWholeFormat.format(budgetAmount);
            }
            return prefManager.getUserCurrecny() + " " + threeDecimalWholeFormat.format(budgetAmount);
        }
        if (utilsValue != 3) {
            return "Invalid format";
        }
        if (budgetAmount != 0.0d) {
            DecimalFormat threeDecimalBudgetFormat = new DecimalFormat("#,###,###.000");
            if (!utilsFlag) {
                return threeDecimalBudgetFormat.format(budgetAmount);
            }
            return prefManager.getUserCurrecny() + " " + threeDecimalBudgetFormat.format(budgetAmount);
        }
        DecimalFormat threeDecimalBudgetWholeFormat = new DecimalFormat("#,###,###0.000");
        if (!utilsFlag) {
            return threeDecimalBudgetWholeFormat.format(budgetAmount);
        }
        return prefManager.getUserCurrecny() + " " + threeDecimalBudgetWholeFormat.format(budgetAmount);
    }

    public static String formatCurrencyAmount(double utilsAmount, int utilsValue, boolean utilsFlag) {
        if (utilsValue == 0) {
            DecimalFormat decimalFormat = new DecimalFormat("#,###,###");
            if (!utilsFlag) {
                return decimalFormat.format(utilsAmount);
            }
            return "Rs " + decimalFormat.format(utilsAmount);
        }
        if (utilsValue == 1) {
            if (utilsAmount != 0.0d) {
                DecimalFormat utilsDecimalFormat = new DecimalFormat("#,###,###.0");
                if (!utilsFlag) {
                    return utilsDecimalFormat.format(utilsAmount);
                }
                return "Rs " + utilsDecimalFormat.format(utilsAmount);
            }
            DecimalFormat decimalformat = new DecimalFormat("#,###,###0.0");
            if (!utilsFlag) {
                return decimalformat.format(utilsAmount);
            }
            return "Rs " + decimalformat.format(utilsAmount);
        }
        if (utilsValue == 2) {
            if (utilsAmount != 0.0d) {
                DecimalFormat currencyDecimalFormat = new DecimalFormat("#,###,###.00");
                if (!utilsFlag) {
                    return currencyDecimalFormat.format(utilsAmount);
                }
                return "Rs " + currencyDecimalFormat.format(utilsAmount);
            }
            DecimalFormat currencyValue = new DecimalFormat("#,###,###0.00");
            if (!utilsFlag) {
                return currencyValue.format(utilsAmount);
            }
            return "Rs " + currencyValue.format(utilsAmount);
        }
        if (utilsValue != 3) {
            return "Invalid format";
        }
        if (utilsAmount != 0.0d) {
            DecimalFormat threeDecimalAmountFormat = new DecimalFormat("#,###,###.000");
            if (!utilsFlag) {
                return threeDecimalAmountFormat.format(utilsAmount);
            }
            return "Rs " + threeDecimalAmountFormat.format(utilsAmount);
        }
        DecimalFormat threeDecimalWholeFormat = new DecimalFormat("#,###,###0.000");
        if (!utilsFlag) {
            return threeDecimalWholeFormat.format(utilsAmount);
        }
        return "Rs " + threeDecimalWholeFormat.format(utilsAmount);
    }

    public static String getCurrencyName(String currencyText, Context context) {
        try {
            JSONArray jSONArray = new JSONArray(FileUtils.readUtf8(context.getResources().getAssets().open("core/core_country.json")));
            for (int index = 0; index < jSONArray.length(); index++) {
                JSONObject jSONObject = jSONArray.getJSONObject(index);
                CurrencyModel currencyModel = new CurrencyModel(jSONObject.getString("currency_name"), jSONObject.getString("iso_code_3dg"), jSONObject.getString("country_iso_code_2dg"), "", "", jSONObject.getInt("currency_precision"));
                if (currencyModel.getCurrencyCode().equals(currencyText)) {
                    return currencyModel.getCountryCode();
                }
            }
            return "pk";
        } catch (Exception exception) {
            exception.printStackTrace();
            return "pk";
        }
    }
}
