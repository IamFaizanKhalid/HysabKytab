package com.iamfaizankhalid.hysabkytab.services;

import com.iamfaizankhalid.hysabkytab.ValuePair;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.BudgetMonthModel;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.List;

public class BudgetWebService {
    public static void calculateCategoryBudget(String accountCategoryText, String accountValue, String accountText, String budgetWebText, WebServiceResponseInterface responseHandler) {
        String budgetWebValue = accountValue == null ? "0" : accountValue;
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(budgetWebText));
        hkb_category.setBudget_amount(QueryUtils.calculateText(accountText, accountCategoryText, Integer.parseInt(budgetWebValue), budgetWebText));
        hkb_category.setBalance_amount(Math.abs(QueryUtils.calculateExpenseForPeriod(0L, hkb_category.getId().longValue(), 0, accountText, budgetWebValue, accountCategoryText, budgetWebValue, accountCategoryText, budgetWebValue, accountCategoryText + 1, budgetWebValue)));
        responseHandler.onWebServiceResult(hkb_category);
    }

    public static ValuePair<List<Hkb_category>, Double> calculateMonthlyBudget(String monthlyMonth, String monthlyYear, String monthly, String branchId) {
        List<Hkb_category> listFind = SugarRecord.find(Hkb_category.class, "active = 1 and isexpense =1", new String[0]);
        double budget_amount = 0.0d;
        for (Hkb_category category : listFind) {
            category.setBudget_amount(QueryUtils.calculateText(monthly, monthlyMonth, Integer.parseInt(monthlyYear), String.valueOf(category.getId())));
            category.setBalance_amount(Math.abs(QueryUtils.calculateExpenseForPeriod(0L, category.getId().longValue(), 0, monthly, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear)));
            budget_amount += category.getBudget_amount();
        }
        listFind.add(0, new Hkb_category());
        return new ValuePair<>(listFind, Double.valueOf(budget_amount));
    }

    public static void loadBudgetMonths(PrefManager prefManager, long categoryId, String year, WebServiceResponseInterface budgetMonthsResponseHandler) {
        List<Hkb_budget> listFind = SugarRecord.find(Hkb_budget.class, "categoryid = ? and budgetyear = ?", String.valueOf(categoryId), year);
        ArrayList<BudgetMonthModel> arrayList = new ArrayList<>();
        for (Hkb_budget budget : listFind) {
            if (budget.getBudgetvalue() > 0.0d) {
                arrayList.add(new BudgetMonthModel(budget.getBudgetmonth(), budget.getId().longValue(), budget.getCategoryid()));
            }
        }
        budgetMonthsResponseHandler.onWebServiceResult(arrayList);
    }
}
