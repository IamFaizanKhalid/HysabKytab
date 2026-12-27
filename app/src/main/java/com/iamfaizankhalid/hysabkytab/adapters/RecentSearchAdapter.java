package com.iamfaizankhalid.hysabkytab.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import java.util.ArrayList;

public class RecentSearchAdapter extends RecyclerView.Adapter<RecentSearchAdapter.ViewHolder> {


    private final ArrayList<String> textList;


    private final IntervalListener intervalListener;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;

        public ViewHolder(RecentSearchAdapter viewHolderRecentSearchAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_name);
        }
    }

    public RecentSearchAdapter(FragmentActivity fragmentActivity, ArrayList<String> arrayList, IntervalListener intervalListener) {
        this.textList = arrayList;
        this.intervalListener = intervalListener;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.textView.setText(this.textList.get(bindValue));
        viewHolder.itemView.setOnClickListener(clickedView -> this.intervalListener.onIntervalSelected(0, this.textList.get(bindValue)));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int recentSearchValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_recent_search, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.textList.size();
    }
}
