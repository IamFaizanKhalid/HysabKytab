package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CategoryAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.orm.SugarRecord;

public class FragmentCategoryDetails extends BaseFragment implements View.OnClickListener {

    private RecyclerView recyclerView;
    private int isExpense;
    private TextView textView;

    private void isActive() {
        if (getArguments() != null) {
            this.isExpense = getArguments().getInt("is_active", 0);
        }
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_category);
    }

    private void loadCategories() {
        CategoryAdapter categoryAdapter = new CategoryAdapter(getActivity(), SugarRecord.find(Hkb_category.class, "isexpense = " + this.isExpense, new String[0]));
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.recyclerView.setAdapter(categoryAdapter);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_category) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putLong("is_expense", (long) this.isExpense);
        FragmentAddCategory fragmentAddCategory = new FragmentAddCategory();
        fragmentAddCategory.setArguments(bundle);
        BaseActivity.pushFragment(fragmentAddCategory);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_category_detail, viewGroup, false);
        isActive();
        setRecyclerView(viewInflate);
        loadCategories();
        setupClickListeners();
        return viewInflate;
    }
}
