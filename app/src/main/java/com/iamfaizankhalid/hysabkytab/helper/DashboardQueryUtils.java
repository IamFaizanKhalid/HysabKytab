package com.iamfaizankhalid.hysabkytab.helper;

import android.graphics.Color;
import com.github.mikephil.charting.data.PieEntry;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.models.PieChartDataModel;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.List;

public class DashboardQueryUtils {
    public static PieChartDataModel createPieChartDataModelFromText(String pieText, double pieAmount, String budgetInterval, String yearlyMonth, String monthlyMonth, String monthlyYear, String halfYearlyRange, String halfYearlyYear, String quarterlyRange, String quarterlyYear) {
        ArrayList<Integer> colors = new ArrayList<>();
        ArrayList<Hkb_category> chartCategories = new ArrayList<>();
        ArrayList<Float> percentages = new ArrayList<>();
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        List<Hkb_category> categories = SugarRecord.find(Hkb_category.class, "isExpense=? and active  = 1", pieText);
        for (Hkb_category category : categories) {
            double categoryAmount = getCategoryAmount(category.getId(), budgetInterval, yearlyMonth, monthlyMonth, monthlyYear, halfYearlyRange, halfYearlyYear, quarterlyRange, quarterlyYear);
            if (categoryAmount != 0.0d) {
                colors.add(Integer.valueOf(Color.parseColor(category.getBox_color())));
                category.setBalance_amount(categoryAmount);
            } else {
                categoryAmount = 0.0d;
            }
            double percentage = (((float) categoryAmount) / pieAmount) * 100.0d;
            if (percentage != 0.0d && !Double.isNaN(percentage)) {
                chartCategories.add(category);
                percentages.add(Float.valueOf((float) percentage));
            }
            if (percentage != 0.0d) {
                pieEntries.add(new PieEntry((float) Math.abs(percentage)));
            }
        }
        return new PieChartDataModel(chartCategories, percentages, pieEntries, colors);
    }

    private static double getCategoryAmount(long categoryId, String budgetInterval, String yearlyMonth, String monthlyMonth, String monthlyYear, String halfYearlyRange, String halfYearlyYear, String quarterlyRange, String quarterlyYear) {
        String categoryIdText = String.valueOf(categoryId);
        if (budgetInterval.equals("YEARLY")) {
            return QueryUtils.getVoucherSumFromQuery("where vchyear=? and categoryid = ?   and active = 1 ", new String[]{yearlyMonth, categoryIdText});
        }
        if (budgetInterval.equals("HALF_YEARLY")) {
            if (halfYearlyRange.equals("0-5")) {
                return QueryUtils.getVoucherSumFromQuery("where month >= 0 and month <=6 and vchyear=? and categoryid = ?  and active = 1 ", new String[]{halfYearlyYear, categoryIdText});
            }
            return QueryUtils.getVoucherSumFromQuery("where  month > 6 and month <= 12 and vchyear=? and categoryid = ?  and active = 1 ", new String[]{halfYearlyYear, categoryIdText});
        }
        if (budgetInterval.equals("MONTHLY")) {
            return QueryUtils.getVoucherSumFromQuery("where  month=? and vchyear=? and categoryid = ?  and active = 1 ", new String[]{monthlyMonth, monthlyYear, categoryIdText});
        }
        if (budgetInterval.equals("ALL_TIME")) {
            return QueryUtils.getVoucherSumFromQuery("where categoryid = ?  and active = 1 ", new String[]{categoryIdText});
        }
        if (quarterlyRange.equals("1-3")) {
            return QueryUtils.getVoucherSumFromQuery("where  month >= 1 and month < 4 and vchyear=? and categoryid = ? and active = 1 ", new String[]{quarterlyYear, categoryIdText});
        }
        if (quarterlyRange.equals("4-6")) {
            return QueryUtils.getVoucherSumFromQuery("where  month >= 4 and month <= 6 and vchyear=? and categoryid = ? and active = 1 ", new String[]{quarterlyYear, categoryIdText});
        }
        if (quarterlyRange.equals("7-9")) {
            return QueryUtils.getVoucherSumFromQuery("where   month >= 7 and month < 10 and vchyear=? and categoryid = ? and active = 1 ", new String[]{quarterlyYear, categoryIdText});
        }
        return QueryUtils.getVoucherSumFromQuery("where   month >= 10 and month < 13 and vchyear=? and categoryid = ? and active = 1 ", new String[]{quarterlyYear, categoryIdText});
    }

    public static double calculateText(String dashboardQueryText, String budgetInterval, String yearlyMonth, String monthlyMonth, String monthlyYear, String halfYearlyRange, String halfYearlyYear, String quarterlyRange, String quarterlyYear) {
        double[] dashboardQueryAmountArray = new double[1];
        String expense = dashboardQueryText.equals("1") ? "Expense" : "Income";
        if (budgetInterval.equals("YEARLY")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and vchyear=?   and active = 1 ", new String[]{expense, yearlyMonth});
        } else if (budgetInterval.equals("HALF_YEARLY")) {
            if (halfYearlyRange.equals("0-5")) {
                dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 0 and month <=6 and vchyear=?  and active = 1 ", new String[]{expense, halfYearlyYear});
            } else {
                dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month > 6 and month <= 12 and vchyear=?  and active = 1 ", new String[]{expense, halfYearlyYear});
            }
        } else if (budgetInterval.equals("MONTHLY")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month=? and vchyear=?  and active = 1 ", new String[]{expense, monthlyMonth, monthlyYear});
        } else if (budgetInterval.equals("ALL_TIME")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and active = 1 ", new String[]{expense});
        } else if (quarterlyRange.equals("1-3")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 1 and month < 4 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else if (quarterlyRange.equals("4-6")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 4 and month <= 6 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else if (quarterlyRange.equals("7-9")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and  month >= 7 and month < 10 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and  month >= 10 and month < 13 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        }
        return dashboardQueryAmountArray[0];
    }

    public static Double calculateDashboardValue(String typeCode, String interval, String yearlyYear, String monthlyMonth, String monthlyYear, String halfYearlyRange, String halfYearlyYear, String quarterlyRange, String quarterlyYear) {
        double[] dashboardQueryAmountArray = new double[1];
        String expense = typeCode.equals("1") ? "Expense" : "Income";
        if (interval.equals("YEARLY")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and vchyear=?   and active = 1 ", new String[]{expense, yearlyYear});
        } else if (interval.equals("HALF_YEARLY")) {
            if (halfYearlyRange.equals("0-5")) {
                dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 0 and month <=6 and vchyear=?  and active = 1 ", new String[]{expense, halfYearlyYear});
            } else {
                dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month > 6 and month <= 12 and vchyear=?  and active = 1 ", new String[]{expense, halfYearlyYear});
            }
        } else if (interval.equals("MONTHLY")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month=? and vchyear=?  and active = 1 ", new String[]{expense, monthlyMonth, monthlyYear});
        } else if (interval.equals("ALL_TIME")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and active = 1 ", new String[]{expense});
        } else if (quarterlyRange.equals("1-3")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 1 and month < 4 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else if (quarterlyRange.equals("4-6")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and month >= 4 and month <= 6 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else if (quarterlyRange.equals("7-9")) {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and  month >= 7 and month < 10 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        } else {
            dashboardQueryAmountArray[0] = QueryUtils.getVoucherSumFromQuery("where vchtype = ? and  month >= 10 and month < 13 and vchyear=?  and active = 1 ", new String[]{expense, quarterlyYear});
        }
        return Double.valueOf(dashboardQueryAmountArray[0]);
    }
}
