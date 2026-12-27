package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.ValuePair;
import com.iamfaizankhalid.hysabkytab.activity.AccountActivity;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsDashboardAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsPfmDashboardAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountSelectionListener;
import com.iamfaizankhalid.hysabkytab.models.ActivitiesModel;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.services.PfmDashboardWebServices;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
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

public class FragmentPfmDashboardDetail extends BaseFragment implements AccountSelectionListener, View.OnClickListener {
    private View pfmView;
    private TextView textView;
    private TextView titleActivityTextView;
    private TextView viewMoreAccountTextView;
    private AccountsPfmDashboardAdapter adapter;
    private Disposable disposable;
    private Disposable pfmDisposable;
    private Disposable pfmDashboardDetailDisposable;

    public FloatingActionButton button;
    public FloatingActionButton eventsButton;
    public String budgetInterval = "";
    public String yearlyMonth = "";
    public String monthlyMonth = "";
    public String monthlyYear = "";
    private RecyclerView recyclerView;
    private RecyclerView transactionRecyclerView;
    private FloatingActionButton goalsButton;
    private FloatingActionButton historyButton;
    private TextView viewAllTextView;
    private TextView incomeAmountTextView;
    private TextView expenseAmountTextView;
    private PrefManager prefManager;
    private ArrayList<Hkb_account> accountList;
    private ProgressBar progressBar;
    private LinearLayout linearLayout;
    private LinearLayout expenseLinearLayout;
    private LinearLayout incomeLinearLayout;
    private int pfmValue;
    private ImageView imageView;

    class PfmSummaryObserver implements Observer<ArrayList<String>> {
        PfmSummaryObserver() {
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentPfmDashboardDetail.this.pfmDashboardDetailDisposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ArrayList<String> arrayList) {
            FragmentPfmDashboardDetail.this.incomeAmountTextView.setText(String.format("%s %s", FragmentPfmDashboardDetail.this.prefManager.getUserCurrecny(), arrayList.get(0)));
            FragmentPfmDashboardDetail.this.expenseAmountTextView.setText(String.format("%s %s", FragmentPfmDashboardDetail.this.prefManager.getUserCurrecny(), arrayList.get(1)));
        }
    }

    class CallableTask implements Callable<ArrayList<String>> {
        CallableTask() {
        }

        @Override

        public ArrayList<String> call() throws Exception {
            PrefManager prefManagerLocal = new PrefManager(FragmentPfmDashboardDetail.this.getActivity());
            FragmentPfmDashboardDetail host = FragmentPfmDashboardDetail.this;
            return PfmDashboardWebServices.getPrefManagerList(prefManagerLocal, host.monthlyMonth, host.monthlyYear, host.budgetInterval, "", 0L, 0L, "");
        }
    }

    class PfmActivityObserver implements Observer<ActivitiesModel> {
        PfmActivityObserver() {
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentPfmDashboardDetail.this.pfmDisposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override

        public void onNext(ActivitiesModel nextValue) {
            FragmentPfmDashboardDetail.this.progressBar.setVisibility(View.GONE);
            if (nextValue.getVoucherList().size() == 0) {
                FragmentPfmDashboardDetail.this.linearLayout.setVisibility(View.VISIBLE);
                return;
            }
            FragmentPfmDashboardDetail.this.linearLayout.setVisibility(View.GONE);
            ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(FragmentPfmDashboardDetail.this.getActivity(), nextValue.getVoucherList(), FragmentPfmDashboardDetail.this.budgetInterval, null, 0L);
            FragmentPfmDashboardDetail.this.transactionRecyclerView.setLayoutManager(new LinearLayoutManager(FragmentPfmDashboardDetail.this.getActivity()));
            FragmentPfmDashboardDetail.this.transactionRecyclerView.setNestedScrollingEnabled(false);
            FragmentPfmDashboardDetail.this.transactionRecyclerView.setAdapter(activitiesAdapter);
        }
    }

    class PfmActivityCallable implements Callable<ActivitiesModel> {
        PfmActivityCallable() {
        }

        @Override

        public ActivitiesModel call() throws Exception {
            PrefManager prefManagerLocal = FragmentPfmDashboardDetail.this.prefManager;
            FragmentPfmDashboardDetail host = FragmentPfmDashboardDetail.this;
            return DataSyncService.createActivitiesModelFromPrefManager(prefManagerLocal, host.monthlyMonth, host.monthlyYear, host.budgetInterval, "0", 0L, 0L, 0L, "", "limit 4", "", "vchyear desc,month DESC,vchday desc, id desc");
        }
    }

    class PfmAccountObserver implements Observer<ValuePair<List<Hkb_account>, Double>> {
        PfmAccountObserver() {
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
            FragmentPfmDashboardDetail.this.disposable = disposable;
        }

        @Override
        public void onError(Throwable exception) {
            FragmentPfmDashboardDetail.this.progressBar.setVisibility(View.GONE);
            AccountsDashboardAdapter accountsDashboardAdapter = new AccountsDashboardAdapter(FragmentPfmDashboardDetail.this.getActivity(), FragmentPfmDashboardDetail.this.accountList, FragmentPfmDashboardDetail.this);
            FragmentPfmDashboardDetail.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentPfmDashboardDetail.this.getActivity(), 0, false));
            FragmentPfmDashboardDetail.this.recyclerView.setNestedScrollingEnabled(true);
            FragmentPfmDashboardDetail.this.recyclerView.setAdapter(accountsDashboardAdapter);
        }

        @Override

        public void onNext(ValuePair<List<Hkb_account>, Double> nextValue) {
            FragmentPfmDashboardDetail.this.progressBar.setVisibility(View.GONE);
            List<Hkb_account> listA = nextValue.getFirst();
            double dDoubleValue = nextValue.getSecond().doubleValue();
            FragmentPfmDashboardDetail host = FragmentPfmDashboardDetail.this;
            FragmentActivity activity = FragmentPfmDashboardDetail.this.getActivity();
            FragmentManager fragmentManager = FragmentPfmDashboardDetail.this.getFragmentManager();
            FragmentPfmDashboardDetail nextFragmentPfmDashboardDetail = FragmentPfmDashboardDetail.this;
            host.adapter = new AccountsPfmDashboardAdapter(activity, listA, nextFragmentPfmDashboardDetail, true, nextFragmentPfmDashboardDetail.pfmValue);
            FragmentPfmDashboardDetail.this.recyclerView.setLayoutManager(new GridLayoutManager(FragmentPfmDashboardDetail.this.getActivity(), 3));
            FragmentPfmDashboardDetail.this.recyclerView.setNestedScrollingEnabled(true);
            FragmentPfmDashboardDetail.this.recyclerView.setAdapter(FragmentPfmDashboardDetail.this.adapter);
            FragmentPfmDashboardDetail.this.textView.setText(FormatUtils.formatAmount(dDoubleValue, FragmentPfmDashboardDetail.this.prefManager.getFormatLimit().intValue(), true));
            if (dDoubleValue < 0.0d) {
                FragmentPfmDashboardDetail.this.textView.setTextColor(ContextCompat.getColor(FragmentPfmDashboardDetail.this.textView.getContext(), R.color.softRed));
            }
        }
    }

    class PfmAccountCallable implements Callable<ValuePair<List<Hkb_account>, Double>> {
        PfmAccountCallable() {
        }

        @Override

        public ValuePair<List<Hkb_account>, Double> call() throws Exception {
            PrefManager prefManagerLocal = new PrefManager(FragmentPfmDashboardDetail.this.getActivity());
            FragmentPfmDashboardDetail host = FragmentPfmDashboardDetail.this;
            return PfmDashboardWebServices.calculateAccountsBalance(false, prefManagerLocal, host.monthlyMonth, host.monthlyYear, host.budgetInterval, "", 0L, 0L, "", "Cash,Bank,Person,Savings", 6);
        }
    }

    private void bindDetailTitle() {
        if (this.budgetInterval.equalsIgnoreCase("MONTHLY")) {
            this.titleActivityTextView.setText("Transactions for " + DateUtils.getMonthAbbreviation(Integer.parseInt(this.monthlyMonth) - 1, "DEFAULT") + " " + this.monthlyYear);
        }
    }

    private void initPfmDetailScreen() {
        this.prefManager = new PrefManager(getActivity());
        ViewUtils.tintFloatingActionButtonBackground(this.button, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.eventsButton, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.goalsButton, -1);
        ViewUtils.tintFloatingActionButtonBackground(this.historyButton, -1);
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_accounts);
        this.transactionRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_transaction);
        this.button = (FloatingActionButton) viewInflate.findViewById(R.id.fab_budget);
        this.eventsButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_events);
        this.goalsButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_goals);
        this.historyButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_history);
        this.viewAllTextView = (TextView) viewInflate.findViewById(R.id.btn_view_all);
        this.incomeAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_income_amount);
        this.expenseAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_expense_amount);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_placeholder);
        this.incomeLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_income);
        this.expenseLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_expense);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_spent_amount);
        this.titleActivityTextView = (TextView) viewInflate.findViewById(R.id.tv_title_activity);
        this.viewMoreAccountTextView = (TextView) viewInflate.findViewById(R.id.tv_view_more_account);
    }

    private void loadPfmAccounts() {
        this.progressBar.setVisibility(View.VISIBLE);
        this.accountList = new ArrayList<>();
        this.accountList.add(new Hkb_account());
        Hkb_account hkb_account = new Hkb_account();
        hkb_account.setBalance_amount(0.0d);
        this.accountList.add(hkb_account);
        Observable.fromCallable(new PfmAccountCallable()).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new PfmAccountObserver());
    }

    private void loadPfmSummary() {
        Observable.fromCallable(new CallableTask()).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new PfmSummaryObserver());
    }

    private void setupClickListeners() {
        this.button.setOnClickListener(this);
        this.eventsButton.setOnClickListener(this);
        this.goalsButton.setOnClickListener(this);
        this.historyButton.setOnClickListener(this);
        this.viewAllTextView.setOnClickListener(this);
        this.expenseLinearLayout.setOnClickListener(this);
        this.incomeLinearLayout.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.viewMoreAccountTextView.setOnClickListener(this);
    }

    private void loadPfmActivities() {
        Observable.fromCallable(new PfmActivityCallable()).subscribeOn(Schedulers.computation()).observeOn(AndroidSchedulers.mainThread()).subscribe(new PfmActivityObserver());
    }

    @Override
    public void onAccountSelected(String pfmDashboardDetailText, String pfmDashboardDetailValue, int accountValue) {
        if (accountValue == 0) {
            getActivity().startActivityForResult(new Intent(getActivity(), (Class<?>) AccountActivity.class), 100);
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_view_all:
                FragmentActivities fragmentActivities = new FragmentActivities();
                Bundle bundle = new Bundle();
                bundle.putInt("tab_position", this.pfmValue);
                bundle.putBoolean("check_pfm_history", true);
                fragmentActivities.setArguments(bundle);
                BaseActivity.pushFragment(fragmentActivities);
                break;
            case R.id.fab_budget:
                FragmentBudget fragmentBudget = new FragmentBudget();
                Bundle clickBundle = new Bundle();
                clickBundle.putString("budgetInterval", this.budgetInterval);
                clickBundle.putString("yearlyBudgetYear", this.yearlyMonth);
                clickBundle.putString("monthlyBudgetMonth", this.monthlyMonth);
                clickBundle.putString("monthlyBudgetYear", this.monthlyYear);
                clickBundle.putString("position", "" + this.pfmValue);
                fragmentBudget.setArguments(clickBundle);
                BaseActivity.pushFragment(fragmentBudget);
                break;
            case R.id.fab_events:
                BaseActivity.pushFragment(new FragmentEvent());
                break;
            case R.id.fab_goals:
                Intent intent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                intent.putExtra("transaction_type", 2);
                intent.putExtra("use_case", "atm");
                startActivityForResult(intent, 21);
                break;
            case R.id.fab_history:
                FragmentActivities fragmentActivitiesLocal = new FragmentActivities();
                Bundle pfmDashboardDetailBundle = new Bundle();
                pfmDashboardDetailBundle.putInt("tab_position", this.pfmValue);
                pfmDashboardDetailBundle.putBoolean("check_pfm_history", true);
                fragmentActivitiesLocal.setArguments(pfmDashboardDetailBundle);
                BaseActivity.pushFragment(fragmentActivitiesLocal);
                break;
            case R.id.icon_right:
                BaseActivity.pushFragment(new FragmentTransactionSearch());
                break;
            case R.id.ll_expense:
                FragmentActivities clickFragmentActivities = new FragmentActivities();
                Bundle clickValue = new Bundle();
                clickValue.putString("type", "2");
                clickFragmentActivities.setArguments(clickValue);
                BaseActivity.pushFragment(clickFragmentActivities);
                break;
            case R.id.ll_income:
                FragmentActivities pfmDashboardDetailFragmentActivities = new FragmentActivities();
                Bundle pfmDashboardDetailValue = new Bundle();
                pfmDashboardDetailValue.putString("type", "1");
                pfmDashboardDetailFragmentActivities.setArguments(pfmDashboardDetailValue);
                BaseActivity.pushFragment(pfmDashboardDetailFragmentActivities);
                break;
            case R.id.tv_view_more_account:
                BaseActivity.pushFragment(new FragmentAllAccounts());
                break;
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.budgetInterval = getArguments().getString("budget_interval");
            this.yearlyMonth = getArguments().getString("YEARLY_MONTH");
            this.monthlyMonth = getArguments().getString("MONTHLY_MONTH");
            this.monthlyYear = getArguments().getString("MONTHLY_YEAR");
            int selectedPosition = getArguments().getInt("position");
            this.pfmValue = selectedPosition;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_pfm_dashboard_detail, viewGroup, false);
        this.pfmView = viewInflate;
        setRecyclerView(viewInflate);
        initPfmDetailScreen();
        bindDetailTitle();
        loadPfmAccounts();
        loadPfmActivities();
        setupClickListeners();
        loadPfmSummary();
        return this.pfmView;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Disposable disposableLocal = this.pfmDashboardDetailDisposable;
        if (disposableLocal != null) {
            disposableLocal.dispose();
        }
        Disposable destroyDisposable = this.disposable;
        if (destroyDisposable != null) {
            destroyDisposable.dispose();
        }
        Disposable destroyValue = this.pfmDisposable;
        if (destroyValue != null) {
            destroyValue.dispose();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPfmAccounts();
        loadPfmActivities();
        setupClickListeners();
        loadPfmSummary();
    }
}
