package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentOpeningBalance;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class AllBanksAdapter extends RecyclerView.Adapter<AllBanksAdapter.ViewHolder> {


    private List<Hkb_account> accountList;


    private Context allContext;


    private void openOpeningBalance(int index) {
        Hkb_account account = this.accountList.get(index);
        FragmentOpeningBalance fragmentOpeningBalance = new FragmentOpeningBalance();
        Bundle bundle = new Bundle();
        bundle.putString("acc_type", "Bank");
        bundle.putString("bank_name", account.getTitle());
        bundle.putString("box_icon", account.getBoxicon());
        fragmentOpeningBalance.setArguments(bundle);
        BaseActivity.pushFragment(fragmentOpeningBalance);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final CircleImageView imageView;


        private TextView textView;


        private View viewHolderView;

        public ViewHolder(AllBanksAdapter allBanksAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_bank_name);
            this.imageView = (CircleImageView) viewHolderValue.findViewById(R.id.iv_bank_icon);
        }
    }

    public AllBanksAdapter(Context context, List<Hkb_account> list, SelectionListener selectionCallback) {
        this.allContext = context;
        this.accountList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.textView.setText(this.accountList.get(bindValue).getTitle());
        viewHolder.imageView.setImageResource(Utils.hasDrawable(this.accountList.get(bindValue).getBoxicon(), this.allContext));
        viewHolder.viewHolderView.setOnClickListener(clickedView -> openOpeningBalance(bindValue));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int allBanksValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_abank, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.accountList.size();
    }
}
