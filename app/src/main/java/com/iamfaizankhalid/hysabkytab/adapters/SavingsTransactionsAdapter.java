package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddSavingTransaction;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.SavingWebService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.orm.SugarRecord;
import java.util.List;

public class SavingsTransactionsAdapter extends RecyclerView.Adapter<SavingsTransactionsAdapter.ViewHolder> {

    private final Hkb_goal goal;

    private final List<Hkb_goal_trx> goal_trxList;

    private final Context savingsContext;

    private ImageCompat.Options options;

    private class DeleteSavingTransactionResponseHandler implements WebServiceResponseInterface {
        private final Hkb_goal_trx goalTrx;
        private final boolean triggerSync;

        DeleteSavingTransactionResponseHandler(Hkb_goal_trx goalTrx, int clickValue) {
            this.goalTrx = goalTrx;
            this.triggerSync = clickValue == 0;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            this.goalTrx.setSync(0);
            this.goalTrx.setActive(0);
            this.goalTrx.save();
            BaseActivity.popFragmentBackStack();
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            this.goalTrx.setSync(1);
            this.goalTrx.setActive(0);
            this.goalTrx.save();
            if (this.triggerSync) {
                MainActivity.mutableLiveData.setValue(Boolean.TRUE);
            }
            BaseActivity.popFragmentBackStack();
            return null;
        }
    }

    private void deleteSavingTransaction(Hkb_goal_trx goalTrx, int clickValue) {
        if (QueryUtils.getAccountSyncState(goalTrx.getAccount_id()) == 1 && QueryUtils.getGoalSyncState(goalTrx.getGoalid()) == 1) {
            SavingWebService.hasSaving(goalTrx, this.savingsContext, new DeleteSavingTransactionResponseHandler(goalTrx, clickValue));
            return;
        }
        Hkb_voucher[] hkb_voucherArr = new Hkb_voucher[2];
        Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(goalTrx.getHkbvchid()));
        hkb_voucher.setActive(0);
        hkb_voucherArr[0] = hkb_voucher;
        hkb_voucherArr[0].save();
        String ref_no = hkb_voucher.getRef_no();
        if (hkb_voucher.getRef_no() != null && hkb_voucher.getRef_no().contains("Saving")) {
            ref_no = hkb_voucher.getRef_no().split("_")[1];
        }
        Hkb_voucher hkbVoucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(Double.valueOf(Double.parseDouble(ref_no)).longValue()));
        hkbVoucher.setActive(0);
        hkb_voucherArr[1] = hkbVoucher;
        hkb_voucherArr[1].save();
        goalTrx.setSync(0);
        goalTrx.setActive(0);
        goalTrx.save();
        BaseActivity.popFragmentBackStack();
        MainActivity.mutableLiveData.setValue(Boolean.FALSE);
    }

    private void handleGoalTransactionMenuItem(MenuItem menuItem, Hkb_goal_trx goalTrx) {
        if (menuItem.getItemId() == R.id.edit) {
            Bundle bundle = new Bundle();
            bundle.putString("goal_trx", new Gson().toJson(goalTrx));
            FragmentAddSavingTransaction fragmentAddSavingTransaction = new FragmentAddSavingTransaction();
            fragmentAddSavingTransaction.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddSavingTransaction);
            return;
        }
        Bundle menuBundle = new Bundle();
        menuBundle.putString("title", "Delete Saving Transaction?");
        menuBundle.putString("desc", "This will delete the following saving transaction");
        menuBundle.putString("action", "DELETE");
        OneButtonDialog oneButtonDialog = new OneButtonDialog(() -> deleteSavingTransaction(goalTrx, goalTrx.getSync()));
        oneButtonDialog.setArguments(menuBundle);
        oneButtonDialog.show(BaseActivity.getAppFragmentManager(), "");
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final ImageView moreImageView;

        public TextView textView;

        public ImageView imageImageView;

        public TextView categoryNameTextView;

        public TextView dateTextView;

        public TextView amountTextView;

        public ViewHolder(SavingsTransactionsAdapter viewHolderSavingsTransactionsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.imageImageView = (ImageView) viewHolderView.findViewById(R.id.iv_image);
            this.categoryNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_category_name);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_account_name);
            this.dateTextView = (TextView) viewHolderView.findViewById(R.id.tv_date);
            this.amountTextView = (TextView) viewHolderView.findViewById(R.id.tv_amount);
            this.moreImageView = (ImageView) viewHolderView.findViewById(R.id.iv_more);
        }
    }

    public SavingsTransactionsAdapter(Context context, List<Hkb_goal_trx> list, Hkb_goal hkb_goal) {
        this.savingsContext = context;
        this.goal_trxList = list;
        this.goal = hkb_goal;
    }

    public void showGoalTransactionOptionsMenu(ImageView imageView, Hkb_goal_trx hkb_goal_trx, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(this.savingsContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        popupMenu.getMenu().getItem(0).setVisible(false);
        popupMenu.getMenu().getItem(1).setTitle("Delete");
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            handleGoalTransactionMenuItem(menuItem, hkb_goal_trx);
            return true;
        });
        popupMenu.show();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        PrefManager prefManager = new PrefManager(this.savingsContext);
        Hkb_goal_trx hkb_goal_trx = this.goal_trxList.get(bindValue);
        ImageCompat.createRequestFromContext(this.savingsContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(this.goal.getIcon(), this.savingsContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.saving_goal)).loadInto(viewHolder.imageImageView);
        viewHolder.categoryNameTextView.setText(this.goal.getTitle());
        viewHolder.textView.setText(hkb_goal_trx.getDESCRIPTION());
        viewHolder.dateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_goal_trx.getTrx_date()));
        viewHolder.amountTextView.setText(FormatUtils.formatAmount(hkb_goal_trx.getAmount(), prefManager.getFormatLimit().intValue(), true));
        viewHolder.moreImageView.setOnClickListener(clickedView -> showGoalTransactionOptionsMenu(viewHolder.moreImageView, hkb_goal_trx, null));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int savingsTransactionsValue) {
        View viewInflate = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_saving_transactions, viewGroup, false);
        this.options = new ImageCompat.Options().getThis();
        return new ViewHolder(this, viewInflate);
    }

    @Override
    public int getItemCount() {
        return this.goal_trxList.size();
    }
}
