package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.util.ArrayList;
import java.util.List;

public class ChartLegendsAdapter extends RecyclerView.Adapter<ChartLegendsAdapter.ViewHolder> {


    private int[] chartValueArray;


    private List<Hkb_category> categoryList;


    private Context chartContext;




    private int chartValue;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final ImageView imageView;


        private TextView textView;


        private TextView amountTextView;

        public ViewHolder(ChartLegendsAdapter chartLegendsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_legend_name);
            this.amountTextView = (TextView) viewHolderView.findViewById(R.id.tv_amount);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_color);
        }
    }

    public ChartLegendsAdapter(Context context, List<Hkb_category> list, List<Float> chartLegendsAmountList, int[] chartLegendsValueArray, ArrayList<Integer> arrayList) {
        this.chartContext = context;
        this.categoryList = list;
        this.chartValueArray = chartLegendsValueArray;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.amountTextView.setText(FormatUtils.formatAmount(Math.abs(this.categoryList.get(bindValue).getBalance_amount()), new PrefManager(this.chartContext).getFormatLimit().intValue(), false));
        viewHolder.textView.setText(this.categoryList.get(bindValue).getTitile());
        try {
            viewHolder.imageView.setColorFilter(this.categoryList.get(bindValue).getBox_color() != null ? Color.parseColor(this.categoryList.get(bindValue).getBox_color()) : -16777216);
        } catch (Exception unused) {
            viewHolder.imageView.setColorFilter(this.chartValueArray[bindValue]);
        }
        if (bindValue == this.chartValue) {
            viewHolder.textView.setTypeface(Typeface.createFromAsset(this.chartContext.getAssets(), "fonts/Montserrat-Bold.ttf"));
            viewHolder.amountTextView.setTypeface(Typeface.createFromAsset(this.chartContext.getAssets(), "fonts/Montserrat-Bold.ttf"));
        } else {
            viewHolder.textView.setTypeface(Typeface.createFromAsset(this.chartContext.getAssets(), "fonts/Montserrat-Regular.ttf"));
            viewHolder.amountTextView.setTypeface(Typeface.createFromAsset(this.chartContext.getAssets(), "fonts/Montserrat-Regular.ttf"));
        }
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int chartLegendsValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_chart_legends, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }
}
