package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentActivities;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class AllAccountsAdapter extends RecyclerView.Adapter<AllAccountsAdapter.ViewHolder> {


    private final Context allContext;


    private final List<Hkb_account> accountList;


    private ImageCompat.Options options;


    private void openAccountActivities(Hkb_account hkbAccount) {
        Bundle bundle = new Bundle();
        bundle.putString("account", new Gson().toJson(hkbAccount));
        bundle.putString("account_name", hkbAccount.getTitle());
        bundle.putString("account_type", hkbAccount.getAcctype());
        bundle.putDouble("closing_balance", hkbAccount.getBalance_amount());
        bundle.putLong("category_id", 0L);
        FragmentActivities fragmentActivities = new FragmentActivities();
        fragmentActivities.setArguments(bundle);
        BaseActivity.pushFragment(fragmentActivities);
    }

    private class ActivationResponseHandler implements WebServiceResponseInterface {
        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            AllAccountsAdapter.this.notifyDataSetChanged();
            return null;
        }
    }

    private void activateAccount(Hkb_account hkbAccount, PrefManager prefManager) {
        int sync = hkbAccount.getSync();
        hkbAccount.setSync(0);
        hkbAccount.setActive(1);
        DataSyncService.saveAccountLocally(hkbAccount, prefManager, true, sync, new ActivationResponseHandler());
    }

    private void showAccountActivationDialog(Hkb_account hkbAccount, PrefManager prefManager) {
        Bundle bundle = new Bundle();
        bundle.putString("title", "Activate account?");
        bundle.putString("desc", "This will activate your account");
        bundle.putString("action", "ACTIVATE ACCOUNT");
        OneButtonDialog oneButtonDialog = new OneButtonDialog(() -> activateAccount(hkbAccount, prefManager));
        oneButtonDialog.setArguments(bundle);
        oneButtonDialog.show(BaseActivity.getAppFragmentManager(), "");
    }

    public class ViewHolder extends RecyclerView.ViewHolder {


        private final CircleImageView accountIconImageView;


        private final TextView textView;


        private final TextView accountBalanceTextView;


        private final ImageView moreImageView;

        public ViewHolder(AllAccountsAdapter allAccountsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.accountIconImageView = (CircleImageView) viewHolderView.findViewById(R.id.iv_account_icon);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_account_name);
            this.accountBalanceTextView = (TextView) viewHolderView.findViewById(R.id.tv_account_balance);
            this.moreImageView = (ImageView) viewHolderView.findViewById(R.id.iv_more);
        }
    }

    public AllAccountsAdapter(Context context, List<Hkb_account> list) {
        this.allContext = context;
        this.accountList = list;
    }


    public void showAccountOptionsMenu(ImageView imageView, Hkb_account hkb_account, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(this.allContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        popupMenu.getMenu().getItem(0).setVisible(false);
        popupMenu.getMenu().getItem(1).setTitle("Activate");
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == R.id.edit) {
                return true;
            }
            showAccountActivationDialog(hkb_account, prefManager);
            return true;
        });
        popupMenu.show();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        Hkb_account hkb_account = this.accountList.get(bindValue);
        PrefManager prefManager = new PrefManager(this.allContext);
        viewHolder.textView.setText(hkb_account.getTitle());
        viewHolder.accountBalanceTextView.setText(FormatUtils.formatAmount(hkb_account.getBalance_amount() + hkb_account.getOpeningbalance(), new PrefManager(this.allContext).getFormatLimit().intValue(), true));
        if (hkb_account.getActive() == 0) {
            viewHolder.textView.setText(Html.fromHtml(hkb_account.getTitle() + "<br> <font color=red>Deactivated</font>"));
            viewHolder.moreImageView.setVisibility(View.VISIBLE);
            viewHolder.moreImageView.setOnClickListener(clickedView -> showAccountOptionsMenu(viewHolder.moreImageView, hkb_account, prefManager));
        }
        if (hkb_account.getAcctype() == null || hkb_account.getAcctype().equalsIgnoreCase("Cash")) {
            viewHolder.accountIconImageView.setImageResource(R.drawable.cash_account);
        } else if (hkb_account.getAcctype().equalsIgnoreCase("Person")) {
            viewHolder.accountIconImageView.setImageResource(R.drawable.personal_inactive);
        } else if (hkb_account.getAcctype().equalsIgnoreCase("Savings")) {
            viewHolder.accountIconImageView.setImageResource(R.drawable.saving_plan);
        } else {
            ImageCompat.createRequestFromContext(this.allContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_account.getBoxicon(), this.allContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.accounts)).loadInto(viewHolder.accountIconImageView);
        }
        viewHolder.itemView.setOnClickListener(clickedView -> openAccountActivities(hkb_account));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int allAccountsValue) {
        this.options = new ImageCompat.Options().getThis();
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_all_account, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.accountList.size();
    }
}
