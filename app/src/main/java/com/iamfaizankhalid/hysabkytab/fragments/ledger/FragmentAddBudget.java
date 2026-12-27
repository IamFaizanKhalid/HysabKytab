package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.CategoriesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.dialogs.DialogCalculator;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.CalculatorValueListener;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.BudgetMonthModel;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.services.BudgetWebService;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FragmentAddBudget extends BaseFragment implements CategoriesAdapterNotifyOnClick, View.OnClickListener, CalculatorValueListener {

    private RecyclerView recyclerView;
    private ImageView imageView;
    private TextView textView;
    private PrefManager prefManager;
    private long categoryId;
    private CheckBox checkBox;
    private String selectedYear;
    private String selectedMonth;
    private EditText editText;
    private ArrayList<BudgetMonthModel> budgetMonthModelList;
    private Hkb_category category;
    private ImageView calculatorImageView;
    private RelativeLayout relativeLayout;
    TextView addTextView;
    TextView categoryTextView;
    ImageView iconImageView;
    LinearLayout linearLayout;
    TextView currencyTextView;
    private List<MonthlyBudget> monthlyBudgetList = new ArrayList<>();
    WebServiceResponseInterface webServiceResponseHandler = new BudgetSaveResponseHandler();

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            CategoriesAdapter categoriesAdapter = new CategoriesAdapter(FragmentAddBudget.this.getActivity(), (List) hkbCategory, FragmentAddBudget.this, false);
            FragmentAddBudget.this.recyclerView.setLayoutManager(new GridLayoutManager((Context) FragmentAddBudget.this.getActivity(), 2, 0, false));
            FragmentAddBudget.this.recyclerView.setAdapter(categoriesAdapter);
            if (FragmentAddBudget.this.categoryId <= 0) {
                return null;
            }
            categoriesAdapter.setValue(FragmentAddBudget.this.categoryId);
            FragmentAddBudget.this.recyclerView.scrollToPosition(categoriesAdapter.findSelectedCategoryPosition());
            FragmentAddBudget host = FragmentAddBudget.this;
            host.loadBudgetMonths(host.categoryId);
            return null;
        }
    }

    class BudgetMonthsResponseHandler implements WebServiceResponseInterface {
        BudgetMonthsResponseHandler() {
        }

        @Override
        public void onWebServiceError(String budgetMonthsResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentAddBudget.this.budgetMonthModelList = (ArrayList) hkbCategory;
            return null;
        }
    }

    
    class BudgetSaveResponseHandler implements WebServiceResponseInterface {
        BudgetSaveResponseHandler() {
        }

        @Override
        public void onWebServiceError(String budgetSaveResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (hkbCategory.toString().equalsIgnoreCase("backup")) {
                return null;
            }
            FragmentAddBudget.this.getActivity().getSupportFragmentManager().popBackStack();
            return null;
        }
    }

    private Hkb_budget createBudgetFromText(String monthLabel, Hkb_budget hkb_budget) {
        if (this.budgetMonthModelList != null) {
            for (int index = 0; index < this.budgetMonthModelList.size(); index++) {
                if (this.budgetMonthModelList.get(index).getValue() == Integer.parseInt(monthLabel)) {
                    hkb_budget.setId(Long.valueOf(this.budgetMonthModelList.get(index).getBudgetId()));
                    return hkb_budget;
                }
            }
        }
        return hkb_budget;
    }

    private Hkb_budget findBudgetForMonth(String budgetText, Hkb_budget hkb_budget) {
        if (this.budgetMonthModelList != null) {
            for (int index = 0; index < this.budgetMonthModelList.size(); index++) {
                if (this.budgetMonthModelList.get(index).getValue() == Integer.parseInt(budgetText) - 1) {
                    hkb_budget.setId(Long.valueOf(this.budgetMonthModelList.get(index).getBudgetId()));
                    return hkb_budget;
                }
            }
        }
        return hkb_budget;
    }

    private void bindExistingBudget() {
        try {
            this.editText.setText(new DecimalFormat("#").format(this.category.getBudget_amount()));
            this.categoryId = this.category.getId().longValue();
            loadBudgets();
            this.checkBox.setChecked(true);
            this.checkBox.setEnabled(false);
            this.textView.setText("UPDATE");
            this.linearLayout.setVisibility(View.VISIBLE);
            this.iconImageView.setImageResource(Utils.hasDrawable(this.category.getBox_icon(), getContext()));
            this.categoryTextView.setText(this.category.getTitile());
            ToolbarController.configureToolbar(getActivity(), "edit_budget");
        } catch (Exception exception) {
        }
    }

    private void getMonth() {
        if (getArguments() != null) {
            this.selectedMonth = getArguments().getString("month");
            this.selectedYear = getArguments().getString("year");
            this.categoryId = getArguments().getLong("category_id", 0L);
            this.category = (Hkb_category) new Gson().fromJson(getArguments().getString("category", ""), Hkb_category.class);
        }
    }

    public void loadBudgetMonths(long addBudgetValue) {
        BudgetWebService.loadBudgetMonths(new PrefManager(getActivity()), addBudgetValue, this.selectedYear, new BudgetMonthsResponseHandler());
    }

    private void configureToolbar() {
        ToolbarController.configureToolbar(getActivity(), "create_budget");
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_save);
        this.checkBox = (CheckBox) viewInflate.findViewById(R.id.cb_month_only);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount);
        this.calculatorImageView = (ImageView) viewInflate.findViewById(R.id.iv_calculator);
        this.addTextView = (TextView) viewInflate.findViewById(R.id.budget_category_label);
        this.categoryTextView = (TextView) viewInflate.findViewById(R.id.tv_category);
        this.iconImageView = (ImageView) viewInflate.findViewById(R.id.iv_icon);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_selection);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_layout);
        this.currencyTextView = (TextView) viewInflate.findViewById(R.id.tv_currency);
        float recyclerAmount = ViewUtils.getGridSpanForScreenSize(getContext().getResources().getConfiguration().screenLayout & 15);
        this.currencyTextView.setTextSize(2, recyclerAmount);
        this.editText.setTextSize(2, recyclerAmount);
    }

    private void populateRemainingMonths() {
        Calendar calendar = Calendar.getInstance();
        int iIntValue = Integer.valueOf(this.selectedMonth).intValue() - 1;
        calendar.set(2, iIntValue);
        calendar.set(1, Integer.parseInt(this.selectedYear));
        while (iIntValue < 12) {
            this.monthlyBudgetList.add(new MonthlyBudget(String.valueOf(iIntValue), Integer.parseInt(this.selectedYear)));
            iIntValue++;
        }
    }

    private void saveMonthlyBudget() {
        ViewUtils.hideSoftKeyboard(getActivity());
        if (this.checkBox.isChecked()) {
            Hkb_budget hkb_budget = new Hkb_budget(this.categoryId, FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue(), Integer.valueOf(this.selectedMonth).intValue() - 1, Integer.valueOf(this.selectedYear).intValue());
            hkb_budget.setId(Long.valueOf(Utils.generateRecordId()));
            findBudgetForMonth(this.selectedMonth, hkb_budget);
            hkb_budget.setActive(1);
            ArrayList<Hkb_budget> arrayList = new ArrayList<>();
            arrayList.add(hkb_budget);
            arrayList.get(0).setActive(1);
            if (QueryUtils.getCategorySyncState(this.categoryId) == 1) {
                DataSyncService.saveBudgetsLocally(arrayList, this.prefManager, false, 1, false, this.webServiceResponseHandler);
                return;
            }
            for (Hkb_budget hkbBudget : arrayList) {
                hkbBudget.setSync(0);
                hkbBudget.save();
            }
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
            return;
        }
        ArrayList<Hkb_budget> list = new ArrayList<>();
        for (int addBudgetValue = 0; addBudgetValue < this.monthlyBudgetList.size(); addBudgetValue++) {
            Hkb_budget budget = new Hkb_budget(this.categoryId, FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue(), Integer.valueOf(this.monthlyBudgetList.get(addBudgetValue).getText()).intValue(), this.monthlyBudgetList.get(addBudgetValue).getValue());
            budget.setId(Long.valueOf(Utils.generateRecordId()));
            createBudgetFromText(this.monthlyBudgetList.get(addBudgetValue).getText(), budget);
            budget.setActive(1);
            list.add(budget);
        }
        if (QueryUtils.getCategorySyncState(this.categoryId) == 1) {
            DataSyncService.saveBudgetsLocally(list, new PrefManager(getActivity()), false, 1, false, this.webServiceResponseHandler);
            return;
        }
        for (Hkb_budget addBudget : list) {
            addBudget.setSync(0);
            addBudget.save();
        }
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void loadBudgets() {
        DataSyncService.loadCategoriesByType(this.prefManager, 1, new ResponseHandler());
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.calculatorImageView.setOnClickListener(this);
    }

    private void saveBudget() {
        ViewUtils.hideSoftKeyboard(getActivity());
        Hkb_budget hkb_budget = new Hkb_budget(this.categoryId, FormatUtils.parseAmount(this.editText.getText().toString()).doubleValue(), Integer.valueOf(this.selectedMonth).intValue() - 1, Integer.valueOf(this.selectedYear).intValue());
        findBudgetForMonth(this.selectedMonth, hkb_budget);
        int sync = hkb_budget.getSync();
        hkb_budget.setSync(0);
        hkb_budget.setActive(1);
        ArrayList<Hkb_budget> arrayList = new ArrayList<>();
        arrayList.add(hkb_budget);
        if (QueryUtils.getCategorySyncState(this.categoryId) == 1) {
            DataSyncService.saveBudgetsLocally(arrayList, this.prefManager, true, sync, false, this.webServiceResponseHandler);
            return;
        }
        for (Hkb_budget hkbBudget : arrayList) {
            hkbBudget.setSync(0);
            hkbBudget.save();
        }
        this.webServiceResponseHandler.onWebServiceResult("");
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void validateAndSaveBudget() {
        if (Validation.validateAmount(getActivity(), this.editText.getText().toString(), "Please Enter Amount", true) && Validation.validateSelectedId(getActivity(), this.categoryId, "Please select a category")) {
            if (this.category == null) {
                saveMonthlyBudget();
            } else {
                saveBudget();
            }
        }
    }

    @Override
    public void onCalculatorResult(String calculatorValueText) {
        this.editText.setText(calculatorValueText);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_save) {
            if (this.editText.getText().toString().contains("-")) {
                SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), "Invalid amount", -1);
                return;
            } else {
                validateAndSaveBudget();
                return;
            }
        }
        if (id != R.id.icon_right) {
            if (id != R.id.iv_calculator) {
                return;
            }
            new DialogCalculator(this).show(getFragmentManager(), "");
        } else if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_budget, viewGroup, false);
        getMonth();
        setRecyclerView(viewInflate);
        initPrefManager();
        configureToolbar();
        loadBudgets();
        setupClickListeners();
        populateRemainingMonths();
        this.relativeLayout.setOnClickListener(clickedView -> {
            FragmentActivity activity = getActivity();
            ((InputMethodManager) activity.getSystemService("input_method")).showSoftInput(this.editText, 0);
        });
        if (this.category != null) {
            this.addTextView.setVisibility(View.VISIBLE);
            this.addTextView.setText("Selected Category");
            this.recyclerView.setVisibility(View.GONE);
            this.linearLayout.setVisibility(View.VISIBLE);
            bindExistingBudget();
        }
        this.editText.requestFocus();
        this.editText.setCursorVisible(true);
        return viewInflate;
    }

    @Override
    public void onStart() {
        super.onStart();
        FragmentActivity activity = getActivity();
        ((InputMethodManager) activity.getSystemService("input_method")).showSoftInput(this.editText, 0);
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
        this.categoryId = monthValue;
        loadBudgetMonths(monthValue);
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
