package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.listeners.RecurringReminderListener;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.Calendar;

public class ReminderDialog extends DialogFragment implements View.OnClickListener, IntervalListener {

    private RecurringReminderListener recurringReminderListener;
    private RelativeLayout relativeLayout;
    private RelativeLayout timeRelativeLayout;
    private RelativeLayout intervalRelativeLayout;
    private TextView textView;
    private TextView timeTextView;
    private TextView recuringTextView;
    private String monthly;
    private String reminderText;
    private String reminderValue;
    private TextView applyTextView;
    private ImageView imageView;

    @SuppressLint({"ValidFragment"})
    public ReminderDialog(RecurringReminderListener recurringReminderListener) {
        this.recurringReminderListener = recurringReminderListener;
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(getActivity(), R.style.DialogTheme, (timePicker, hour, minute) -> {
            this.reminderText = hour + ":" + minute;
            this.timeTextView.setText(DateUtils.formatTime12Hour(this.reminderText));
        }, calendar.get(11), calendar.get(12), false);
        timePickerDialog.setTitle("Select Time");
        timePickerDialog.show();
    }

    private void initializeReminderSchedule() {
        Calendar calendar = Calendar.getInstance();
        this.reminderValue = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        this.reminderText = calendar.get(11) + ":" + calendar.get(12);
        this.monthly = "Monthly";
        this.textView.setText("Monthly");
        this.timeTextView.setText(DateUtils.formatTime12Hour(this.reminderText));
        updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(this.reminderValue, this.reminderText));
    }

    private void setRelativeLayout(View viewInflate) {
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_date);
        this.timeRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_time);
        this.intervalRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_interval);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_interval);
        this.timeTextView = (TextView) viewInflate.findViewById(R.id.tv_time);
        this.applyTextView = (TextView) viewInflate.findViewById(R.id.btn_apply);
        this.recuringTextView = (TextView) viewInflate.findViewById(R.id.tv_recuring);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(getActivity(), R.style.DialogTheme, (datePicker, year, monthOfYear, dayOfMonth) -> {
            String onDateSetText = String.valueOf(monthOfYear + 1);
            String onDateSetValue = String.valueOf(dayOfMonth);
            if (onDateSetText.length() == 1) {
                onDateSetText = "0" + onDateSetText;
            }
            if (String.valueOf(dayOfMonth).length() == 1) {
                onDateSetValue = "0" + onDateSetValue;
            }
            this.reminderValue = onDateSetValue + "/" + onDateSetText + "/" + year;
            updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(this.reminderValue, this.reminderText));
        }, calendar.get(1), calendar.get(2), calendar.get(5)).show();
    }

    public void updateReminderRepeatLabel(int unusedReminderValue, Calendar calendar) {
        if (this.monthly.equalsIgnoreCase("Weekly")) {
            this.recuringTextView.setText("Repeat on every " + Utils.getTexts()[calendar.get(7) - 1]);
            return;
        }
        if (this.monthly.equalsIgnoreCase("Daily")) {
            this.recuringTextView.setText("Repeat daily");
            return;
        }
        if (!this.monthly.equalsIgnoreCase("Monthly")) {
            if (this.monthly.equalsIgnoreCase("once")) {
                this.recuringTextView.setText("Only once");
                return;
            } else {
                this.recuringTextView.setText("Repeat Never");
                return;
            }
        }
        this.recuringTextView.setText("Repeat on " + calendar.get(5) + " of every month");
    }

    private void setupClickListeners() {
        this.relativeLayout.setOnClickListener(this);
        this.timeRelativeLayout.setOnClickListener(this);
        this.intervalRelativeLayout.setOnClickListener(this);
        this.applyTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onIntervalSelected(int clickValue, String intervalText) {
        this.monthly = intervalText;
        this.textView.setText(intervalText);
        updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(this.reminderValue, this.reminderText));
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_apply:
                this.recurringReminderListener.onRecurringReminderSelected(this.monthly, this.reminderText, this.reminderValue);
                getDialog().dismiss();
                break;
            case R.id.iv_close:
                getDialog().dismiss();
                break;
            case R.id.rl_date:
                showDatePicker();
                break;
            case R.id.rl_interval:
                new ReminderIntervalDialog(this).show(getFragmentManager(), "");
                break;
            case R.id.rl_time:
                showTimePicker();
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_reminder, viewGroup, false);
        setRelativeLayout(viewInflate);
        initializeReminderSchedule();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public ReminderDialog() {
    }
}
