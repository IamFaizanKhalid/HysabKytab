package com.iamfaizankhalid.hysabkytab.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.models.WishlistDealModel;
import java.util.List;

public class WishListOfferAdapter extends RecyclerView.Adapter<WishListOfferAdapter.ViewHolder> {




    private final List<WishlistDealModel> wishlistDealModelList;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final TextView dealCategoryTextView;









        public ViewHolder(WishListOfferAdapter viewHolderWishListOfferAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_deal_name);
            this.dealCategoryTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_category);
        }
    }

    public WishListOfferAdapter(FragmentActivity fragmentActivity, List<WishlistDealModel> list) {
        this.wishlistDealModelList = list;
    }

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        WishlistDealModel wishlistDealModel = this.wishlistDealModelList.get(bindValue);
        viewHolder.textView.setText(wishlistDealModel.getDealModel().getText());
        if (wishlistDealModel.getDealModel().getBrandModel() != null) {
            viewHolder.dealCategoryTextView.setText(wishlistDealModel.getDealModel().getBrandModel().getText());
        }
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int wishListOfferValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_wishlist_offers, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.wishlistDealModelList.size();
    }

}
