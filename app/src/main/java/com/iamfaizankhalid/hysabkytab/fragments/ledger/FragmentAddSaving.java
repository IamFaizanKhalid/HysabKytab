package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.IconAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.TagsEditText;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.dialogs.DialogCalculator;
import com.iamfaizankhalid.hysabkytab.dialogs.TagDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.CalculatorValueListener;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.listeners.SelectedAccountActionListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.Calendar;
import java.util.Collection;

public class FragmentAddSaving extends BaseFragment implements CategoriesAdapterNotifyOnClick, SelectedAccountActionListener, View.OnClickListener, CalculatorValueListener {
    private RecyclerView recyclerView;
    private ImageView imageView;
    private EditText editText;
    private EditText goalAmountEditText;
    private TextView textView;
    private TagsEditText tagEditText;
    private TextView addGoalTextView;
    private String targetEndDate;
    private String savingName;
    private Hkb_goal goal;
    private double savingAmount;
    private ImageView calculatorImageView;
    RelativeLayout relativeLayout;
    TextView currencyTextView;

    TagsEditText.Callback savingTagsCallback = new SavingTagsCallback();
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private String personalInactive = "personal_inactive";

    class SavingTagsCallback implements TagsEditText.Callback {
        SavingTagsCallback() {
        }

        @Override
        public void onTagsChanged(Collection<String> collection) {
            FragmentAddSaving.this.tagEditText.setTags((String[]) collection.toArray(new String[collection.size()]));
        }

        @Override
        public void onTagAdded() {
        }

        @Override
        public void onTagClicked(String source) {
        }
    }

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
            SnackBarUtils.showSuccessSnackbar(FragmentAddSaving.this.getActivity().findViewById(R.id.content_frame), "Saving Goal Added", -1);
            FragmentAddSaving.this.getActivity().getSupportFragmentManager().popBackStack();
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
        this.targetEndDate = onDateSetValue + "/" + onDateSetText + "/" + year;
        this.textView.setText(DateUtils.formatDateToDayMonthYear(this.targetEndDate));
    }

    private void hasValue() {
        this.editText.setText(this.goal.getTitle());
        this.goalAmountEditText.setText(FormatUtils.formatAmount(this.goal.getAmount(), new PrefManager(getActivity()).getFormatLimit().intValue(), false));
        if (this.goal.getTags() != null) {
            if (this.goal.getTags().contains("`")) {
                this.tagEditText.setTags(this.goal.getTags().split("`"));
            } else {
                this.tagEditText.setTags(this.goal.getTags());
            }
        }
        this.textView.setText(DateUtils.formatDateToDayMonthYear(this.goal.getTarget_end_date()));
        this.targetEndDate = this.goal.getTarget_end_date();
        this.personalInactive = this.goal.getIcon();
        setupIconAdapter();
    }

    private void getName() {
        if (getArguments() != null) {
            this.savingName = getArguments().getString("name", "");
            this.savingAmount = getArguments().getDouble("amount", 0.0d);
            this.personalInactive = getArguments().getString("icon", "personal_inactive");
            this.goal = (Hkb_goal) new Gson().fromJson(getArguments().getString("goal", ""), Hkb_goal.class);
        }
    }

    private void populateSavingData() {
        ToolbarController.configureToolbar(getActivity(), "add_saving_goal");
        this.editText.setText(this.savingName);
        this.goalAmountEditText.setText(FormatUtils.formatAmount(this.savingAmount, 0, false));
        String addSavingText = DateUtils.formatDateDayMonthYear(DateUtils.getDate());
        this.targetEndDate = addSavingText;
        this.textView.setText(DateUtils.formatDateToDayMonthYear(addSavingText));
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_icons);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_goal_name);
        this.goalAmountEditText = (EditText) viewInflate.findViewById(R.id.et_goal_amount);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_target_date);
        this.tagEditText = (TagsEditText) viewInflate.findViewById(R.id.et_tag);
        this.addGoalTextView = (TextView) viewInflate.findViewById(R.id.btn_add_goal);
        this.calculatorImageView = (ImageView) viewInflate.findViewById(R.id.iv_calculator);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.ll_top);
        this.currencyTextView = (TextView) viewInflate.findViewById(R.id.tv_currency);
        float recyclerAmount = ViewUtils.getGridSpanForScreenSize(getContext().getResources().getConfiguration().screenLayout & 15);
        this.currencyTextView.setTextSize(2, recyclerAmount);
        this.goalAmountEditText.setTextSize(2, recyclerAmount);
    }

    private void saveGoal() {
        Hkb_goal hkb_goal = new Hkb_goal();
        hkb_goal.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_goal.setAmount(FormatUtils.parseAmount(this.goalAmountEditText.getText().toString()).doubleValue());
        hkb_goal.setTitle(this.editText.getText().toString());
        hkb_goal.setTarget_end_date(this.targetEndDate);
        hkb_goal.setCurrency(new PrefManager(getActivity()).getUserCurrecny());
        hkb_goal.setCreated_on(DateUtils.formatDate(DateUtils.getDate()));
        hkb_goal.setTags(TextUtils.join("`", this.tagEditText.getTags()));
        hkb_goal.setIcon(this.personalInactive);
        hkb_goal.setActive(1);
        DataSyncService.saveGoalLocally(hkb_goal, new PrefManager(getActivity()), false, 1, this.webServiceResponseHandler);
    }

    private void showTargetDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, this::handleEndDateSet, calendar.get(1), calendar.get(2), calendar.get(5));
        datePickerDialog.show();
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        this.textView.clearFocus();
        this.tagEditText.requestFocus();
    }

    private void setupIconAdapter() {
        IconAdapter iconAdapter = new IconAdapter(getActivity(), this, 0, this.personalInactive);
        this.recyclerView.setLayoutManager(new GridLayoutManager((Context) getActivity(), 2, 0, false));
        this.recyclerView.setAdapter(iconAdapter);
        String addSavingText = this.personalInactive;
        if (addSavingText != null) {
            iconAdapter.setSelectedIconName(addSavingText);
            this.recyclerView.scrollToPosition((int) iconAdapter.getSelectedIconIndex());
        }
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.addGoalTextView.setOnClickListener(this);
        this.calculatorImageView.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.tagEditText.setOnClickListener(this);
    }

    private void updateGoal() {
        int sync = this.goal.getSync();
        this.goal.setAmount(FormatUtils.parseAmount(this.goalAmountEditText.getText().toString()).doubleValue());
        this.goal.setTitle(this.editText.getText().toString());
        this.goal.setTarget_end_date(this.targetEndDate);
        this.goal.setCurrency(new PrefManager(getActivity()).getUserCurrecny());
        this.goal.setCreated_on(DateUtils.formatDate(DateUtils.getDate()));
        this.goal.setTags(TextUtils.join("`", this.tagEditText.getTags()));
        this.goal.setIcon(this.personalInactive);
        this.goal.setSync(0);
        DataSyncService.saveGoalLocally(this.goal, new PrefManager(getActivity()), true, sync, this.webServiceResponseHandler);
    }

    private void validateGoalAmount() {
        if (this.goalAmountEditText.getText().toString().contains("-")) {
            Validation.showValidationError(getActivity(), "Please Enter valid Goal Amount");
            return;
        }
        if (this.goalAmountEditText.getText().toString().length() == 0) {
            Validation.showValidationError(getActivity(), "Please Enter valid Goal Amount");
            return;
        }
        if (Validation.validateAmount(getActivity(), this.goalAmountEditText.getText().toString(), "Please Enter Goal Amount", true) && Validation.validateName(getActivity(), this.editText.getText().toString(), "Please Enter Goal Name") && Validation.checkFragmentActivity(getActivity(), this.personalInactive, "Please select icon")) {
            if (this.tagEditText.getText().toString().length() > 170) {
                SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Max number of tags reached", -1);
            } else if (this.goal == null) {
                saveGoal();
            } else {
                updateGoal();
            }
        }
    }

    @Override
    public void setAccTypePerson(String accText, String title, int clickValue, Boolean bool) {
    }

    @Override
    public void onCalculatorResult(String calculatorValueText) {
        this.goalAmountEditText.setText(calculatorValueText);
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add_goal:
                validateGoalAmount();
                break;
            case R.id.et_tag:
                Bundle bundle = new Bundle();
                bundle.putLong("category_id", 600L);
                bundle.putStringArray("tags", (String[]) this.tagEditText.getTags().toArray(new String[this.tagEditText.getTags().size()]));
                TagDialog tagDialog = new TagDialog(this.savingTagsCallback);
                tagDialog.setArguments(bundle);
                tagDialog.show(getFragmentManager(), "");
                break;
            case R.id.icon_right:
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                break;
            case R.id.iv_calculator:
                new DialogCalculator(this).show(getFragmentManager(), "");
                break;
            case R.id.ll_top:
                this.goalAmountEditText.requestFocus();
                ((InputMethodManager) getActivity().getSystemService("input_method")).showSoftInput(this.goalAmountEditText, 1);
                break;
            case R.id.tv_target_date:
                showTargetDatePicker();
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_saving, viewGroup, false);
        getName();
        setRecyclerView(viewInflate);
        populateSavingData();
        setupIconAdapter();
        setupClickListeners();
        if (this.goal != null) {
            hasValue();
        }
        this.goalAmountEditText.requestFocus();
        this.goalAmountEditText.setCursorVisible(true);
        this.tagEditText.setKeyListener(null);
        this.goalAmountEditText.performClick();
        return viewInflate;
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
    }

    @Override
    public void setPersonalInactive(String personalText) {
        this.personalInactive = personalText;
    }
}
