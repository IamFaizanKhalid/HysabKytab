package com.iamfaizankhalid.hysabkytab.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.models.DealModel;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.util.List;

public class SimilarDealAdapter extends RecyclerView.Adapter<SimilarDealAdapter.ViewHolder> {


    private final List<DealModel> dealModelList;




    public class ViewHolder extends RecyclerView.ViewHolder {










        private TextView dealNameTextView;


        private TextView brandNameTextView;
        private TextView orginalPriceTextView;
        private TextView dealPriceTextView;

        public ViewHolder(SimilarDealAdapter viewHolderSimilarDealAdapter, View viewHolderView) {
            super(viewHolderView);
            this.dealNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_name);
            this.brandNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_brand_name);
            this.orginalPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_orginal_price);
            this.dealPriceTextView = (TextView) viewHolderView.findViewById(R.id.tv_deal_price);
        }
    }

    public SimilarDealAdapter(List<DealModel> list, FragmentActivity fragmentActivity) {
        this.dealModelList = list;
    }

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        DealModel dealModel = this.dealModelList.get(bindValue);
        viewHolder.dealNameTextView.setText(dealModel.getText());
        viewHolder.orginalPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getDealPrice().intValue(), 0, false));
        viewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getValue().intValue(), 0, false));
        if (dealModel.getBrandModel() != null) {
            viewHolder.brandNameTextView.setText(dealModel.getBrandModel().getText());
        }
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int similarDealValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_similar_deal, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.dealModelList.size();
    }

}
