package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentManager;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.EventIncomeExpenseClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class FragmentAddEvent extends BaseFragment implements View.OnClickListener {

    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private ImageView imageView;
    private TextView textView;
    private TextView startDateTextView;
    private TextView endDateTextView;
    private EditText editText;
    private EditText descriptionEditText;
    private String startdate;
    private String enddate;
    private Hkb_event event;
    private TextView titleTextView;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (hkbCategory.toString().equalsIgnoreCase("backup")) {
                return null;
            }
            if (!FragmentAddEvent.this.titleTextView.getText().toString().equalsIgnoreCase("Edit Event")) {
                FragmentAddEvent.this.getActivity().getSupportFragmentManager().popBackStack();
                return null;
            }
            FragmentAddEvent.this.getActivity().getSupportFragmentManager().popBackStack();
            FragmentAddEvent.this.popToRootFragment();
            BaseActivity.pushFragment(new FragmentEvent());
            return null;
        }
    }

    private void handleEndDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
        String onDateSetText = String.valueOf(monthOfYear + 1);
        String onDateSetValue = String.valueOf(dayOfMonth);
        if (onDateSetText.length() == 1) {
            onDateSetText = "0" + onDateSetText;
        }
        if (String.valueOf(dayOfMonth).length() == 1) {
            onDateSetValue = "0" + onDateSetValue;
        }
        this.enddate = onDateSetValue + "/" + onDateSetText + "/" + year;
        this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.enddate));
    }

    private void handleStartDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
        String eventDateSetText = String.valueOf(monthOfYear + 1);
        String eventDateSetValue = String.valueOf(dayOfMonth);
        if (eventDateSetText.length() == 1) {
            eventDateSetText = "0" + eventDateSetText;
        }
        if (String.valueOf(dayOfMonth).length() == 1) {
            eventDateSetValue = "0" + eventDateSetValue;
        }
        this.startdate = eventDateSetValue + "/" + eventDateSetText + "/" + year;
        this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.startdate));
    }

    @SuppressLint({"ValidFragment"})
    public FragmentAddEvent(EventIncomeExpenseClickListener eventIncomeExpenseClickListener) {
    }

    public void popToRootFragment() {
        FragmentManager supportFragmentManager = getActivity().getSupportFragmentManager();
        if (supportFragmentManager.getBackStackEntryCount() > 0) {
            supportFragmentManager.popBackStack(supportFragmentManager.getBackStackEntryAt(0).getId(), 1);
        }
    }

    private void bindEventData() {
        this.descriptionEditText.setText(this.event.getDesc());
        this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.event.getStartdate()));
        this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.event.getEnddate()));
        this.editText.setText(this.event.getName());
        this.startdate = this.event.getStartdate();
        this.enddate = this.event.getEnddate();
        this.titleTextView.setText("Edit Event");
        this.textView.setText("Edit Event");
    }

    private void getEvent() {
        if (getArguments() != null) {
            this.event = (Hkb_event) new Gson().fromJson(getArguments().getString("event"), Hkb_event.class);
        }
    }

    public static void hideSoftKeyboardIfActive(Activity activity) {
        InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService("input_method");
        if (inputMethodManager.isAcceptingText()) {
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        }
    }

    private void initializeDefaultEventDates() {
        ToolbarController.configureToolbar(getActivity(), "add_event");
        Calendar calendar = Calendar.getInstance();
        calendar.add(5, 7);
        Date date = new Date();
        date.setTime(calendar.getTimeInMillis());
        this.startdate = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        this.enddate = DateUtils.formatDateDayMonthYear(date);
        this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.startdate));
        this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.enddate));
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_event);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_event_name);
        this.startDateTextView = (TextView) viewInflate.findViewById(R.id.et_start_date);
        this.endDateTextView = (TextView) viewInflate.findViewById(R.id.et_end_date);
        this.descriptionEditText = (EditText) viewInflate.findViewById(R.id.et_description);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private void validateEventForm() {
        Date date = null;
        Date addEventDate = null;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        try {
            date = simpleDateFormat.parse(this.startdate);
        } catch (Exception exception) {
        }
        try {
            addEventDate = simpleDateFormat.parse(this.enddate);
        } catch (Exception addEventException) {
        }
        if (date == null || addEventDate == null) {
            return;
        }
        if (addEventDate.before(date)) {
            Toast.makeText(getActivity(), "End date cannot be before start date", 0).show();
            return;
        }
        Hkb_event hkb_event = new Hkb_event();
        hkb_event.setName(this.editText.getText().toString());
        hkb_event.setEnddate(this.enddate);
        hkb_event.setStartdate(this.startdate);
        hkb_event.setDesc(this.descriptionEditText.getText().toString());
        hkb_event.setActive(1);
        hkb_event.setId(Long.valueOf(Utils.generateRecordId()));
        DataSyncService.saveEventLocally(hkb_event, new PrefManager(getActivity()), false, 1, this.webServiceResponseHandler);
    }

    private void showStartDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, this::handleEndDateSet, calendar.get(1), calendar.get(2), calendar.get(5));
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
        this.endDateTextView.clearFocus();
        this.descriptionEditText.requestFocus();
    }

    private void showEndDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, this::handleStartDateSet, calendar.get(1), calendar.get(2), calendar.get(5));
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
        this.startDateTextView.clearFocus();
        this.endDateTextView.requestFocus();
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.startDateTextView.setOnClickListener(this);
        this.endDateTextView.setOnClickListener(this);
    }

    private void saveEvent() {
        int sync = this.event.getSync();
        this.event.setName(this.editText.getText().toString());
        this.event.setEnddate(this.enddate);
        this.event.setStartdate(this.startdate);
        this.event.setDesc(this.descriptionEditText.getText().toString());
        this.event.setActive(1);
        this.event.setSync(0);
        DataSyncService.saveEventLocally(this.event, new PrefManager(getActivity()), true, sync, this.webServiceResponseHandler);
    }

    private void validateAndSaveEvent() {
        hideSoftKeyboardIfActive(getActivity());
        if (Validation.validateName(getActivity(), this.editText.getText().toString(), "Please Enter event name")) {
            if (this.startdate.equals(this.enddate)) {
                Toast.makeText(getActivity(), "End date cannot be same as start date", 0).show();
            } else if (this.event == null) {
                validateEventForm();
            } else {
                saveEvent();
            }
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add_event:
                try {
                    validateAndSaveEvent();
                } catch (Exception unused) {
                    return;
                }
                break;
            case R.id.et_end_date:
                showStartDatePicker();
                break;
            case R.id.et_start_date:
                showEndDatePicker();
                break;
            case R.id.icon_right:
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_event, viewGroup, false);
        getEvent();
        setImageView(viewInflate);
        initializeDefaultEventDates();
        setupClickListeners();
        if (this.event != null) {
            bindEventData();
        }
        this.editText.requestFocus();
        this.editText.setCursorVisible(true);
        return viewInflate;
    }

    public FragmentAddEvent() {
    }
}
