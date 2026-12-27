package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import java.util.ArrayList;

public class RecordSyncedUnsyncedAdapter extends RecyclerView.Adapter<RecordSyncedUnsyncedAdapter.ViewHolder> {


    private final Context recordContext;


    private ArrayList<String> textList;


    private int recordValue;




    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final TextView recordNameTextView;

        public ViewHolder(RecordSyncedUnsyncedAdapter viewHolderRecordSyncedUnsyncedAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_record_count);
            this.recordNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_record_name);
        }
    }

    public RecordSyncedUnsyncedAdapter(Context context, ArrayList<String> arrayList, int recordSyncedUnsyncedValue) {
        this.recordContext = context;
        this.textList = arrayList;
        this.recordValue = recordSyncedUnsyncedValue;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        String[] bindTextArray = this.textList.get(bindValue).split(" ", 2);
        viewHolder.textView.setText(bindTextArray[0]);
        viewHolder.recordNameTextView.setText(bindTextArray[1]);
        if (this.recordValue == 1) {
            viewHolder.textView.setTextColor(this.recordContext.getResources().getColor(R.color.red));
        } else {
            viewHolder.textView.setTextColor(this.recordContext.getResources().getColor(R.color.colorAccent));
        }
        viewHolder.itemView.setOnClickListener(clickedView -> {
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int recordSyncedUnsyncedValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_synced_unsynced_record, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.textList.size();
    }
}
