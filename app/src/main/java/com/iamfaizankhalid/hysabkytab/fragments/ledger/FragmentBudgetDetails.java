package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.ValuePair;
import com.iamfaizankhalid.hysabkytab.adapters.DashboardExpensesAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.NoBudgetAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.listeners.CategorySelectedListener;
import com.iamfaizankhalid.hysabkytab.services.BudgetWebService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class FragmentBudgetDetails extends BaseFragment implements View.OnClickListener, CategorySelectedListener {

    private View budgetView;
    private ProgressBar progressBar;
    private PrefManager prefManager;
    private String monthly;
    private String monthlyMonth;
    private String monthlyYear;
    CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick;
    private RecyclerView recyclerView;
    private RecyclerView noBudgetRecyclerView;
    private TextView textView;
    private TextView budgetSpentTextView;
    private TextView budgetAmountTextView;
    private TextView leftAmountTextView;
    private ProgressBar budgetProgressBar;
    private RelativeLayout relativeLayout;
    private RelativeLayout topRelativeLayout;
    private Disposable disposable;

    class BudgetCategoryClickListener implements CategoriesAdapterNotifyOnClick {
        BudgetCategoryClickListener() {
        }

        @Override
        public void setMonth(long monthValue, String boxIcon, String boxColor) {
            Bundle bundle = new Bundle();
            bundle.putString("month", FragmentBudgetDetails.this.monthlyMonth);
            bundle.putString("year", FragmentBudgetDetails.this.monthlyYear);
            bundle.putLong("category_id", monthValue);
            FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
            fragmentAddBudget.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddBudget);
        }

        @Override
        public void setPersonalInactive(String personalInactive) {
        }
    }

    class BudgetCategoryObserver implements Observer<ValuePair<List<Hkb_category>, Double>> {
        BudgetCategoryObserver() {
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentBudgetDetails.this.disposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ValuePair<List<Hkb_category>, Double> nextValue) {
            FragmentBudgetDetails.this.budgetProgressBar.setVisibility(View.GONE);
            List<Hkb_category> listA = nextValue.getFirst();
            ArrayList<Hkb_category> arrayList = new ArrayList<>();
            ArrayList<Hkb_category> list = new ArrayList<>();
            double budget_amount = 0.0d;
            double balance_amount = 0.0d;
            for (int index = 1; index < listA.size(); index++) {
                if (listA.get(index).getBudget_amount() == 0.0d) {
                    list.add(listA.get(index));
                } else {
                    arrayList.add(listA.get(index));
                    balance_amount += listA.get(index).getBalance_amount();
                    budget_amount += listA.get(index).getBudget_amount();
                }
            }
            if (arrayList.size() > 0) {
                DashboardExpensesAdapter dashboardExpensesAdapter = new DashboardExpensesAdapter(arrayList, FragmentBudgetDetails.this.getActivity());
                FragmentBudgetDetails.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentBudgetDetails.this.getActivity()));
                FragmentBudgetDetails.this.recyclerView.setAdapter(dashboardExpensesAdapter);
                FragmentBudgetDetails.this.recyclerView.setNestedScrollingEnabled(false);
                FragmentBudgetDetails.this.displayBudgetAmounts(budget_amount, balance_amount);
            } else {
                FragmentBudgetDetails.this.budgetProgressBar.setVisibility(View.GONE);
                FragmentBudgetDetails.this.relativeLayout.setVisibility(View.VISIBLE);
                FragmentBudgetDetails.this.recyclerView.setVisibility(View.GONE);
                FragmentBudgetDetails.this.topRelativeLayout.setVisibility(View.GONE);
            }
            FragmentBudgetDetails.this.displayNoBudgetList(list);
        }
    }

    class CallableTask implements Callable<ValuePair<List<Hkb_category>, Double>> {
        CallableTask() {
        }

        @Override

        public ValuePair<List<Hkb_category>, Double> call() throws Exception {
            return BudgetWebService.calculateMonthlyBudget(FragmentBudgetDetails.this.monthlyMonth, FragmentBudgetDetails.this.monthlyYear, FragmentBudgetDetails.this.monthly, FragmentBudgetDetails.this.prefManager.getName().get("branch_id"));
        }
    }

    public FragmentBudgetDetails() {
        this.monthly = "MONTHLY";
        this.monthlyMonth = "";
        this.monthlyYear = "";
        this.categoriesAdapterNotifyOnClick = new BudgetCategoryClickListener();
    }

    private void resetAlphaAnimation() {
        AnimationUtils.loadAnimation(getActivity(), R.anim.alpha).reset();
    }

    private void initBudgetDetails() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void setRecyclerView(View budgetDetailsView) {
        this.recyclerView = (RecyclerView) budgetDetailsView.findViewById(R.id.rv_budget);
        this.noBudgetRecyclerView = (RecyclerView) budgetDetailsView.findViewById(R.id.rv_no_budget);
        this.textView = (TextView) budgetDetailsView.findViewById(R.id.btn_add_budget);
        this.budgetSpentTextView = (TextView) budgetDetailsView.findViewById(R.id.tv_budget_spent);
        this.budgetAmountTextView = (TextView) budgetDetailsView.findViewById(R.id.tv_budget_amount);
        this.leftAmountTextView = (TextView) budgetDetailsView.findViewById(R.id.tv_left_amount);
        this.progressBar = (ProgressBar) budgetDetailsView.findViewById(R.id.progressBar);
        this.budgetProgressBar = (ProgressBar) budgetDetailsView.findViewById(R.id.progress_bar);
        this.relativeLayout = (RelativeLayout) budgetDetailsView.findViewById(R.id.rl_placeholder);
        this.topRelativeLayout = (RelativeLayout) budgetDetailsView.findViewById(R.id.rl_top);
    }

    private void loadBudgetCategoryDetails() {
        this.budgetProgressBar.setVisibility(View.VISIBLE);
        Observable.fromCallable(new CallableTask()).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new BudgetCategoryObserver());
    }

    public void displayBudgetAmounts(double budgetAmount, double balanceAmount) {
        this.budgetAmountTextView.setText(FormatUtils.formatAmount(budgetAmount, this.prefManager.getFormatLimit().intValue(), false));
        this.budgetSpentTextView.setText(FormatUtils.formatAmount(balanceAmount, this.prefManager.getFormatLimit().intValue(), true) + "/");
        this.leftAmountTextView.setText(FormatUtils.formatAmount(budgetAmount - balanceAmount, this.prefManager.getFormatLimit().intValue(), false));
        ViewUtils.updateBalanceProgress(getActivity(), (int) ((balanceAmount / budgetAmount) * 100.0d), this.progressBar, new TextView(getActivity()));
    }

    public void displayNoBudgetList(List<Hkb_category> list) {
        NoBudgetAdapter noBudgetAdapter = new NoBudgetAdapter(getActivity(), list, this.categoriesAdapterNotifyOnClick);
        this.noBudgetRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.noBudgetRecyclerView.setAdapter(noBudgetAdapter);
        this.noBudgetRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_budget) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putString("month", this.monthlyMonth);
        bundle.putString("year", this.monthlyYear);
        FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
        fragmentAddBudget.setArguments(bundle);
        BaseActivity.pushFragment(fragmentAddBudget);
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.monthly = getArguments().getString("budget_interval");
        this.monthlyMonth = getArguments().getString("MONTHLY_MONTH");
        this.monthlyYear = getArguments().getString("MONTHLY_YEAR");
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.budgetView = layoutInflater.inflate(R.layout.fragment_budget_detail, viewGroup, false);
        initBudgetDetails();
        setRecyclerView(this.budgetView);
        resetAlphaAnimation();
        setupClickListeners();
        loadBudgetCategoryDetails();
        return this.budgetView;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Disposable disposableLocal = this.disposable;
        if (disposableLocal != null) {
            disposableLocal.dispose();
        }
    }


}
