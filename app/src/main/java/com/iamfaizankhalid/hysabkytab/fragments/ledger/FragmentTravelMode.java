package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.helper.InternetProbe;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.CurrencyListener;
import com.iamfaizankhalid.hysabkytab.models.CurrencyModel;
import com.iamfaizankhalid.hysabkytab.models.TravelModel;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FileUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class FragmentTravelMode extends Fragment implements View.OnClickListener, CurrencyListener {
    private LinearLayout linearLayout;
    private LinearLayout endDateLinearLayout;

    private TabLayout tabLayout;
    private TextView startDateTextView;
    private TextView endDateTextView;
    private String travelText;
    private String travelModeText;
    private TextView currencyToTextView;
    private TextView countryToTextView;
    private PrefManager prefManager;
    private TextView currencyFromTextView;
    private TextView descTextView;
    private RelativeLayout relativeLayout;
    private TextView countryFromTextView;
    private SwitchCompat switchCompat;
    private LinearLayout middleLinearLayout;
    private TextView travelOnTextView;
    private Snackbar content;
    private RelativeLayout placeholderRelativeLayout;
    private TextView travelModeTextView;
    private TextView setTravelTextView;
    private String travelValue;







    private void onTravelModeToggled(boolean isChecked) {
        if (isChecked) {
            this.middleLinearLayout.setVisibility(View.VISIBLE);
            this.placeholderRelativeLayout.setVisibility(View.GONE);
            this.currencyToTextView.setText("---");
            this.descTextView.setText("");
            this.countryToTextView.setText("Tap to select currency");
            this.travelOnTextView.setText("ON");
            return;
        }
        this.middleLinearLayout.setVisibility(View.GONE);
        this.placeholderRelativeLayout.setVisibility(View.VISIBLE);
        this.travelOnTextView.setText("OFF");
        if (this.prefManager.getTravelMode() != null) {
            MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(this.getActivity());
            materialDialogBuilder.setContent("Do you really want to disable Travel Mode?");
            materialDialogBuilder.setPositiveText("Yes");
            materialDialogBuilder.setNegativeText("No");
            materialDialogBuilder.setNegativeCallback((materialDialog, positive) -> {
                this.switchCompat.setChecked(true);
                this.middleLinearLayout.setVisibility(View.VISIBLE);
                this.placeholderRelativeLayout.setVisibility(View.GONE);
                this.travelOnTextView.setText("On");
            });
            materialDialogBuilder.setPositiveCallback((materialDialog, positive) -> {
                this.prefManager.resetTravelMode(null, "FromTravelMode");
                this.initializeTravelDates();
            });
            materialDialogBuilder.getMaterialDialog();
        }
    }

    private DatePickerDialog.OnDateSetListener createDateSetListener(int dateField) {
        return (datePicker, year, monthOfYear, dayOfMonth) -> {
            String monthText = String.valueOf(monthOfYear + 1);
            String dayText = String.valueOf(dayOfMonth);
            if (monthText.length() == 1) {
                monthText = "0" + monthText;
            }
            if (dayText.length() == 1) {
                dayText = "0" + dayText;
            }
            if (dateField == 1) {
                this.travelText = dayText + "/" + monthText + "/" + year;
                this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.travelText));
            } else {
                this.travelModeText = dayText + "/" + monthText + "/" + year;
                this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.travelModeText));
            }
        };
    }

    private void setupTravelModeToggle() {
        this.switchCompat.setOnCheckedChangeListener((compoundButton, isChecked) -> onTravelModeToggled(isChecked));
    }

    private void showExchangeRate(String travelModeValue) {
        this.descTextView.setText("");
        if (travelModeValue == null) {
            return;
        }
        // Remote exchange-rate lookup was removed; keep travel mode usable offline at 1:1.
        this.descTextView.setText(String.format("1 %s = %s %s", travelModeValue, String.format(Locale.ENGLISH, "%.4f", Double.valueOf(1.0d)), this.prefManager.getUserCurrecny()));
    }

    private String getCountryName(String userCurrecny) {
        try {
            JSONArray jSONArray = new JSONArray(FileUtils.readUtf8(getResources().getAssets().open("core/core_country.json")));
            for (int index = 0; index < jSONArray.length(); index++) {
                JSONObject jSONObject = jSONArray.getJSONObject(index);
                CurrencyModel currencyModel = new CurrencyModel(jSONObject.getString("country_name"), jSONObject.getString("iso_code_3dg"), jSONObject.getString("country_iso_code_2dg"), "", "", jSONObject.getInt("currency_precision"));
                if (currencyModel.getCurrencyCode().equals(userCurrecny)) {
                    return currencyModel.getText();
                }
            }
            return null;
        } catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    private void initTravelModeScreen() {
        ToolbarController.configureToolbar(getActivity(), "travel_mode");
        this.tabLayout.setVisibility(View.GONE);
        this.currencyFromTextView.setText(this.prefManager.getUserCurrecny());
        initializeTravelDates();
        this.countryFromTextView.setText(getCountryName(this.prefManager.getUserCurrecny()));
        if (this.prefManager.getTravelMode() != null) {
            TravelModel travelModel = (TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class);
            this.currencyToTextView.setText(travelModel.getToCurrency());
            this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(travelModel.getText()));
            this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(travelModel.getEndDate()));
            this.countryToTextView.setText(getCountryName(travelModel.getToCurrency()));
            this.countryFromTextView.setText(getCountryName(travelModel.getFromCurrency()));
            this.switchCompat.setChecked(true);
            this.middleLinearLayout.setVisibility(View.VISIBLE);
            this.travelOnTextView.setText("ON");
            this.placeholderRelativeLayout.setVisibility(View.GONE);
            TextView textView = this.descTextView;
            Locale locale = Locale.ENGLISH;
            textView.setContentDescription(String.format(locale, "%.4f", Double.valueOf(travelModel.getAmount())));
            this.descTextView.setText(String.format("1 %s = %s %s", travelModel.getToCurrency(), String.format(locale, "%.4f", Double.valueOf(travelModel.getAmount())), this.prefManager.getUserCurrecny()));
        }
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    public void showNoInternetSnackbar() {
        if (getActivity() != null) {
            if (!InternetProbe.checkValue(2000)) {
                if (this.content == null) {
                    this.content = SnackBarUtils.createSnackbarFromView(getActivity().findViewById(android.R.id.content), "No Internet Connection", 0);
                }
            } else {
                Snackbar snackbar = this.content;
                if (snackbar == null || !snackbar.isShown()) {
                    return;
                }
                this.content.dismiss();
            }
        }
    }

    private void setTabLayout(View viewInflate) {
        this.tabLayout = ToolbarController.getBottomTabLayout(getActivity());
        this.startDateTextView = (TextView) viewInflate.findViewById(R.id.et_start_date);
        this.endDateTextView = (TextView) viewInflate.findViewById(R.id.et_end_date);
        this.currencyToTextView = (TextView) viewInflate.findViewById(R.id.tv_currency_to);
        this.countryToTextView = (TextView) viewInflate.findViewById(R.id.tv_country_to);
        this.countryFromTextView = (TextView) viewInflate.findViewById(R.id.tv_country_from);
        this.currencyFromTextView = (TextView) viewInflate.findViewById(R.id.tv_currency_from);
        this.descTextView = (TextView) viewInflate.findViewById(R.id.tv_desc);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_currency_to);
        this.switchCompat = (SwitchCompat) viewInflate.findViewById(R.id.toggle_button);
        this.middleLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_middle);
        this.travelOnTextView = (TextView) viewInflate.findViewById(R.id.tv_travel_on);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_start_date);
        this.placeholderRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_placeholder);
        this.travelModeTextView = (TextView) viewInflate.findViewById(R.id.btn_travel_mode);
        this.setTravelTextView = (TextView) viewInflate.findViewById(R.id.btn_set_travel);
        this.endDateLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_end_date);
    }

    private void setupClickListeners() {
        this.linearLayout.setOnClickListener(this);
        this.endDateLinearLayout.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.travelModeTextView.setOnClickListener(this);
        this.setTravelTextView.setOnClickListener(this);
    }

    private void setTravelJson() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd MMM yyyy");
        try {
            if (simpleDateFormat.parse(this.startDateTextView.getText().toString()).after(simpleDateFormat.parse(this.endDateTextView.getText().toString()))) {
                Toast.makeText(getActivity(), "Start date cannot be after end date !", 0).show();
            } else {
                TravelModel travelModel = new TravelModel();
                travelModel.setAmount(Double.parseDouble(this.descTextView.getContentDescription().toString()));
                travelModel.setToCurrency(this.currencyToTextView.getText().toString());
                travelModel.setFromCurrency(this.currencyFromTextView.getText().toString());
                travelModel.setEndDate(this.travelModeText);
                travelModel.setText(this.travelText);
                travelModel.setPlace(this.travelValue);
                travelModel.setDateDiff(DateUtils.parseDateByMode(this.travelModeText, this.travelText, 0));
                String travelModeValue = new Gson().toJson(travelModel);
                this.prefManager.setTravelMode(travelModeValue);
                getActivity().getSupportFragmentManager().popBackStack();
                ViewUtils.hideSoftKeyboard(getActivity());
            }
        } catch (Exception exception) {
        }
    }

    private void showTravelDatePicker(int travelModeValue) {
        if (this.prefManager.getTravelMode() == null) {
            int travelDay = travelModeValue == 1 ? DateUtils.calculateText(this.travelText) : DateUtils.calculateText(this.travelModeText);
            Calendar calendar = Calendar.getInstance();
            calendar.set(5, travelDay);
            DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, createDateSetListener(travelModeValue), calendar.get(1), calendar.get(2), travelDay);
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
            return;
        }
        try {
            Date date = new SimpleDateFormat("dd/MM/yyyy").parse(((TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class)).getText());
            Calendar instance = Calendar.getInstance();
            instance.setTime(date);
            int selectedYear = instance.get(1);
            int selectedMonth = instance.get(2);
            int selectedDay = instance.get(5);
            DatePickerDialog travelModeDatePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, createDateSetListener(travelModeValue), selectedYear, selectedMonth, selectedDay);
            travelModeDatePickerDialog.getDatePicker().setMinDate(instance.getTime().getTime() + 1000);
            travelModeDatePickerDialog.show();
        } catch (Exception unused) {
        }
    }

    private void saveTravelMode(int travelModeValue) {
        if (this.prefManager.getTravelMode() == null) {
            int travelDay = travelModeValue == 1 ? DateUtils.calculateText(this.travelText) : DateUtils.calculateText(this.travelModeText);
            Calendar calendar = Calendar.getInstance();
            calendar.set(5, travelDay);
            DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, createDateSetListener(travelModeValue), calendar.get(1), calendar.get(2), travelDay);
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
            return;
        }
        try {
            Date date = new SimpleDateFormat("dd/MM/yyyy").parse(((TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class)).getEndDate());
            Calendar instance = Calendar.getInstance();
            instance.setTime(date);
            int selectedYear = instance.get(1);
            int selectedMonth = instance.get(2);
            int selectedDay = instance.get(5);
            DatePickerDialog travelModeDatePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, createDateSetListener(travelModeValue), selectedYear, selectedMonth, selectedDay);
            travelModeDatePickerDialog.getDatePicker().setMinDate(instance.getTime().getTime() + 1000);
            travelModeDatePickerDialog.show();
        } catch (Exception unused) {
        }
    }

    public void initializeTravelDates() {
        Calendar calendar = Calendar.getInstance();
        String travelModeValue = calendar.get(5) + "/" + (calendar.get(2) + 1) + "/" + calendar.get(1);
        this.travelText = travelModeValue;
        calendar.set(calendar.get(1), calendar.get(2), calendar.get(5) + 7);
        String initializeText = calendar.get(5) + "/" + (calendar.get(2) + 1) + "/" + calendar.get(1);
        this.travelModeText = initializeText;
        String initializeValue = DateUtils.formatDateToDayMonthYear(travelModeValue);
        String formattedDate = DateUtils.formatDateToDayMonthYear(initializeText);
        this.startDateTextView.setText(initializeValue);
        this.endDateTextView.setText(formattedDate);
    }

    private void validateAndSaveTravelMode() {
        if (!hasTargetCurrency()) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "Enter Currency", 0).show();
            }
        } else {
            setTravelJson();
        }
    }

    private boolean hasTargetCurrency() {
        return !this.currencyToTextView.getText().toString().equals("---");
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_set_travel:
                validateAndSaveTravelMode();
                break;
            case R.id.btn_travel_mode:
                this.switchCompat.setChecked(true);
                break;
            case R.id.icon_right:
                validateAndSaveTravelMode();
                break;
            case R.id.ll_end_date:
                saveTravelMode(0);
                break;
            case R.id.ll_start_date:
                showTravelDatePicker(1);
                break;
            case R.id.rl_currency_to:
                BaseActivity.pushFragment(new FragmentCurrency(this));
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_travel_mode, viewGroup, false);
        initPrefManager();
        setTabLayout(viewInflate);
        initTravelModeScreen();
        setupClickListeners();
        setupTravelModeToggle();
        return viewInflate;
    }

    @Override
    public void onStop() {
        super.onStop();
        Snackbar snackbar = this.content;
        if (snackbar != null) {
            snackbar.dismiss();
        }
    }

    @Override
    public void onCurrencySelected(String currencyCode, String clickValue, String countryName, int precision, String countryCode) {
        new Handler().postDelayed(() -> {
            FragmentTravelMode.this.currencyToTextView.setText(currencyCode);
            FragmentTravelMode.this.countryToTextView.setText(countryName);
        }, 100L);
        this.travelValue = countryName;
        showExchangeRate(currencyCode);
    }
}
