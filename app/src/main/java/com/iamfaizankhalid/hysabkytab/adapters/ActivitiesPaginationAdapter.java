package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentTransactionDetail;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.viewholders.ActivitiesItemHolder;
import com.orm.SugarRecord;
import java.util.Iterator;
import java.util.List;

public class ActivitiesPaginationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final long activitiesValue;

    private Context activitiesContext;

    private List<Hkb_voucher> voucherList;

    private String activitiesText;

    private PrefManager prefManager;

    private boolean activitiesFlag;

    private void openVoucherDetail(Hkb_voucher voucher) {
        Bundle bundle = new Bundle();
        bundle.putDouble("amount", voucher.getVch_amount());
        bundle.putDouble("account_id", voucher.getAccount_id());
        bundle.putDouble("category_id", voucher.getCategory_id());
        bundle.putString("account_name", voucher.getAccountname());
        bundle.putString("category_name", voucher.getCategroryname());
        bundle.putString("use_case", voucher.getUse_case());
        bundle.putInt("is_expense", QueryUtils.getVoucherTypeIndex(voucher.getVch_type(), null));
        bundle.putString("voucher", new Gson().toJson(voucher));
        FragmentTransactionDetail fragmentTransactionDetail = new FragmentTransactionDetail();
        fragmentTransactionDetail.setArguments(bundle);
        BaseActivity.pushFragment(fragmentTransactionDetail);
    }

    private void openTransferVoucherDetail(Hkb_voucher voucher, Hkb_voucher transferVoucher) {
        if (voucher.getUse_case() != null && voucher.getUse_case().equalsIgnoreCase("Savings")) {
            MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(this.activitiesContext);
            materialDialogBuilder.setTitle("Alert");
            materialDialogBuilder.setContent("Saving transactions can only be modified from savings module. ");
            materialDialogBuilder.setPositiveText("OKAY");
            materialDialogBuilder.getMaterialDialog();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putDouble("amount", voucher.getVch_amount());
        bundle.putDouble("account_id", voucher.getAccount_id());
        bundle.putDouble("category_id", transferVoucher.getAccount_id());
        bundle.putString("account_name", voucher.getAccountname());
        bundle.putString("category_name", transferVoucher.getAccountname());
        bundle.putString("use_case", voucher.getUse_case());
        bundle.putInt("is_expense", QueryUtils.getVoucherTypeIndex(voucher.getVch_type(), null));
        bundle.putString("voucher", new Gson().toJson(voucher));
        FragmentTransactionDetail fragmentTransactionDetail = new FragmentTransactionDetail();
        fragmentTransactionDetail.setArguments(bundle);
        BaseActivity.pushFragment(fragmentTransactionDetail);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final ProgressBar progressBar;

        public ViewHolder(ActivitiesPaginationAdapter activitiesPaginationAdapter, View viewHolderView) {
            super(viewHolderView);
            this.progressBar = (ProgressBar) viewHolderView.findViewById(R.id.progressBar);
        }
    }

    public ActivitiesPaginationAdapter(Context context, List<Hkb_voucher> list, String activitiesPaginationText, ActivityLongPressListener activityLongPressListener, long activitiesPaginationValue) {
        this.activitiesText = "";
        this.activitiesFlag = false;
        this.activitiesContext = context;
        this.voucherList = list;
        this.activitiesText = activitiesPaginationText;
        this.activitiesValue = activitiesPaginationValue;
    }

    private void removeVoucher(Hkb_voucher hkb_voucher) {
        int iIndexOf;
        if (hkb_voucher == null || (iIndexOf = this.voucherList.indexOf(hkb_voucher)) <= -1) {
            return;
        }
        this.voucherList.remove(iIndexOf);
        notifyItemRemoved(iIndexOf);
    }

    private void bindTransferActivity(ActivitiesItemHolder activitiesItemHolder, Hkb_voucher hkb_voucher) {
        activitiesItemHolder.categoryNameTextView.setText(Utils.getTransactionTypeLabel(hkb_voucher.getUse_case()));
        activitiesItemHolder.imageImageView.setImageResource(R.drawable.icon_transfer);
        activitiesItemHolder.imageImageView.setRotation(90.0f);
        activitiesItemHolder.descriptionTextView.setText(hkb_voucher.getDescription());
        if (hkb_voucher.getDescription() == null || hkb_voucher.getDescription().length() == 0) {
            activitiesItemHolder.descriptionTextView.setVisibility(View.GONE);
        } else {
            activitiesItemHolder.descriptionTextView.setVisibility(View.VISIBLE);
        }
        if (this.activitiesValue > 0) {
            activitiesItemHolder.amountTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(hkb_voucher.getVch_amount(), this.prefManager.getFormatLimit().intValue(), false)));
        } else {
            activitiesItemHolder.amountTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(Math.abs(hkb_voucher.getVch_amount()), this.prefManager.getFormatLimit().intValue(), false)));
        }
        activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_voucher.getVch_date()));
        activitiesItemHolder.amountTextView.setTextColor(ContextCompat.getColor(this.activitiesContext, R.color.colorPrimaryDark));
        activitiesItemHolder.typeView.setBackgroundColor(ContextCompat.getColor(this.activitiesContext, R.color.income_acitivit));
        if (this.activitiesText.equalsIgnoreCase("Monthly")) {
            activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthWeekday(hkb_voucher.getVch_date()));
        }
        try {
            Hkb_voucher hkbVoucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(hkb_voucher.getRef_no()));
            if (hkbVoucher.getVch_amount() < 0.0d) {
                hkbVoucher = hkb_voucher;
            }
            activitiesItemHolder.textView.setText(String.format("%s > %s", hkb_voucher.getAccountname(), hkbVoucher.getAccountname()));
            Hkb_voucher transferVoucher = hkbVoucher;
            activitiesItemHolder.itemView.setOnClickListener(clickedView -> openTransferVoucherDetail(hkb_voucher, transferVoucher));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void appendVoucher(Hkb_voucher hkb_voucher) {
        this.voucherList.add(hkb_voucher);
        notifyItemInserted(this.voucherList.size() - 1);
    }

    public void appendVouchers(List<Hkb_voucher> list) {
        Iterator<Hkb_voucher> voucherIterator = list.iterator();
        while (voucherIterator.hasNext()) {
            appendVoucher(voucherIterator.next());
        }
    }

    public void appendLoadingRow() {
        this.activitiesFlag = true;
        appendVoucher(new Hkb_voucher());
    }

    public void clearVoucherList() {
        while (getItemCount() > 0) {
            removeVoucher(createVoucherFromValue(0));
        }
    }

    Hkb_voucher createVoucherFromValue(int size) {
        try {
            return this.voucherList.get(size);
        } catch (Exception unused) {
            return null;
        }
    }

    @Override
    public int getItemCount() {
        List<Hkb_voucher> list = this.voucherList;
        if (list == null) {
            return 0;
        }
        return list.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (this.activitiesFlag && position == this.voucherList.size() - 1) ? 0 : 1;
    }

    public void removeLoadingRow() {
        this.activitiesFlag = false;
        int size = this.voucherList.size() - 1;
        if (createVoucherFromValue(size) != null) {
            this.voucherList.remove(size);
            notifyItemRemoved(size);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        this.prefManager = new PrefManager(this.activitiesContext);
        if (!(bindViewHolder instanceof ActivitiesItemHolder)) {
            ((ViewHolder) bindViewHolder).progressBar.setVisibility(View.INVISIBLE);
            return;
        }
        Hkb_voucher hkb_voucher = this.voucherList.get(bindValue);
        if (hkb_voucher.getVch_amount() != 0.0d) {
            ActivitiesItemHolder activitiesItemHolder = (ActivitiesItemHolder) bindViewHolder;
            if (hkb_voucher.getVch_type() != null && hkb_voucher.getVch_type().equalsIgnoreCase("Transfer")) {
                bindTransferActivity(activitiesItemHolder, hkb_voucher);
                return;
            }
            if (hkb_voucher.getCategroryname() == null || hkb_voucher.getCategroryname().equals("")) {
                Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(hkb_voucher.getCategory_id()));
                if (hkb_category != null) {
                    activitiesItemHolder.categoryNameTextView.setText(hkb_category.getTitile());
                }
            } else {
                activitiesItemHolder.categoryNameTextView.setText(hkb_voucher.getCategroryname());
            }
            activitiesItemHolder.descriptionTextView.setText(hkb_voucher.getDescription());
            if (hkb_voucher.getDescription() == null || hkb_voucher.getDescription().length() == 0) {
                activitiesItemHolder.descriptionTextView.setVisibility(View.GONE);
            } else {
                activitiesItemHolder.descriptionTextView.setVisibility(View.VISIBLE);
            }
            activitiesItemHolder.amountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(hkb_voucher.getVch_amount(), this.prefManager.getFormatLimit().intValue(), false));
            activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_voucher.getVch_date()));
            activitiesItemHolder.textView.setText(hkb_voucher.getAccountname());
            Hkb_account hkb_account = (Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(hkb_voucher.getAccount_id()));
            if (hkb_account != null) {
                activitiesItemHolder.textView.setText(hkb_account.getTitle());
                if (hkb_account.getActive() == 2) {
                    activitiesItemHolder.textView.setText(Html.fromHtml(hkb_account.getTitle() + "<font color=red>(Deleted)</font>"));
                }
            }
            if (DataSyncService.createCategoryFromValue(hkb_voucher.getCategory_id()) != null) {
                activitiesItemHolder.imageImageView.setImageResource(Utils.hasDrawable(DataSyncService.createCategoryFromValue(hkb_voucher.getCategory_id()).getBox_icon(), this.activitiesContext));
            }
            if (hkb_voucher.getVch_type().equals("Income")) {
                activitiesItemHolder.typeView.setBackgroundColor(ContextCompat.getColor(this.activitiesContext, R.color.income_acitivit));
            } else {
                activitiesItemHolder.typeView.setBackgroundColor(ContextCompat.getColor(this.activitiesContext, R.color.red));
            }
            if (hkb_voucher.getVch_amount() > 0.0d) {
                activitiesItemHolder.amountTextView.setTextColor(ContextCompat.getColor(this.activitiesContext, R.color.hk_black));
            } else {
                activitiesItemHolder.amountTextView.setTextColor(ContextCompat.getColor(this.activitiesContext, R.color.softRed));
            }
            if (hkb_voucher.getTravelmode() == 1) {
                activitiesItemHolder.travelAmountTextView.setVisibility(View.VISIBLE);
                activitiesItemHolder.travelAmountTextView.setText(String.format("%s %s", FormatUtils.formatAmount(hkb_voucher.getFcamount(), this.prefManager.getFormatLimit().intValue(), false), hkb_voucher.getFccurrency()));
            } else {
                activitiesItemHolder.travelAmountTextView.setVisibility(View.GONE);
            }
            if (this.activitiesText.equalsIgnoreCase("Monthly")) {
                activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthWeekday(hkb_voucher.getVch_date()));
            }
            Hkb_voucher detailVoucher = hkb_voucher;
            bindViewHolder.itemView.setOnClickListener(clickedView -> openVoucherDetail(detailVoucher));
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int activitiesPaginationValue) {
        if (activitiesPaginationValue == 0) {
            return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_loading, viewGroup, false));
        }
        if (activitiesPaginationValue != 1) {
            return null;
        }
        return new ActivitiesItemHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_activities, viewGroup, false));
    }
}
