package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.EventDialogAdapter;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.EventIncomeExpenseClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.EventWebService;
import java.util.List;

public class EventDialog extends DialogFragment implements EventIncomeExpenseClickListener, View.OnClickListener {

    private long eventValue;
    private String eventText;
    private RecyclerView recyclerView;
    private TextView textView;
    private EventIncomeExpenseClickListener eventIncomeExpenseClickListener;
    private TextView applyTextView;
    private ImageView imageView;
    EventIncomeExpenseClickListener eventIncomeExpenseClickListenerHandler = new EventIncomeExpenseClickListenerHandler();

    class EventIncomeExpenseClickListenerHandler implements EventIncomeExpenseClickListener {
        EventIncomeExpenseClickListenerHandler() {
        }

        @Override
        public void onAddNewEventRequested() {
        }

        @Override
        public void onEventSelected(String clickCheckBoxText, long eventIncomeExpenseClickValue) {
            EventDialog.this.eventText = clickCheckBoxText;
            EventDialog.this.eventValue = eventIncomeExpenseClickValue;
        }
    }

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            EventDialogAdapter eventDialogAdapter = new EventDialogAdapter(EventDialog.this.getActivity(), (List) hkbCategory, EventDialog.this.eventValue, EventDialog.this.eventText, EventDialog.this.eventIncomeExpenseClickListenerHandler);
            EventDialog.this.recyclerView.setLayoutManager(new LinearLayoutManager(EventDialog.this.getActivity()));
            EventDialog.this.recyclerView.setAdapter(eventDialogAdapter);
            return null;
        }
    }

    @SuppressLint({"ValidFragment"})
    public EventDialog(EventIncomeExpenseClickListener eventIncomeExpenseClickListener, long eventValue, String eventText) {
        this.eventIncomeExpenseClickListener = eventIncomeExpenseClickListener;
        this.eventValue = eventValue;
        this.eventText = eventText;
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_create_new);
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_event);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.applyTextView = (TextView) viewInflate.findViewById(R.id.btn_apply);
    }

    private void requestActiveEvents() {
        EventWebService.loadActiveEvents(new PrefManager(getActivity()), 0, new ResponseHandler());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.applyTextView.setOnClickListener(this);
    }

    @Override
    public void onAddNewEventRequested() {
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_apply) {
            this.eventIncomeExpenseClickListener.onEventSelected(this.eventText, this.eventValue);
            getDialog().dismiss();
        } else if (id == R.id.btn_create_new) {
            this.eventIncomeExpenseClickListener.onAddNewEventRequested();
            getDialog().dismiss();
        } else {
            if (id != R.id.iv_close) {
                return;
            }
            getDialog().dismiss();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_event, viewGroup, false);
        bindViews(viewInflate);
        setupClickListeners();
        requestActiveEvents();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    @Override
    public void onEventSelected(String clickCheckBoxText, long eventValue) {
    }

    public EventDialog() {
    }
}
