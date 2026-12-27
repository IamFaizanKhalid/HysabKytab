package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyerDeal;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddReminder;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.Date;
import java.util.List;

public class FlyerDealsAdapter extends RecyclerView.Adapter<FlyerDealsAdapter.ViewHolder> {


    private final Context flyerContext;


    private final List<FlyerDealModel> flyerDealModelList;


    private class WishlistResponseHandler implements WebServiceResponseInterface {
        private final ViewHolder holder;
        private final FlyerDealModel flyerDealModel;

        WishlistResponseHandler(ViewHolder holder, FlyerDealModel flyerDealModel) {
            this.holder = holder;
            this.flyerDealModel = flyerDealModel;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ViewUtils.tintRelativeLayoutBackground(this.holder.wishlistRelativeLayout, ContextCompat.getColor(FlyerDealsAdapter.this.flyerContext, R.color.colorPrimaryDark));
            this.flyerDealModel.setFlag(true);
            return null;
        }
    }

    private void addReminderForDeal(FlyerDealModel flyerDealModel) {
        FragmentAddReminder fragmentAddReminder = new FragmentAddReminder();
        Bundle bundle = new Bundle();
        bundle.putString("name", flyerDealModel.getTitle());
        fragmentAddReminder.setArguments(bundle);
        BaseActivity.pushFragment(fragmentAddReminder);
    }

    private void openFlyerDeal(FlyerDealModel flyerDealModel) {
        FragmentFlyerDeal fragmentFlyerDeal = new FragmentFlyerDeal();
        Bundle bundle = new Bundle();
        bundle.putString("deal", new Gson().toJson(flyerDealModel));
        fragmentFlyerDeal.setArguments(bundle);
        BaseActivity.pushFragment(fragmentFlyerDeal);
    }

    private void toggleWishlist(FlyerDealModel flyerDealModel, ViewHolder holder) {
        new FlyerWebService(this.flyerContext, null).updateWishlistStatus(flyerDealModel.getText(), flyerDealModel.isFlag() ? "delete" : "add", new WishlistResponseHandler(holder, flyerDealModel));
    }

    private void shareDeal() {
        Intent intent = new Intent();
        intent.setAction("android.intent.action.SEND");
        intent.putExtra("android.intent.extra.TEXT", "https://github.com/IamFaizanKhalid/HysabKytab");
        intent.setType("text/plain");
        this.flyerContext.startActivity(intent);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private final TextView textView;


        private final TextView dealViewsTextView;


        private final TextView dealExpiryTextView;


        private final TextView dealDiscountPriceTextView;


        private final TextView dealPriceTextView;
        private final TextView dealCountTextView;
        private final RelativeLayout relativeLayout;
        private final RelativeLayout shareRelativeLayout;
        private final RelativeLayout wishlistRelativeLayout;
        private final TextView brandNameTextView;
        private final ImageView brandImageImageView;

        public ViewHolder(FlyerDealsAdapter flyerDealsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_deal_image);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_deal_name);
            this.dealViewsTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_views);
            this.dealExpiryTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_expiry);
            this.dealDiscountPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_discount_price);
            this.dealPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_price);
            this.dealCountTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_count);
            this.wishlistRelativeLayout = (RelativeLayout) viewHolderView.findViewById(R.id.btn_wishlist);
            this.relativeLayout = (RelativeLayout) viewHolderView.findViewById(R.id.rl_reminder);
            this.shareRelativeLayout = (RelativeLayout) viewHolderView.findViewById(R.id.rl_share);
            this.brandNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_brand_name);
            this.brandImageImageView = (ImageView) viewHolderView.findViewById(R.id.iv_brand_image);
        }
    }

    public FlyerDealsAdapter(Context context, List<FlyerDealModel> list) {
        this.flyerContext = context;
        this.flyerDealModelList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        FlyerDealModel flyerDealModel = this.flyerDealModelList.get(bindValue);
        viewHolder.textView.setText(flyerDealModel.getTitle());
        viewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(flyerDealModel.getValue().intValue(), 0, true));
        viewHolder.dealDiscountPriceTextView.setText(FormatUtils.formatAmount(flyerDealModel.getSalePrice().intValue(), 0, true));
        ImageCompat.createRequestFromContext(this.flyerContext).createRequestFromText(flyerDealModel.getImageUrl()).loadInto(viewHolder.imageView);
        Date date = new Date(flyerDealModel.getFlyerModel().getExpiry());
        viewHolder.dealExpiryTextView.setText(String.format("Valid until :%s", DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(flyerDealModel.getFlyerModel().getExpiry())))));
        if (date.before(DateUtils.getDate())) {
            viewHolder.dealExpiryTextView.setText("Expired");
            viewHolder.dealExpiryTextView.setTextColor(-65536);
        }
        viewHolder.dealViewsTextView.setText(String.format("%s Views", flyerDealModel.getTotalViews()));
        viewHolder.dealCountTextView.setText(String.format(" (%s)", flyerDealModel.getTotalRating()));
        ImageCompat.createRequestFromContext(this.flyerContext).createRequestFromText(flyerDealModel.getRetailerModel().getImageUrl()).loadInto(viewHolder.brandImageImageView);
        viewHolder.brandNameTextView.setText(flyerDealModel.getRetailerModel().getTitle());
        viewHolder.relativeLayout.setOnClickListener(clickedView -> addReminderForDeal(flyerDealModel));
        viewHolder.itemView.setOnClickListener(clickedView -> openFlyerDeal(flyerDealModel));
        viewHolder.wishlistRelativeLayout.setOnClickListener(clickedView -> toggleWishlist(flyerDealModel, viewHolder));
        viewHolder.shareRelativeLayout.setOnClickListener(clickedView -> shareDeal());
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int flyerDealsValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_flyer_deals, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.flyerDealModelList.size();
    }
}
