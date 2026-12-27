package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.ValuePair;
import com.iamfaizankhalid.hysabkytab.activity.AccountActivity;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsPfmDashboardAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.DashboardExpensesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.chart.ChartViewModel;
import com.iamfaizankhalid.hysabkytab.chart.CircleChartView;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.DashboardQueryUtils;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.models.ActivitiesModel;
import com.iamfaizankhalid.hysabkytab.models.PieChartDataModel;
import com.iamfaizankhalid.hysabkytab.services.BudgetWebService;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.services.PfmDashboardWebServices;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class FragmentDashboard extends BaseFragment implements View.OnClickListener, AccountSelectionListener {
    private TextView textView;
    private TextView viewMoreAccountTextView;
    private TextView expenseDetailTextView;
    private ImageView imageView;
    private LinearLayout linearLayout;
    private TabLayout tabLayout;
    private TextView createBudgetTextView;
    Disposable disposable;
    Disposable dashboardDisposable;
    RelativeLayout relativeLayout;
    private ProgressBar progressBar;
    private Disposable dashboardValue;
    private Disposable dashboardLoadDisposable;

    private CircleChartView circleChartView;
    private RecyclerView recyclerView;
    private RecyclerView budgetRecyclerView;
    private RecyclerView dealsRecyclerView;
    private ImageView rightImageView;
    private FloatingActionButton button;
    private FloatingActionButton expenseButton;
    private FloatingActionButton transferButton;
    private FloatingActionButton moreButton;
    private TextView spentAmountTextView;
    private PrefManager prefManager;
    private LinearLayout placeholderExpenseLinearLayout;
    private LinearLayout placeholderTransferLinearLayout;
    private LinearLayout expenseLinearLayout;
    private LinearLayout transferLinearLayout;
    private ImageView plusExpenseImageView;
    private ImageView plusIncomeImageView;
    private Double second;
    private TextView dealsTextView;
    private RecyclerView activitiesRecyclerView;

    class ActivitiesObserver implements Observer<ActivitiesModel> {
        ActivitiesObserver() {
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentDashboard.this.dashboardDisposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ActivitiesModel nextValue) {
            if (nextValue.getVoucherList().size() == 0) {
                FragmentDashboard.this.linearLayout.setVisibility(View.VISIBLE);
                return;
            }
            ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(BaseActivity.getAppContext(), nextValue.getVoucherList(), "MONTHLY", null, 0L);
            FragmentDashboard.this.activitiesRecyclerView.setLayoutManager(new LinearLayoutManager(BaseActivity.getAppContext()));
            FragmentDashboard.this.activitiesRecyclerView.setNestedScrollingEnabled(false);
            FragmentDashboard.this.activitiesRecyclerView.setAdapter(activitiesAdapter);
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
            FragmentDashboard.this.dashboardLoadDisposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ValuePair<List<Hkb_category>, Double> nextValue) {
            double dDoubleValue = nextValue.getSecond().doubleValue();
            List<Hkb_category> listA = nextValue.getFirst();
            if (dDoubleValue > 0.0d) {
                FragmentDashboard.this.placeholderTransferLinearLayout.setVisibility(View.GONE);
                FragmentDashboard.this.relativeLayout.setVisibility(View.GONE);
            } else {
                FragmentDashboard.this.transferLinearLayout.setVisibility(View.GONE);
                FragmentDashboard.this.relativeLayout.setVisibility(View.VISIBLE);
            }
            listA.remove(0);
            Collections.sort(listA, (hkb_category, secondItem) -> Float.valueOf((float) secondItem.getBudget_amount()).compareTo(Float.valueOf((float) hkb_category.getBudget_amount())));
            ArrayList<Hkb_category> arrayList = new ArrayList<>();
            for (int index = 0; index < listA.size() && arrayList.size() != 2; index++) {
                if (listA.get(index).getBudget_amount() > 0.0d) {
                    arrayList.add(listA.get(index));
                }
            }
            FragmentDashboard.this.budgetRecyclerView.setAdapter(new DashboardExpensesAdapter(arrayList, BaseActivity.getAppContext()));
            FragmentDashboard.this.budgetRecyclerView.setLayoutManager(new LinearLayoutManager(BaseActivity.getAppContext()));
        }
    }


    class AccountBalanceObserver implements Observer<ValuePair<List<Hkb_account>, Double>> {


        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentDashboard.this.dashboardValue = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ValuePair<List<Hkb_account>, Double> nextValue) {
            FragmentDashboard.this.progressBar.setVisibility(View.GONE);
            List<Hkb_account> listA = nextValue.getFirst();
            FragmentDashboard.this.second = nextValue.getSecond();
            AccountsPfmDashboardAdapter accountsPfmDashboardAdapter = new AccountsPfmDashboardAdapter(FragmentDashboard.this.getActivity(), listA, FragmentDashboard.this, true);
            FragmentDashboard.this.recyclerView.setLayoutManager(new GridLayoutManager(FragmentDashboard.this.getActivity(), 3));
            FragmentDashboard.this.recyclerView.setAdapter(accountsPfmDashboardAdapter);
            FragmentDashboard.this.spentAmountTextView.setText(FormatUtils.formatAmount(FragmentDashboard.this.second.doubleValue(), FragmentDashboard.this.prefManager.getFormatLimit().intValue(), true));
            if (FragmentDashboard.this.second.doubleValue() < 0.0d) {
                FragmentDashboard.this.spentAmountTextView.setTextColor(ContextCompat.getColor(FragmentDashboard.this.spentAmountTextView.getContext(), R.color.softRed));
            }
        }
    }


    class MonthlySpendObserver implements Observer<Double> {

        final Calendar monthlyCalendar;

        MonthlySpendObserver(Calendar calendar) {
            this.monthlyCalendar = calendar;
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentDashboard.this.disposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(Double nextValue) {
            FragmentDashboard.this.loadDashboardPieChart(nextValue.doubleValue(), this.monthlyCalendar);
        }
    }





public FragmentDashboard() {
    }

    private void loadBudgetCategoryData() {
        Calendar budgetCalendar = Calendar.getInstance();
        Observable.fromCallable(() -> BudgetWebService.calculateMonthlyBudget(String.valueOf(budgetCalendar.get(2) + 1), String.valueOf(budgetCalendar.get(1)), "MONTHLY", "")).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new BudgetCategoryObserver());
    }

    private void initializeDashboardButtons() {
        ViewUtils.tintFloatingActionButtonBackground(this.expenseButton, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.button, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.moreButton, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.transferButton, -1);
        if (this.prefManager.getUserCountry().equalsIgnoreCase("pk")) {
            return;
        }
        this.dealsTextView.setVisibility(View.GONE);
        this.dealsRecyclerView.setVisibility(View.GONE);
    }

    private void initDashboardPrefs() {
        this.prefManager = new PrefManager(BaseActivity.getAppContext());
    }

    private void setProgressBar(View progressView) {
        this.progressBar = (ProgressBar) progressView.findViewById(R.id.progress_bar);
        this.circleChartView = (CircleChartView) progressView.findViewById(R.id.pie_chart);
        this.recyclerView = (RecyclerView) progressView.findViewById(R.id.rv_legends_income);
        this.budgetRecyclerView = (RecyclerView) progressView.findViewById(R.id.rv_budget);
        this.dealsRecyclerView = (RecyclerView) progressView.findViewById(R.id.rv_deals);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.tabLayout = ToolbarController.getBottomTabLayout(getActivity());
        this.button = (FloatingActionButton) progressView.findViewById(R.id.fab_income);
        this.expenseButton = (FloatingActionButton) progressView.findViewById(R.id.fab_expense);
        this.transferButton = (FloatingActionButton) progressView.findViewById(R.id.fab_transfer);
        this.moreButton = (FloatingActionButton) progressView.findViewById(R.id.fab_more);
        this.spentAmountTextView = (TextView) progressView.findViewById(R.id.tv_spent_amount);
        this.placeholderExpenseLinearLayout = (LinearLayout) progressView.findViewById(R.id.ll_placeholder_expense);
        this.placeholderTransferLinearLayout = (LinearLayout) progressView.findViewById(R.id.ll_placeholder_transfer);
        this.expenseLinearLayout = (LinearLayout) progressView.findViewById(R.id.ll_expense);
        this.transferLinearLayout = (LinearLayout) progressView.findViewById(R.id.ll_transfer);
        this.plusExpenseImageView = (ImageView) progressView.findViewById(R.id.plus_expense);
        this.plusIncomeImageView = (ImageView) progressView.findViewById(R.id.plus_income);
        this.dealsTextView = (TextView) progressView.findViewById(R.id.tv_deals);
        this.textView = (TextView) progressView.findViewById(R.id.tv_spent_expense);
        this.activitiesRecyclerView = (RecyclerView) progressView.findViewById(R.id.rv_activities);
        this.viewMoreAccountTextView = (TextView) progressView.findViewById(R.id.tv_view_more_account);
        this.expenseDetailTextView = (TextView) progressView.findViewById(R.id.tv_expense_detail);
        this.imageView = (ImageView) progressView.findViewById(R.id.toolTip);
        this.linearLayout = (LinearLayout) progressView.findViewById(R.id.ll_placeholder_activity);
        this.createBudgetTextView = (TextView) progressView.findViewById(R.id.btn_create_budget);
        this.relativeLayout = (RelativeLayout) progressView.findViewById(R.id.rl_placeholder_budget);
    }

    public void loadDashboardPieChart(double dashboardAmount, Calendar calendar) {
        PieChartDataModel pieChartDataModel = DashboardQueryUtils.createPieChartDataModelFromText("1", dashboardAmount, "MONTHLY", "", String.valueOf(calendar.get(2) + 1), String.valueOf(calendar.get(1)), "", "", "", "");
        List<Hkb_category> listB = pieChartDataModel.getCategoryList();
        List<PieEntry> listC = pieChartDataModel.getPieEntryList();
        Collections.sort(listB, (hkb_category, secondItem) -> Float.valueOf((float) Math.abs(secondItem.getBalance_amount())).compareTo(Float.valueOf((float) Math.abs(hkb_category.getBalance_amount()))));
        Collections.sort(listC, (pieEntry, secondItem) -> Float.valueOf(secondItem.getValue()).compareTo(Float.valueOf(pieEntry.getValue())));
        ArrayList<ChartViewModel> arrayList = new ArrayList<>();
        for (int index = 0; index < pieChartDataModel.getCategoryList().size(); index++) {
            if (getActivity() != null) {
                arrayList.add(new ChartViewModel("testing", (float) Math.abs(pieChartDataModel.getCategoryList().get(index).getBalance_amount()), BitmapFactory.decodeResource(getResources(), Utils.hasDrawable(pieChartDataModel.getCategoryList().get(index).getBox_icon(), getActivity()))));
            }
        }
        if (arrayList.size() > 0) {
            this.circleChartView.setChartData(arrayList, pieChartDataModel.getCategoryList());
            this.circleChartView.startChartAnimationOnce();
            this.circleChartView.setStartAnimationOnLoad(true);
        }
        displayMonthlySpendSummary(dashboardAmount);
        if (Math.abs(dashboardAmount) > 0.0d) {
            this.placeholderExpenseLinearLayout.setVisibility(View.GONE);
        } else {
            this.expenseLinearLayout.setVisibility(View.GONE);
        }
    }

    private void loadMonthlyAccountBalance(Calendar calendar) {
        this.progressBar.setVisibility(View.VISIBLE);
        Observable.fromCallable(() -> PfmDashboardWebServices.calculateAccountsBalance(false, new PrefManager(this.getActivity()), String.valueOf(calendar.get(2) + 1), String.valueOf(calendar.get(1)), "MONTHLY", "", 0L, 0L, "", "Cash,Bank,Person,Savings", 6)).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new AccountBalanceObserver());
    }

    private void loadDashboardForCurrentMonth() {
        loadMonthlyAccountBalance(Calendar.getInstance());
    }

    private void loadDashboardSummary() {
        Calendar calendar = Calendar.getInstance();
        Observable.fromCallable(() -> DataSyncService.createActivitiesModelFromPrefManager(this.prefManager, String.valueOf(calendar.get(2) + 1), String.valueOf(calendar.get(1)), "MONTHLY", "0", 0L, 0L, 0L, "", "limit 4", "", "vchyear desc,month DESC,vchday desc, id desc")).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new ActivitiesObserver());
    }

    private void displayMonthlySpendSummary(double dashboardAmount) {
        this.textView.setText(String.format("This month you spent %s", FormatUtils.formatAmount(Math.abs(dashboardAmount), this.prefManager.getFormatLimit().intValue(), true)));
    }

    private void loadMonthlySpend() {
        Calendar calendar = Calendar.getInstance();
        Observable.fromCallable(() -> DashboardQueryUtils.calculateDashboardValue("1", "MONTHLY", "", String.valueOf(calendar.get(2) + 1), String.valueOf(calendar.get(1)), "", "", "", "")).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new MonthlySpendObserver(calendar));
    }

    private void setupClickListeners() {
        this.rightImageView.setOnClickListener(this);
        this.expenseButton.setOnClickListener(this);
        this.button.setOnClickListener(this);
        this.transferButton.setOnClickListener(this);
        this.moreButton.setOnClickListener(this);
        this.plusExpenseImageView.setOnClickListener(this);
        this.plusIncomeImageView.setOnClickListener(this);
        this.viewMoreAccountTextView.setOnClickListener(this);
        this.expenseDetailTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.createBudgetTextView.setOnClickListener(this);
    }

@Override
    public void onAccountSelected(String dashboardText, String accountText, int accountValue) {
        getActivity().startActivityForResult(new Intent(getActivity(), (Class<?>) AccountActivity.class), 100);
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_create_budget:
                Bundle bundle = new Bundle();
                bundle.putString("month", String.valueOf(Calendar.getInstance().get(2) + 1));
                bundle.putString("year", String.valueOf(Calendar.getInstance().get(1)));
                FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
                fragmentAddBudget.setArguments(bundle);
                BaseActivity.pushFragment(fragmentAddBudget);
                break;
            case R.id.fab_expense:
                Intent intent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                intent.putExtra("transaction_type", 1);
                intent.putExtra("use_case", "atm");
                startActivityForResult(intent, 21);
                break;
            case R.id.fab_income:
                Intent clickIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                clickIntent.putExtra("transaction_type", 0);
                clickIntent.putExtra("use_case", "atm");
                startActivityForResult(clickIntent, 21);
                break;
            case R.id.fab_more:
                ((MainActivity) getActivity()).layoutTabLayout.getTabAt(1).select();
                new Handler().postDelayed(() -> BaseActivity.replaceFragment(new FragmentPfmDashboard()), 100L);
                break;
            case R.id.fab_transfer:
                Intent dashboardIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                dashboardIntent.putExtra("transaction_type", 2);
                dashboardIntent.putExtra("use_case", "atm");
                startActivityForResult(dashboardIntent, 21);
                break;
            case R.id.icon_right:
                BaseActivity.pushFragment(new FragmentTransactionSearch());
                break;
            case R.id.plus_expense:
                Intent clickValue = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                clickValue.putExtra("transaction_type", 1);
                clickValue.putExtra("use_case", "atm");
                startActivityForResult(clickValue, 21);
                break;
            case R.id.plus_income:
                Intent incomeIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                incomeIntent.putExtra("transaction_type", 0);
                incomeIntent.putExtra("use_case", "atm");
                startActivityForResult(incomeIntent, 21);
                break;
            case R.id.tv_expense_detail:
                this.tabLayout.getTabAt(4).select();
                BaseActivity.replaceFragment(new FragmentChart());
                break;
            case R.id.tv_view_more_account:
                BaseActivity.pushFragment(new FragmentAllAccounts());
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View dashboardView = layoutInflater.inflate(R.layout.fragment_dashboard, viewGroup, false);
        initDashboardPrefs();
        setProgressBar(dashboardView);
        initializeDashboardButtons();
        loadMonthlySpend();
        loadDashboardForCurrentMonth();
        loadBudgetCategoryData();
        loadDashboardSummary();
        setupClickListeners();
        ToolbarController.configureToolbar(getActivity(), "dashboard");
        ((MainActivity) getActivity()).showBackupNoteDialog();
        return dashboardView;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Disposable disposableLocal = this.disposable;
        if (disposableLocal != null) {
            disposableLocal.dispose();
        }
        Disposable destroyDisposable = this.dashboardValue;
        if (destroyDisposable != null) {
            destroyDisposable.dispose();
        }
        Disposable destroyValue = this.dashboardDisposable;
        if (destroyValue != null) {
            destroyValue.dispose();
        }
        Disposable primary = this.dashboardLoadDisposable;
        if (primary != null) {
            primary.dispose();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        ((MainActivity) getActivity()).hideSyncStatusViews();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardForCurrentMonth();
        loadBudgetCategoryData();
        loadDashboardSummary();
    }

}
