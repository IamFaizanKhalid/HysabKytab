package com.iamfaizankhalid.hysabkytab.receiver;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.orm.SugarRecord;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import org.json.JSONException;
import org.json.JSONObject;

public class ReminderReceiver extends BroadcastReceiver {

    private PrefManager prefManager;

    private void processTriggeredReminder(Context context, boolean reminderReceiverFlag, Hkb_reminder hkb_reminder) {
        if (!reminderReceiverFlag) {
            JSONObject jSONObject = new JSONObject();
            try {
                jSONObject.put("category_id", hkb_reminder.getCategoryid());
                jSONObject.put("desc", hkb_reminder.getTitle());
                this.prefManager.setReminder(jSONObject.toString());
                return;
            } catch (JSONException exception) {
                exception.printStackTrace();
                return;
            }
        }
        if (hkb_reminder.getVchtype() != null) {
            Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", hkb_reminder.getDate(), hkb_reminder.getAmount() * (-1.0d), hkb_reminder.getTitle(), "0", hkb_reminder.getCategoryid(), DateUtils.getYearFromDate(hkb_reminder.getDate()), DateUtils.calculateText(hkb_reminder.getDate()), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(hkb_reminder.getDate().substring(3, 5)).intValue());
            hkb_voucher.setFlex3("0");
            hkb_voucher.setAccountname(((Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(hkb_reminder.getCategoryid()))).getTitle());
            long jSave = hkb_voucher.save();
            Hkb_voucher voucher = new Hkb_voucher("Transfer", "1", hkb_reminder.getDate(), hkb_reminder.getAmount(), hkb_reminder.getTitle(), String.valueOf(jSave), hkb_reminder.getAccountid(), DateUtils.getYearFromDate(hkb_reminder.getDate()), DateUtils.calculateText(hkb_reminder.getDate()), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(hkb_reminder.getDate().substring(3, 5)).intValue());
            voucher.setFlex3("0");
            voucher.setAccountname(((Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(hkb_reminder.getAccountid()))).getTitle());
            long reminderReceiverValue = voucher.save();
            Hkb_voucher hkbVoucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(jSave));
            hkbVoucher.setRef_no(String.valueOf(reminderReceiverValue));
            hkbVoucher.save();
            return;
        }
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(hkb_reminder.getCategoryid()));
        Hkb_account hkb_account = (Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(hkb_reminder.getAccountid()));
        if (hkb_category == null || hkb_account == null) {
            return;
        }
        Hkb_voucher reminderReceiverVoucher = new Hkb_voucher(Utils.getTransactionModeLabel(hkb_category.getIs_expense()), "1", 1, hkb_reminder.getDate(), hkb_reminder.getAmount(), hkb_reminder.getTitle(), "1", hkb_reminder.getCategoryid(), hkb_reminder.getAccountid(), 0, null, 1, DateUtils.formatDate(DateUtils.getDate()), 0, hkb_reminder.getRmmonth() + 1, hkb_reminder.getRmyear(), hkb_reminder.getRmday(), "");
        reminderReceiverVoucher.setTag("recurring");
        reminderReceiverVoucher.setAccountname(hkb_account.getTitle());
        reminderReceiverVoucher.setCategroryname(hkb_category.getTitile());
        reminderReceiverVoucher.setVch_currency(this.prefManager.getUserCurrecny());
        String rmdate = hkb_reminder.getRmdate();
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(simpleDateFormat.parse(rmdate));
            calendar.add(5, 1);
            String reminderReceiverText = simpleDateFormat.format(calendar.getTime());
            scheduleNextReminder(context, hkb_reminder, hkb_category, reminderReceiverText, hkb_reminder.getRecurring(), hkb_reminder.getRmtime());
        } catch (Exception unused) {
        }
    }

    private long saveRecurringReminder(int isExpense, Double reminderReceiverAmount, long accountid, long categoryid, int reminderReceiverValue, int reminderValueDetail, int reminderValueInfo, String[] reminderReceiverTextArray, Calendar calendar, String rmtime, String reminderReceiverText, String recurring) {
        Hkb_reminder hkb_reminder = new Hkb_reminder();
        hkb_reminder.setTitle("Reminder " + Utils.getTransactionModeLabel(isExpense));
        hkb_reminder.setAmount(reminderReceiverAmount.doubleValue());
        hkb_reminder.setAccountid(accountid);
        hkb_reminder.setCategoryid(categoryid);
        hkb_reminder.setCreatedon(DateUtils.formatDate(DateUtils.getDate()));
        hkb_reminder.setDate(reminderReceiverText);
        hkb_reminder.setRmday(reminderValueInfo);
        hkb_reminder.setRmhours(Integer.parseInt(reminderReceiverTextArray[0]));
        hkb_reminder.setRmmonth(reminderReceiverValue);
        hkb_reminder.setRmyear(reminderValueDetail);
        if (isExpense > 1) {
            hkb_reminder.setVchtype("Transfer");
        }
        hkb_reminder.setRmminutes(Integer.parseInt(reminderReceiverTextArray[1]));
        hkb_reminder.setTime(rmtime);
        hkb_reminder.setActive(1);
        hkb_reminder.setRecurring(recurring);
        hkb_reminder.setFlex1(String.valueOf(true));
        hkb_reminder.setFlex2(String.valueOf(calendar.get(7)));
        return hkb_reminder.save();
    }

    private void scheduleNextReminder(Context context, Hkb_reminder hkb_reminder, Hkb_category hkb_category, String reminderText, String recurring, String rmtime) {
        String reminderReceiverText = reminderText;
        String reminderValue = reminderText;
        int reminderReceiverValue = DateUtils.getMonthFromDate(reminderText);
        int scheduleValue = DateUtils.getYearFromDate(reminderText);
        int selectedDay = DateUtils.calculateText(reminderText);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.clear();
        calendar.set(2, reminderReceiverValue);
        calendar.set(1, scheduleValue);
        calendar.set(5, selectedDay);
        String[] reminderTextArray = rmtime.split(":");
        calendar.set(11, Integer.parseInt(reminderTextArray[0]));
        calendar.set(12, Integer.parseInt(reminderTextArray[1]));
        calendar.set(13, 0);
        if (recurring.equalsIgnoreCase("monthly")) {
            calendar.add(2, 1);
            reminderValue = DateUtils.formatDateDayMonthYear(calendar.getTime());
        } else {
            if (!recurring.equalsIgnoreCase("Weekly")) {
                if (recurring.equalsIgnoreCase("Daily")) {
                    reminderValue = DateUtils.formatDateDayMonthYear(calendar.getTime());
                } else {
                    reminderReceiverText = reminderText;
                }
                int nextMonth = DateUtils.getMonthFromDate(reminderReceiverText);
                int nextYear = DateUtils.getYearFromDate(reminderReceiverText);
                int nextDay = DateUtils.calculateText(reminderReceiverText);
                AlarmUtils.scheduleReminder(calendar, context, saveRecurringReminder(hkb_category.getIs_expense(), Double.valueOf(hkb_reminder.getAmount()), hkb_reminder.getAccountid(), hkb_reminder.getCategoryid(), nextMonth, nextYear, nextDay, reminderTextArray, calendar, rmtime, reminderReceiverText, recurring), true);
            }
            calendar.add(5, 7);
            reminderValue = DateUtils.formatDateDayMonthYear(calendar.getTime());
        }
        reminderReceiverText = reminderValue;
        int nextMonth = DateUtils.getMonthFromDate(reminderReceiverText);
        int nextYear = DateUtils.getYearFromDate(reminderReceiverText);
        int nextDay = DateUtils.calculateText(reminderReceiverText);
        AlarmUtils.scheduleReminder(calendar, context, saveRecurringReminder(hkb_category.getIs_expense(), Double.valueOf(hkb_reminder.getAmount()), hkb_reminder.getAccountid(), hkb_reminder.getCategoryid(), nextMonth, nextYear, nextDay, reminderTextArray, calendar, rmtime, reminderReceiverText, recurring), true);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        this.prefManager = new PrefManager(context);
        if (intent != null) {
            String action = intent.getAction();
            if (action != null) {
                action.equalsIgnoreCase("android.intent.action.BOOT_COMPLETED");
            } else {
                Utils.showReminderNotification(PendingIntent.getActivity(context, 0, new Intent(context, (Class<?>) MainActivity.class), 134217728), intent.getExtras().getString("message", "You have a transaction reminder!"), context);
            }
            try {
                intent.getExtras().getBoolean("is_recurring", false);
                Hkb_reminder hkb_reminder = (Hkb_reminder) SugarRecord.findById(Hkb_reminder.class, Long.valueOf(intent.getExtras().getLong("id")));
                if (hkb_reminder != null) {
                    String falseValue = hkb_reminder.getFlex1();
                    if (falseValue == null) {
                        falseValue = "false";
                    }
                    processTriggeredReminder(context, Boolean.parseBoolean(falseValue), hkb_reminder);
                    hkb_reminder.setActive(0);
                    hkb_reminder.save();
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }
}
