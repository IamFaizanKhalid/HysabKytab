package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;

public class ReminderIntervalAdapter extends RecyclerView.Adapter<ReminderIntervalAdapter.ViewHolder> {


    private boolean reminderFlag;


    private IntervalListener intervalListener;


    private ArrayList<String> textList;


    private Context reminderContext;


    private int reminderValue;




    public class ViewHolder extends RecyclerView.ViewHolder {


        private ImageView imageView;


        private TextView textView;


        private RelativeLayout relativeLayout;

        public ViewHolder(ReminderIntervalAdapter viewHolderReminderIntervalAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_male);
            this.relativeLayout = (RelativeLayout) viewHolderView.findViewById(R.id.ll_main);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.iv_image);
        }
    }

    public ReminderIntervalAdapter(Context context, ArrayList<String> arrayList, IntervalListener intervalListener, boolean reminderIntervalFlag) {
        this.reminderContext = context;
        this.textList = arrayList;
        this.intervalListener = intervalListener;
        this.reminderFlag = reminderIntervalFlag;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        String bindText = this.textList.get(bindValue);
        viewHolder.textView.setText(bindText);
        if (bindValue == this.reminderValue) {
            viewHolder.textView.setTextColor(ContextCompat.getColor(this.reminderContext, R.color.colorPrimaryDark));
            viewHolder.imageView.setColorFilter(ContextCompat.getColor(this.reminderContext, R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.reminderContext, R.color.colorPrimaryDark));
        } else {
            viewHolder.textView.setTextColor(-16777216);
            viewHolder.imageView.setColorFilter(ContextCompat.getColor(this.reminderContext, R.color.hk_black), PorterDuff.Mode.SRC_IN);
            ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.reminderContext, R.color.white));
        }
        if (this.reminderFlag) {
            viewHolder.imageView.setVisibility(View.VISIBLE);
        } else {
            viewHolder.imageView.setVisibility(View.GONE);
        }
        if (bindText.equalsIgnoreCase("male")) {
            viewHolder.imageView.setImageResource(R.drawable.male);
        } else {
            viewHolder.imageView.setImageResource(R.drawable.female);
        }
        viewHolder.itemView.setOnClickListener(clickedView -> {
            this.reminderValue = bindValue;
            this.intervalListener.onIntervalSelected(bindValue, bindText);
            notifyDataSetChanged();
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int reminderIntervalValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_reminder_interval, viewGroup, false));
    }

    public void setValue(String recurring) {
        this.reminderValue = this.textList.indexOf(recurring);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return this.textList.size();
    }
}
