package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.Calendar;

final class TransactionReminderScheduler {

    private TransactionReminderScheduler() {
    }

    static String scheduleNextReminder(
            String reminderDateText,
            String reminderTimeText,
            String reminderIntervalText,
            int expenseType,
            double transactionAmount,
            long selectedAccountId,
            long transactionDetailValue,
            Activity activity) {
        int reminderValue = DateUtils.getMonthFromDate(reminderDateText);
        int reminderYear = DateUtils.getYearFromDate(reminderDateText);
        int reminderDay = DateUtils.calculateText(reminderDateText);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.clear();
        calendar.set(2, reminderValue);
        calendar.set(1, reminderYear);
        calendar.set(5, reminderDay);
        String[] timeParts = reminderTimeText.split(":");
        calendar.set(11, Integer.parseInt(timeParts[0]));
        calendar.set(12, Integer.parseInt(timeParts[1]));
        calendar.set(13, 0);
        String updatedDateText = reminderDateText;
        if (reminderIntervalText.equalsIgnoreCase("monthly")) {
            calendar.add(2, 1);
            updatedDateText = DateUtils.formatDateDayMonthYear(calendar.getTime());
        } else if (reminderIntervalText.equalsIgnoreCase("Weekly")) {
            calendar.add(5, 7);
            updatedDateText = DateUtils.formatDateDayMonthYear(calendar.getTime());
        } else if (reminderIntervalText.equalsIgnoreCase("Daily")) {
            calendar.add(5, 1);
            updatedDateText = DateUtils.formatDateDayMonthYear(calendar.getTime());
        }
        int updatedMonth = DateUtils.getMonthFromDate(updatedDateText);
        int updatedYear = DateUtils.getYearFromDate(updatedDateText);
        int updatedDay = DateUtils.calculateText(updatedDateText);
        AlarmUtils.scheduleReminder(calendar, activity,
                saveReminder(updatedMonth, updatedYear, updatedDay, timeParts, calendar,
                        reminderTimeText, updatedDateText, reminderIntervalText,
                        expenseType, transactionAmount, selectedAccountId, transactionDetailValue),
                true);
        return updatedDateText;
    }

    private static long saveReminder(
            int month,
            int year,
            int dayOfMonth,
            String[] timeParts,
            Calendar calendar,
            String alarmTime,
            String alarmDate,
            String repeatInterval,
            int expenseType,
            double transactionAmount,
            long selectedAccountId,
            long transactionDetailValue) {
        Hkb_reminder hkb_reminder = new Hkb_reminder();
        hkb_reminder.setTitle("Reminder " + Utils.getTransactionModeLabel(expenseType));
        hkb_reminder.setAmount(transactionAmount);
        hkb_reminder.setAccountid(selectedAccountId);
        hkb_reminder.setCategoryid(transactionDetailValue);
        hkb_reminder.setCreatedon(DateUtils.formatDate(DateUtils.getDate()));
        hkb_reminder.setDate(alarmDate);
        hkb_reminder.setRmday(dayOfMonth);
        hkb_reminder.setRmhours(Integer.parseInt(timeParts[0]));
        hkb_reminder.setRmmonth(month);
        hkb_reminder.setRmyear(year);
        if (expenseType > 1) {
            hkb_reminder.setVchtype("Transfer");
        }
        hkb_reminder.setRmminutes(Integer.parseInt(timeParts[1]));
        hkb_reminder.setTime(alarmTime);
        hkb_reminder.setActive(1);
        hkb_reminder.setRecurring(repeatInterval);
        hkb_reminder.setFlex1(String.valueOf(true));
        hkb_reminder.setFlex2(String.valueOf(calendar.get(7)));
        return hkb_reminder.save();
    }

    static String repeatLabel(Calendar calendar, String recurring) {
        if (recurring.equalsIgnoreCase("Weekly")) {
            return "Repeat on every " + Utils.getTexts()[calendar.get(7) - 1];
        }
        if (recurring.equalsIgnoreCase("Daily")) {
            return "Repeat daily";
        }
        if (recurring.equalsIgnoreCase("Monthly")) {
            return "Repeat on " + calendar.get(5) + " of every month";
        }
        if (recurring.equalsIgnoreCase("once")) {
            return "Only once";
        }
        return null;
    }
}
