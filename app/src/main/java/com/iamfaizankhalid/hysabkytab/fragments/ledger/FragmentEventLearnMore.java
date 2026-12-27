package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CategoriesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.orm.SugarRecord;

public class FragmentEventLearnMore extends BaseFragment implements CategoriesAdapterNotifyOnClick, View.OnClickListener {


    private RecyclerView recyclerView;
    private TextView textView;

    private void applyEventLearnMoreToolbar() {
        ToolbarController.configureToolbar(getActivity(), "event_learn_more");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_event);
    }

    private void displayCategories() {
        CategoriesAdapter categoriesAdapter = new CategoriesAdapter(getActivity(), SugarRecord.findWithQuery(Hkb_category.class, "select * from hkbcategory where isexpense =1 and active = 1", new String[0]), this, false);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.recyclerView.setAdapter(categoriesAdapter);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_event) {
            return;
        }
        getActivity().getSupportFragmentManager().popBackStack();
        BaseActivity.pushFragment(new FragmentAddEvent());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_event_learn_more, viewGroup, false);
        setRecyclerView(viewInflate);
        applyEventLearnMoreToolbar();
        setupClickListeners();
        displayCategories();
        return viewInflate;
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
