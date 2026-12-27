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
import java.util.Iterator;
import java.util.List;

public class SimilarDealPaginationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private final List<DealModel> dealModelList;




    private boolean similarFlag = false;


    public class ViewHolder extends RecyclerView.ViewHolder {
        public ViewHolder(SimilarDealPaginationAdapter viewHolderSimilarDealPaginationAdapter, View viewHolderView) {
            super(viewHolderView);
        }
    }


    public class SimilarDealViewHolder extends RecyclerView.ViewHolder {










        private TextView dealNameTextView;


        private TextView brandNameTextView;
        private TextView orginalPriceTextView;
        private TextView dealPriceTextView;

        public SimilarDealViewHolder(SimilarDealPaginationAdapter similarDealSimilarDealPaginationAdapter, View similarDealView) {
            super(similarDealView);
            this.dealNameTextView = (TextView) similarDealView.findViewById(R.id.tv_deal_name);
            this.brandNameTextView = (TextView) similarDealView.findViewById(R.id.tv_brand_name);
            this.orginalPriceTextView = (TextView) similarDealView.findViewById(R.id.tv_orginal_price);
            this.dealPriceTextView = (TextView) similarDealView.findViewById(R.id.tv_deal_price);
        }
    }

    public SimilarDealPaginationAdapter(List<DealModel> list, FragmentActivity fragmentActivity) {
        this.dealModelList = list;
    }

    public void addDeal(DealModel dealModel) {
        this.dealModelList.add(dealModel);
        notifyItemInserted(this.dealModelList.size() - 1);
    }

    public void appendDealModels(List<DealModel> list) {
        Iterator<DealModel> dealModelIterator = list.iterator();
        while (dealModelIterator.hasNext()) {
            addDeal(dealModelIterator.next());
        }
    }

    public void appendLoadingDeal() {
        this.similarFlag = true;
        addDeal(new DealModel());
    }

    DealModel createDealModelFromValue(int size) {
        return this.dealModelList.get(size);
    }

    public void removeLoadingPlaceholder() {
        this.similarFlag = false;
        int size = this.dealModelList.size() - 1;
        if (createDealModelFromValue(size) != null) {
            this.dealModelList.remove(size);
            notifyItemRemoved(size);
        }
    }

    @Override
    public int getItemCount() {
        List<DealModel> list = this.dealModelList;
        if (list == null) {
            return 0;
        }
        return list.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (this.similarFlag && position == this.dealModelList.size() - 1) ? 0 : 1;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        if (bindViewHolder instanceof SimilarDealViewHolder) {
            SimilarDealViewHolder similarDealViewHolder = (SimilarDealViewHolder) bindViewHolder;
            DealModel dealModel = this.dealModelList.get(bindValue);
            similarDealViewHolder.dealNameTextView.setText(dealModel.getText());
            similarDealViewHolder.orginalPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getDealPrice().intValue(), 0, false));
            similarDealViewHolder.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(dealModel.getValue().intValue(), 0, false));
            if (dealModel.getBrandModel() != null) {
                similarDealViewHolder.brandNameTextView.setText(dealModel.getBrandModel().getText());
            }
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int similarDealPaginationValue) {
        if (similarDealPaginationValue == 0) {
            return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_loading, viewGroup, false));
        }
        if (similarDealPaginationValue != 1) {
            return null;
        }
        return new SimilarDealViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_similar_deal, viewGroup, false));
    }
}
