package com.iamfaizankhalid.hysabkytab.utilities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.orm.SugarDb;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QueryUtils {
    public static int getAccountSyncState(long accountId) {
        Hkb_account hkb_account = (Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(accountId));
        if (hkb_account != null) {
            return hkb_account.getSync();
        }
        return 1;
    }

    public static int getCategorySyncState(long categoryId) {
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(categoryId));
        if (hkb_category != null) {
            return hkb_category.getSync();
        }
        return 1;
    }

    public static int getEventSyncState(long eventid) {
        Hkb_event hkb_event = (Hkb_event) SugarRecord.findById(Hkb_event.class, Long.valueOf(eventid));
        if (hkb_event != null) {
            return hkb_event.getSync();
        }
        return 1;
    }

    public static int getGoalSyncState(long goalid) {
        Hkb_goal hkb_goal = (Hkb_goal) SugarRecord.findById(Hkb_goal.class, Long.valueOf(goalid));
        if (hkb_goal != null) {
            return hkb_goal.getSync();
        }
        return 1;
    }

    public static List<Hkb_voucher> getTextList(String transactionTypeCode, long accountId, long categoryId, long eventId, int voucherType, String intervalType, String yearlyYear, String monthlyMonth, String year, String range, String halfYearlyYear, String quarterlyRange, String quarterlyYear, String limitClause, String voucherTypeFilter, String sortColumn) {
        List<Hkb_voucher> results = new ArrayList<>();
        if (intervalType.equals("YEARLY")) {
            return SugarRecord.findWithQuery(Hkb_voucher.class, "select * from hkbvoucher " + hasValue("where (vchtype =? or vchtype=? or (vchtype=? and vchno in (?,?))) and vchyear = ? and active = 1 ", accountId, categoryId, transactionTypeCode, eventId, voucherTypeFilter) + " order by " + sortColumn + " " + limitClause, buildVoucherQueryArgs(new String[]{"Expense", "Income", "Transfer", "1", "1", yearlyYear}, accountId, categoryId, voucherType, eventId, voucherTypeFilter));
        }
        if (intervalType.equals("HALF_YEARLY")) {
            return SugarRecord.findWithQuery(Hkb_voucher.class, "select * from hkbvoucher " + hasValue("where (vchtype =? or vchtype=? or (vchtype=? and vchno in (?,?))) and month >= ? and month <= ? and vchyear = ? and active = 1 ", accountId, categoryId, transactionTypeCode, eventId, voucherTypeFilter) + " order by " + sortColumn + " " + limitClause, buildVoucherQueryArgs(new String[]{"Expense", "Income", "Transfer", "1", "1", String.valueOf(hasValue(range) + 1), String.valueOf(parseRangeEnd(range) + 1), halfYearlyYear}, accountId, categoryId, voucherType, eventId, voucherTypeFilter));
        }
        if (intervalType.equals("QUARTERLY")) {
            return SugarRecord.findWithQuery(Hkb_voucher.class, "select * from hkbvoucher " + hasValue("where (vchtype =? or vchtype=? or (vchtype=? and vchno in (?,?))) and month >= ? and month <= ? and vchyear = ? and active = 1 ", accountId, categoryId, transactionTypeCode, eventId, voucherTypeFilter) + " order by " + sortColumn + " " + limitClause, buildVoucherQueryArgs(new String[]{"Expense", "Income", "Transfer", "1", "1", String.valueOf(hasValue(quarterlyRange)), String.valueOf(parseRangeEnd(quarterlyRange)), quarterlyYear}, accountId, categoryId, voucherType, eventId, voucherTypeFilter));
        }
        if (intervalType.equals("MONTHLY")) {
            return SugarRecord.findWithQuery(Hkb_voucher.class, "select * from hkbvoucher " + hasValue("where (vchtype =? or vchtype=? or (vchtype=? and vchno in (?,?))) and month = ? and vchyear = ? and active = 1 ", accountId, categoryId, transactionTypeCode, eventId, voucherTypeFilter) + " order by " + sortColumn + " " + limitClause, buildVoucherQueryArgs(new String[]{"Expense", "Income", "Transfer", "1", "1", monthlyMonth, year}, accountId, categoryId, voucherType, eventId, voucherTypeFilter));
        }
        if (!intervalType.equals("ALL_TIME")) {
            return results;
        }
        return SugarRecord.findWithQuery(Hkb_voucher.class, "select * from hkbvoucher " + hasValue("where (vchtype =? or vchtype=? or (vchtype=? and vchno in (?,?))) and active = 1 ", accountId, categoryId, transactionTypeCode, eventId, voucherTypeFilter) + " order by " + sortColumn + " " + limitClause, buildVoucherQueryArgs(new String[]{"Expense", "Income", "Transfer", "1", "1"}, accountId, categoryId, voucherType, eventId, voucherTypeFilter));
    }

    public static double calculateText(String accountText, String accountCategoryText, int queryValue, String queryText) {
        double budgetvalue;
        if (accountText.equals("MONTHLY")) {
            List<Hkb_budget> budgets = SugarRecord.find(Hkb_budget.class, formatText(" budgetmonth = ? and budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(Integer.parseInt(accountCategoryText) - 1), String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
            if (budgets.size() == 1) {
                budgetvalue = budgets.get(0).getBudgetvalue();
                return (int) budgetvalue;
            }
            return 0.0d;
        }
        if (accountText.equals("YEARLY")) {
            budgetvalue = hasWhere(formatText("where  budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
        } else if (accountText.equals("HALF_YEARLY")) {
            if (!accountCategoryText.equals("0-5")) {
                if (accountCategoryText.equals("6-11")) {
                    budgetvalue = hasWhere(formatText("where budgetmonth > 5 and budgetmonth <= 12 and budgetyear = ?  and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
                }
                return 0.0d;
            }
            budgetvalue = hasWhere(formatText("where  budgetmonth >= 0 and budgetmonth <= 5 and budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
        } else if (accountText.equals("ALL_TIME")) {
            budgetvalue = hasWhere(formatText("where 1 and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[0], 0L, Long.parseLong(queryText)));
        } else if (accountCategoryText.equals("1-3")) {
            budgetvalue = hasWhere(formatText("where  budgetmonth >= 0 and budgetmonth <= 2 and budgetyear = ?  and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
        } else if (accountCategoryText.equals("4-6")) {
            budgetvalue = hasWhere(formatText("where budgetmonth > 2 and budgetmonth <= 5 and budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
        } else {
            budgetvalue = accountCategoryText.equals("7-9") ? hasWhere(formatText("where  budgetmonth > 5 and budgetmonth <= 8 and budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText))) : hasWhere(formatText("where budgetmonth > 8 and budgetmonth <= 12 and budgetyear = ? and active = 1", 0L, Long.parseLong(queryText)), createTextsFromTexts(new String[]{String.valueOf(queryValue)}, 0L, Long.parseLong(queryText)));
        }
        return (int) budgetvalue;
    }

    public static double calculateBalanceForPeriod(long queryValue, long balanceValue, int voucherType, String allTime, String queryYearText, String accountText, String queryText, String monthText, String yearText, String monthlyMonth, String monthlyYear) {
        double queryAmount;
        double balanceAmount;
        if (allTime.equals("YEARLY")) {
            return getBalanceFromQuery(formatText("where vchyear <= ? and active = 1 ", queryValue, balanceValue), createTextsFromTexts(new String[]{queryYearText}, queryValue, balanceValue), queryValue);
        }
        if (allTime.equals("HALF_YEARLY")) {
            return calculateExpenseForPeriod(queryValue, balanceValue, voucherType, allTime, queryYearText, accountText, queryText, monthText, yearText, monthlyMonth, monthlyYear) + calculateCarryOverBalance(queryValue, balanceValue, voucherType, allTime, queryYearText, accountText, queryText, monthText, yearText, monthlyMonth, monthlyYear) + calculateIncomeForPeriod(queryValue, balanceValue, voucherType, allTime, queryYearText, accountText, queryText, monthText, yearText, monthlyMonth, monthlyYear);
        }
        if (allTime.equals("QUARTERLY")) {
            queryAmount = getBalanceFromQuery(formatText("where month<=? and vchyear = ? and active = 1 ", queryValue, balanceValue), createTextsFromTexts(new String[]{String.valueOf(parseRangeEnd(monthlyMonth)), String.valueOf(monthlyYear)}, queryValue, balanceValue), queryValue);
            balanceAmount = getBalanceFromQuery(formatText("where month<=? and vchyear < ? and active = 1 ", queryValue, balanceValue), createTextsFromTexts(new String[]{String.valueOf(13), String.valueOf(monthlyYear)}, queryValue, balanceValue), 0L);
        } else {
            if (!allTime.equals("MONTHLY")) {
                if (allTime.equals("ALL_TIME")) {
                    return getBalanceFromQuery(formatText("where active = 1", queryValue, balanceValue), createTextsFromTexts(new String[0], queryValue, balanceValue), queryValue);
                }
                return 0.0d;
            }
            queryAmount = getBalanceFromQuery(formatText("where month<=? and vchyear = ? and active = 1 ", queryValue, balanceValue), createTextsFromTexts(new String[]{String.valueOf(accountText), String.valueOf(queryText)}, queryValue, balanceValue), queryValue);
            balanceAmount = getBalanceFromQuery(formatText("where month<=? and vchyear < ? and active = 1 ", queryValue, balanceValue), createTextsFromTexts(new String[]{String.valueOf(13), String.valueOf(queryText)}, queryValue, balanceValue), 0L);
        }
        return balanceAmount + queryAmount;
    }

    public static double calculateIncomeForPeriod(long selectedAccountId, long selectedCategoryId, int queryValue, String budgetInterval, String monthlyYear, String monthlyMonth, String year, String range, String queryYearText, String accountText, String queryText) {
        if (budgetInterval.equals("YEARLY")) {
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " vchyear = ? and vchamount >= 0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{monthlyYear}, selectedAccountId, selectedCategoryId));
        }
        if (budgetInterval.equals("HALF_YEARLY")) {
            if (range.equals("0-5")) {
                int rangeStartMonth = hasValue(range);
                return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount>=0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth + 1), String.valueOf(rangeStartMonth + 7), String.valueOf(queryYearText)}, selectedAccountId, selectedCategoryId));
            }
            int rangeStartMonth = hasValue(range);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount>=0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth + 1), String.valueOf(rangeStartMonth + 7), String.valueOf(queryYearText)}, selectedAccountId, selectedCategoryId));
        }
        if (!budgetInterval.equals("QUARTERLY")) {
            if (budgetInterval.equals("MONTHLY")) {
                return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month=? and vchyear = ? and vchamount>=0 and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(monthlyMonth), year}, selectedAccountId, selectedCategoryId));
            }
            if (!budgetInterval.equals("ALL_TIME")) {
                return 0.0d;
            }
            return getVoucherSumFromQuery(formatText(" where " + getVoucherTypeWhereClause(queryValue) + " vchamount>=0 and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[0], selectedAccountId, selectedCategoryId));
        }
        if (accountText.equals("1-3")) {
            int rangeStartMonth = hasValue(accountText);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount>=0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, selectedAccountId, selectedCategoryId));
        }
        if (accountText.equals("4-6")) {
            int rangeStartMonth = hasValue(accountText);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount>=0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, selectedAccountId, selectedCategoryId));
        }
        if (accountText.equals("7-9")) {
            int rangeStartMonth = hasValue(accountText);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount>=0  and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, selectedAccountId, selectedCategoryId));
        }
        int rangeStartMonth = hasValue(accountText);
        return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  month>=? and month < ?and vchyear = ? and vchamount>=0 and active = 1 ", selectedAccountId, selectedCategoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, selectedAccountId, selectedCategoryId));
    }

    public static double calculateCarryOverBalance(long accountId, long categoryId, int queryValue, String budgetInterval, String monthlyYear, String monthlyMonth, String year, String range, String queryYearText, String accountText, String queryText) {
        double queryAmount;
        double carryAmount;
        if (budgetInterval.equals("YEARLY")) {
            formatText("where vchyear < ?  and active = 1", accountId, categoryId);
            createTextsFromTexts(new String[]{monthlyYear}, accountId, categoryId);
            return getBalanceFromQuery(formatText("where vchyear < ?  and active = 1", accountId, categoryId), createTextsFromTexts(new String[]{monthlyYear}, accountId, categoryId), accountId);
        }
        if (budgetInterval.equals("HALF_YEARLY")) {
            queryAmount = getBalanceFromQuery(formatText("where month<? and vchyear < ? and active = 1", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(13), String.valueOf(queryYearText)}, accountId, categoryId), accountId);
            carryAmount = getBalanceFromQuery(formatText("where month<? and vchyear = ? and active = 1", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(hasValue(range) + 1), String.valueOf(queryYearText)}, accountId, categoryId), 0L);
        } else {
            if (!budgetInterval.equals("QUARTERLY")) {
                if (budgetInterval.equals("MONTHLY")) {
                    int carryValue = Integer.parseInt(monthlyMonth);
                    int selectedYear = Integer.parseInt(year);
                    return getBalanceFromQuery(formatText("where month<? and vchyear < ? and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(13), String.valueOf(selectedYear)}, accountId, categoryId), 0L) + getBalanceFromQuery(formatText("where month<? and vchyear = ? and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(carryValue), String.valueOf(selectedYear)}, accountId, categoryId), accountId);
                }
                if (budgetInterval.equals("ALL_TIME") && accountId != 0 && categoryId == 0) {
                    return ((Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(accountId))).getOpeningbalance();
                }
                return 0.0d;
            }
            queryAmount = getBalanceFromQuery(formatText("where month<? and vchyear = ? and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(hasValue(accountText)), String.valueOf(queryText)}, accountId, categoryId), accountId);
            carryAmount = getBalanceFromQuery(formatText("where month<? and vchyear < ? and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(13), String.valueOf(queryText)}, accountId, categoryId), 0L);
        }
        return carryAmount + queryAmount;
    }

    public static double calculateExpenseForPeriod(long accountId, long categoryId, int queryValue, String accountText, String monthlyYear, String accountCategoryText, String year, String monthlyMonth, String queryYearText, String range, String queryText) {
        if (accountText.equals("YEARLY")) {
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  vchyear = ? and vchamount < 0  and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{monthlyYear}, accountId, categoryId));
        }
        if (accountText.equals("HALF_YEARLY")) {
            if (monthlyMonth.equals("0-5")) {
                int rangeStartMonth = hasValue(monthlyMonth);
                return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  month>=? and month < ?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth + 1), String.valueOf(rangeStartMonth + 7), String.valueOf(queryYearText)}, accountId, categoryId));
            }
            int rangeStartMonth = hasValue(monthlyMonth);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month < ?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth + 1), String.valueOf(rangeStartMonth + 7), String.valueOf(queryYearText)}, accountId, categoryId));
        }
        if (!accountText.equals("QUARTERLY")) {
            if (accountText.equals("MONTHLY")) {
                return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  month=? and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(accountCategoryText), year}, accountId, categoryId));
            }
            if (!accountText.equals("ALL_TIME")) {
                return 0.0d;
            }
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[0], accountId, categoryId));
        }
        if (range.equals("1-3")) {
            int rangeStartMonth = hasValue(range);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  month>=? and month <?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, accountId, categoryId));
        }
        if (range.equals("4-6")) {
            int rangeStartMonth = hasValue(range);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + "  month>=? and month <?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, accountId, categoryId));
        }
        if (range.equals("7-9")) {
            int rangeStartMonth = hasValue(range);
            return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month <?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, accountId, categoryId));
        }
        int rangeStartMonth = hasValue(range);
        return getVoucherSumFromQuery(formatText("where " + getVoucherTypeWhereClause(queryValue) + " month>=? and month <?and vchyear = ? and vchamount<0 and active = 1 ", accountId, categoryId), createTextsFromTexts(new String[]{String.valueOf(rangeStartMonth), String.valueOf(rangeStartMonth + 3), String.valueOf(queryText)}, accountId, categoryId));
    }

    public static String[] createTextsFromTexts(String[] queryTextArray, long selectedAccountId, long selectedCategoryId) {
        String[] result = queryTextArray;
        if (selectedAccountId != 0) {
            result = appendArg(result, String.valueOf(selectedAccountId));
        }
        if (selectedCategoryId != 0) {
            result = appendArg(result, String.valueOf(selectedCategoryId));
        }
        return result;
    }

    private static String[] appendArg(String[] args, String value) {
        List<String> result = new ArrayList<>(Arrays.asList(args));
        result.add(value);
        return result.toArray(new String[0]);
    }

    public static String[] buildVoucherQueryArgs(String[] queryTextArray, long accountId, long selectedCategoryId, int queryValue, long selectedEventId, String detailsTextData) {
        String[] textarray = queryTextArray;
        if (accountId != 0) {
            textarray = appendArg(textarray, String.valueOf(accountId));
            textarray[3] = "0";
            textarray[4] = "1";
        }
        if (selectedCategoryId != 0) {
            textarray = appendArg(textarray, String.valueOf(selectedCategoryId));
        }
        if (selectedEventId != 0) {
            textarray = appendArg(textarray, String.valueOf(selectedEventId));
        }
        if (queryValue != 0) {
            if (queryValue == 2) {
                textarray[0] = "Expense";
                textarray[1] = "Expense";
                textarray[2] = "Expense";
            } else if (queryValue == 1) {
                textarray[0] = "Income";
                textarray[1] = "Income";
                textarray[2] = "Income";
            } else if (queryValue == 3) {
                textarray[0] = "";
                textarray[1] = "";
                textarray[2] = "Transfer";
            }
        }
        if ((queryValue != 0 && accountId != 0) || (queryValue != 0 && selectedCategoryId != 0)) {
            if (queryValue == 2) {
                textarray[0] = "Expense";
                textarray[1] = "Expense";
                textarray[2] = "Expense";
            } else if (queryValue == 1) {
                textarray[0] = "Income";
                textarray[1] = "Income";
                textarray[2] = "Income";
            } else if (queryValue == 3) {
                textarray[0] = "";
                textarray[1] = "";
                textarray[2] = "Transfer";
            }
        }
        return textarray;
    }

    public static String formatText(String queryText, long queryValue, long selectedCategoryId) {
        if (queryValue != 0) {
            queryText = queryText + " and accountid = ? ";
        }
        if (selectedCategoryId == 0) {
            return queryText;
        }
        return queryText + " and categoryid = ?";
    }

    public static String hasValue(String queryText, long accountId, long selectedCategoryId, String queryValue, long selectedEventId, String detailsTextData) {
        if (accountId != 0) {
            queryText = queryText + " and accountid = ? ";
        }
        if (selectedCategoryId != 0) {
            queryText = queryText + " and categoryid = ?";
        }
        if (selectedEventId != 0) {
            queryText = queryText + " and eventid = ?";
        }
        if (!queryValue.equals("")) {
            queryText = queryText + " and tag like '%" + queryValue + "%'";
        }
        if (detailsTextData.equalsIgnoreCase("") || !detailsTextData.contains("~")) {
            return queryText;
        }
        String[] queryTextArray = detailsTextData.split("~");
        return queryText + " and abs(vchamount) >= " + queryTextArray[0] + " and abs(vchamount) <= " + queryTextArray[1];
    }

    public static int getVoucherTypeIndex(String vchType, String useCase) {
        if (vchType.equalsIgnoreCase("Income")) {
            return 0;
        }
        if (vchType.equalsIgnoreCase("Expense")) {
            return 1;
        }
        if (vchType.equalsIgnoreCase("Transfer")) {
            return (useCase == null || useCase.equalsIgnoreCase("Transfer") || useCase.equalsIgnoreCase("atm")) ? 2 : 3;
        }
        return 3;
    }

    

public static int hasValue(String halfYearlyRange) {
        if (halfYearlyRange.contains("-")) {
            return Integer.parseInt(halfYearlyRange.split("-")[0]);
        }
        return 0;
    }

public static int getTransactionTypeRadioId(String useCase) {
        if (useCase.equalsIgnoreCase("Pay")) {
            return R.id.rb_pay_money;
        }
        if (useCase.equalsIgnoreCase("Receive")) {
            return R.id.rb_receive_money;
        }
        if (useCase.equalsIgnoreCase("lend")) {
            return R.id.rb_lend_money;
        }
        if (useCase.equalsIgnoreCase("borrow")) {
            return R.id.rb_borrow_money;
        }
        return 0;
    }

    

    public static String getSortOrderClause(int itemId) {
        if (itemId == R.id.tv_date_asc) {
            return "vchyear ,month ,vchday";
        }
        if (itemId == R.id.tv_date_dsc) {
            return "vchyear desc,month DESC,vchday desc";
        }
        return itemId == R.id.tv_price_asc ? "vchamount" : "vchamount desc";
    }

    

public static String getVoucherTypeWhereClause(int utilsValue) {
        if (utilsValue == 1) {
            return "vchtype = \"Income\" and";
        }
        if (utilsValue == 0) {
            return "";
        }
        return "vchtype = \"Expense\" and";
    }

    

public static int parseRangeEnd(String halfYearlyRange) {
        if (halfYearlyRange.contains("-")) {
            return Integer.parseInt(halfYearlyRange.split("-")[1]);
        }
        return 0;
    }

    

public static double getSumFromQuery(String utilsText, String[] textarray) {
        SQLiteDatabase sQLiteDatabaseA = new SugarDb(MyApplication.getAppContext()).getDB();
        Cursor cursorRawQuery = sQLiteDatabaseA.rawQuery(utilsText, textarray, null);
        double utilsAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
        sQLiteDatabaseA.close();
        cursorRawQuery.close();
        return utilsAmount;
    }

public static double getVoucherSumFromQuery(String utilsText, String[] textarray) {
        String utilsValue = "Select Sum(vchamount) as s from hkbvoucher " + utilsText;
        double utilsAmount = 0.0d;
        try {
            SQLiteDatabase sQLiteDatabaseA = MyApplication.getSugarDb().getDB();
            Cursor cursorRawQuery = sQLiteDatabaseA.rawQuery(utilsValue, textarray, null);
            utilsAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
            sQLiteDatabaseA.close();
            cursorRawQuery.close();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return utilsAmount;
    }

    

public static double getBalanceFromQuery(String utilsText, String[] textarray, long queryValue) {
        String utilsValue = "Select Sum(vchamount) as s from hkbvoucher " + utilsText;
        double utilsAmount = 0.0d;
        double openingbalance = queryValue != 0 ? ((Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(queryValue))).getOpeningbalance() : 0.0d;
        try {
            SQLiteDatabase sQLiteDatabaseA = MyApplication.getSugarDb().getDB();
            Cursor cursorRawQuery = sQLiteDatabaseA.rawQuery(utilsValue, textarray, null);
            utilsAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
            sQLiteDatabaseA.close();
            cursorRawQuery.close();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return utilsAmount + openingbalance;
    }

    

public static double hasWhere(String whereText, String[] whereTextArray) {
        String utilsText;
        String whereValue = "Select Sum(hkbbudget.budgetvalue) as s from hkbbudget join hkbcategory on hkbcategory.id = hkbbudget.categoryid " + whereText;
        if (whereValue.contains("where")) {
            utilsText = whereValue + " and hkbcategory.isexpense = 1 ";
        } else {
            utilsText = whereValue + " where hkbcategory.isexpense = 1 ";
        }
        SQLiteDatabase sQLiteDatabaseA = MyApplication.getSugarDb().getDB();
        Cursor cursorRawQuery = sQLiteDatabaseA.rawQuery(utilsText, whereTextArray, null);
        double whereAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
        sQLiteDatabaseA.close();
        cursorRawQuery.close();
        return whereAmount;
    }

    

public static Double getGoalTransactionSumFromQuery(String utilsText, String[] textarray) {
        String utilsValue = "Select Sum(amount) as s from hkbgoaltrx " + utilsText;
        Cursor cursorRawQuery = MyApplication.getSugarDb().getDB().rawQuery(utilsValue, textarray, null);
        double utilsAmount = cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("s")) : 0.0d;
        cursorRawQuery.close();
        return Double.valueOf(utilsAmount);
    }
}
