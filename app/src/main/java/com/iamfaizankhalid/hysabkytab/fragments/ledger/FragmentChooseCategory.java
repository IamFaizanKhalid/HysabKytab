package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ChooseCategoryAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.GradientUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.List;

public class FragmentChooseCategory extends BaseFragment {


    private RecyclerView recyclerView;
    private LinearLayout linearLayout;


    public class CategoryGroup {


        String categoryText;


        List<Hkb_category> categoryList;

        public CategoryGroup(FragmentChooseCategory fragmentChooseCategory, String categoryGroupText, List<Hkb_category> list) {
            this.categoryText = categoryGroupText;
            this.categoryList = list;
        }

        public List<Hkb_category> getCategoryList() {
            return this.categoryList;
        }

        public String getCategoryText() {
            return this.categoryText;
        }
    }

    private void applyChooseCategoryToolbar() {
        ToolbarController.configureToolbar(getActivity(), "choose_option");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_main);
    }

    private void displayCategories() {
        ChooseCategoryAdapter chooseCategoryAdapter = new ChooseCategoryAdapter(getActivity(), new ArrayList<>(), "");
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        ArrayList<CategoryGroup> arrayList = new ArrayList<>();
        arrayList.add(new CategoryGroup(this, "Entertainment", SugarRecord.findWithQuery(Hkb_category.class, "select * from hkbcategory limit 4", new String[0])));
        arrayList.add(new CategoryGroup(this, "General", SugarRecord.findWithQuery(Hkb_category.class, "select * from hkbcategory limit 4", new String[0])));
        arrayList.add(new CategoryGroup(this, "Entertainment", SugarRecord.findWithQuery(Hkb_category.class, "select * from hkbcategory limit 4", new String[0])));
        arrayList.add(new CategoryGroup(this, "Eating out", SugarRecord.findWithQuery(Hkb_category.class, "select * from hkbcategory limit 4", new String[0])));
        chooseCategoryAdapter.appendCategoryGroups(arrayList);
        this.recyclerView.setAdapter(chooseCategoryAdapter);
    }

    private void applyCategoryBackgroundGradient() {
        GradientUtils.applyVerticalGradient(getActivity(), this.linearLayout, 0);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_choose_category, viewGroup, false);
        setRecyclerView(viewInflate);
        applyChooseCategoryToolbar();
        displayCategories();
        applyCategoryBackgroundGradient();
        return viewInflate;
    }
}
