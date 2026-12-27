package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ReminderIntervalAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.GradientButton;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.dialogs.ReminderIntervalDialog;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.receiver.ReminderReceiver;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.Calendar;

public class FragmentAddReminder extends BaseFragment implements View.OnClickListener {

    private EditText editText;
    private TextView textView;
    private TextView dateTextView;
    private RecyclerView recyclerView;
    private TextView expenseTextView;
    private TextView incomeTextView;
    private TextView transferTextView;
    private TextView otherTextView;
    private GradientButton button;
    private String addText;
    private String addReminderText;
    private TextView repeatTextView;
    private long reminderId;
    private Hkb_reminder reminder;
    private String expense;
    private ImageView imageView;
    private String reminderName;
    private ReminderIntervalAdapter adapter;
    private String recurring;
    IntervalListener intervalListener = (clickValue, intervalText) -> {
        this.recurring = intervalText;
        updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(this.addReminderText, this.addText));
    };

    private void handleDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
        String onDateSetText = String.valueOf(monthOfYear + 1);
        String onDateSetValue = String.valueOf(dayOfMonth);
        if (onDateSetText.length() == 1) {
            onDateSetText = "0" + onDateSetText;
        }
        if (String.valueOf(dayOfMonth).length() == 1) {
            onDateSetValue = "0" + onDateSetValue;
        }
        this.addReminderText = onDateSetValue + "/" + onDateSetText + "/" + year;
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(this.addReminderText));
        FragmentAddReminder host = FragmentAddReminder.this;
        host.updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(host.addReminderText, this.addText));
    }

    private void handleTimeSet(TimePicker timePicker, int hour, int minute) {
        this.addText = hour + ":" + minute;
        this.textView.setText(DateUtils.formatTime12Hour(this.addText));
    }

    private void bindExistingReminder() {
        Hkb_reminder hkb_reminder = (Hkb_reminder) SugarRecord.findById(Hkb_reminder.class, Long.valueOf(this.reminderId));
        this.reminder = hkb_reminder;
        this.recurring = hkb_reminder.getRecurring();
        this.addText = this.reminder.getTime();
        String date = this.reminder.getDate();
        this.addReminderText = date;
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(date));
        this.textView.setText(DateUtils.formatTime12Hour(this.addText));
        this.adapter.setValue(this.recurring);
        this.editText.setText(this.reminder.getTitle());
        if (this.reminder.getVchtype() != null) {
            if (this.reminder.getVchtype().equalsIgnoreCase("Expense")) {
                this.expenseTextView.performClick();
            } else if (this.reminder.getVchtype().equalsIgnoreCase("Income")) {
                this.incomeTextView.performClick();
            } else if (this.reminder.getVchtype().equalsIgnoreCase("Transfer")) {
                this.transferTextView.performClick();
            } else {
                this.otherTextView.performClick();
            }
        }
        updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(this.addReminderText, this.addText));
    }

    private void getReminderId() {
        if (getArguments() != null) {
            this.reminderId = getArguments().getLong("reminder_id", 0L);
            this.reminderName = getArguments().getString("name", "");
        }
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(getActivity(), R.style.DialogTheme, this::handleTimeSet, calendar.get(11), calendar.get(12), false);
        timePickerDialog.setTitle("Select Time");
        timePickerDialog.show();
        this.textView.clearFocus();
        this.dateTextView.requestFocus();
    }

    private void loadReminderData() {
        Calendar calendar = Calendar.getInstance();
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(DateUtils.getDate())));
        this.addReminderText = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        String addReminderValue = calendar.get(11) + ":" + calendar.get(12);
        this.addText = addReminderValue;
        this.recurring = "Monthly";
        this.textView.setText(DateUtils.formatTime12Hour(addReminderValue));
        ToolbarController.configureToolbar(getActivity(), "add_reminder");
    }

    private void setEditText(View viewInflate) {
        this.editText = (EditText) viewInflate.findViewById(R.id.et_title);
        this.textView = (TextView) viewInflate.findViewById(R.id.et_time);
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.et_interval);
        this.dateTextView = (TextView) viewInflate.findViewById(R.id.et_date);
        this.expenseTextView = (TextView) viewInflate.findViewById(R.id.tv_expense);
        this.incomeTextView = (TextView) viewInflate.findViewById(R.id.tv_income);
        this.transferTextView = (TextView) viewInflate.findViewById(R.id.tv_transfer);
        this.otherTextView = (TextView) viewInflate.findViewById(R.id.tv_other);
        this.button = (GradientButton) viewInflate.findViewById(R.id.btn_add);
        this.repeatTextView = (TextView) viewInflate.findViewById(R.id.tv_repeat);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
    }

    private void updateReminderSchedule() {
        int month = DateUtils.getMonthFromDate(this.addReminderText);
        int year = DateUtils.getYearFromDate(this.addReminderText);
        int selectedDay = DateUtils.calculateText(this.addReminderText);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.clear();
        calendar.set(2, month);
        calendar.set(1, year);
        calendar.set(5, selectedDay);
        String[] timeParts = this.addText.split(":");
        calendar.set(11, Integer.parseInt(timeParts[0]));
        calendar.set(12, Integer.parseInt(timeParts[1]));
        calendar.set(13, 0);
        AlarmUtils.scheduleReminder(calendar, getActivity(), saveReminder(month, year, selectedDay, timeParts, calendar), true);
        getActivity().getSupportFragmentManager().popBackStack();
    }

    private long saveReminder(int month, int year, int day, String[] timeParts, Calendar calendar) {
        if (this.reminderId == 0) {
            Hkb_reminder hkb_reminder = new Hkb_reminder();
            hkb_reminder.setTitle(this.editText.getText().toString());
            hkb_reminder.setCreatedon(DateUtils.formatDate(DateUtils.getDate()));
            hkb_reminder.setDate(this.addReminderText);
            hkb_reminder.setRmday(day);
            hkb_reminder.setRmhours(Integer.parseInt(timeParts[0]));
            hkb_reminder.setRmmonth(month);
            hkb_reminder.setRmyear(year);
            hkb_reminder.setRmminutes(Integer.parseInt(timeParts[1]));
            hkb_reminder.setTime(this.addText);
            hkb_reminder.setActive(1);
            hkb_reminder.setRecurring(this.recurring);
            hkb_reminder.setFlex1(String.valueOf(false));
            hkb_reminder.setVchtype(this.expense);
            hkb_reminder.setFlex2(String.valueOf(calendar.get(7)));
            return hkb_reminder.save();
        }
        AlarmUtils.cancelReminder(this.reminder.getId().longValue(), getActivity(), ReminderReceiver.class);
        this.reminder.setTitle(this.editText.getText().toString());
        this.reminder.setCreatedon(DateUtils.formatDate(DateUtils.getDate()));
        this.reminder.setDate(this.addReminderText);
        this.reminder.setRmday(day);
        this.reminder.setRmhours(Integer.parseInt(timeParts[0]));
        this.reminder.setRmmonth(month);
        this.reminder.setRmyear(year);
        this.reminder.setRmminutes(Integer.parseInt(timeParts[1]));
        this.reminder.setTime(this.addText);
        this.reminder.setActive(1);
        this.reminder.setVchtype(this.expense);
        this.reminder.setRecurring(this.recurring);
        this.reminder.setFlex1(String.valueOf(false));
        this.reminder.setFlex2(String.valueOf(calendar.get(7)));
        return this.reminder.save();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, this::handleDateSet, calendar.get(1), calendar.get(2), calendar.get(5));
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void setupIntervalAdapter() {
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("Monthly");
        arrayList.add("Daily");
        arrayList.add("Weekly");
        arrayList.add("Never");
        this.adapter = new ReminderIntervalAdapter(getActivity(), arrayList, this.intervalListener, false);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), 0, false));
        this.recyclerView.setAdapter(this.adapter);
        this.adapter.setValue("Monthly");
    }

    public void updateReminderRepeatLabel(int addReminderValue, Calendar calendar) {
        if (this.recurring.equalsIgnoreCase("Weekly")) {
            this.repeatTextView.setText("Repeat on every " + Utils.getTexts()[calendar.get(7) - 1]);
            return;
        }
        if (this.recurring.equalsIgnoreCase("Daily")) {
            this.repeatTextView.setText("Repeat daily");
            return;
        }
        if (!this.recurring.equalsIgnoreCase("Monthly")) {
            this.repeatTextView.setText("Only once");
            return;
        }
        this.repeatTextView.setText("Repeat on " + calendar.get(5) + " of every month");
    }

    private void setupClickListeners() {
        this.dateTextView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.expenseTextView.setOnClickListener(this);
        this.incomeTextView.setOnClickListener(this);
        this.otherTextView.setOnClickListener(this);
        this.button.setOnClickListener(this);
        this.transferTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add:
                if (this.editText.getText().toString().equals("")) {
                    this.editText.requestFocus();
                    this.editText.setError("Insert a title");
                } else if (this.recurring.equals("Never")) {
                    int clickValue = DateUtils.getMonthFromDate(this.addReminderText);
                    int addReminderValue = DateUtils.getYearFromDate(this.addReminderText);
                    int selectedDay = DateUtils.calculateText(this.addReminderText);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(System.currentTimeMillis());
                    calendar.clear();
                    calendar.set(2, clickValue);
                    calendar.set(1, addReminderValue);
                    calendar.set(5, selectedDay);
                    String[] clickTextArray = this.addText.split(":");
                    calendar.set(11, Integer.parseInt(clickTextArray[0]));
                    calendar.set(12, Integer.parseInt(clickTextArray[1]));
                    calendar.set(13, 0);
                    if (Calendar.getInstance().getTime().before(calendar.getTime())) {
                        updateReminderSchedule();
                    } else {
                        this.textView.setError("");
                        Toast.makeText(getActivity(), "Please select any future time / date.", 0).show();
                    }
                } else {
                    updateReminderSchedule();
                }
                ((InputMethodManager) getActivity().getSystemService("input_method")).hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(), 0);
                break;
            case R.id.et_date:
                showDatePicker();
                break;
            case R.id.et_interval:
                new ReminderIntervalDialog(this.intervalListener).show(getFragmentManager(), "");
                break;
            case R.id.et_time:
                showTimePicker();
                break;
            case R.id.icon_right:
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                break;
            case R.id.tv_expense:
                this.expenseTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                this.expenseTextView.setBackgroundResource(R.drawable.round_shape_button);
                ViewUtils.tintTextViewBackground(this.expenseTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.transferTextView.setTextColor(-1);
                this.transferTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.transferTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.incomeTextView.setTextColor(-1);
                this.incomeTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.incomeTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.otherTextView.setTextColor(-1);
                this.otherTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.otherTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.expense = "Expense";
                break;
            case R.id.tv_income:
                this.expenseTextView.setTextColor(-1);
                this.expenseTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.expenseTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.transferTextView.setTextColor(-1);
                this.transferTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.transferTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.incomeTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                this.incomeTextView.setBackgroundResource(R.drawable.round_shape_button);
                ViewUtils.tintTextViewBackground(this.incomeTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.otherTextView.setTextColor(-1);
                this.otherTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.otherTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.expense = "Income";
                break;
            case R.id.tv_other:
                this.expenseTextView.setTextColor(-1);
                this.expenseTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.expenseTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.transferTextView.setTextColor(-1);
                this.transferTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.transferTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.incomeTextView.setTextColor(-1);
                this.incomeTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.incomeTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.otherTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                this.otherTextView.setBackgroundResource(R.drawable.round_shape_button);
                ViewUtils.tintTextViewBackground(this.otherTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.expense = "Other";
                break;
            case R.id.tv_transfer:
                this.expenseTextView.setTextColor(-1);
                this.expenseTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.expenseTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.transferTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
                this.transferTextView.setBackgroundResource(R.drawable.round_shape_button);
                ViewUtils.tintTextViewBackground(this.transferTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.incomeTextView.setTextColor(-1);
                this.incomeTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.incomeTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.otherTextView.setTextColor(-1);
                this.otherTextView.setBackgroundResource(R.drawable.round_corners_transperant);
                ViewUtils.tintTextViewBackground(this.otherTextView, ContextCompat.getColor(getActivity(), R.color.white));
                this.expense = "Transfer";
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_reminder, viewGroup, false);
        getReminderId();
        setEditText(viewInflate);
        loadReminderData();
        setupIntervalAdapter();
        this.editText.requestFocus();
        setupClickListeners();
        if (this.reminderId != 0) {
            bindExistingReminder();
        }
        String addReminderValue = this.reminderName;
        if (addReminderValue != null && !addReminderValue.equalsIgnoreCase("")) {
            this.editText.setText(this.reminderName);
            this.otherTextView.performClick();
            this.otherTextView.setOnClickListener(null);
            this.transferTextView.setOnClickListener(null);
            this.incomeTextView.setOnClickListener(null);
            this.expenseTextView.setOnClickListener(null);
        }
        return viewInflate;
    }
}
