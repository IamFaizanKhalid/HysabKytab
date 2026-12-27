package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.RecordSyncedUnsyncedAdapter;
import com.iamfaizankhalid.hysabkytab.listeners.SyncRecordsListener;
import com.iamfaizankhalid.hysabkytab.models.UnsyncedRecordListModel;
import java.util.ArrayList;

public class SyncedUnsyncedDialog extends DialogFragment implements View.OnClickListener {


    private ImageView imageView;
    private RecyclerView recyclerView;
    private TextView textView;
    private TextView syncNowTextView;
    private TextView syncedUnsyncedTitleTextView;
    private TextView infoDetailTextView;
    private SyncRecordsListener syncRecordsListener;
    private int syncedValue;
    private RecordSyncedUnsyncedAdapter adapter;
    private ArrayList<String> textList = new ArrayList<>();
    private boolean syncedFlag;
    UnsyncedRecordListModel unsyncedRecordListModel;
    private int syncedUnsyncedValue;
    private int syncedAccountsCount;
    private int syncedGoalsCount;
    private int syncedGoalTransactionsCount;
    private int syncedEventsCount;
    private int syncedBudgetsCount;
    private int syncedCategoriesCount;
    private ProgressBar progressBar;

    @SuppressLint({"ValidFragment"})
    public SyncedUnsyncedDialog(UnsyncedRecordListModel unsyncedRecordListModel, int syncedValueDetail, SyncRecordsListener syncRecordsListener) {
        this.unsyncedRecordListModel = unsyncedRecordListModel;
        this.syncedValue = syncedValueDetail;
        this.syncRecordsListener = syncRecordsListener;
    }

    private void bindSyncStatusContent() {
        if (this.syncedFlag) {
            this.textView.setText("Dismiss");
            this.textView.setTextColor(getActivity().getResources().getColor(R.color.colorPrimary));
            this.syncNowTextView.setVisibility(View.GONE);
            this.recyclerView.setVisibility(View.GONE);
            this.syncedUnsyncedTitleTextView.setText("Backup Alert");
            this.infoDetailTextView.setVisibility(View.VISIBLE);
            this.infoDetailTextView.setMovementMethod(LinkMovementMethod.getInstance());
            return;
        }
        this.infoDetailTextView.setVisibility(View.GONE);
        int bindValue = this.syncedValue;
        if (bindValue != 1 && bindValue == 3) {
            this.syncNowTextView.setVisibility(View.GONE);
            this.textView.setText("Dismiss");
            this.syncedUnsyncedTitleTextView.setText("Synced Records");
        }
        this.adapter = new RecordSyncedUnsyncedAdapter(getActivity(), this.textList, this.syncedValue);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(this.adapter);
        if (this.textList.size() == 0) {
            this.recyclerView.setVisibility(View.GONE);
            this.progressBar.setVisibility(View.VISIBLE);
        } else {
            this.recyclerView.setVisibility(View.VISIBLE);
            this.progressBar.setVisibility(View.GONE);
        }
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_records_synced_unsynced);
        this.syncedUnsyncedTitleTextView = (TextView) viewInflate.findViewById(R.id.tv_synced_unsynced_title);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_cancel);
        this.syncNowTextView = (TextView) viewInflate.findViewById(R.id.tv_sync_now);
        this.infoDetailTextView = (TextView) viewInflate.findViewById(R.id.tv_info_detail);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.pb_loading);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.syncNowTextView.setOnClickListener(this);
    }

    public ArrayList<String> getTextList() {
        this.textList = new ArrayList<>();
        int size = this.unsyncedRecordListModel.getVoucherList().size();
        this.syncedUnsyncedValue = size;
        if (size > 0) {
            this.textList.add(this.syncedUnsyncedValue + " Transactions");
        }
        int accountCount = this.unsyncedRecordListModel.accountList.size();
        this.syncedAccountsCount = accountCount;
        if (accountCount > 0) {
            this.textList.add(this.syncedAccountsCount + " Accounts");
        }
        int eventCount = this.unsyncedRecordListModel.eventList.size();
        this.syncedEventsCount = eventCount;
        if (eventCount > 0) {
            this.textList.add(this.syncedEventsCount + " Events");
        }
        int goalCount = this.unsyncedRecordListModel.goalList.size();
        this.syncedGoalsCount = goalCount;
        if (goalCount > 0) {
            this.textList.add(this.syncedGoalsCount + " Goals");
        }
        int goalTransactionCount = this.unsyncedRecordListModel.goal_trxList.size();
        this.syncedGoalTransactionsCount = goalTransactionCount;
        if (goalTransactionCount > 0) {
            this.textList.add(this.syncedGoalTransactionsCount + " Goal transaction");
        }
        int budgetCount = this.unsyncedRecordListModel.budgetList.size();
        this.syncedBudgetsCount = budgetCount;
        if (budgetCount > 0) {
            this.textList.add(this.syncedBudgetsCount + " Budgets");
        }
        int categoryCount = this.unsyncedRecordListModel.categoryList.size();
        this.syncedCategoriesCount = categoryCount;
        if (categoryCount > 0) {
            this.textList.add(this.syncedCategoriesCount + " Categories");
        }
        return this.textList;
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.iv_close || id == R.id.tv_cancel) {
            dismiss();
        } else {
            if (id != R.id.tv_sync_now) {
                return;
            }
            this.syncRecordsListener.onSyncRequested();
            dismiss();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_synced_unsynced_records, viewGroup, false);
        if (this.unsyncedRecordListModel != null) {
            getTextList();
        }
        setRecyclerView(viewInflate);
        bindSyncStatusContent();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.dialog_inset);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public SyncedUnsyncedDialog(boolean syncedUnsyncedFlag) {
        this.syncedFlag = syncedUnsyncedFlag;
    }
}
