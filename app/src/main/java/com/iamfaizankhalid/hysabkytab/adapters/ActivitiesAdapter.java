package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentTransactionDetail;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.viewholders.ActivitiesItemHolder;
import com.iamfaizankhalid.hysabkytab.viewholders.ActivitiesTotalTransactionsHolder;
import com.iamfaizankhalid.hysabkytab.viewholders.ActivitiesTransferHolder;
import com.orm.SugarRecord;
import java.util.List;

public class ActivitiesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final long activitiesValue;

    private Context activitiesContext;

    private List<Hkb_voucher> voucherList;

    private String activitiesText;

    private PrefManager prefManager;

    private ImageCompat.Options options;

    private void openActivityDetail(Hkb_voucher hkbVoucher) {
        if (hkbVoucher.getUse_case() != null && hkbVoucher.getUse_case().equalsIgnoreCase("Savings")) {
            MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(this.activitiesContext);
            materialDialogBuilder.setTitle("Alert");
            materialDialogBuilder.setContent("Saving transactions can only be modified from savings module. ");
            materialDialogBuilder.setPositiveText("OKAY");
            materialDialogBuilder.getMaterialDialog().show();
            return;
        }
        Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(hkbVoucher.getRef_no()));
        Bundle bundle = new Bundle();
        bundle.putDouble("amount", hkbVoucher.getVch_amount());
        bundle.putDouble("account_id", hkbVoucher.getAccount_id());
        bundle.putDouble("category_id", hkbVoucher.getCategory_id());
        bundle.putString("account_name", hkbVoucher.getAccountname());
        bundle.putString("category_name", hkbVoucher.getCategroryname());
        bundle.putString("use_case", hkbVoucher.getUse_case());
        bundle.putString("systemFlex4", hkbVoucher.getFlex4());
        bundle.putInt("is_expense", QueryUtils.getVoucherTypeIndex(hkbVoucher.getVch_type(), null));
        bundle.putString("voucher", new Gson().toJson(hkbVoucher));
        bundle.putString("voucherTo", new Gson().toJson(hkb_voucher));
        FragmentTransactionDetail fragmentTransactionDetail = new FragmentTransactionDetail();
        fragmentTransactionDetail.setArguments(bundle);
        BaseActivity.pushFragment(fragmentTransactionDetail);
    }

    public ActivitiesAdapter(Context context, List<Hkb_voucher> list, String activitiesText, ActivityLongPressListener activityLongPressListener, long activitiesValue) {
        this.activitiesText = "";
        this.activitiesContext = context;
        this.voucherList = list;
        this.activitiesText = activitiesText;
        this.activitiesValue = activitiesValue;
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
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return this.voucherList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return 1;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        try {
            this.prefManager = new PrefManager(this.activitiesContext);
            Hkb_voucher hkb_voucher = this.voucherList.get(bindValue);
            if (bindViewHolder instanceof ActivitiesItemHolder) {
                ActivitiesItemHolder activitiesItemHolder = (ActivitiesItemHolder) bindViewHolder;
                if (hkb_voucher.getVch_type() != null) {
                    if (hkb_voucher.getVch_type().equalsIgnoreCase("Transfer")) {
                        bindTransferActivity(activitiesItemHolder, hkb_voucher);
                    } else {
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
                            ((ActivitiesItemHolder) bindViewHolder).descriptionTextView.setVisibility(View.GONE);
                        } else {
                            ((ActivitiesItemHolder) bindViewHolder).descriptionTextView.setVisibility(View.VISIBLE);
                        }
                        activitiesItemHolder.amountTextView.setText(this.prefManager.getUserCurrecny() + " " + FormatUtils.formatAmount(hkb_voucher.getVch_amount(), this.prefManager.getFormatLimit().intValue(), false));
                        activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_voucher.getVch_date()));
                        activitiesItemHolder.textView.setText(hkb_voucher.getAccountname());
                        Hkb_account hkb_account = (Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(hkb_voucher.getAccount_id()));
                        if (hkb_account != null) {
                            activitiesItemHolder.textView.setText(hkb_account.getTitle());
                            if (hkb_account.getActive() == 2) {
                                activitiesItemHolder.textView.setText(Html.fromHtml(hkb_account.getTitle() + " <font color=red>(Deleted)</font>"));
                            }
                        }
                        if (DataSyncService.createCategoryFromValue(hkb_voucher.getCategory_id()) != null) {
                            ImageCompat.createRequestFromContext(this.activitiesContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(DataSyncService.createCategoryFromValue(hkb_voucher.getCategory_id()).getBox_icon(), this.activitiesContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.category)).loadInto(activitiesItemHolder.imageImageView);
                            if (activitiesItemHolder.imageImageView.getRotation() != 0.0d) {
                                activitiesItemHolder.imageImageView.setRotation(0.0f);
                            }
                        }
                        activitiesItemHolder.typeView.setBackgroundColor(ContextCompat.getColor(this.activitiesContext, R.color.income_acitivit));
                        if (hkb_voucher.getVch_amount() > 0.0d) {
                            activitiesItemHolder.amountTextView.setTextColor(ContextCompat.getColor(this.activitiesContext, R.color.colorPrimaryDark));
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
                    }
                    if (this.activitiesText.equalsIgnoreCase("Monthly")) {
                        activitiesItemHolder.dateTextView.setText(DateUtils.formatDateToDayMonthWeekday(hkb_voucher.getVch_date()));
                    }
                    bindViewHolder.itemView.setOnClickListener(clickedView -> openActivityDetail(hkb_voucher));
                }
            }
        } catch (Exception unused) {
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int activitiesValue) {
        this.options = new ImageCompat.Options().getThis();
        if (activitiesValue == 0) {
            return new ActivitiesTransferHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_transfer, viewGroup, false));
        }
        return activitiesValue == 1 ? new ActivitiesItemHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_activities, viewGroup, false)) : new ActivitiesTotalTransactionsHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_total_transactions, viewGroup, false));
    }
}
