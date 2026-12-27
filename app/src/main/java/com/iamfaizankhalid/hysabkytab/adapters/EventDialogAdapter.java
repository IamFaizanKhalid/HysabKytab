package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.listeners.EventIncomeExpenseClickListener;
import java.util.List;

public class EventDialogAdapter extends RecyclerView.Adapter<EventDialogAdapter.ViewHolder> {

    private List<Hkb_event> eventList;

    private int eventValue = -1;

    private long selectedEventId;

    private EventIncomeExpenseClickListener eventIncomeExpenseClickListener;


    public class ViewHolder extends RecyclerView.ViewHolder {

        private CheckBox checkCheckBox;

        private TextView textView;

        public ViewHolder(EventDialogAdapter eventDialogAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.event_name);
            this.checkCheckBox = (CheckBox) viewHolderView.findViewById(R.id.check);
        }
    }

    public EventDialogAdapter(Context context, List<Hkb_event> list, long selectedEventId, String eventText, EventIncomeExpenseClickListener eventIncomeExpenseClickListener) {
        this.selectedEventId = 0L;
        this.eventList = list;
        this.selectedEventId = selectedEventId;
        this.eventIncomeExpenseClickListener = eventIncomeExpenseClickListener;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.textView.setText(this.eventList.get(bindValue).getName());
        viewHolder.checkCheckBox.setContentDescription(this.eventList.get(bindValue).getId().toString());
        viewHolder.checkCheckBox.setText(this.eventList.get(bindValue).getName().toString());
        if (bindValue == this.eventValue) {
            viewHolder.checkCheckBox.setChecked(true);
        } else {
            viewHolder.checkCheckBox.setChecked(false);
        }
        if (this.selectedEventId == this.eventList.get(bindValue).getId().longValue()) {
            viewHolder.checkCheckBox.setChecked(true);
            this.selectedEventId = 0L;
        }
        CheckBox checkBox = viewHolder.checkCheckBox;
        checkBox.setOnClickListener(clickedView -> {
            if (checkBox.isChecked()) {
                this.eventValue = bindValue;
                this.eventIncomeExpenseClickListener.onEventSelected(checkBox.getText().toString(), Long.parseLong(checkBox.getContentDescription().toString()));
            } else {
                this.eventValue = -1;
                this.eventIncomeExpenseClickListener.onEventSelected("", 0L);
            }
            notifyDataSetChanged();
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.event_list_dialog, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.eventList.size();
    }
}
