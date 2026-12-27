package com.iamfaizankhalid.hysabkytab.viewholders;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;

public class ActivitiesItemHolder extends RecyclerView.ViewHolder {


    public ImageView imageView;


    public View typeView;


    public TextView textView;


    public TextView travelAmountTextView;


    public ImageView imageImageView;


    public RelativeLayout relativeLayout;
    public View activitiesView;
    public TextView categoryNameTextView;
    public TextView descriptionTextView;
    public TextView dateTextView;
    public TextView amountTextView;
    public TextView dayTextView;
    public TextView pkrTextView;
    public TextView yearTextView;

    public ActivitiesItemHolder(View activitiesItemHolderView) {
        super(activitiesItemHolderView);
        this.activitiesView = activitiesItemHolderView;
        this.imageImageView = (ImageView) activitiesItemHolderView.findViewById(R.id.iv_image);
        this.typeView = activitiesItemHolderView.findViewById(R.id.view_type);
        this.categoryNameTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_category_name);
        this.textView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_account_name);
        this.descriptionTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_description);
        this.dateTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_date);
        this.amountTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_amount);
        this.dayTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_day);
        this.pkrTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_pkr);
        this.relativeLayout = (RelativeLayout) activitiesItemHolderView.findViewById(R.id.iv_store_image);
        this.yearTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_year);
        this.imageView = (ImageView) activitiesItemHolderView.findViewById(R.id.iv_more);
        this.travelAmountTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_travel_amount);
        this.descriptionTextView = (TextView) activitiesItemHolderView.findViewById(R.id.tv_description);
    }
}
