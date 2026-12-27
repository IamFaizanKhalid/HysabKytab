package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentFlyerDeal;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.models.WishlistModel;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.util.Date;
import java.util.List;

public class WishListAdapter extends RecyclerView.Adapter<WishListAdapter.ViewHolder> {


    private final List<WishlistModel> wishlistModelList;


    private final Context wishContext;


    private void openWishlistDeal(WishlistModel wishlistModel) {
        Bundle bundle = new Bundle();
        bundle.putString("deal", new Gson().toJson(wishlistModel.getFlyerDealModel()));
        FragmentFlyerDeal fragmentFlyerDeal = new FragmentFlyerDeal();
        fragmentFlyerDeal.setArguments(bundle);
        BaseActivity.pushFragment(fragmentFlyerDeal);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final TextView dealCategoryTextView;


        private final TextView dealExpiryTextView;


        private final TextView dealPriceTextView;


        private final ImageView imageView;

        public ViewHolder(WishListAdapter viewHolderWishListAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_deal_name);
            this.dealCategoryTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_category);
            this.dealExpiryTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_expiry);
            this.dealPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_price);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_image);
        }
    }

    public WishListAdapter(Context context, List<WishlistModel> list) {
        this.wishlistModelList = list;
        this.wishContext = context;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        WishlistModel wishlistModel = this.wishlistModelList.get(bindValue);
        viewHolder.textView.setText(wishlistModel.getFlyerDealModel().getTitle());
        viewHolder.dealCategoryTextView.setText(wishlistModel.getFlyerDealModel().getRetailerModel().getTitle());
        viewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(wishlistModel.getFlyerDealModel().getSalePrice().intValue(), 0, true));
        ImageCompat.createRequestFromContext(this.wishContext).createRequestFromText(wishlistModel.getFlyerDealModel().getImageUrl()).loadInto(viewHolder.imageView);
        viewHolder.dealExpiryTextView.setText("Expiry : " + DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(wishlistModel.getFlyerDealModel().getFlyerModel().getExpiry()))));
        viewHolder.itemView.setOnClickListener(clickedView -> openWishlistDeal(wishlistModel));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int wishListValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_wishlist, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.wishlistModelList.size();
    }
}
