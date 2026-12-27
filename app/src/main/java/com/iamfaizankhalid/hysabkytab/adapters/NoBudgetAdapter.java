package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.components.CustomImageView;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.List;

public class NoBudgetAdapter extends RecyclerView.Adapter<NoBudgetAdapter.ViewHolder> {


    private List<Hkb_category> categoryList;


    private Context noBudgetContext;


    private CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick;




    public class ViewHolder extends RecyclerView.ViewHolder {


        private final CustomImageView imageView;


        private TextView textView;


        private TextView budgetSpentTextView;

        public ViewHolder(NoBudgetAdapter viewHolderNoBudgetAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_category_name);
            this.budgetSpentTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_spent);
            this.imageView = (CustomImageView) viewHolderView.findViewById(R.id.iv_category_image);
        }
    }

    public NoBudgetAdapter(Context context, List<Hkb_category> list, CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick) {
        this.noBudgetContext = context;
        this.categoryList = list;
        this.categoriesAdapterNotifyOnClick = categoriesAdapterNotifyOnClick;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.itemView.setOnClickListener(clickedView -> this.categoriesAdapterNotifyOnClick.setMonth(this.categoryList.get(bindValue).getId().longValue(), "", null));
        viewHolder.imageView.setImageResource(Utils.hasDrawable(this.categoryList.get(bindValue).getBox_icon(), this.noBudgetContext));
        viewHolder.textView.setText(this.categoryList.get(bindValue).getTitile());
        viewHolder.budgetSpentTextView.setText(String.format("You spent %s", Double.valueOf(this.categoryList.get(bindValue).getBalance_amount())));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int noBudgetValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_no_budget, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }
}
