package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.listeners.DealClickListener;
import com.iamfaizankhalid.hysabkytab.models.DealModel;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.util.Date;
import java.util.List;

public class DealsAdapter extends RecyclerView.Adapter<DealsAdapter.ViewHolder> {


    private final Context dealsContext;


    private final List<DealModel> dealModelList;


    private final DealClickListener dealClickListener;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private final TextView textView;




        private final TextView dealExpiryTextView;


        private final TextView dealDiscountPriceTextView;


        private final TextView dealPriceTextView;
        private final TextView brandNameTextView;

        public ViewHolder(DealsAdapter dealsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_deal_image);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_deal_name);
            this.dealExpiryTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_expiry);
            this.dealDiscountPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_discount_price);
            this.dealPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_price);
            this.brandNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_brand_name);
        }
    }

    public DealsAdapter(Context context, List<DealModel> list, DealClickListener dealClickListener) {
        this.dealsContext = context;
        this.dealModelList = list;
        this.dealClickListener = dealClickListener;
    }

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        DealClickListener dealClickListenerLocal;
        DealModel dealModel = this.dealModelList.get(bindValue);
        if (bindValue == 0 && (dealClickListenerLocal = this.dealClickListener) != null) {
            dealClickListenerLocal.onDealClicked(viewHolder.itemView);
        }
        viewHolder.textView.setText(dealModel.getText());
        viewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getDealPrice().intValue(), 0, true));
        viewHolder.dealDiscountPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getValue().intValue(), 0, true));
        ImageCompat.createRequestFromContext(this.dealsContext).createRequestFromText(dealModel.getDealImageLink()).loadInto(viewHolder.imageView);
        viewHolder.dealExpiryTextView.setText("Valid until :" + DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(dealModel.getDealExpiry()))));
        if (dealModel.getBrandModel() != null) {
            viewHolder.brandNameTextView.setText(dealModel.getBrandModel().getText());
        }
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int dealsValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_deals, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.dealModelList.size();
    }

}
