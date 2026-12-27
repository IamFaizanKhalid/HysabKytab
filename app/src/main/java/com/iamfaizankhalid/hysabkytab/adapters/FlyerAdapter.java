package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyerDetails;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.models.RetailerModel;
import java.util.List;

public class FlyerAdapter extends RecyclerView.Adapter<FlyerAdapter.ViewHolder> {


    private final Context flyerContext;


    private final List<RetailerModel> retailerModelList;


    private void openFlyerDetails(RetailerModel retailerModel) {
        Bundle bundle = new Bundle();
        bundle.putString("id", retailerModel.getText());
        bundle.putString("name", retailerModel.getTitle());
        FragmentFlyerDetails fragmentFlyerDetails = new FragmentFlyerDetails();
        fragmentFlyerDetails.setArguments(bundle);
        BaseActivity.pushFragment(fragmentFlyerDetails);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private final TextView textView;


        private final TextView flyerCountTextView;

        public ViewHolder(FlyerAdapter flyerAdapter, View viewHolderView) {
            super(viewHolderView);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_flyer_image);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_flyer_name);
            this.flyerCountTextView = (TextView) viewHolderView.findViewById(R.id.tv_flyer_count);
        }
    }

    public FlyerAdapter(Context context, List<RetailerModel> list) {
        this.flyerContext = context;
        this.retailerModelList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        RetailerModel retailerModel = this.retailerModelList.get(bindValue);
        viewHolder.textView.setText(retailerModel.getTitle());
        ImageCompat.createRequestFromContext(this.flyerContext).createRequestFromText(retailerModel.getImageUrl()).loadInto(viewHolder.imageView);
        viewHolder.flyerCountTextView.setText(retailerModel.getFlyersCount() + " Flyers");
        viewHolder.itemView.setOnClickListener(clickedView -> openFlyerDetails(retailerModel));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int flyerValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_flyer, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.retailerModelList.size();
    }
}
