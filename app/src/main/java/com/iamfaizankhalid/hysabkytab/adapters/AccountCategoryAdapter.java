package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.dialogs.DeleteAccountDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddBudget;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentOpeningBalance;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentReceiveablePayable;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.BudgetWebService;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.ArrayList;
import java.util.List;

public class AccountCategoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements ButtonClickListener {

    private final Context accountContext;
    private String accountText;
    private String accountCategoryText;
    private String accountValue;
    private double accountAmount;
    private Hkb_account account;
    private Hkb_category category;
    private String accountCategoryValue;
    private double accountCategoryAmount;
    private double accountOutflowAmount;
    PrefManager prefManager;
    private FragmentManager fragmentManager;
    private ImageCompat.Options options;
    private AccountSelectionListener accountSelectionListener = (accountSelectionText, accountSelectionValue, accountValue) -> BaseActivity.popFragmentBackStack();
    WebServiceResponseInterface webServiceResponseHandler = new AccountDeleteResponseHandler();

    




    class ResponseHandler implements WebServiceResponseInterface {

        final RecyclerView.ViewHolder holder;

        

        ResponseHandler(RecyclerView.ViewHolder viewholder) {
            this.holder = viewholder;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            AccountCategoryAdapter.this.category = (Hkb_category) hkbCategory;
            ViewHolder viewHolder = (ViewHolder) this.holder;
            viewHolder.budgetAmountTextView.setText(FormatUtils.formatAmount(AccountCategoryAdapter.this.category.getBudget_amount(), AccountCategoryAdapter.this.prefManager.getFormatLimit().intValue(), false));
            viewHolder.budgetSpentTextView.setText(FormatUtils.formatAmount(AccountCategoryAdapter.this.category.getBalance_amount(), AccountCategoryAdapter.this.prefManager.getFormatLimit().intValue(), true) + "/");
            viewHolder.leftAmountTextView.setText(FormatUtils.formatAmount(AccountCategoryAdapter.this.category.getBudget_amount() - AccountCategoryAdapter.this.category.getBalance_amount(), AccountCategoryAdapter.this.prefManager.getFormatLimit().intValue(), true));
            ViewUtils.updateBalanceProgress(AccountCategoryAdapter.this.accountContext, (int) ((AccountCategoryAdapter.this.category.getBalance_amount() / AccountCategoryAdapter.this.category.getBudget_amount()) * 100.0d), viewHolder.progressBar, new TextView(AccountCategoryAdapter.this.accountContext));
            viewHolder.textView.setText(AccountCategoryAdapter.this.category.getTitile());
            viewHolder.moreImageView.setOnClickListener(clickedView -> AccountCategoryAdapter.this.showCategoryOptionsMenu(viewHolder.moreImageView, AccountCategoryAdapter.this.category));
            return null;
        }
    }


    private static class ToggleAccountResponseHandler implements WebServiceResponseInterface {
        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            BaseActivity.popFragmentBackStack();
            return null;
        }
    }

    private void toggleAccountActive(Hkb_account hkbAccount, PrefManager prefManager) {
        int sync = hkbAccount.getSync();
        if (hkbAccount.getActive() == 1) {
            hkbAccount.setActive(0);
        } else {
            hkbAccount.setActive(1);
        }
        hkbAccount.setSync(0);
        if (QueryUtils.getAccountSyncState(hkbAccount.getId().longValue()) == 1) {
            DataSyncService.saveAccountLocally(hkbAccount, prefManager, true, sync, new ToggleAccountResponseHandler());
        } else {
            hkbAccount.setSync(0);
            hkbAccount.save();
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
    }

    private void handleAccountMenuItem(MenuItem menuItem, Hkb_account hkbAccount, PrefManager prefManager) {
        if (menuItem.getItemId() == R.id.edit) {
            Bundle bundle = new Bundle();
            bundle.putString("acc_type", hkbAccount.getAcctype());
            bundle.putString("box_icon", hkbAccount.getBoxicon());
            bundle.putString("bank_name", hkbAccount.getBank_name());
            bundle.putString("account", new Gson().toJson(hkbAccount));
            bundle.putString("account_Id", String.valueOf(hkbAccount.getId()));
            bundle.putString("opening_balance", FormatUtils.formatAmount(this.accountAmount, prefManager.getFormatLimit().intValue(), false));
            if (hkbAccount.getAcctype().equalsIgnoreCase("Person")) {
                FragmentReceiveablePayable fragmentReceiveablePayable = new FragmentReceiveablePayable();
                fragmentReceiveablePayable.setArguments(bundle);
                BaseActivity.pushFragment(fragmentReceiveablePayable);
            } else {
                FragmentOpeningBalance fragmentOpeningBalance = new FragmentOpeningBalance();
                fragmentOpeningBalance.setArguments(bundle);
                BaseActivity.pushFragment(fragmentOpeningBalance);
            }
        } else if (menuItem.getItemId() == R.id.delete) {
            Bundle bundle = new Bundle();
            if (hkbAccount.getActive() == 1) {
                bundle.putString("title", "Deactivate account?");
                bundle.putString("desc", "This will deactivate the account, but the remaining balance (if any) will be included in your net worth and past transactions made from this account will remain visible in your history. You can reactivate this account at any time to make transactions with it again.");
                bundle.putString("action", "DEACTIVATE ACCOUNT");
            } else {
                bundle.putString("title", "Activate account?");
                bundle.putString("desc", "This will activate your account");
                bundle.putString("action", "ACTIVATE ACCOUNT");
            }
            OneButtonDialog oneButtonDialog = new OneButtonDialog(() -> toggleAccountActive(hkbAccount, prefManager));
            oneButtonDialog.setArguments(bundle);
            oneButtonDialog.show(this.fragmentManager, "");
        } else {
            Bundle menuValue = new Bundle();
            menuValue.putDouble("amount", QueryUtils.calculateBalanceForPeriod(hkbAccount.getId().longValue(), 0L, 0, "ALL_TIME", "", "", "", "", "", "", ""));
            menuValue.putString("account", new Gson().toJson(hkbAccount));
            DeleteAccountDialog deleteAccountDialog = new DeleteAccountDialog(this.accountSelectionListener);
            deleteAccountDialog.setArguments(menuValue);
            deleteAccountDialog.show(this.fragmentManager, "");
        }
    }

    class AccountDeleteResponseHandler implements WebServiceResponseInterface {
        @Override
        public void onWebServiceError(String accountDeleteResponseText) {
            BaseActivity.popFragmentBackStack();
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            BaseActivity.popFragmentBackStack();
            return null;
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final ProgressBar progressBar;

        private final ImageView moreImageView;

        private TextView textView;

        private TextView budgetSpentTextView;

        private TextView budgetAmountTextView;

        private TextView leftAmountTextView;

        public ViewHolder(AccountCategoryAdapter accountCategoryAdapter, View viewHolderView) {
            super(viewHolderView);
            this.budgetSpentTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_spent);
            this.budgetAmountTextView = (TextView) viewHolderView.findViewById(R.id.tv_budget_amount);
            this.leftAmountTextView = (TextView) viewHolderView.findViewById(R.id.tv_left_amount);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_category_name);
            this.progressBar = (ProgressBar) viewHolderView.findViewById(R.id.progressBar);
            this.moreImageView = (ImageView) viewHolderView.findViewById(R.id.iv_more);
        }
    }

    public class AccountCategoryViewHolder extends RecyclerView.ViewHolder {

        private final TextView inflowAmountTextView;

        private final TextView outflowAmountTextView;

        private final TextView accountNameTextView;

        private final CircleImageView accountIconImageView;

        private final TextView personDetailTextView;

        private final TextView openingBalanceTextView;
        private final ImageView tooltipOutflowImageView;
        private final ImageView tooltipImageView;
        private TextView totalBalanceTextView;
        private ImageView accountImageView;

        public AccountCategoryViewHolder(AccountCategoryAdapter accountCategoryAdapter, View accountCategoryView) {
            super(accountCategoryView);
            this.accountImageView = (ImageView) accountCategoryView.findViewById(R.id.iv_more);
            this.inflowAmountTextView = (TextView) accountCategoryView.findViewById(R.id.tv_inflow_amount);
            this.outflowAmountTextView = (TextView) accountCategoryView.findViewById(R.id.tv_outflow_amount);
            this.totalBalanceTextView = (TextView) accountCategoryView.findViewById(R.id.tv_total_balance);
            this.accountNameTextView = (TextView) accountCategoryView.findViewById(R.id.tv_account_name);
            this.accountIconImageView = (CircleImageView) accountCategoryView.findViewById(R.id.iv_account_icon);
            this.personDetailTextView = (TextView) accountCategoryView.findViewById(R.id.tv_person_detail);
            this.openingBalanceTextView = (TextView) accountCategoryView.findViewById(R.id.tv_opening_balance);
            this.tooltipOutflowImageView = (ImageView) accountCategoryView.findViewById(R.id.toolTip_outflow);
            this.tooltipImageView = (ImageView) accountCategoryView.findViewById(R.id.toolTip);
        }
    }

    public AccountCategoryAdapter(Context context, Hkb_account hkb_account, Hkb_category hkb_category, FragmentManager fragmentManager, double accountCategoryAmount, double accountOutflowAmount, String accountCategoryValue, double accountAmount, String accountCategoryText, String accountValue, String accountText) {
        this.accountContext = context;
        this.account = hkb_account;
        this.category = hkb_category;
        this.fragmentManager = fragmentManager;
        this.accountCategoryAmount = accountCategoryAmount;
        this.accountOutflowAmount = accountOutflowAmount;
        this.accountCategoryValue = accountCategoryValue;
        this.accountAmount = accountAmount;
        this.accountCategoryText = accountCategoryText;
        this.accountValue = accountValue;
        this.accountText = accountText;
    }

    public void showAccountOptionsMenu(ImageView imageView, Hkb_account hkb_account, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(this.accountContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        if (hkb_account.getActive() == 0) {
            popupMenu.getMenu().getItem(1).setTitle("Activate");
        }
        popupMenu.getMenu().add("Delete");
        if (hkb_account.getAcctype() != null && hkb_account.getAcctype().equalsIgnoreCase("Savings")) {
            popupMenu.getMenu().getItem(1).setVisible(false);
            popupMenu.getMenu().getItem(0).setVisible(false);
            popupMenu.getMenu().getItem(2).setVisible(false);
        }
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            handleAccountMenuItem(menuItem, hkb_account, prefManager);
            return true;
        });
        popupMenu.show();
    }

    public void showCategoryOptionsMenu(ImageView imageView, Hkb_category hkb_category) {
        PopupMenu popupMenu = new PopupMenu(this.accountContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        popupMenu.getMenu().getItem(1).setTitle("Delete");
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == R.id.edit) {
                if (this.accountText.equalsIgnoreCase("MONTHLY")) {
                    Bundle bundle = new Bundle();
                    bundle.putString("category", new Gson().toJson(hkb_category));
                    bundle.putString("month", this.accountCategoryText);
                    bundle.putString("year", this.accountValue);
                    FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
                    fragmentAddBudget.setArguments(bundle);
                    BaseActivity.pushFragment(fragmentAddBudget);
                }
            } else {
                try {
                    Bundle menuBundle = new Bundle();
                    menuBundle.putString("title", "Delete budget?");
                    menuBundle.putString("desc", "This will delete the budget for " + FormatUtils.formatValue(Integer.parseInt(this.accountCategoryText) - 1));
                    menuBundle.putString("action", "DELETE BUDGET");
                    OneButtonDialog oneButtonDialog = new OneButtonDialog(this);
                    oneButtonDialog.setArguments(menuBundle);
                    oneButtonDialog.show(this.fragmentManager, "");
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
            return true;
        });
        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (this.category.getId().longValue() != 0) {
            return 1;
        }
        if (this.account != null) {
            return (this.accountCategoryValue.equalsIgnoreCase("Cash") || this.accountCategoryValue.equalsIgnoreCase("Savings") || this.accountCategoryValue.equalsIgnoreCase("Bank")) ? 2 : 3;
        }
        return 3;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        this.prefManager = new PrefManager(this.accountContext);
        if (!(bindViewHolder instanceof AccountCategoryViewHolder)) {
            if (bindViewHolder instanceof ViewHolder) {
                BudgetWebService.calculateCategoryBudget(this.accountCategoryText, this.accountValue, this.accountText, String.valueOf(this.category.getId()), new ResponseHandler(bindViewHolder));
                return;
            }
            return;
        }
        AccountCategoryViewHolder accountCategoryViewHolder = (AccountCategoryViewHolder) bindViewHolder;
        accountCategoryViewHolder.accountImageView.setOnClickListener(clickedView -> showAccountOptionsMenu(accountCategoryViewHolder.accountImageView, this.account, this.prefManager));
        accountCategoryViewHolder.tooltipImageView.setOnClickListener(clickedView -> { });
        accountCategoryViewHolder.tooltipOutflowImageView.setOnClickListener(clickedView -> { });
        if (this.prefManager.formatText(this.account.getId().toString()).equals("")) {
            accountCategoryViewHolder.accountNameTextView.setText(this.account.getTitle());
        } else {
            accountCategoryViewHolder.accountNameTextView.setText(this.prefManager.formatText(this.account.getId().toString()));
        }
        accountCategoryViewHolder.inflowAmountTextView.setText("" + FormatUtils.formatAmount(this.accountCategoryAmount, this.prefManager.getFormatLimit().intValue(), false));
        accountCategoryViewHolder.outflowAmountTextView.setText(FormatUtils.formatAmount(this.accountOutflowAmount, this.prefManager.getFormatLimit().intValue(), false));
        accountCategoryViewHolder.totalBalanceTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.accountCategoryAmount + this.accountOutflowAmount + this.accountAmount, this.prefManager.getFormatLimit().intValue(), false)));
        accountCategoryViewHolder.accountIconImageView.setImageResource(Utils.hasDrawable(this.account.getBoxicon(), this.accountContext));
        accountCategoryViewHolder.openingBalanceTextView.setText(String.format("Opening balance %s", FormatUtils.formatAmount(this.accountAmount, this.prefManager.getFormatLimit().intValue(), true)));
        if (this.account.getAcctype() == null || this.account.getAcctype().equals("Cash")) {
            accountCategoryViewHolder.accountIconImageView.setImageResource(R.drawable.cash_account);
            return;
        }
        if (!this.account.getAcctype().equals("Person")) {
            if (!this.account.getAcctype().equals("Savings")) {
                ImageCompat.createRequestFromContext(this.accountContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(this.account.getBoxicon(), this.accountContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.accounts)).loadInto(accountCategoryViewHolder.accountIconImageView);
                return;
            } else {
                accountCategoryViewHolder.accountImageView.setVisibility(View.GONE);
                accountCategoryViewHolder.accountIconImageView.setImageResource(R.drawable.saving_plan);
                return;
            }
        }
        double bindAmount = this.accountAmount + this.accountCategoryAmount + this.accountOutflowAmount;
        accountCategoryViewHolder.accountIconImageView.setImageResource(R.drawable.personal_inactive);
        if (bindAmount > 0.0d) {
            try {
                if (this.prefManager.formatText(this.account.getId().toString()).equals("")) {
                    accountCategoryViewHolder.personDetailTextView.setText(String.format("%s Owes You", this.account.getTitle()));
                } else {
                    accountCategoryViewHolder.personDetailTextView.setText(String.format("%s Owes You", this.prefManager.formatText(this.account.getId().toString())));
                }
            } catch (Exception exception) {
                exception.printStackTrace();
                return;
            }
        }
        if (bindAmount < 0.0d) {
            if (this.prefManager.formatText(this.account.getId().toString()).equals("")) {
                accountCategoryViewHolder.personDetailTextView.setText(String.format("You Owe %s", this.account.getTitle()));
            } else {
                accountCategoryViewHolder.personDetailTextView.setText(String.format("You Owe %s", this.prefManager.formatText(this.account.getId().toString())));
            }
        }
        if (bindAmount == 0.0d) {
            accountCategoryViewHolder.personDetailTextView.setText("No pending debts");
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int accountCategoryValue) {
        this.options = new ImageCompat.Options().getThis();
        if (accountCategoryValue == 2) {
            return new AccountCategoryViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_account_category, viewGroup, false));
        }
        return accountCategoryValue == 3 ? new AccountCategoryViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_account_category_2, viewGroup, false)) : new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_account_category_1, viewGroup, false));
    }

    @Override
    public void hasSaving() {
        List<Hkb_budget> listFind = SugarRecord.find(Hkb_budget.class, "categoryid = ? and budgetmonth = ? and budgetyear = ? and active = 1", String.valueOf(this.category.getId()), String.valueOf(Integer.parseInt(this.accountCategoryText) - 1), this.accountValue);
        if (listFind.size() > 0) {
            int sync = listFind.get(0).getSync();
            listFind.get(0).setSync(0);
            listFind.get(0).setActive(0);
            if (QueryUtils.getCategorySyncState(this.category.getId().longValue()) == 1) {
                @SuppressWarnings("unchecked")
                ArrayList<Hkb_budget> budgets = (ArrayList<Hkb_budget>) listFind;
                DataSyncService.saveBudgetsLocally(budgets, this.prefManager, true, sync, true, this.webServiceResponseHandler);
                return;
            }
            for (Hkb_budget hkb_budget : listFind) {
                hkb_budget.setSync(0);
                hkb_budget.save();
            }
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
    }
}
