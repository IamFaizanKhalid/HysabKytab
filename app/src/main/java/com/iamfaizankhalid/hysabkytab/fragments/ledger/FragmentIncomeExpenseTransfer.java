package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;

public class FragmentIncomeExpenseTransfer extends BaseFragment {

    private TabLayout layoutTabLayout;
    private int incomeValue;
    private View incomeView;
    private String useCase;
    private String voucher;
    private String voucherTo;
    private TextView titleTextView;
    private String[] incomeTextArray = {"Expense", "Income", "Transfer", "People"};
    TabLayout.BaseOnTabSelectedListener baseOnTabSelectedListener = new BaseOnTabSelectedListenerHandler();

    class BaseOnTabSelectedListenerHandler implements TabLayout.BaseOnTabSelectedListener {
        BaseOnTabSelectedListenerHandler() {
        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {
        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_name);
            textView.setBackgroundResource(R.drawable.round_corners_transperant);
            textView.setTextColor(-1);
            ViewUtils.tintTextViewBackground(textView, -1);
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_name);
            textView.setBackgroundResource(R.drawable.round_shape_button);
            textView.setTextColor(ContextCompat.getColor(FragmentIncomeExpenseTransfer.this.getActivity(), R.color.colorPrimaryDark));
            ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(FragmentIncomeExpenseTransfer.this.getActivity(), R.color.white));
            Bundle bundle = new Bundle();
            if (tab.getPosition() == 0) {
                bundle.putInt(FragmentIncomeExpense.isExpense, 1);
                bundle.putString("acc_type", "all");
                bundle.putString("use_case", FragmentIncomeExpenseTransfer.this.useCase);
                bundle.putString("voucher", FragmentIncomeExpenseTransfer.this.voucher);
                FragmentIncomeExpense fragmentIncomeExpense = new FragmentIncomeExpense();
                fragmentIncomeExpense.setArguments(bundle);
                FragmentIncomeExpenseTransfer.this.replaceChildFragment(fragmentIncomeExpense);
                return;
            }
            if (tab.getPosition() == 1) {
                bundle.putInt(FragmentIncomeExpense.isExpense, 0);
                bundle.putString("acc_type", "all");
                bundle.putString("use_case", FragmentIncomeExpenseTransfer.this.useCase);
                FragmentIncomeExpense tabFragmentIncomeExpense = new FragmentIncomeExpense();
                tabFragmentIncomeExpense.setArguments(bundle);
                FragmentIncomeExpenseTransfer.this.replaceChildFragment(tabFragmentIncomeExpense);
                return;
            }
            if (tab.getPosition() == 2) {
                bundle.putInt(FragmentIncomeExpense.isExpense, 2);
                bundle.putString("acc_type", "all");
                bundle.putString("use_case", FragmentIncomeExpenseTransfer.this.useCase);
                bundle.putString("voucher", FragmentIncomeExpenseTransfer.this.voucher);
                FragmentIncomeExpense baseOnTabSelectedFragmentIncomeExpense = new FragmentIncomeExpense();
                baseOnTabSelectedFragmentIncomeExpense.setArguments(bundle);
                FragmentIncomeExpenseTransfer.this.replaceChildFragment(baseOnTabSelectedFragmentIncomeExpense);
                return;
            }
            bundle.putInt(FragmentIncomeExpense.isExpense, 3);
            bundle.putString("acc_type", "Person");
            bundle.putString("use_case", FragmentIncomeExpenseTransfer.this.useCase);
            bundle.putString("voucher", FragmentIncomeExpenseTransfer.this.voucher);
            FragmentIncomeExpense fragmentincomeexpense = new FragmentIncomeExpense();
            fragmentincomeexpense.setArguments(bundle);
            FragmentIncomeExpenseTransfer.this.replaceChildFragment(fragmentincomeexpense);
        }
    }

    private void getTransactionType() {
        if (getArguments() != null) {
            int transactionType = getArguments().getInt("transaction_type", 0);
            this.incomeValue = transactionType;
            this.useCase = getArguments().getString("use_case", "income");
            this.voucher = getArguments().getString("voucher", "");
            this.voucherTo = getArguments().getString("voucherTo", "");
        }
    }

    private View createViewFromValue(int incomeExpenseTransferValue) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_income_expense, (ViewGroup) null);
        ((TextView) viewInflate.findViewById(R.id.tv_tab_name)).setText(this.incomeTextArray[incomeExpenseTransferValue]);
        return viewInflate;
    }

    private void setExpense() {
        int expenseValue = this.incomeValue;
        if (expenseValue == 0) {
            this.layoutTabLayout.getTabAt(1).select();
            TextView textView = (TextView) this.layoutTabLayout.getTabAt(1).getCustomView().findViewById(R.id.tv_tab_name);
            textView.setBackgroundResource(R.drawable.round_shape_button);
            ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(getActivity(), R.color.white));
            textView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
            Bundle bundle = new Bundle();
            bundle.putInt(FragmentIncomeExpense.isExpense, 0);
            bundle.putString("acc_type", "all");
            bundle.putString("use_case", this.useCase);
            bundle.putString("voucher", this.voucher);
            FragmentIncomeExpense fragmentIncomeExpense = new FragmentIncomeExpense();
            fragmentIncomeExpense.setArguments(bundle);
            replaceChildFragment(fragmentIncomeExpense);
            return;
        }
        if (expenseValue == 1) {
            this.layoutTabLayout.getTabAt(0).select();
            TextView tabNameTextView = (TextView) this.layoutTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_name);
            tabNameTextView.setBackgroundResource(R.drawable.round_shape_button);
            ViewUtils.tintTextViewBackground(tabNameTextView, ContextCompat.getColor(getActivity(), R.color.white));
            tabNameTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
            Bundle expenseBundle = new Bundle();
            expenseBundle.putInt(FragmentIncomeExpense.isExpense, 1);
            expenseBundle.putString("acc_type", "all");
            expenseBundle.putString("use_case", this.useCase);
            expenseBundle.putString("voucher", this.voucher);
            FragmentIncomeExpense expenseFragmentIncomeExpense = new FragmentIncomeExpense();
            expenseFragmentIncomeExpense.setArguments(expenseBundle);
            replaceChildFragment(expenseFragmentIncomeExpense);
            return;
        }
        if (expenseValue == 2) {
            this.layoutTabLayout.getTabAt(2).select();
            TextView tabName = (TextView) this.layoutTabLayout.getTabAt(2).getCustomView().findViewById(R.id.tv_tab_name);
            tabName.setBackgroundResource(R.drawable.round_shape_button);
            ViewUtils.tintTextViewBackground(tabName, ContextCompat.getColor(getActivity(), R.color.white));
            tabName.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
            Bundle incomeExpenseTransferBundle = new Bundle();
            incomeExpenseTransferBundle.putInt(FragmentIncomeExpense.isExpense, 2);
            incomeExpenseTransferBundle.putString("acc_type", "all");
            incomeExpenseTransferBundle.putString("use_case", this.useCase);
            incomeExpenseTransferBundle.putString("voucher", this.voucher);
            incomeExpenseTransferBundle.putString("voucherTo", this.voucherTo);
            FragmentIncomeExpense incomeExpenseTransferFragmentIncomeExpense = new FragmentIncomeExpense();
            incomeExpenseTransferFragmentIncomeExpense.setArguments(incomeExpenseTransferBundle);
            replaceChildFragment(incomeExpenseTransferFragmentIncomeExpense);
            return;
        }
        this.layoutTabLayout.getTabAt(3).select();
        TextView expenseTextView = (TextView) this.layoutTabLayout.getTabAt(3).getCustomView().findViewById(R.id.tv_tab_name);
        expenseTextView.setBackgroundResource(R.drawable.round_shape_button);
        ViewUtils.tintTextViewBackground(expenseTextView, ContextCompat.getColor(getActivity(), R.color.white));
        expenseTextView.setTextColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
        Bundle incomeExpenseTransferValue = new Bundle();
        incomeExpenseTransferValue.putString("acc_type", "Person");
        incomeExpenseTransferValue.putString("use_case", this.useCase);
        incomeExpenseTransferValue.putInt(FragmentIncomeExpense.isExpense, 3);
        incomeExpenseTransferValue.putString("is_person_edit", "editperson");
        incomeExpenseTransferValue.putString("voucher", this.voucher);
        FragmentIncomeExpense fragmentincomeexpense = new FragmentIncomeExpense();
        fragmentincomeexpense.setArguments(incomeExpenseTransferValue);
        replaceChildFragment(fragmentincomeexpense);
    }

    private void bindViews(View tabView) {
        this.layoutTabLayout = (TabLayout) tabView.findViewById(R.id.tab_layout);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private void initializeTransferScreen() {
    }

    private void setupTabSelectionListener() {
        this.layoutTabLayout.addOnTabSelectedListener(this.baseOnTabSelectedListener);
    }

    private void addTransferTabs() {
        TabLayout tabLayout = this.layoutTabLayout;
        TabLayout.Tab addTab = tabLayout.newTab();
        addTab.setCustomView(createViewFromValue(0));
        tabLayout.addTab(addTab);
        TabLayout incomeExpenseTransferTabLayout = this.layoutTabLayout;
        TabLayout.Tab zTab = incomeExpenseTransferTabLayout.newTab();
        zTab.setCustomView(createViewFromValue(1));
        incomeExpenseTransferTabLayout.addTab(zTab);
        TabLayout incomeExpenseTransferValue = this.layoutTabLayout;
        TabLayout.Tab incomeExpenseTransferTab = incomeExpenseTransferValue.newTab();
        incomeExpenseTransferTab.setCustomView(createViewFromValue(2));
        incomeExpenseTransferValue.addTab(incomeExpenseTransferTab);
        TabLayout addTabLayout = this.layoutTabLayout;
        TabLayout.Tab tab = addTabLayout.newTab();
        tab.setCustomView(createViewFromValue(3));
        addTabLayout.addTab(tab);
        setupTabSelectionListener();
    }

    public void replaceChildFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame, fragment);
        fragmentTransaction.commitAllowingStateLoss();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        ToolbarController.configureToolbar(getActivity(), "add_transaction");
        if (this.incomeView == null) {
            this.incomeView = layoutInflater.inflate(R.layout.fragment_income_expense_transfer, viewGroup, false);
            getTransactionType();
            bindViews(this.incomeView);
            addTransferTabs();
            setExpense();
            initializeTransferScreen();
            if (this.voucher.equalsIgnoreCase("")) {
                this.titleTextView.setText("Add Transaction");
            } else {
                this.layoutTabLayout.removeOnTabSelectedListener(this.baseOnTabSelectedListener);
                this.titleTextView.setText("Edit Transaction");
                try {
                    MainActivity.editingTransactionFlag = 1;
                } catch (Exception unused) {
                }
            }
            if (this.useCase.equals("atm")) {
                this.layoutTabLayout.removeOnTabSelectedListener(this.baseOnTabSelectedListener);
            }
        } else {
            this.incomeView = layoutInflater.inflate(R.layout.fragment_income_expense_transfer, viewGroup, false);
            getTransactionType();
            bindViews(this.incomeView);
            addTransferTabs();
            setExpense();
            initializeTransferScreen();
            if (this.voucher.equalsIgnoreCase("")) {
                this.titleTextView.setText("Add Transaction");
            } else {
                this.layoutTabLayout.removeOnTabSelectedListener(this.baseOnTabSelectedListener);
                this.titleTextView.setText("Edit Transaction");
                try {
                    MainActivity.editingTransactionFlag = 1;
                } catch (Exception unusedException) {
                }
            }
        }
        return this.incomeView;
    }
}
