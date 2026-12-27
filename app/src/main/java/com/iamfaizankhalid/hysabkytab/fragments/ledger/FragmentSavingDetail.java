package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.SavingsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.SavingItemClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.SavingWebService;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ProgressBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.List;

public class FragmentSavingDetail extends BaseFragment implements SavingItemClickListener, View.OnClickListener {

    private int savingValue;
    private RecyclerView recyclerView;
    private RecyclerView dealsRecyclerView;
    private TextView textView;
    private TextView learnMoreTextView;
    private LinearLayout linearLayout;
    private TextView leftAmountTextView;
    private TextView goalAmountTextView;
    private TextView goalSpentTextView;
    private ProgressBar progressBar;
    private PrefManager prefManager;
    private ProgressBar savingProgressBar;
    private TextView titleTextView;
    double savingAmount;
    double savingDetailAmount;
    double savingDetailValue;
    double savedProgressPercent;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            ProgressBarUtils.hideProgressBar(FragmentSavingDetail.this.savingProgressBar, FragmentSavingDetail.this.getActivity());
            FragmentSavingDetail.this.recyclerView.setVisibility(View.GONE);
            FragmentSavingDetail.this.linearLayout.setVisibility(View.VISIBLE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentSavingDetail.this.savingProgressBar, FragmentSavingDetail.this.getActivity());
            List<Hkb_goal> list = (List) hkbCategory;
            FragmentSavingDetail.this.logGoalProgress((Hkb_goal) list.get(0));
            list.remove(0);
            if (list.size() <= 0) {
                FragmentSavingDetail.this.goalSpentTextView.setText("0");
                FragmentSavingDetail.this.leftAmountTextView.setText("0");
                FragmentSavingDetail.this.goalAmountTextView.setText("/0");
                onWebServiceError("");
                return null;
            }
            for (Hkb_goal hkb_goal : list) {
                if (hkb_goal.getTitle() != "null") {
                    FragmentSavingDetail.this.applySavingAmount(hkb_goal.getAmount(), hkb_goal.getFlex1());
                    FragmentSavingDetail.this.addToSpentAmount(hkb_goal.getFlex1());
                    FragmentSavingDetail.this.addToSavedAmount(hkb_goal.getAmount());
                    FragmentSavingDetail.this.updateSavingProgress();
                }
            }
            FragmentSavingDetail host = FragmentSavingDetail.this;
            host.savingAmount = 0.0d;
            host.savingDetailAmount = 0.0d;
            host.savingDetailValue = 0.0d;
            host.savedProgressPercent = 0.0d;
            SavingsAdapter savingsAdapter = new SavingsAdapter(host.getActivity(), list, FragmentSavingDetail.this);
            FragmentSavingDetail.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentSavingDetail.this.getActivity()));
            FragmentSavingDetail.this.recyclerView.setNestedScrollingEnabled(false);
            FragmentSavingDetail.this.recyclerView.setAdapter(savingsAdapter);
            return null;
        }
    }

    class GoalListResponseHandler implements WebServiceResponseInterface {
        GoalListResponseHandler() {
        }

        @Override
        public void onWebServiceError(String goalListResponseText) {
            ProgressBarUtils.hideProgressBar(FragmentSavingDetail.this.savingProgressBar, FragmentSavingDetail.this.getActivity());
            FragmentSavingDetail.this.dealsRecyclerView.setVisibility(View.GONE);
            FragmentSavingDetail.this.titleTextView.setVisibility(View.GONE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentSavingDetail.this.savingProgressBar, FragmentSavingDetail.this.getActivity());
            List<Hkb_goal> list = (List) hkbCategory;
            FragmentSavingDetail.this.logGoalProgress((Hkb_goal) list.get(0));
            list.remove(0);
            if (list.size() <= 0) {
                onWebServiceError("");
                return null;
            }
            SavingsAdapter savingsAdapter = new SavingsAdapter(FragmentSavingDetail.this.getActivity(), list, FragmentSavingDetail.this);
            FragmentSavingDetail.this.dealsRecyclerView.setLayoutManager(new LinearLayoutManager(FragmentSavingDetail.this.getActivity()));
            FragmentSavingDetail.this.dealsRecyclerView.setNestedScrollingEnabled(false);
            FragmentSavingDetail.this.dealsRecyclerView.setAdapter(savingsAdapter);
            return null;
        }
    }

    class GoalDeleteResponseHandler implements WebServiceResponseInterface {

        final Hkb_goal goal;
        final int goalValue;

        GoalDeleteResponseHandler(Hkb_goal hkb_goal, int goalDeleteResponseValue) {
            this.goal = hkb_goal;
            this.goalValue = goalDeleteResponseValue;
        }

        @Override
        public void onWebServiceError(String goalDeleteResponseText) {
            this.goal.setSync(0);
            this.goal.setActive(0);
            this.goal.save();
            FragmentSavingDetail.this.loadSavingGoals();
            FragmentSavingDetail.this.loadSavingDetailData();
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            this.goal.setSync(1);
            this.goal.setActive(0);
            this.goal.save();
            if (this.goalValue == 0) {
                MainActivity.mutableLiveData.setValue(Boolean.FALSE);
            }
            FragmentSavingDetail.this.loadSavingGoals();
            FragmentSavingDetail.this.loadSavingDetailData();
            return null;
        }
    }

    private void initializeSavingDetailScreen() {
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_saving);
        this.dealsRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_deals);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_saving);
        this.learnMoreTextView = (TextView) viewInflate.findViewById(R.id.tv_learn_more);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_placeholder);
        this.goalAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_amount);
        this.goalSpentTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_spent);
        this.leftAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_left_amount);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.savingProgressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.titleTextView = (TextView) viewInflate.findViewById(R.id.tv_title);
    }

    public void loadSavingDetailData() {
        ProgressBarUtils.showProgressBar(this.savingProgressBar, getActivity());
        SavingWebService.loadGoalsByType(new PrefManager(getActivity()), 1, new GoalListResponseHandler());
    }

    public void addToSavedAmount(double addAmount) {
        if (addAmount != 0.0d) {
            double addValue = this.savingDetailValue + addAmount;
            this.savingDetailValue = addValue;
            String savingDetailText = FormatUtils.formatAmount(addValue, this.prefManager.getFormatLimit().intValue(), false);
            this.goalAmountTextView.setText("/" + savingDetailText);
        }
    }

    public void updateSavingProgress() {
        double updatedProgress = this.savedProgressPercent + ((this.savingDetailAmount / this.savingDetailValue) * 100.0d);
        this.savedProgressPercent = updatedProgress;
        ViewUtils.updateBalanceProgress(getActivity(), (int) this.savedProgressPercent, this.progressBar, new TextView(BaseActivity.getAppContext()));
    }

    public void addToSpentAmount(String savingDetailText) {
        double addAmount = this.savingDetailAmount + Double.parseDouble(savingDetailText);
        this.savingDetailAmount = addAmount;
        this.goalSpentTextView.setText(FormatUtils.formatAmount(addAmount, this.prefManager.getFormatLimit().intValue(), true));
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.learnMoreTextView.setOnClickListener(this);
    }

    public void applySavingAmount(double amount, String amountText) {
        double updatedAmount = this.savingAmount + (amount - Double.parseDouble(amountText));
        this.savingAmount = updatedAmount;
        this.leftAmountTextView.setText(FormatUtils.formatAmount(updatedAmount, this.prefManager.getFormatLimit().intValue(), false));
    }

    public void loadSavingGoals() {
        SavingWebService.loadGoalsByType(this.prefManager, 0, new ResponseHandler());
    }

    public void logGoalProgress(Hkb_goal hkb_goal) {
    }

    public void isFromNotif() {
        Bundle arguments = getArguments();
        if (arguments == null || !arguments.getBoolean("is_fromNotif", false)) {
            return;
        }
        BaseActivity.pushFragment(new FragmentAddSaving());
    }

    @Override
    public void setGoal(Hkb_goal hkb_goal) {
        Bundle bundle = new Bundle();
        bundle.putString("goal", new Gson().toJson(hkb_goal));
        bundle.putLong("is_active", this.savingValue);
        FragmentSavingTransactions fragmentSavingTransactions = new FragmentSavingTransactions();
        fragmentSavingTransactions.setArguments(bundle);
        BaseActivity.pushFragment(fragmentSavingTransactions);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_add_saving) {
            BaseActivity.pushFragment(new FragmentAddSaving());
        } else {
            if (id != R.id.tv_learn_more) {
                return;
            }
            BaseActivity.pushFragment(new FragmentSavingLearnMore());
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_saving_detail, viewGroup, false);
        initPrefManager();
        setRecyclerView(viewInflate);
        initializeSavingDetailScreen();
        isFromNotif();
        loadSavingGoals();
        loadSavingDetailData();
        setupClickListeners();
        ToolbarController.configureToolbar(getActivity(), "saving_goal_detail");
        return viewInflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) getActivity()).hideSyncStatusViews();
        loadSavingGoals();
        loadSavingDetailData();
    }

    @Override
    public void onSavingGoalAction(Hkb_goal hkb_goal) {
        int sync = hkb_goal.getSync();
        hkb_goal.setActive(0);
        SavingWebService.deleteGoal(hkb_goal, sync, getActivity(), new GoalDeleteResponseHandler(hkb_goal, sync));
    }
}
