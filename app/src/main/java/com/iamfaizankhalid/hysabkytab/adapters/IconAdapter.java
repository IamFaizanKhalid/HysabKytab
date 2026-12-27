package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.Arrays;

public class IconAdapter extends RecyclerView.Adapter<IconAdapter.ViewHolder> {


    private final int displayMode;


    private Context fieldContext;


    private long selectedIconIndex;


    private CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick;


    String[] textarray = {"personal_inactive", "home_active", "vehicle_inactive", "education_inactive", "travel_inactive", "wedding_inactive", "family_inactive", "electronics_inactive", "emergency_inactive", "hajj_inactive", "profit_inactive", "gifts_inactive", "shopping_inactive", "party_inactive", "appliances_inactive", "other_inactive"};




    public class ViewHolder extends RecyclerView.ViewHolder {


        private TextView textView;


        private ImageView imageView;


        private RelativeLayout relativeLayout;


        private RelativeLayout backgroundSolidRelativeLayout;


        private View viewHolderView;

        public ViewHolder(IconAdapter viewHolderIconAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_category);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_category);
            this.relativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_background_stroke);
            this.backgroundSolidRelativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_background_solid);
        }
    }

    public IconAdapter(Context context, CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick, int displayMode, String errorMessage) {
        this.fieldContext = context;
        this.categoriesAdapterNotifyOnClick = categoriesAdapterNotifyOnClick;
        this.displayMode = displayMode;
    }

    public long getSelectedIconIndex() {
        return this.selectedIconIndex;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        int identifier;
        int highlightColor = ContextCompat.getColor(this.fieldContext, R.color.colorPrimaryDark);
        ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, highlightColor);
        viewHolder.textView.setText(this.textarray[bindValue].split("_")[0].substring(0, 1).toUpperCase() + this.textarray[bindValue].split("_")[0].substring(1).toLowerCase());
        if (this.selectedIconIndex == bindValue) {
            ViewUtils.tintRelativeLayoutBackground(viewHolder.backgroundSolidRelativeLayout, 0);
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, highlightColor);
        } else {
            ViewUtils.tintRelativeLayoutBackground(viewHolder.backgroundSolidRelativeLayout, -1);
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, 0);
        }
        identifier = this.fieldContext.getResources().getIdentifier("@drawable/" + this.textarray[bindValue], null, this.fieldContext.getPackageName());
        viewHolder.imageView.setImageResource(identifier);
        viewHolder.viewHolderView.setOnClickListener(clickedView -> {
            this.selectedIconIndex = bindValue;
            this.categoriesAdapterNotifyOnClick.setPersonalInactive(this.textarray[bindValue]);
            notifyDataSetChanged();
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_categories, viewGroup, false));
    }

    public void setSelectedIconName(String errorMessage) {
        this.selectedIconIndex = Arrays.asList(this.textarray).indexOf(errorMessage.replace("@drawable/", ""));
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return this.textarray.length;
    }
}
