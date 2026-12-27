package com.iamfaizankhalid.hysabkytab.adapters;

import android.app.Dialog;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentOpeningBalance;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.listeners.SelectedAccountActionListener;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.List;

public class AccountsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    int accountsValue;

    private int accountListMode;

    private List<Hkb_account> accountList;

    private Context accountsContext;

    private SelectedAccountActionListener selectedAccountActionListener;

    private long selectedAccountId;
    private Boolean falseValue;
    private ImageCompat.Options options;

    private void selectAccount(int clickValue) {
        Hkb_account account = this.accountList.get(clickValue);
        if (account != null) {
            this.selectedAccountId = account.getId().longValue();
            this.selectedAccountActionListener.setAccTypePerson(String.valueOf(account.getId()), account.getTitle(), clickValue, this.falseValue);
            this.accountsValue = clickValue;
            TransactionActivity.accountCategorySelectedListener.onAccountCategorySelected(account.getTitle(), account.getId().toString(), clickValue);
            notifyDataSetChanged();
        }
    }

    private void openOpeningBalance(int index) {
        Hkb_account account = this.accountList.get(index);
        if (account != null) {
            FragmentOpeningBalance fragmentOpeningBalance = new FragmentOpeningBalance();
            Bundle bundle = new Bundle();
            bundle.putString("acc_type", "Bank");
            bundle.putString("bank_name", account.getTitle());
            bundle.putString("box_icon", account.getBoxicon());
            fragmentOpeningBalance.setArguments(bundle);
            BaseActivity.pushFragment(fragmentOpeningBalance);
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView textView;

        private FloatingActionButton button;

        private View viewHolderView;

        public ViewHolder(AccountsAdapter accountsAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.button = (FloatingActionButton) viewHolderValue.findViewById(R.id.iv_account);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_title);
        }
    }

    public class AccountItemViewHolder extends RecyclerView.ViewHolder {

        private final RelativeLayout relativeLayout;

        private final RelativeLayout circularBgSolidRelativeLayout;

        public TextView accountTextView;

        private LinearLayout linearLayout;

        private ImageView imageView;

        private View accountView;

        public AccountItemViewHolder(AccountsAdapter accountsAdapter, View accountItemView) {
            super(accountItemView);
            this.accountView = accountItemView;
            this.linearLayout = (LinearLayout) accountItemView.findViewById(R.id.ll_main);
            this.imageView = (ImageView) accountItemView.findViewById(R.id.iv_account);
            this.accountTextView = (TextView) accountItemView.findViewById(R.id.tv_account);
            this.relativeLayout = (RelativeLayout) accountItemView.findViewById(R.id.circular_bg);
            this.circularBgSolidRelativeLayout = (RelativeLayout) accountItemView.findViewById(R.id.circular_bg_solid);
        }
    }

    public class BankAccountViewHolder extends RecyclerView.ViewHolder {

        public TextView bankTextView;

        private LinearLayout mainLinearLayout;

        private ImageView accountImageView;

        private View bankView;

        private RelativeLayout circularBgRelativeLayout;

        private RelativeLayout bankRelativeLayout;

        public BankAccountViewHolder(AccountsAdapter accountsAdapter, View bankAccountView) {
            super(bankAccountView);
            this.bankView = bankAccountView;
            this.accountImageView = (ImageView) bankAccountView.findViewById(R.id.iv_account);
            this.bankTextView = (TextView) bankAccountView.findViewById(R.id.tv_account);
            this.circularBgRelativeLayout = (RelativeLayout) bankAccountView.findViewById(R.id.circular_bg);
            this.bankRelativeLayout = (RelativeLayout) bankAccountView.findViewById(R.id.circular_bg_solid);
            this.mainLinearLayout = (LinearLayout) bankAccountView.findViewById(R.id.ll_main);
        }
    }

    public AccountsAdapter(Context context, List<Hkb_account> list, SelectedAccountActionListener selectedAccountActionListener, FragmentManager fragmentManager, int accountListMode, Dialog dialog) {
        this.falseValue = Boolean.FALSE;
        this.accountsContext = context;
        this.accountList = list;
        this.selectedAccountActionListener = selectedAccountActionListener;
        this.accountListMode = accountListMode;
    }

    public int findSelectedAccountPosition() {
        for (int index = 0; index < this.accountList.size(); index++) {
            if (this.accountList.get(index).getId().longValue() == this.selectedAccountId) {
                return index;
            }
        }
        return 0;
    }

    public void setSelectedAccountId(long accountId) {
        this.selectedAccountId = accountId;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return this.accountList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == this.accountList.size()) {
            return 1;
        }
        return this.accountListMode == 1 ? 3 : 2;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        if (bindViewHolder instanceof BankAccountViewHolder) {
            Hkb_account hkb_account = this.accountList.get(bindValue);
            BankAccountViewHolder bankAccountViewHolder = (BankAccountViewHolder) bindViewHolder;
            bankAccountViewHolder.bankTextView.setText(hkb_account.getTitle());
            String boxicon = hkb_account.getBoxicon() == null ? "@drawable/accounts" : hkb_account.getBoxicon();
            int drawableResId = Utils.hasDrawable(boxicon, this.accountsContext);
            bankAccountViewHolder.bankView.setOnClickListener(clickedView -> selectAccount(bindValue));
            int highlightColor = ContextCompat.getColor(this.accountsContext, R.color.colorPrimaryDark);
            if (hkb_account.getAcctype().equalsIgnoreCase("Cash")) {
                bankAccountViewHolder.accountImageView.setImageResource(R.drawable.cashartboard);
            } else if (hkb_account.getAcctype().equalsIgnoreCase("Person")) {
                bankAccountViewHolder.accountImageView.setImageResource(R.drawable.personartboard);
            } else if (hkb_account.getAcctype().equalsIgnoreCase("Savings") || hkb_account.getAcctype().equalsIgnoreCase("Saving")) {
                bankAccountViewHolder.accountImageView.setImageResource(R.drawable.saving_plan);
            } else {
                ImageCompat.createRequestFromContext(this.accountsContext).createRequestFromValue(Integer.valueOf(drawableResId)).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.accounts)).loadInto(bankAccountViewHolder.accountImageView);
            }
            if (this.selectedAccountId == this.accountList.get(bindValue).getId().longValue()) {
                ViewUtils.tintRelativeLayoutBackground(bankAccountViewHolder.bankRelativeLayout, 0);
                ViewUtils.tintRelativeLayoutBackground(bankAccountViewHolder.circularBgRelativeLayout, highlightColor);
                ViewUtils.tintLinearLayoutBackground(bankAccountViewHolder.mainLinearLayout, ContextCompat.getColor(this.accountsContext, R.color.colorPrimaryDark));
                return;
            } else {
                ViewUtils.tintRelativeLayoutBackground(bankAccountViewHolder.circularBgRelativeLayout, ContextCompat.getColor(this.accountsContext, R.color.hk_grey));
                ViewUtils.tintRelativeLayoutBackground(bankAccountViewHolder.bankRelativeLayout, -1);
                ViewUtils.tintRelativeLayoutBackground(bankAccountViewHolder.circularBgRelativeLayout, ContextCompat.getColor(this.accountsContext, R.color.white));
                return;
            }
        }
        if (bindViewHolder instanceof ViewHolder) {
            ViewHolder viewHolder = (ViewHolder) bindViewHolder;
            viewHolder.button.setImageResource(Utils.hasDrawable(this.accountList.get(bindValue).getBoxicon(), this.accountsContext));
            viewHolder.textView.setText(this.accountList.get(bindValue).getTitle());
            viewHolder.viewHolderView.setOnClickListener(clickedView -> openOpeningBalance(bindValue));
            return;
        }
        if (bindViewHolder instanceof AccountItemViewHolder) {
            if (this.accountListMode != 1) {
                AccountItemViewHolder accountItemViewHolder = (AccountItemViewHolder) bindViewHolder;
                accountItemViewHolder.accountTextView.setText("Add Account");
                ViewUtils.tintLinearLayoutBackground(accountItemViewHolder.linearLayout, 0);
                accountItemViewHolder.imageView.setImageResource(R.drawable.ic_add_black_24dp);
                ViewUtils.tintRelativeLayoutBackground(accountItemViewHolder.relativeLayout, ContextCompat.getColor(this.accountsContext, R.color.white));
                ViewUtils.tintRelativeLayoutBackground(accountItemViewHolder.circularBgSolidRelativeLayout, -1);
                accountItemViewHolder.imageView.setColorFilter(ContextCompat.getColor(this.accountsContext, R.color.hk_black), PorterDuff.Mode.SRC_ATOP);
                accountItemViewHolder.accountTextView.setTextColor(ContextCompat.getColor(this.accountsContext, R.color.hk_black));
                accountItemViewHolder.accountView.setOnClickListener(clickedView -> this.selectedAccountActionListener.setAccTypePerson("0", "", -1, this.falseValue));
                return;
            }
            AccountItemViewHolder bindAccountItemViewHolder = (AccountItemViewHolder) bindViewHolder;
            bindAccountItemViewHolder.accountTextView.setText("View All");
            bindAccountItemViewHolder.accountTextView.setVisibility(View.VISIBLE);
            ViewUtils.tintLinearLayoutBackground(bindAccountItemViewHolder.linearLayout, 0);
            bindAccountItemViewHolder.imageView.setImageResource(R.drawable.ic_keyboard_arrow_right_black_24dp);
            ViewUtils.tintRelativeLayoutBackground(bindAccountItemViewHolder.relativeLayout, ContextCompat.getColor(this.accountsContext, R.color.transparent));
            ViewUtils.tintRelativeLayoutBackground(bindAccountItemViewHolder.circularBgSolidRelativeLayout, -1);
            bindAccountItemViewHolder.imageView.setColorFilter(ContextCompat.getColor(this.accountsContext, R.color.colorPrimaryDark), PorterDuff.Mode.SRC_ATOP);
            bindAccountItemViewHolder.accountTextView.setTypeface(Typeface.createFromAsset(this.accountsContext.getResources().getAssets(), "fonts/Montserrat-Bold.ttf"));
            bindAccountItemViewHolder.accountView.setOnClickListener(clickedView -> this.selectedAccountActionListener.setAccTypePerson("0", "", 0, this.falseValue));
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        this.options = new ImageCompat.Options().getThis();
        if (viewType == 2) {
            return new BankAccountViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_accounts, viewGroup, false));
        }
        return viewType == 3 ? new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_bank_accounts, viewGroup, false)) : new AccountItemViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_accounts, viewGroup, false));
    }

    public AccountsAdapter(Context context, List<Hkb_account> list, SelectedAccountActionListener selectedAccountActionListener, FragmentManager fragmentManager, int accountListMode, Dialog dialog, Boolean bool) {
        this.falseValue = Boolean.FALSE;
        this.accountsContext = context;
        this.accountList = list;
        this.selectedAccountActionListener = selectedAccountActionListener;
        this.accountListMode = accountListMode;
        this.falseValue = bool;
    }
}
