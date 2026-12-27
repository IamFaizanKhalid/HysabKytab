package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CategoriesAdapter;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FileUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

public class FragmentAddCategory extends BaseFragment implements CategoriesAdapterNotifyOnClick, View.OnClickListener {

    private RecyclerView recyclerView;
    private ArrayList<Hkb_category> categoryList;
    private long isExpense;
    private EditText editText;
    private long addValue;
    private TextView textView;
    private String boxIcon;
    private Hkb_category category;
    private CategoriesAdapter adapter;
    private TextView titleTextView;
    private String boxColor;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            ViewUtils.hideSoftKeyboard(FragmentAddCategory.this.getActivity());
            SnackBarUtils.showWarningSnackbar(((Activity) BaseActivity.getAppContext()).findViewById(android.R.id.content), errorMessage, 0);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ViewUtils.hideSoftKeyboard(FragmentAddCategory.this.getActivity());
            FragmentAddCategory.this.getActivity().getSupportFragmentManager().popBackStack();
            return null;
        }
    }

    private void bindExistingCategory() {
        try {
            this.editText.setText(this.category.getTitile());
            this.titleTextView.setText("Edit Category");
            this.textView.setText("Update Category");
            this.adapter.setValue(this.category.getParentid());
            long parentid = this.category.getParentid();
            this.addValue = parentid;
            this.boxIcon = this.category.getBox_icon();
            this.boxColor = this.category.getBox_color();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void isExpense() {
        if (getArguments() != null) {
            this.isExpense = getArguments().getLong("is_expense", 0L);
            this.category = (Hkb_category) new Gson().fromJson(getArguments().getString("category", ""), Hkb_category.class);
        }
    }

    private void getTitle() {
        try {
            this.categoryList = new ArrayList<>();
            JSONArray jSONArray = new JSONArray(FileUtils.readUtf8(getResources().getAssets().open("core/hkb_category.json")));
            for (int index = 0; index < jSONArray.length(); index++) {
                JSONObject jSONObject = (JSONObject) jSONArray.get(index);
                Hkb_category hkb_category = new Hkb_category(jSONObject.getDouble("budget_amount"), jSONObject.getString("title"), jSONObject.getString("box_icon"), jSONObject.getString("box_color"), Double.parseDouble(jSONObject.getString("balance_amount")), jSONObject.getInt("is_expense"), Integer.parseInt(jSONObject.getString("user_id")));
                hkb_category.setFlex3(jSONObject.getString("tags"));
                hkb_category.setId(Long.valueOf(jSONObject.getLong("category_id")));
                if (this.isExpense == hkb_category.getIs_expense()) {
                    this.categoryList.add(hkb_category);
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void configureToolbar() {
        ToolbarController.configureToolbar(getActivity(), "add_category");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_category_name);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_category);
    }

    private void saveNewCategory() {
        Hkb_category hkb_category = new Hkb_category();
        hkb_category.setTitile(this.editText.getText().toString());
        hkb_category.setBox_icon(this.boxIcon);
        hkb_category.setParentid(this.addValue);
        hkb_category.setActive(1);
        hkb_category.setBox_color(this.boxColor);
        hkb_category.setIs_expense((int) this.isExpense);
        hkb_category.setId(Long.valueOf(Utils.generateRecordId()));
        DataSyncService.saveCategoryLocally(hkb_category, new PrefManager(getActivity()), false, hkb_category.getSync(), new ResponseHandler());
    }

    private void setupCategoryGrid() {
        this.adapter = new CategoriesAdapter(getActivity(), this.categoryList, this, true);
        this.recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 4));
        this.recyclerView.setAdapter(this.adapter);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    private void updateCategory() {
        int sync = this.category.getSync();
        this.category.setTitile(this.editText.getText().toString());
        this.category.setBox_icon(this.boxIcon);
        this.category.setParentid(this.addValue);
        this.category.setActive(1);
        this.category.setSync(0);
        this.category.setBox_color(this.boxColor);
        this.category.setIs_expense((int) this.isExpense);
        DataSyncService.saveCategoryLocally(this.category, new PrefManager(getActivity()), true, sync, new ResponseHandler());
    }

    private void validateAndSaveCategory() {
        if (Validation.validateName(getActivity(), this.editText.getText().toString(), "Please Enter Category Name") && Validation.validateSelectedId(getActivity(), this.addValue, "Please select category")) {
            if (this.category == null) {
                saveNewCategory();
            } else {
                updateCategory();
            }
        }
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_category) {
            return;
        }
        validateAndSaveCategory();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_category, viewGroup, false);
        isExpense();
        setRecyclerView(viewInflate);
        configureToolbar();
        getTitle();
        setupCategoryGrid();
        setupClickListeners();
        this.editText.setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(1));
        if (this.category != null) {
            bindExistingCategory();
        }
        this.editText.setFilters(new InputFilter[]{(source, start, end, dest, dstart, dend) -> source});
        return viewInflate;
    }

    @Override
    public void setMonth(long monthValue, String monthText, String addCategoryText) {
        this.addValue = monthValue;
        this.boxIcon = monthText;
        this.boxColor = addCategoryText;
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
