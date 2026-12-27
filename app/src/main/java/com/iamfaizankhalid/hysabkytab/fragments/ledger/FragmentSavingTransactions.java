package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.SavingsTransactionsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.SavingWebService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ProgressBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;

public class FragmentSavingTransactions extends BaseFragment implements ActivityLongPressListener, View.OnClickListener {

    private RecyclerView recyclerView;
    private TextView textView;
    private TextView goalAcheievedTextView;
    private Hkb_goal goal;
    private String savingText;
    private LinearLayout linearLayout;
    private long isActive;
    private TextView goalNameTextView;
    private TextView targetDateTextView;
    private TextView goalSpentTextView;
    private TextView goalAmountTextView;
    private TextView goalSpentPercentageTextView;
    private ProgressBar progressBar;
    private ImageView imageView;
    private ProgressBar savingProgressBar;
    private TextView titleTextView;
    private PrefManager prefManager;
    private ImageCompat.Options options;
    ButtonClickListener buttonClickListener = new ButtonClickListenerHandler();
    double savingAmount = 0.0d;

    class ButtonClickListenerHandler implements ButtonClickListener {

        
        class ResponseHandler implements WebServiceResponseInterface {
            ResponseHandler() {
            }

            @Override
            public void onWebServiceError(String errorMessage) {
            }

            @Override
            public <T> T[] onWebServiceResult(T hkbCategory) {
                FragmentSavingTransactions.this.getActivity().getSupportFragmentManager().popBackStack();
                return null;
            }
        }

        ButtonClickListenerHandler() {
        }

        @Override
        public void hasSaving() {
            SavingWebService.completeGoal(new PrefManager(FragmentSavingTransactions.this.getActivity()), FragmentSavingTransactions.this.goal, new ResponseHandler());
        }
    }

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            Hkb_goal hkb_goal = (Hkb_goal) hkbCategory;
            FragmentSavingTransactions.this.goalAmountTextView.setText("/" + FormatUtils.formatAmount(hkb_goal.getAmount(), new PrefManager(FragmentSavingTransactions.this.getActivity()).getFormatLimit().intValue(), false));
            FragmentSavingTransactions.this.goalNameTextView.setText(hkb_goal.getTitle());
            FragmentSavingTransactions.this.goalSpentTextView.setText(FormatUtils.formatAmount(Double.parseDouble(hkb_goal.getFlex1()), FragmentSavingTransactions.this.prefManager.getFormatLimit().intValue(), true));
            FragmentSavingTransactions.this.targetDateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_goal.getTarget_end_date()));
            double searchAmount = (Double.parseDouble(hkb_goal.getFlex1()) / hkb_goal.getAmount()) * 100.0d;
            FragmentSavingTransactions.this.savingAmount = Double.parseDouble(hkb_goal.getFlex1());
            ViewUtils.updateBalanceProgress(FragmentSavingTransactions.this.getActivity(), (int) searchAmount, FragmentSavingTransactions.this.progressBar, FragmentSavingTransactions.this.goalSpentPercentageTextView);
            ImageCompat.createRequestFromContext(FragmentSavingTransactions.this.getContext()).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_goal.getIcon(), FragmentSavingTransactions.this.getActivity()))).createRequestFromOptions(FragmentSavingTransactions.this.options.createOptionsFromValue(R.drawable.saving_goal)).loadInto(FragmentSavingTransactions.this.imageView);
            return null;
        }
    }

    class SavingTransactionsResponseHandler implements WebServiceResponseInterface {
        SavingTransactionsResponseHandler() {
        }

        @Override
        public void onWebServiceError(String savingTransactionsResponseText) {
            ProgressBarUtils.hideProgressBar(FragmentSavingTransactions.this.savingProgressBar, FragmentSavingTransactions.this.getActivity());
            FragmentSavingTransactions.this.recyclerView.setVisibility(View.GONE);
            FragmentSavingTransactions.this.linearLayout.setVisibility(View.VISIBLE);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ProgressBarUtils.hideProgressBar(FragmentSavingTransactions.this.savingProgressBar, FragmentSavingTransactions.this.getActivity());
            List<Hkb_goal_trx> list = (List<Hkb_goal_trx>) hkbCategory;
            if (list.size() <= 0) {
                onWebServiceError("");
                return null;
            }
            SavingsTransactionsAdapter savingsTransactionsAdapter = new SavingsTransactionsAdapter(FragmentSavingTransactions.this.getActivity(), list, FragmentSavingTransactions.this.goal);
            FragmentSavingTransactions.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentSavingTransactions.this.getActivity()));
            FragmentSavingTransactions.this.recyclerView.setAdapter(savingsTransactionsAdapter);
            return null;
        }
    }

    private void onSavingDateChanged(String savingTransactionsText) {
        long savingTransactionsValue = DateUtils.currentTimeMillis();
        Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(new SimpleDateFormat("dd/MM/yyyy").parse(this.savingText));
            if (savingTransactionsValue >= calendar.getTimeInMillis()) {
                this.goalAcheievedTextView.setVisibility(View.GONE);
            }
        } catch (ParseException exception) {
            exception.printStackTrace();
        }
    }

    private void getGoal() {
        if (getArguments() != null) {
            this.goal = (Hkb_goal) new Gson().fromJson(getArguments().getString("goal"), Hkb_goal.class);
            this.isActive = getArguments().getLong("is_active", 0L);
        }
    }

    private void initializeSavingTransactionsScreen() {
        ToolbarController.configureToolbar(getActivity(), "saving_goal_transactions");
        this.prefManager = new PrefManager(getActivity());
        this.savingText = String.valueOf(formatValue(this.goal.getId().longValue()));
        if (this.isActive == 1) {
            this.goalAcheievedTextView.setVisibility(View.GONE);
            this.textView.setVisibility(View.GONE);
        }
        onSavingDateChanged(this.savingText);
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_saving_transaction);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_saving);
        this.goalAcheievedTextView = (TextView) viewInflate.findViewById(R.id.btn_goal_acheieved);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_placeholder);
        this.goalNameTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_name);
        this.targetDateTextView = (TextView) viewInflate.findViewById(R.id.tv_target_date);
        this.goalSpentTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_spent);
        this.goalAmountTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_amount);
        this.goalSpentPercentageTextView = (TextView) viewInflate.findViewById(R.id.tv_goal_spent_percentage);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_goal_image);
        this.savingProgressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private String formatValue(long savingTransactionsValue) {
        List<Hkb_goal> listFindWithQuery = SugarRecord.findWithQuery(Hkb_goal.class, "select * from hkbgoal where id = " + savingTransactionsValue, new String[0]);
        return listFindWithQuery.size() > 0 ? String.valueOf(listFindWithQuery.get(0).getActual_end_date()) : "";
    }

    private void loadSavingTransactions() {
        SavingWebService.loadGoalTransactionTotal(new PrefManager(getActivity()), 1, this.goal.getId().longValue(), new ResponseHandler());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.goalAcheievedTextView.setOnClickListener(this);
    }

    private void loadSavingTransactionsForGoal() {
        ProgressBarUtils.showProgressBar(this.savingProgressBar, getActivity());
        SavingWebService.loadGoalTransactions(new PrefManager(getActivity()), this.goal.getId(), new SavingTransactionsResponseHandler());
    }

    private void updateSavingTransactionsTitle() {
        this.titleTextView.setText("Saving Goals");
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_add_saving) {
            Bundle bundle = new Bundle();
            bundle.putLong("id", this.goal.getId().longValue());
            FragmentAddSavingTransaction fragmentAddSavingTransaction = new FragmentAddSavingTransaction();
            fragmentAddSavingTransaction.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddSavingTransaction);
            return;
        }
        if (id != R.id.btn_goal_acheieved) {
            return;
        }
        Bundle clickBundle = new Bundle();
        clickBundle.putString("title", "Goal Achieved");
        clickBundle.putString("desc", "Well Done!! You have successfully achieved your saving goal. More power to you");
        clickBundle.putString("action", "Mark as Achieved");
        OneButtonDialog oneButtonDialog = new OneButtonDialog(this.buttonClickListener);
        oneButtonDialog.setArguments(clickBundle);
        oneButtonDialog.show(getFragmentManager(), "");
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_saving_transaction, viewGroup, false);
        this.options = new ImageCompat.Options().getThis();
        getGoal();
        setRecyclerView(viewInflate);
        initializeSavingTransactionsScreen();
        loadSavingTransactionsForGoal();
        setupClickListeners();
        loadSavingTransactions();
        updateSavingTransactionsTitle();
        formatValue(this.goal.getId().longValue());
        return viewInflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            ViewUtils.updateBalanceProgress(getActivity(), (int) ((Double.parseDouble(String.valueOf(this.savingAmount)) / this.goal.getAmount()) * 100.0d), this.progressBar, this.goalSpentPercentageTextView);
        } catch (Exception unused) {
        }
    }
}
