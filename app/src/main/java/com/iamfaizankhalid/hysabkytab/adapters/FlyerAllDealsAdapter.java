package com.iamfaizankhalid.hysabkytab.adapters;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyerDeal;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

public class FlyerAllDealsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private final List<FlyerDealModel> flyerDealModelList;


    private final FragmentActivity activity;


    private boolean flyerFlag = false;


    private void openFlyerDeal(FlyerDealModel flyerDealModel) {
        Bundle bundle = new Bundle();
        bundle.putString("deal", new Gson().toJson(flyerDealModel));
        FragmentFlyerDeal fragmentFlyerDeal = new FragmentFlyerDeal();
        fragmentFlyerDeal.setArguments(bundle);
        BaseActivity.pushFragment(fragmentFlyerDeal);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public ViewHolder(FlyerAllDealsAdapter flyerAllDealsAdapter, View viewHolderView) {
            super(viewHolderView);
        }
    }


    public class FlyerDealViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final TextView dealCategoryTextView;


        private final TextView dealExpiryTextView;


        private final TextView dealPriceTextView;


        private final ImageView imageView;

        public FlyerDealViewHolder(FlyerAllDealsAdapter flyerAllDealsAdapter, View flyerDealView) {
            super(flyerDealView);
            this.textView = (TextView) flyerDealView.findViewById(R.id.tv_deal_name);
            this.dealCategoryTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_category);
            this.dealExpiryTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_expiry);
            this.dealPriceTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_price);
            this.imageView = (ImageView) flyerDealView.findViewById(R.id.iv_image);
        }
    }

    public FlyerAllDealsAdapter(FragmentActivity fragmentActivity, List<FlyerDealModel> list) {
        this.activity = fragmentActivity;
        this.flyerDealModelList = list;
    }

    public void addFlyerDeal(FlyerDealModel flyerDealModel) {
        this.flyerDealModelList.add(flyerDealModel);
        notifyItemInserted(this.flyerDealModelList.size() - 1);
    }

    public void appendFlyerDealModels(List<FlyerDealModel> list) {
        Iterator<FlyerDealModel> flyerDealModelIterator = list.iterator();
        while (flyerDealModelIterator.hasNext()) {
            addFlyerDeal(flyerDealModelIterator.next());
        }
    }

    public void appendLoadingDeal() {
        this.flyerFlag = true;
        addFlyerDeal(new FlyerDealModel());
    }

    FlyerDealModel createFlyerDealModelFromValue(int size) {
        return this.flyerDealModelList.get(size);
    }

    public void removeLoadingPlaceholder() {
        this.flyerFlag = false;
        int size = this.flyerDealModelList.size() - 1;
        if (createFlyerDealModelFromValue(size) != null) {
            this.flyerDealModelList.remove(size);
            notifyItemRemoved(size);
        }
    }

    @Override
    public int getItemCount() {
        return this.flyerDealModelList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (this.flyerFlag && position == this.flyerDealModelList.size() - 1) ? 0 : 1;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        if (bindViewHolder instanceof FlyerDealViewHolder) {
            FlyerDealViewHolder flyerDealViewHolder = (FlyerDealViewHolder) bindViewHolder;
            FlyerDealModel flyerDealModel = this.flyerDealModelList.get(bindValue);
            flyerDealViewHolder.textView.setText(flyerDealModel.getTitle());
            flyerDealViewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(flyerDealModel.getSalePrice().intValue(), 0, true));
            ImageCompat.createRequestForContext(this.activity).createRequestFromText(flyerDealModel.getImageUrl()).loadInto(flyerDealViewHolder.imageView);
            Date date = new Date(flyerDealModel.getFlyerModel().getExpiry());
            flyerDealViewHolder.dealExpiryTextView.setText(String.format("Valid until :%s", DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(flyerDealModel.getFlyerModel().getExpiry())))));
            if (date.before(DateUtils.getDate())) {
                flyerDealViewHolder.dealExpiryTextView.setText("Expired");
                flyerDealViewHolder.dealExpiryTextView.setTextColor(-65536);
            }
            flyerDealViewHolder.dealCategoryTextView.setText(flyerDealModel.getRetailerModel().getTitle());
            flyerDealViewHolder.itemView.setOnClickListener(clickedView -> openFlyerDeal(flyerDealModel));
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int flyerAllDealsValue) {
        if (flyerAllDealsValue == 0) {
            return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_loading, viewGroup, false));
        }
        if (flyerAllDealsValue != 1) {
            return null;
        }
        return new FlyerDealViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_all_flyer_deal, viewGroup, false));
    }
}
