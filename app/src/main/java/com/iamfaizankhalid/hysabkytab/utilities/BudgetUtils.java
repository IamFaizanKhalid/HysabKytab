package com.iamfaizankhalid.hysabkytab.utilities;

import com.iamfaizankhalid.hysabkytab.models.HalfYearlyBudget;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.models.QuarterlyBudget;
import java.util.Calendar;
import java.util.List;

public class BudgetUtils {
    public void populateHalfYearlyBudgets(List<HalfYearlyBudget> list) {
        int budgetValue = Calendar.getInstance().get(2);
        int populateValue = Calendar.getInstance().get(1);
        list.clear();
        if (budgetValue >= 0 && budgetValue < 7) {
            StringBuilder builder = new StringBuilder();
            builder.append("JUL-DEC ");
            int previousYear = populateValue - 1;
            builder.append(String.valueOf(previousYear).substring(2, 4));
            list.add(new HalfYearlyBudget(builder.toString(), "6-11", String.valueOf(previousYear)));
            list.add(new HalfYearlyBudget("JAN-JUN " + String.valueOf(populateValue).substring(2, 4), "0-5", String.valueOf(populateValue)));
            list.add(new HalfYearlyBudget("JUL-DEC " + String.valueOf(populateValue).substring(2, 4), "6-11", String.valueOf(populateValue)));
            return;
        }
        if (budgetValue <= 6 || budgetValue > 12) {
            return;
        }
        list.add(new HalfYearlyBudget("JAN-JUN " + String.valueOf(populateValue).substring(2, 4), "0-5", String.valueOf(populateValue)));
        list.add(new HalfYearlyBudget("JUL-DEC " + String.valueOf(populateValue).substring(2, 4), "6-11", String.valueOf(populateValue)));
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("JAN-JUN ");
        int nextYear = populateValue + 1;
        stringBuilder.append(String.valueOf(nextYear).substring(2, 4));
        list.add(new HalfYearlyBudget(stringBuilder.toString(), "0-5", String.valueOf(nextYear)));
    }

    public void populateMonthlyBudgets(List<MonthlyBudget> list) {
        list.clear();
        for (int index = 10; index >= 1; index--) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(2, index * (-1));
            MonthlyBudget monthlyBudget = new MonthlyBudget();
            monthlyBudget.setText(DateUtils.getMonthAbbreviation(calendar.get(2), "DEFAULT"));
            monthlyBudget.setValue(calendar.get(1));
            monthlyBudget.setMonthValue(String.valueOf(calendar.get(2) + 1));
            list.add(monthlyBudget);
        }
        Calendar instance = Calendar.getInstance();
        MonthlyBudget monthlyBudgetLocal = new MonthlyBudget();
        monthlyBudgetLocal.setText(DateUtils.getMonthAbbreviation(instance.get(2), "DEFAULT"));
        monthlyBudgetLocal.setValue(instance.get(1));
        monthlyBudgetLocal.setMonthValue(String.valueOf(instance.get(2) + 1));
        list.add(monthlyBudgetLocal);
        instance.add(2, 1);
        MonthlyBudget budgetMonthlyBudget = new MonthlyBudget();
        budgetMonthlyBudget.setText(DateUtils.getMonthAbbreviation(instance.get(2), "DEFAULT"));
        budgetMonthlyBudget.setValue(instance.get(1));
        budgetMonthlyBudget.setMonthValue(String.valueOf(instance.get(2) + 1));
        list.add(budgetMonthlyBudget);
    }

    public void populateQuarterlyBudgets(List<QuarterlyBudget> list) {
        int budgetValue = Calendar.getInstance().get(2);
        int populateValue = Calendar.getInstance().get(1);
        list.clear();
        if (budgetValue >= 0 && budgetValue < 3) {
            StringBuilder builder = new StringBuilder();
            builder.append("JUL-SEP ");
            int previousYear = populateValue - 1;
            builder.append(String.valueOf(previousYear).substring(2, 4));
            list.add(new QuarterlyBudget("7-9", builder.toString(), String.valueOf(previousYear)));
            list.add(new QuarterlyBudget("10-12", "OCT-DEC " + String.valueOf(previousYear).substring(2, 4), String.valueOf(previousYear)));
            list.add(new QuarterlyBudget("1-3", "JAN-MAR " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("4-6", "APR-JUN " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            return;
        }
        if (budgetValue > 2 && budgetValue < 6) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("OCT-DEC ");
            int previousYear = populateValue - 1;
            stringBuilder.append(String.valueOf(previousYear).substring(2, 4));
            list.add(new QuarterlyBudget("10-12", stringBuilder.toString(), String.valueOf(previousYear)));
            list.add(new QuarterlyBudget("1-3", "JAN-MAR " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("4-6", "APR-JUN " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("7-9", "JUL-SEP " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            return;
        }
        if (budgetValue > 5 && budgetValue < 9) {
            list.add(new QuarterlyBudget("1-3", "JAN-MAR " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("4-6", "APR-JUN " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("7-9", "JUL-SEP " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            list.add(new QuarterlyBudget("10-12", "OCT-DEC " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
            return;
        }
        if (budgetValue <= 8 || budgetValue > 11) {
            return;
        }
        list.add(new QuarterlyBudget("4-6", "APR-JUN " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
        list.add(new QuarterlyBudget("7-9", "JUL-SEP " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
        list.add(new QuarterlyBudget("10-12", "OCT-DEC " + String.valueOf(populateValue).substring(2, 4), String.valueOf(populateValue)));
        StringBuilder budgetStringBuilder = new StringBuilder();
        budgetStringBuilder.append("JAN-MAR ");
        int nextYear = populateValue + 1;
        budgetStringBuilder.append(String.valueOf(nextYear).substring(2, 4));
        list.add(new QuarterlyBudget("1-3", budgetStringBuilder.toString(), String.valueOf(nextYear)));
    }
}
