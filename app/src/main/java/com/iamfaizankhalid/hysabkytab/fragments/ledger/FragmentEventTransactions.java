package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.ActivitiesModel;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ProgressBarUtils;

public class FragmentEventTransactions extends BaseFragment implements ActivityLongPressListener, View.OnClickListener {


    private TextView textView;
    private RecyclerView recyclerView;
    private Hkb_event event;
    private TextView eventNameTextView;
    private TextView endDateTextView;
    private TextView startDateTextView;
    private TextView eventDesciptionTextView;
    private ProgressBar progressBar;
    private LinearLayout linearLayout;
    private ImageView moreImageView;
    private TextView titleTextView;
    ButtonClickListener buttonClickListener = new ButtonClickListenerHandler();
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();


    class ButtonClickListenerHandler implements ButtonClickListener {


        
        class ResponseHandler implements WebServiceResponseInterface {
            ResponseHandler() {
            }

            @Override
            public void onWebServiceError(String errorMessage) {
            }

            @Override
            public <T> T[] onWebServiceResult(T hkbCategory) {
                FragmentEventTransactions.this.getActivity().getSupportFragmentManager().popBackStack();
                return null;
            }
        }

        ButtonClickListenerHandler() {
        }

        @Override
        public void hasSaving() {
            int sync = FragmentEventTransactions.this.event.getSync();
            FragmentEventTransactions.this.event.setActive(0);
            FragmentEventTransactions.this.event.setSync(0);
            DataSyncService.saveEventLocally(FragmentEventTransactions.this.event, new PrefManager(FragmentEventTransactions.this.getActivity()), true, sync, new ResponseHandler());
        }
    }


    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            ProgressBarUtils.hideProgressBar(FragmentEventTransactions.this.progressBar, FragmentEventTransactions.this.getActivity());
            FragmentEventTransactions.this.recyclerView.setVisibility(View.GONE);
            FragmentEventTransactions.this.linearLayout.setVisibility(View.VISIBLE);
        }


        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentEventTransactions.this.progressBar, FragmentEventTransactions.this.getActivity());
            ActivitiesModel activitiesModel = (ActivitiesModel) hkbCategory;
            if (activitiesModel.getVoucherList().size() <= 0) {
                onWebServiceError("");
                return null;
            }
            ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(FragmentEventTransactions.this.getActivity(), activitiesModel.getVoucherList(), "", FragmentEventTransactions.this, 0L);
            FragmentEventTransactions.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentEventTransactions.this.getActivity()));
            FragmentEventTransactions.this.recyclerView.setAdapter(activitiesAdapter);
            return null;
        }
    }


    private boolean onEventMenuItemClick(Hkb_event hkbEvent, MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.edit) {
            Bundle bundle = new Bundle();
            bundle.putString("event", new Gson().toJson(hkbEvent));
            FragmentAddEvent fragmentAddEvent = new FragmentAddEvent();
            fragmentAddEvent.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddEvent);
        } else {
            Bundle menuBundle = new Bundle();
            menuBundle.putString("title", "Delete this event?");
            menuBundle.putString("desc", "This will delete the following transaction and all its data from your transaction history");
            menuBundle.putString("action", "DELETE EVENT");
            menuBundle.putBoolean("is_delete", true);
            OneButtonDialog oneButtonDialog = new OneButtonDialog(this.buttonClickListener);
            oneButtonDialog.setArguments(menuBundle);
            oneButtonDialog.show(this.getFragmentManager(), "");
        }
        return true;
    }

    private void getEvent() {
        if (getArguments() != null) {
            this.event = (Hkb_event) new Gson().fromJson(getArguments().getString("event"), Hkb_event.class);
        }
    }

    private void applyEventTransactionsToolbar() {
        ToolbarController.configureToolbar(getActivity(), "event_transactions");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_event_transaction);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_saving);
        this.eventNameTextView = (TextView) viewInflate.findViewById(R.id.tv_event_name);
        this.startDateTextView = (TextView) viewInflate.findViewById(R.id.tv_start_date);
        this.endDateTextView = (TextView) viewInflate.findViewById(R.id.tv_end_date);
        this.eventDesciptionTextView = (TextView) viewInflate.findViewById(R.id.tv_event_desciption);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_placeholder);
        this.moreImageView = (ImageView) viewInflate.findViewById(R.id.iv_more);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private void bindEventData() {
        this.eventNameTextView.setText(this.event.getName());
        this.startDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.event.getStartdate()));
        this.endDateTextView.setText(DateUtils.formatDateToDayMonthYear(this.event.getEnddate()));
        this.eventDesciptionTextView.setText(this.event.getDesc());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.moreImageView.setOnClickListener(this);
    }

    private void loadEventTransactions() {
        ProgressBarUtils.showProgressBar(this.progressBar, getActivity());
        DataSyncService.loadActivitiesModel(new PrefManager(getActivity()), "", "", "ALL_TIME", "0", this.event.getId().longValue(), 0L, 0L, "", "", "", "vchyear desc,month DESC,vchday desc", this.webServiceResponseHandler);
    }

    private void updateEventTitle() {
        this.titleTextView.setText(this.event.getName());
    }

    private void showEventOptionsMenu(ImageView imageView, Hkb_event hkb_event, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(getActivity(), imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        popupMenu.getMenu().getItem(1).setTitle("Delete");
        popupMenu.setOnMenuItemClickListener(menuItem -> onEventMenuItemClick(hkb_event, menuItem));
        popupMenu.show();
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_add_saving) {
            BaseActivity.pushFragment(new FragmentAddEvent());
        } else {
            if (id != R.id.iv_more) {
                return;
            }
            showEventOptionsMenu(this.moreImageView, this.event, new PrefManager(getActivity()));
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_event_transaction, viewGroup, false);
        getEvent();
        setRecyclerView(viewInflate);
        applyEventTransactionsToolbar();
        updateEventTitle();
        loadEventTransactions();
        setupClickListeners();
        bindEventData();
        return viewInflate;
    }

}
