package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddCategory;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {


    private List<Hkb_category> categoryList;


    private Context categoryContext;


    private ImageCompat.Options options;


    private class CategoryVisibilityResponseHandler implements WebServiceResponseInterface {
        private final ViewHolder holder;
        private final boolean active;

        CategoryVisibilityResponseHandler(ViewHolder holder, boolean active) {
            this.holder = holder;
            this.active = active;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (this.active) {
                this.holder.imageView.setColorFilter(ContextCompat.getColor(CategoryAdapter.this.categoryContext, R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
                this.holder.imageView.setImageResource(R.drawable.ic_remove_red_eye_black_24dp);
            } else {
                this.holder.imageView.setColorFilter(-7829368, PorterDuff.Mode.SRC_IN);
                this.holder.imageView.setImageResource(R.drawable.ic_visibility_off_black_24dp);
            }
            return null;
        }
    }

    private void toggleCategoryActive(Hkb_category category, PrefManager prefManager, ViewHolder holder) {
        if (category.getActive() == 1) {
            category.setActive(0);
            int sync = category.getSync();
            category.setSync(0);
            DataSyncService.saveCategoryLocally(category, prefManager, true, sync, new CategoryVisibilityResponseHandler(holder, false));
            return;
        }
        category.setActive(1);
        int clickValue = category.getSync();
        category.setSync(0);
        DataSyncService.saveCategoryLocally(category, prefManager, true, clickValue, new CategoryVisibilityResponseHandler(holder, true));
    }

    private void editCategory(Hkb_category hkbCategory) {
        if (hkbCategory.getParentid() != 0) {
            Bundle bundle = new Bundle();
            bundle.putLong("is_expense", hkbCategory.getIs_expense());
            bundle.putString("category", new Gson().toJson(hkbCategory));
            FragmentAddCategory fragmentAddCategory = new FragmentAddCategory();
            fragmentAddCategory.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddCategory);
        }
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private ImageView categoryImageImageView;


        private TextView textView;

        public ViewHolder(CategoryAdapter categoryAdapter, View viewHolderView) {
            super(viewHolderView);
            this.categoryImageImageView = (ImageView) viewHolderView.findViewById(R.id.iv_category_image);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_category_name);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_visible);
        }
    }

    public CategoryAdapter(Context context, List<Hkb_category> list) {
        this.categoryContext = context;
        this.categoryList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        Hkb_category hkb_category = this.categoryList.get(bindValue);
        PrefManager prefManager = new PrefManager(this.categoryContext);
        viewHolder.categoryImageImageView.setImageResource(Utils.hasDrawable(hkb_category.getBox_icon(), this.categoryContext));
        ImageCompat.createRequestFromContext(this.categoryContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_category.getBox_icon(), this.categoryContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.category)).loadInto(viewHolder.categoryImageImageView);
        viewHolder.textView.setText(hkb_category.getTitile());
        if (hkb_category.getActive() == 1) {
            viewHolder.imageView.setColorFilter(ContextCompat.getColor(this.categoryContext, R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            viewHolder.imageView.setImageResource(R.drawable.ic_remove_red_eye_black_24dp);
        } else {
            viewHolder.imageView.setColorFilter(ContextCompat.getColor(this.categoryContext, R.color.hk_black), PorterDuff.Mode.SRC_IN);
            viewHolder.imageView.setImageResource(R.drawable.ic_visibility_off_black_24dp);
        }
        viewHolder.imageView.setOnClickListener(clickedView -> toggleCategoryActive(hkb_category, prefManager, viewHolder));
        viewHolder.itemView.setOnClickListener(clickedView -> editCategory(hkb_category));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int categoryValue) {
        View viewInflate = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_category, viewGroup, false);
        this.options = new ImageCompat.Options().getThis();
        return new ViewHolder(this, viewInflate);
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }
}
