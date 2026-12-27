package com.iamfaizankhalid.hysabkytab.services;

import com.iamfaizankhalid.hysabkytab.ValuePair;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.DashboardQueryUtils;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PfmDashboardWebServices {




    static class AccountBalanceDescendingComparator implements Comparator<Hkb_account> {
        AccountBalanceDescendingComparator() {
        }

        @Override

        public int compare(Hkb_account hkb_account, Hkb_account secondItem) {
            return Float.valueOf(((float) secondItem.getBalance_amount()) + ((float) secondItem.getOpeningbalance())).compareTo(Float.valueOf(((float) hkb_account.getBalance_amount()) + ((float) hkb_account.getOpeningbalance())));
        }
    }





    public static void hasValue(boolean includeSummaryRow, PrefManager prefManager, String monthText, String yearValue, String allTime, String unusedSelectedText, long unusedSelectedValue, long balanceValue, String unusedCurrentText, String accountTypes, WebServiceResponseInterface responseHandler) {
        int accountIndex = 0;
        if (includeSummaryRow) {
            ArrayList<Hkb_account> arrayList = new ArrayList<>();
            arrayList.add(new Hkb_account());
            Hkb_account hkb_account = new Hkb_account();
            hkb_account.setBalance_amount(calculateText(allTime, monthText, yearValue));
            arrayList.add(hkb_account);
            List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active !=2 and acctype IN (\"Cash\",\"Bank\",\"null\",\"Person\")", new String[0]);
            while (accountIndex < listFind.size()) {
                Hkb_account account = listFind.get(accountIndex);
                account.setBalance_amount(QueryUtils.calculateBalanceForPeriod(account.getId().longValue(), balanceValue, 0, allTime, yearValue, monthText, yearValue, monthText, yearValue, monthText, yearValue));
                accountIndex++;
            }
            Collections.sort(listFind, new AccountBalanceDescendingComparator());
            arrayList.addAll(listFind);
            responseHandler.onWebServiceResult(arrayList);
            return;
        }
        String normalizedAccountTypes = accountTypes.equals("all") ? "Cash,Bank,Person,Savings" : accountTypes;
        String accountTypeFilter = "active = 1 and acctype IN(";
        if (normalizedAccountTypes.contains(",")) {
            String[] accountTypeList = normalizedAccountTypes.split(",");
            for (int index = 0; index < accountTypeList.length; index++) {
                accountTypeFilter = index == accountTypeList.length - 1 ? accountTypeFilter + "\"" + accountTypeList[index] + "\"" : accountTypeFilter + "\"" + accountTypeList[index] + "\",";
            }
        } else {
            accountTypeFilter = "active = 1 and acctype IN(\"" + normalizedAccountTypes + "\"";
        }
        List<Hkb_account> accountList = SugarRecord.find(Hkb_account.class, accountTypeFilter + ")", new String[0]);
        while (accountIndex < accountList.size()) {
            Hkb_account account = accountList.get(accountIndex);
            account.setBalance_amount(QueryUtils.calculateBalanceForPeriod(account.getId().longValue(), balanceValue, 0, allTime, yearValue, monthText, yearValue, monthText, yearValue, monthText, yearValue));
            accountIndex++;
        }
        Collections.sort(accountList, new AccountBalanceDescendingComparator());
        responseHandler.onWebServiceResult(accountList);
    }

    public static ValuePair<List<Hkb_account>, Double> calculateAccountsBalance(boolean includeSummaryRow, PrefManager prefManager, String accountText, String yearText, String interval, String unusedMonthText, long unusedYearValue, long balanceValue, String unusedAccountText, String accountTypes, int accountLimit) {
        Double totalBalance = Double.valueOf(0.0d);
        if (includeSummaryRow) {
            ArrayList<Hkb_account> arrayList = new ArrayList<>();
            arrayList.add(new Hkb_account());
            Hkb_account hkb_account = new Hkb_account();
            hkb_account.setBalance_amount(calculateText(interval, accountText, yearText));
            arrayList.add(hkb_account);
            List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active !=2 and acctype IN (\"Cash\",\"Bank\",\"null\",\"Person\")", new String[0]);
            for (int index = 0; index < listFind.size(); index++) {
                Hkb_account account = listFind.get(index);
                account.setBalance_amount(QueryUtils.calculateBalanceForPeriod(account.getId().longValue(), balanceValue, 0, interval, yearText, accountText, yearText, accountText, yearText, accountText, yearText));
            }
            Collections.sort(listFind, new AccountBalanceDescendingComparator());
            arrayList.addAll(listFind);
            return new ValuePair<>(arrayList, totalBalance);
        }
        String normalizedAccountTypes = accountTypes.equals("all") ? "Cash,Bank,Person,Savings" : accountTypes;
        String accountTypeFilter = "active = 1 and acctype IN(";
        if (normalizedAccountTypes.contains(",")) {
            String[] accountTypeList = normalizedAccountTypes.split(",");
            for (int typeIndex = 0; typeIndex < accountTypeList.length; typeIndex++) {
                accountTypeFilter = typeIndex == accountTypeList.length - 1 ? accountTypeFilter + "\"" + accountTypeList[typeIndex] + "\"" : accountTypeFilter + "\"" + accountTypeList[typeIndex] + "\",";
            }
        } else {
            accountTypeFilter = "active = 1 and acctype IN(\"" + normalizedAccountTypes + "\"";
        }
        List<Hkb_account> accountList = SugarRecord.find(Hkb_account.class, accountTypeFilter + ")", new String[0]);
        for (int accountIndex = 0; accountIndex < accountList.size(); accountIndex++) {
            Hkb_account account = accountList.get(accountIndex);
            double accountBalance = QueryUtils.calculateBalanceForPeriod(account.getId().longValue(), 0L, 0, "MONTHLY", yearText, accountText, yearText, accountText, yearText, accountText, yearText);
            account.setBalance_amount(accountBalance);
            totalBalance = Double.valueOf(totalBalance.doubleValue() + accountBalance);
        }
        Collections.sort(accountList, new AccountBalanceDescendingComparator());
        if (accountList.size() > 6) {
            accountList = accountList.subList(0, 6);
        }
        return new ValuePair<>(accountList, totalBalance);
    }

    public static ArrayList<String> getPrefManagerList(PrefManager prefManager, String monthlyMonth, String monthlyYear, String budgetInterval, String unusedPrefText, long unusedPrefValue, long unusedDashboardValue, String unusedDashboardText) {
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add(FormatUtils.formatAmount(DashboardQueryUtils.calculateText("0", budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear), prefManager.getFormatLimit().intValue(), false));
        arrayList.add(FormatUtils.formatAmount(DashboardQueryUtils.calculateText("1", budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear), prefManager.getFormatLimit().intValue(), false));
        return arrayList;
    }

    private static double calculateText(String allTime, String accountText, String yearText) {
        List<Hkb_account> accounts = SugarRecord.find(Hkb_account.class, "active != 2 order by active desc", new String[0]);
        double balance_amount = 0.0d;
        for (Hkb_account account : accounts) {
            account.setBalance_amount(QueryUtils.calculateBalanceForPeriod(account.getId().longValue(), 0L, 0, allTime, yearText, accountText, yearText, accountText, yearText, accountText, yearText));
            balance_amount += account.getBalance_amount();
        }
        return balance_amount;
    }
}
