package com.iamfaizankhalid.hysabkytab.utilities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.receiver.AutoBackupReceiver;
import com.iamfaizankhalid.hysabkytab.receiver.ReminderReceiver;
import com.orm.SugarRecord;
import java.util.Calendar;
import java.util.List;

public class AlarmUtils {
    public static void cancelReminder(long alarmValue, Context context, Class cls) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, (Class<?>) cls);
        intent.putExtra("id", alarmValue);
        alarmManager.cancel(PendingIntent.getBroadcast(context, (int) alarmValue, intent, PendingIntent.FLAG_UPDATE_CURRENT));
    }

    public static void cancelAllExpenseReminders(Context context) {
        List<Hkb_reminder> reminders = SugarRecord.find(Hkb_reminder.class, "isexpense  = 1", new String[0]);
        for (Hkb_reminder reminder : reminders) {
            cancelReminder(reminder.getId(), context, ReminderReceiver.class);
        }
    }

    public static void scheduleReminder(Calendar calendar, Context context, long isExpense, boolean alarmFlag) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, (Class<?>) ReminderReceiver.class);
        intent.putExtra("id", isExpense);
        intent.putExtra("is_recurring", alarmFlag);
        intent.putExtra("message", "You have a transaction reminder");
        alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, (int) isExpense, intent, 0));
    }

    public static Calendar createCalendarFromText(String rmdate, String rmtime) {
        int alarmValue = DateUtils.getMonthFromDate(rmdate);
        int year = DateUtils.getYearFromDate(rmdate);
        int day = DateUtils.calculateText(rmdate);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.clear();
        calendar.set(Calendar.MONTH, alarmValue);
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        String[] alarmTextArray = rmtime.split(":");
        calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(alarmTextArray[0]));
        calendar.set(Calendar.MINUTE, Integer.parseInt(alarmTextArray[1]));
        calendar.set(Calendar.SECOND, 0);
        return calendar;
    }

    public static void scheduleAlarm(Calendar calendar, Context context, long alarmValue) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, (Class<?>) AutoBackupReceiver.class);
        intent.putExtra("id", alarmValue);
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, PendingIntent.getBroadcast(context, (int) alarmValue, intent, 0));
    }
}
