package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentEventTransactions;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {


    private List<Hkb_event> eventList;


    private void openEventTransactions(int index) {
        Bundle bundle = new Bundle();
        bundle.putString("event", new Gson().toJson(this.eventList.get(index)));
        FragmentEventTransactions fragmentEventTransactions = new FragmentEventTransactions();
        fragmentEventTransactions.setArguments(bundle);
        BaseActivity.pushFragment(fragmentEventTransactions);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private TextView textView;


        private TextView endDateTextView;


        private TextView startDateTextView;


        private TextView eventNameTextView;

        public ViewHolder(EventAdapter eventAdapter, View viewHolderView) {
            super(viewHolderView);
            this.startDateTextView = (TextView) viewHolderView.findViewById(R.id.tv_start_date);
            this.endDateTextView = (TextView) viewHolderView.findViewById(R.id.tv_end_date);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_event_desciption);
            this.eventNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_event_name);
        }
    }

    public EventAdapter(Context context, List<Hkb_event> list) {
        this.eventList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.eventList.get(bindValue).getStartdate()));
        viewHolder.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.eventList.get(bindValue).getEnddate()));
        viewHolder.eventNameTextView.setText(this.eventList.get(bindValue).getName());
        viewHolder.textView.setText(this.eventList.get(bindValue).getDesc());
        viewHolder.itemView.setOnClickListener(clickedView -> openEventTransactions(bindValue));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int eventValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_event, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.eventList.size();
    }
}
