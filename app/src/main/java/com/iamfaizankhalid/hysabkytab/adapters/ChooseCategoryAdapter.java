package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentChooseCategory;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import java.util.ArrayList;
import java.util.List;

public class ChooseCategoryAdapter extends RecyclerView.Adapter<ChooseCategoryAdapter.ViewHolder> implements ActivityLongPressListener, CategoriesAdapterNotifyOnClick {


    List<List<Hkb_category>> categoryListList;
    List<String> textList = new ArrayList<>();
    private Context chooseContext;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final RecyclerView recyclerView;


        public TextView textView;

        public ViewHolder(ChooseCategoryAdapter chooseCategoryAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_date);
            this.recyclerView = (RecyclerView) viewHolderView.findViewById(R.id.recycler_view);
        }
    }

    public ChooseCategoryAdapter(Context context, List<Object> list, String chooseCategoryText) {
        this.categoryListList = new ArrayList<>();
        this.chooseContext = context;
        this.categoryListList = new ArrayList<>();
    }

    public void appendCategoryGroups(List<FragmentChooseCategory.CategoryGroup> list) {
        for (int index = 0; index < list.size(); index++) {
            this.categoryListList.add(list.get(index).getCategoryList());
            this.textList.add(list.get(index).getCategoryText());
        }
        notifyDataSetChanged();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        List<Hkb_category> list = this.categoryListList.get(bindValue);
        viewHolder.recyclerView.setLayoutManager(new GridLayoutManager(this.chooseContext, 3));
        CategoriesAdapter categoriesAdapter = new CategoriesAdapter(this.chooseContext, list, this, true);
        viewHolder.recyclerView.setNestedScrollingEnabled(false);
        viewHolder.recyclerView.setAdapter(categoriesAdapter);
        viewHolder.textView.setText(this.textList.get(bindValue));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int chooseCategoryValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_transactions, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.categoryListList.size();
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
