package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.listeners.CurrencyListener;
import com.iamfaizankhalid.hysabkytab.models.CurrencyModel;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class CurrencyAdapter extends RecyclerView.Adapter<CurrencyAdapter.ViewHolder> {


    private List<CurrencyModel> currencyModelList;


    private Context currencyContext;


    private CurrencyListener currencyListener;


    private String currencyText;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private RelativeLayout relativeLayout;


        private RelativeLayout flagSolidRelativeLayout;


        private TextView textView;


        private TextView countryTextView;


        private ImageView imageView;


        private View viewHolderView;
        private ImageView countryFlagImageView;

        public ViewHolder(CurrencyAdapter currencyAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.relativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_flag);
            this.flagSolidRelativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_flag_solid);
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_flag);
            this.countryTextView = (TextView) viewHolderValue.findViewById(R.id.tv_country);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_currency);
            this.countryFlagImageView = (ImageView) viewHolderValue.findViewById(R.id.iv_country_flag);
        }
    }

    public CurrencyAdapter(Context context, List<CurrencyModel> list, CurrencyListener currencyListener) {
        this.currencyContext = context;
        this.currencyModelList = list;
        this.currencyListener = currencyListener;
    }

    public void replaceCurrencyList(List<CurrencyModel> list) {
        this.currencyModelList.clear();
        this.currencyModelList.addAll(list);
        notifyDataSetChanged();
    }

    public void setCurrencyModelList(ArrayList<CurrencyModel> arrayList) {
        this.currencyModelList = arrayList;
        notifyDataSetChanged();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        CurrencyModel currencyModel = this.currencyModelList.get(bindValue);
        viewHolder.textView.setText("( " + currencyModel.getCurrencyCode() + " )");
        viewHolder.countryTextView.setText(currencyModel.getText());
        ImageCompat.createRequestFromContext(this.currencyContext).createRequestFromText("").loadInto(viewHolder.countryFlagImageView);
        if (currencyModel.getCurrencyCode().equals(this.currencyText)) {
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.currencyContext, R.color.colorPrimaryDark));
            ViewUtils.tintRelativeLayoutBackground(viewHolder.flagSolidRelativeLayout, ContextCompat.getColor(this.currencyContext, R.color.colorPrimaryDark));
            ViewUtils.setImageViewBackground(viewHolder.imageView, -1, R.drawable.ic_done_white_24dp, this.currencyContext);
        } else {
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.currencyContext, R.color.hk_black));
            ViewUtils.tintRelativeLayoutBackground(viewHolder.flagSolidRelativeLayout, ContextCompat.getColor(this.currencyContext, R.color.transparent));
            ViewUtils.setImageViewBackground(viewHolder.imageView, -1, R.drawable.ic_done_white_24dp, this.currencyContext);
        }
        viewHolder.viewHolderView.setOnClickListener(clickedView -> {
            this.currencyText = currencyModel.getCurrencyCode();
            this.currencyListener.onCurrencySelected(currencyModel.getCurrencyCode(), "", currencyModel.getText(), currencyModel.getValue(), currencyModel.getCountryCode());
            notifyDataSetChanged();
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int currencyValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_currency, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.currencyModelList.size();
    }
}
