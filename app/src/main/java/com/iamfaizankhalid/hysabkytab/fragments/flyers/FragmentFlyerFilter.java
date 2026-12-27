package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.FlyerFilterListener;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.Calendar;

public class FragmentFlyerFilter extends BaseFragment implements View.OnClickListener {


    private FlyerFilterListener flyerFilterListener;
    private TextView textView;
    private TextView dealCategoryTextView;
    private TextView dealExpiryTextView;
    private EditText editText;
    private EditText amountToEditText;
    private TextView applyTextView;
    private View flyerView;
    SelectionListener selectionCallback = new RetailerSelectionCallback();
    SelectionListener dealCategorySelectionCallback = new DealCategorySelectionCallback();
    private String flyerText = "0";


    class RetailerSelectionCallback implements SelectionListener {


        

        RetailerSelectionCallback() {
        }

        @Override
        public void onItemSelected(String title) {
            new Handler().postDelayed(() -> FragmentFlyerFilter.this.textView.setText(title), 100L);
        }
    }


    class DealCategorySelectionCallback implements SelectionListener {



        DealCategorySelectionCallback() {
        }

        @Override
        public void onItemSelected(String title) {
            new Handler().postDelayed(() -> FragmentFlyerFilter.this.dealCategoryTextView.setText(title), 100L);
        }
    }



    @SuppressLint({"ValidFragment"})
    public FragmentFlyerFilter(FlyerFilterListener flyerFilterListener) {
        this.flyerFilterListener = flyerFilterListener;
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_retailer);
        this.dealCategoryTextView = (TextView) viewInflate.findViewById(R.id.tv_deal_category);
        this.dealExpiryTextView = (TextView) viewInflate.findViewById(R.id.tv_deal_expiry);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount_from);
        this.amountToEditText = (EditText) viewInflate.findViewById(R.id.et_amount_to);
        this.applyTextView = (TextView) viewInflate.findViewById(R.id.btn_apply);
    }

    private void showFilterDatePicker() {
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
            this.flyerText = onDateSetValue + "/" + onDateSetText + "/" + year;
            Calendar calendarD = AlarmUtils.createCalendarFromText(this.flyerText, "0:0");
            this.dealExpiryTextView.setText(DateUtils.formatDateToDayMonthYear(this.flyerText));
            this.flyerText = String.valueOf(calendarD.getTime().getTime());
        }, calendar.get(1), calendar.get(2), calendar.get(5)).show();
    }

    private void setupClickListeners() {
        this.dealCategoryTextView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.applyTextView.setOnClickListener(this);
        this.dealExpiryTextView.setOnClickListener(this);
    }

    private String buildFilterAmount() {
        if (this.editText.getText().toString().length() <= 0 || this.amountToEditText.getText().toString().length() <= 0) {
            return "";
        }
        Double flyerFilterAmount = FormatUtils.parseAmount(this.editText.getText().toString());
        Double flyerFilterValue = FormatUtils.parseAmount(this.amountToEditText.getText().toString());
        if (flyerFilterValue.doubleValue() <= flyerFilterAmount.doubleValue()) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Account to must be greater than account from", 0);
            return null;
        }
        return flyerFilterAmount + "~" + flyerFilterValue;
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_apply:
                this.flyerFilterListener.onFlyerFilterChanged(buildFilterAmount(), this.dealCategoryTextView.getText().toString(), this.textView.getText().toString(), this.flyerText);
                getActivity().getSupportFragmentManager().popBackStack();
                break;
            case R.id.tv_deal_category:
                BaseActivity.pushFragment(new FragmentChooseFilter(this.dealCategorySelectionCallback));
                break;
            case R.id.tv_deal_expiry:
                showFilterDatePicker();
                break;
            case R.id.tv_retailer:
                BaseActivity.pushFragment(new FragmentChooseRetailer(this.selectionCallback));
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.flyerView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_flyer_filter, viewGroup, false);
            this.flyerView = viewInflate;
            bindViews(viewInflate);
            setupClickListeners();
            ToolbarController.configureToolbar(getActivity(), "apply_filter");
        } else {
            ToolbarController.configureToolbar(getActivity(), "apply_filter");
        }
        return this.flyerView;
    }

    public FragmentFlyerFilter() {
    }
}
