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
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyerWebViewCompat;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.models.FlyerModel;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.util.Date;
import java.util.List;

public class FlyerDetailAdapter extends RecyclerView.Adapter<FlyerDetailAdapter.ViewHolder> {


    private Context flyerContext;


    private List<FlyerModel> flyerModelList;


    private void openFlyerWebView(FlyerModel flyerModel) {
        Bundle bundle = new Bundle();
        bundle.putString("id", flyerModel.getText());
        bundle.putString("name", flyerModel.getTitle());
        FragmentFlyerWebViewCompat fragmentFlyerWebViewCompat = new FragmentFlyerWebViewCompat();
        fragmentFlyerWebViewCompat.setArguments(bundle);
        BaseActivity.pushFragment(fragmentFlyerWebViewCompat);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private final TextView textView;


        private final TextView flyerDateTextView;

        public ViewHolder(FlyerDetailAdapter flyerDetailAdapter, View viewHolderView) {
            super(viewHolderView);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_flyer_image);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_flyer_name);
            this.flyerDateTextView = (TextView) viewHolderView.findViewById(R.id.tv_flyer_date);
        }
    }

    public FlyerDetailAdapter(Context context, List<FlyerModel> list) {
        this.flyerContext = context;
        this.flyerModelList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        FlyerModel flyerModel = this.flyerModelList.get(bindValue);
        ImageCompat.createRequestFromContext(this.flyerContext).createRequestFromText(flyerModel.getImageUrl()).loadInto(viewHolder.imageView);
        viewHolder.textView.setText(flyerModel.getTitle());
        if (new Date(flyerModel.getValue()).after(DateUtils.getDate())) {
            viewHolder.flyerDateTextView.setText(String.format("Expire on %s", DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(flyerModel.getValue())))));
        } else {
            viewHolder.flyerDateTextView.setTextColor(-65536);
            viewHolder.flyerDateTextView.setText("Expired");
        }
        viewHolder.itemView.setOnClickListener(clickedView -> openFlyerWebView(flyerModel));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int flyerDetailValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_flyer_detail, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.flyerModelList.size();
    }
}
