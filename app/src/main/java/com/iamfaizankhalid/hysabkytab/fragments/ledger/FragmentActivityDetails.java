package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.adapters.AccountCategoryAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesPaginationAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.PaginationScrollActivityListener;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.listeners.FilterListener;
import com.iamfaizankhalid.hysabkytab.listeners.SortingListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.ActivitiesModel;
import com.iamfaizankhalid.hysabkytab.models.MonthlyBudget;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.ExcelExporter;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import io.reactivex.disposables.Disposable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class FragmentActivityDetails extends BaseFragment implements View.OnClickListener, ActivityLongPressListener, SharedPreferences.OnSharedPreferenceChangeListener {
    private static int detailsValue;
    private static int selectedPagerIndex;
    private static String detailsText;
    private static String sortingText;
    private FloatingActionButton button;
    private LinearLayout linearLayout;
    private String accountType;
    private ProgressBar progressBar;
    private String categoryJson;
    private Hkb_category category;
    private String accountJson;
    private Hkb_account account;
    private TextView openingBalanceTextView;
    private int selectedPosition;
    private ImageView clearFilterImageView;
    Disposable disposable;
    View detailsView;
    private LinearLayout filterLinearLayout;
    private ImageView rightImageView;
    private TextView filterCountTextView;
    private ActivitiesPaginationAdapter adapter;
    private LinearLayoutManager detailsLinearLayoutManager;
    private PrefManager prefManager;
    private ImageView middleImageView;
    String selectedPeriodLabel;
    private String transactionCountSummaryText;
    AccountCategoryAdapter accountCategoryAdapter;
    private RecyclerView recyclerView;
    private RecyclerView accountCategoryRecyclerView;
    private ImageView filterImageView;
    public long selectedCategoryId;
    public long selectedAccountId;
    public long selectedEventId;
    private RelativeLayout relativeLayout;
    private TextView addTransactionTextView;
    private TextView sortTextView;
    private LinearLayout placeholderLinearLayout;
    private FloatingActionButton borrowButton;
    private FloatingActionButton receiveButton;
    private FloatingActionButton payButton;
    private static String selectedPositionText = "0";
    private static String selectedFilterDetailText = "";
    private static String selectedFilterValueText = "0";
    private static String detailsTextDetail = "0";
    private static String detailsTextInfo = "0";

    private void handleSortSelected(String itemId, String sortingTextValue) {
        detailsText = itemId;
        FragmentActivityDetails.sortingText = sortingTextValue;
        for (int index = 0; index < ((FragmentActivities) getParentFragment()).layoutActivitiesTabLayout.getTabCount() + 1; index++) {
            FragmentActivities.map.put(Integer.valueOf(index), Boolean.TRUE);
        }
        ((FragmentActivities) getParentFragment()).adapter.refreshPager();
    }


    public String budgetInterval = "";
    public String monthlyMonth = "";
    public String monthlyYear = "";
    int loadedPageOffset = 1;
    SortingListener sortingListener = this::handleSortSelected;
    int selectedTransactionType = 1;
    FilterListener filterListener = new FilterListenerHandler();
    private List<Hkb_voucher> voucherList = new ArrayList<>();
    private String detailsTextData = "";
    private String detailsTextState = "vchyear desc,month DESC,vchday desc,id desc";
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private int loadedPageCount = 1;
    private boolean detailsFlag = false;
    private int detailsValueDetail = 50;
    private boolean paginationComplete = false;




    class FilterListenerHandler implements FilterListener {
        FilterListenerHandler() {
        }

        @Override
        public void onFilterChanged(String accountId, String positionText, String selectedItem, String filterAccountId, String categoryId, String eventId, String detailText) {
            FragmentActivityDetails.detailsValue = Integer.valueOf(positionText).intValue();
            FragmentActivityDetails.selectedPositionText = positionText;
            FragmentActivityDetails.selectedFilterValueText = filterAccountId;
            FragmentActivityDetails.detailsTextDetail = categoryId;
            FragmentActivityDetails.selectedFilterDetailText = detailText;
            FragmentActivityDetails.detailsTextInfo = eventId;
            FragmentActivityDetails.selectedPagerIndex = ((FragmentActivities) FragmentActivityDetails.this.getParentFragment()).viewPager.getCurrentItem() + 1;
            for (int index = 0; index < ((FragmentActivities) FragmentActivityDetails.this.getParentFragment()).layoutActivitiesTabLayout.getTabCount() + 1; index++) {
                FragmentActivities.activitiesMap.put(Integer.valueOf(index), Boolean.TRUE);
            }
            ((FragmentActivities) FragmentActivityDetails.this.getParentFragment()).adapter.notifyPagesChanged();
        }

        @Override
        public void onClearFilter() {
            FragmentActivityDetails.this.clearFilterImageView.performClick();
        }
    }


    
    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentActivityDetails.this.progressBar.setVisibility(View.GONE);
            FragmentActivityDetails.this.recyclerView.setVisibility(View.GONE);
            FragmentActivityDetails.this.placeholderLinearLayout.setVisibility(View.VISIBLE);
        }


        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            ActivitiesModel activitiesModel = (ActivitiesModel) hkbCategory;
            FragmentActivityDetails.this.progressBar.setVisibility(View.GONE);
            FragmentActivityDetails.this.displayAccountCategoryList(activitiesModel.getAmount(), activitiesModel.getOutflowAmount(), activitiesModel.getOpeningBalance());
            FragmentActivityDetails.this.openingBalanceTextView.setVisibility(View.GONE);
            FragmentActivityDetails.this.voucherList = activitiesModel.getVoucherList();
            FragmentActivityDetails.this.adapter.clearVoucherList();
            FragmentActivityDetails.this.adapter.appendVouchers(FragmentActivityDetails.this.voucherList);
            Log.i("accountname", FragmentActivityDetails.this.voucherList.toString());
            FragmentActivityDetails.this.loadNextActivityDetailsPage();
            if (activitiesModel.getVoucherList().size() <= 0) {
                FragmentActivityDetails.this.recyclerView.setVisibility(View.GONE);
                FragmentActivityDetails.this.placeholderLinearLayout.setVisibility(View.VISIBLE);
                return null;
            }
            FragmentActivity activity = FragmentActivityDetails.this.getActivity();
            List<Hkb_voucher> listA = activitiesModel.getVoucherList();
            FragmentActivityDetails controller = FragmentActivityDetails.this;
            ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(activity, listA, "", controller, controller.selectedAccountId);
            FragmentActivityDetails.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentActivityDetails.this.getActivity()));
            FragmentActivityDetails.this.recyclerView.setNestedScrollingEnabled(false);
            FragmentActivityDetails.this.recyclerView.setAdapter(activitiesAdapter);
            return null;
        }
    }


    class ActivityDetailsPaginationListener extends PaginationScrollActivityListener {
        ActivityDetailsPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isFlag() {
            return FragmentActivityDetails.this.detailsFlag;
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentActivityDetails.this.paginationComplete;
        }

        @Override
        protected void loadNextPage() {
            FragmentActivityDetails.this.paginationComplete = true;
            FragmentActivityDetails.this.loadedPageCount++;
            FragmentActivityDetails controller = FragmentActivityDetails.this;
            controller.loadedPageOffset++;
            if (controller.prefManager.getInterval() != null) {
                if (!FragmentActivityDetails.this.prefManager.getInterval().equalsIgnoreCase("ALL_TIME")) {
                    new LoadActivityDetailsTask().execute(new Void[0]);
                    return;
                }
                if (FragmentActivityDetails.this.prefManager.getAllTime().equalsIgnoreCase("income")) {
                    FragmentActivityDetails.this.selectedTransactionType = 1;
                } else {
                    FragmentActivityDetails.this.selectedTransactionType = 2;
                }
                new ActivityDetailsLoaderTask().execute(new Void[0]);
            }
        }
    }




    private class LoadActivityDetailsTask extends AsyncTask<Void, Void, ActivitiesModel> {
        private LoadActivityDetailsTask() {
        }


        @Override

        public ActivitiesModel doInBackground(Void... voidArr) {
            FragmentActivityDetails controller = FragmentActivityDetails.this;
            long accountId = controller.selectedAccountId;
            long categoryId = controller.selectedCategoryId;
            long eventId = controller.selectedEventId;
            int transactionType = Integer.parseInt(FragmentActivityDetails.selectedPositionText);
            FragmentActivityDetails fragmentActivityDetails = FragmentActivityDetails.this;
            String intervalType = fragmentActivityDetails.budgetInterval;
            String queryYear = fragmentActivityDetails.monthlyYear;
            String queryMonth = fragmentActivityDetails.monthlyMonth;
            List<Hkb_voucher> listE = QueryUtils.getTextList("", accountId, categoryId, eventId, transactionType, intervalType, queryYear, queryMonth, queryYear, queryMonth, queryYear, queryMonth, queryYear, fragmentActivityDetails.buildLimitRangeString(), FragmentActivityDetails.this.detailsTextData, FragmentActivityDetails.this.detailsTextState);
            ActivitiesModel activitiesModel = new ActivitiesModel(listE, 0.0d, 0.0d);
            FragmentActivityDetails incomeController = FragmentActivityDetails.this;
            long incomeAccountId = incomeController.selectedAccountId;
            long incomeCategoryId = incomeController.selectedCategoryId;
            int incomeTransactionType = Integer.parseInt(FragmentActivityDetails.selectedPositionText);
            FragmentActivityDetails incomeFragment = FragmentActivityDetails.this;
            String queryInterval = incomeFragment.budgetInterval;
            String summaryYear = incomeFragment.monthlyYear;
            String summaryMonth = incomeFragment.monthlyMonth;
            activitiesModel.setAmount(QueryUtils.calculateIncomeForPeriod(incomeAccountId, incomeCategoryId, incomeTransactionType, queryInterval, summaryYear, summaryMonth, summaryYear, summaryMonth, summaryYear, summaryMonth, summaryYear));
            FragmentActivityDetails outflowController = FragmentActivityDetails.this;
            long outflowAccountId = outflowController.selectedAccountId;
            long outflowCategoryId = outflowController.selectedCategoryId;
            int outflowTransactionType = Integer.parseInt(FragmentActivityDetails.selectedPositionText);
            FragmentActivityDetails outflowFragment = FragmentActivityDetails.this;
            String outflowInterval = outflowFragment.budgetInterval;
            String outflowYear = outflowFragment.monthlyYear;
            String outflowMonth = outflowFragment.monthlyMonth;
            activitiesModel.setOutflowAmount(QueryUtils.calculateExpenseForPeriod(outflowAccountId, outflowCategoryId, outflowTransactionType, outflowInterval, outflowYear, outflowMonth, outflowYear, outflowMonth, outflowYear, outflowMonth, outflowYear));
            FragmentActivityDetails openingController = FragmentActivityDetails.this;
            long openingAccountId = openingController.selectedAccountId;
            long openingCategoryId = openingController.selectedCategoryId;
            int openingTransactionType = Integer.parseInt(FragmentActivityDetails.selectedPositionText);
            FragmentActivityDetails carryController = FragmentActivityDetails.this;
            String carryInterval = carryController.budgetInterval;
            String carryYear = carryController.monthlyYear;
            String carryMonth = carryController.monthlyMonth;
            activitiesModel.setOpeningBalance(QueryUtils.calculateCarryOverBalance(openingAccountId, openingCategoryId, openingTransactionType, carryInterval, carryYear, carryMonth, carryYear, carryMonth, carryYear, carryMonth, carryYear));
            return activitiesModel;
        }


        @Override

        public void onPostExecute(ActivitiesModel activitiesModel) {
            super.onPostExecute(activitiesModel);
            FragmentActivityDetails.this.progressBar.setVisibility(View.GONE);
            FragmentActivityDetails.this.displayAccountCategoryList(activitiesModel.getAmount(), activitiesModel.getOutflowAmount(), activitiesModel.getOpeningBalance());
            FragmentActivityDetails.this.openingBalanceTextView.setText(String.format("Opening balance this month was %s", FormatUtils.formatAmount(activitiesModel.getOpeningBalance(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true)));
            if (FragmentActivityDetails.selectedPositionText.equals("0")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getAmount() + activitiesModel.getOutflowAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            } else if (FragmentActivityDetails.selectedPositionText.equals("1")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            } else if (FragmentActivityDetails.selectedPositionText.equals("2")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getOutflowAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            }
            FragmentActivityDetails.this.voucherList = activitiesModel.getVoucherList();
            FragmentActivityDetails.this.loadNextActivityDetailsPage();
            if (activitiesModel.getVoucherList().size() <= 0 && FragmentActivityDetails.this.adapter.getItemCount() <= 0) {
                FragmentActivityDetails.this.recyclerView.setVisibility(View.GONE);
                FragmentActivityDetails.this.placeholderLinearLayout.setVisibility(View.VISIBLE);
                return;
            }
            if (FragmentActivityDetails.this.loadedPageCount != 1) {
                FragmentActivityDetails.this.adapter.removeLoadingRow();
            }
            FragmentActivityDetails.this.adapter.appendVouchers(activitiesModel.getVoucherList());
            if (FragmentActivityDetails.this.loadedPageCount < FragmentActivityDetails.this.detailsValueDetail) {
                FragmentActivityDetails.this.adapter.appendLoadingRow();
            } else {
                FragmentActivityDetails.this.detailsFlag = true;
            }
            FragmentActivityDetails.this.paginationComplete = false;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            FragmentActivityDetails.this.progressBar.setVisibility(View.VISIBLE);
        }
    }


    private class ActivityDetailsLoaderTask extends AsyncTask<Void, Void, ActivitiesModel> {
        private ActivityDetailsLoaderTask() {
        }


        @Override

        public ActivitiesModel doInBackground(Void... voidArr) {
            FragmentActivityDetails controller = FragmentActivityDetails.this;
            long loaderAccountId = controller.selectedAccountId;
            long loaderCategoryId = controller.selectedCategoryId;
            long loaderEventId = controller.selectedEventId;
            int loaderTransactionType = controller.selectedTransactionType;
            String loaderInterval = controller.budgetInterval;
            String queryYear = controller.monthlyYear;
            String queryMonth = controller.monthlyMonth;
            ActivitiesModel activitiesModel = new ActivitiesModel(QueryUtils.getTextList("", loaderAccountId, loaderCategoryId, loaderEventId, loaderTransactionType, loaderInterval, queryYear, queryMonth, queryYear, queryMonth, queryYear, queryMonth, queryYear, controller.buildLimitRangeString(), FragmentActivityDetails.this.detailsTextData, FragmentActivityDetails.this.detailsTextState), 0.0d, 0.0d);
            FragmentActivityDetails fragmentActivityDetails = FragmentActivityDetails.this;
            long loaderIncomeAccountId = fragmentActivityDetails.selectedAccountId;
            long loaderIncomeCategoryId = fragmentActivityDetails.selectedCategoryId;
            int loaderIncomeTransactionType = fragmentActivityDetails.selectedTransactionType;
            String queryInterval = fragmentActivityDetails.budgetInterval;
            String summaryYear = fragmentActivityDetails.monthlyYear;
            String summaryMonth = fragmentActivityDetails.monthlyMonth;
            activitiesModel.setAmount(QueryUtils.calculateIncomeForPeriod(loaderIncomeAccountId, loaderIncomeCategoryId, loaderIncomeTransactionType, queryInterval, summaryYear, summaryMonth, summaryYear, summaryMonth, summaryYear, summaryMonth, summaryYear));
            FragmentActivityDetails loaderIncomeController = FragmentActivityDetails.this;
            long loaderOutflowAccountId = loaderIncomeController.selectedAccountId;
            long loaderOutflowCategoryId = loaderIncomeController.selectedCategoryId;
            int loaderOutflowTransactionType = loaderIncomeController.selectedTransactionType;
            String outflowInterval = loaderIncomeController.budgetInterval;
            String loaderOutflowYear = loaderIncomeController.monthlyYear;
            String loaderOutflowMonth = loaderIncomeController.monthlyMonth;
            activitiesModel.setOutflowAmount(QueryUtils.calculateExpenseForPeriod(loaderOutflowAccountId, loaderOutflowCategoryId, loaderOutflowTransactionType, outflowInterval, loaderOutflowYear, loaderOutflowMonth, loaderOutflowYear, loaderOutflowMonth, loaderOutflowYear, loaderOutflowMonth, loaderOutflowYear));
            FragmentActivityDetails incomeFragment = FragmentActivityDetails.this;
            long loaderOpeningAccountId = incomeFragment.selectedAccountId;
            long loaderOpeningCategoryId = incomeFragment.selectedCategoryId;
            int loaderOpeningTransactionType = incomeFragment.selectedTransactionType;
            String loaderCarryInterval = incomeFragment.budgetInterval;
            String loaderCarryYear = incomeFragment.monthlyYear;
            String loaderCarryMonth = incomeFragment.monthlyMonth;
            activitiesModel.setOpeningBalance(QueryUtils.calculateCarryOverBalance(loaderOpeningAccountId, loaderOpeningCategoryId, loaderOpeningTransactionType, loaderCarryInterval, loaderCarryYear, loaderCarryMonth, loaderCarryYear, loaderCarryMonth, loaderCarryYear, loaderCarryMonth, loaderCarryYear));
            return activitiesModel;
        }


        @Override

        public void onPostExecute(ActivitiesModel activitiesModel) {
            super.onPostExecute(activitiesModel);
            FragmentActivityDetails.this.progressBar.setVisibility(View.GONE);
            FragmentActivityDetails.this.openingBalanceTextView.setText(String.format("Opening balance this month was %s", FormatUtils.formatAmount(activitiesModel.getOpeningBalance(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true)));
            if (FragmentActivityDetails.selectedPositionText.equals("0")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getAmount() + activitiesModel.getOutflowAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            } else if (FragmentActivityDetails.selectedPositionText.equals("1")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            } else if (FragmentActivityDetails.selectedPositionText.equals("2")) {
                FragmentActivityDetails.this.addTransactionTextView.setText(FormatUtils.formatAmount(activitiesModel.getOutflowAmount(), FragmentActivityDetails.this.prefManager.getFormatLimit().intValue(), true));
            }
            FragmentActivityDetails.this.voucherList = activitiesModel.getVoucherList();
            FragmentActivityDetails.this.loadNextActivityDetailsPage();
            if (activitiesModel.getVoucherList().size() <= 0 && FragmentActivityDetails.this.adapter.getItemCount() <= 0) {
                FragmentActivityDetails.this.recyclerView.setVisibility(View.GONE);
                FragmentActivityDetails.this.placeholderLinearLayout.setVisibility(View.VISIBLE);
                return;
            }
            if (FragmentActivityDetails.this.loadedPageCount != 1) {
                FragmentActivityDetails.this.adapter.removeLoadingRow();
            }
            FragmentActivityDetails.this.adapter.appendVouchers(activitiesModel.getVoucherList());
            if (FragmentActivityDetails.this.loadedPageCount < FragmentActivityDetails.this.detailsValueDetail) {
                FragmentActivityDetails.this.adapter.appendLoadingRow();
            } else {
                FragmentActivityDetails.this.detailsFlag = true;
            }
            FragmentActivityDetails.this.paginationComplete = false;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            FragmentActivityDetails.this.progressBar.setVisibility(View.VISIBLE);
        }
    }

    private boolean checkState() {
        return ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.READ_EXTERNAL_STORAGE") == 0 && ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    private void onFilterChanged() {
        try {
            if (this.prefManager.getInterval() != null) {
                if (this.prefManager.getInterval().equalsIgnoreCase("ALL_TIME")) {
                    this.filterCountTextView.setText("1");
                    String detailsTextContent = MainActivity.mainText;
                    if (detailsTextContent != null) {
                        if (detailsTextContent.equalsIgnoreCase("1")) {
                            detailsValue = 1;
                        } else {
                            detailsValue = 2;
                        }
                        selectedPositionText = MainActivity.mainText;
                        MainActivity.mainText = null;
                    }
                    String detailsTextExtra = MainActivity.pendingCategoryId;
                    if (detailsTextExtra != null) {
                        detailsTextDetail = detailsTextExtra;
                        MainActivity.pendingCategoryId = null;
                    }
                    this.selectedCategoryId = Long.parseLong(detailsTextDetail);
                } else {
                    this.filterCountTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                    this.filterImageView.setColorFilter(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
                }
            }
            if (FragmentActivities.activitiesMap.get(Integer.valueOf(this.selectedPosition)) == null || !FragmentActivities.activitiesMap.get(Integer.valueOf(this.selectedPosition)).booleanValue()) {
                return;
            }
            String detailsTextSupporting = MainActivity.mainText;
            if (detailsTextSupporting != null) {
                if (detailsTextSupporting.equalsIgnoreCase("1")) {
                    detailsValue = 1;
                } else {
                    detailsValue = 2;
                }
                selectedPositionText = MainActivity.mainText;
                MainActivity.mainText = null;
            }
            String filterText = MainActivity.pendingCategoryId;
            if (filterText != null) {
                detailsTextDetail = filterText;
                MainActivity.pendingCategoryId = null;
            }
            ViewUtils.tintLinearLayoutBackground(this.filterLinearLayout, -1);
            this.filterCountTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
            this.filterImageView.setColorFilter(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            this.selectedAccountId = Long.parseLong(selectedFilterValueText);
            this.selectedCategoryId = Long.parseLong(detailsTextDetail);
            this.detailsTextData = selectedFilterDetailText;
            this.selectedEventId = Long.parseLong(detailsTextInfo);
        } catch (Exception exception) {
        }
    }

    private void updateDetailsHeaderText() {
        if (FragmentActivities.map.get(Integer.valueOf(this.selectedPosition)) == null || !FragmentActivities.map.get(Integer.valueOf(this.selectedPosition)).booleanValue()) {
            return;
        }
        this.detailsTextState = detailsText;
        this.sortTextView.setText(sortingText);
    }


    public String buildLimitRangeString() {
        int detailsValueInfo = this.loadedPageOffset * 50;
        StringBuilder builder = new StringBuilder();
        builder.append("limit ");
        builder.append(detailsValueInfo - 50);
        builder.append(",");
        builder.append(detailsValueInfo);
        return builder.toString();
    }

    private void resetFilterUi() {
        try {
            ViewUtils.tintLinearLayoutBackground(this.filterLinearLayout, -1);
            this.filterCountTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
            this.filterImageView.setColorFilter(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            if (!this.categoryJson.equals("")) {
                Hkb_category hkb_category = (Hkb_category) new Gson().fromJson(this.categoryJson, Hkb_category.class);
                this.category = hkb_category;
                long jLongValue = hkb_category.getId().longValue();
                this.selectedCategoryId = jLongValue;
            }
            if (!this.accountJson.equals("")) {
                Hkb_account hkb_account = (Hkb_account) new Gson().fromJson(this.accountJson, Hkb_account.class);
                this.account = hkb_account;
                long resetValue = hkb_account.getId().longValue();
                this.selectedAccountId = resetValue;
            }
            if (this.account.getId().longValue() != 0 || this.category.getId().longValue() != 0) {
                this.relativeLayout.setVisibility(View.VISIBLE);
                displayAccountCategoryList(0.0d, 0.0d, 0.0d);
                this.sortTextView.setVisibility(View.GONE);
                this.filterLinearLayout.setVisibility(View.GONE);
            }
            if (this.accountType.equalsIgnoreCase("Cash") || this.accountType.equalsIgnoreCase("Savings") || this.accountType.equalsIgnoreCase("Bank")) {
                this.linearLayout.setVisibility(View.GONE);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void bindViews(View viewInflate) {
        this.detailsView = viewInflate;
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_activities);
        this.accountCategoryRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_account_category);
        this.filterImageView = (ImageView) viewInflate.findViewById(R.id.btn_filter);
        this.filterLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_filter);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_top);
        this.addTransactionTextView = (TextView) viewInflate.findViewById(R.id.btn_add_transaction);
        this.sortTextView = (TextView) viewInflate.findViewById(R.id.btn_sort);
        this.placeholderLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_placeholder);
        this.receiveButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_receive);
        this.borrowButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_borrow);
        this.payButton = (FloatingActionButton) viewInflate.findViewById(R.id.fab_pay);
        this.button = (FloatingActionButton) viewInflate.findViewById(R.id.fab_lend);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_navigation);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.openingBalanceTextView = (TextView) viewInflate.findViewById(R.id.tv_opening_balance);
        this.clearFilterImageView = (ImageView) viewInflate.findViewById(R.id.iv_clear_filter);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.middleImageView = (ImageView) getActivity().findViewById(R.id.icon_middle);
        this.filterCountTextView = (TextView) viewInflate.findViewById(R.id.tv_filter_count);
    }

    private void resetActivityDetailsState() {
        FragmentActivities.activitiesMap.clear();
        FragmentActivities.map.clear();
        FragmentActivities.hashMap.clear();
        this.selectedAccountId = 0L;
        this.selectedCategoryId = 0L;
        detailsValue = 0;
        selectedFilterDetailText = "";
        detailsText = "";
        sortingText = "";
        detailsTextInfo = "0";
        ((FragmentActivities) getParentFragment()).adapter.notifyPagesChanged();
    }


    public void displayAccountCategoryList(double inflowAmount, double outflowAmount, double openingBalance) {
        this.accountCategoryAdapter = new AccountCategoryAdapter(getActivity(), this.account, this.category, getFragmentManager(), inflowAmount, outflowAmount, this.accountType, openingBalance, this.monthlyMonth, this.monthlyYear, this.budgetInterval);
        this.accountCategoryRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.accountCategoryRecyclerView.setNestedScrollingEnabled(false);
        this.accountCategoryRecyclerView.setAdapter(this.accountCategoryAdapter);
        this.accountCategoryAdapter.notifyDataSetChanged();
    }

    private void setupClickListeners() {
        this.filterImageView.setOnClickListener(this);
        this.sortTextView.setOnClickListener(this);
        this.borrowButton.setOnClickListener(this);
        this.button.setOnClickListener(this);
        this.payButton.setOnClickListener(this);
        this.receiveButton.setOnClickListener(this);
        this.clearFilterImageView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
        this.middleImageView.setOnClickListener(this);
    }

    private void loadActivityDetailsForInterval() {
        try {
            if (this.budgetInterval.equals("MONTHLY")) {
                int currentItem = ((FragmentActivities) getParentFragment()).viewPager.getCurrentItem();
                List<MonthlyBudget> list = ((FragmentActivities) getParentFragment()).monthlyBudgetList;
                Date date = new SimpleDateFormat("MMM").parse(list.get(currentItem).getText());
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                this.selectedPeriodLabel = list.get(currentItem).getText() + " " + list.get(currentItem).getValue();
                this.transactionCountSummaryText = "Monthly : " + this.voucherList.size() + " Transaction(s)";
            } else if (this.budgetInterval.equals("QUARTERLY")) {
                String string = ((FragmentActivities) getParentFragment()).quarterlyBudgetList.get(((FragmentActivities) getParentFragment()).viewPager.getCurrentItem()).toString();
                this.selectedPeriodLabel = string;
                this.transactionCountSummaryText = "Quaterly : " + this.voucherList.size() + " Transaction(s)";
            } else if (this.budgetInterval.equals("HALF_YEARLY")) {
                String detailsTextContent = ((FragmentActivities) getParentFragment()).halfYearlyBudgetList.get(((FragmentActivities) getParentFragment()).viewPager.getCurrentItem()).getText();
                this.selectedPeriodLabel = detailsTextContent;
                this.transactionCountSummaryText = "Half Yearly : " + this.voucherList.size() + " Transaction(s)";
            } else if (this.budgetInterval.equals("YEARLY")) {
                String currentPeriodText = ((FragmentActivities) getParentFragment()).textList.get(((FragmentActivities) getParentFragment()).viewPager.getCurrentItem());
                this.selectedPeriodLabel = currentPeriodText;
                this.transactionCountSummaryText = "Yearly : " + this.voucherList.size() + " Transaction(s)";
            } else if (this.budgetInterval.equals("ALL_TIME")) {
                this.selectedPeriodLabel = "All Time";
                this.transactionCountSummaryText = this.selectedPeriodLabel + " : " + this.voucherList.size() + " Transaction(s)";
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }


    public void loadNextActivityDetailsPage() {
        if (FragmentActivities.hashMap.get(Integer.valueOf(selectedPagerIndex)) == null || !FragmentActivities.hashMap.get(Integer.valueOf(selectedPagerIndex)).booleanValue()) {
            return;
        }
        if (checkState()) {
            exportActivityDetailsExcel();
        } else {
            requestStoragePermissions();
        }
        FragmentActivities.hashMap.put(Integer.valueOf(selectedPagerIndex), Boolean.FALSE);
    }

    private void showActivitySortMenu() {
        PopupMenu popupMenu = new PopupMenu(getActivity(), this.sortTextView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_sort, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            this.sortingListener.onSortSelected(QueryUtils.getSortOrderClause(menuItem.getItemId()), menuItem.getTitle().toString());
            return true;
        });
        popupMenu.show();
    }

    private void requestStoragePermissions() {
        requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, androidx.appcompat.R.styleable.AppCompatTheme_textAppearanceListItem);
    }

    public void resetDetailsValues() {
        this.selectedAccountId = 0L;
        this.selectedCategoryId = 0L;
        selectedFilterValueText = "0";
        detailsTextDetail = "0";
        detailsValue = 0;
        selectedPositionText = "0";
        detailsText = "";
        selectedFilterDetailText = "";
        sortingText = "";
        detailsTextInfo = "0";
    }

    public void exportActivityDetailsExcel() {
        if (getActivity() != null) {
            ExcelExporter.exportTransactions(getActivity(), this.budgetInterval, this.monthlyMonth, this.monthlyYear, this.voucherList, this.selectedAccountId, this.selectedCategoryId, detailsTextInfo, selectedPositionText, this.detailsTextData, this.detailsTextState);
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        if (resultCode == -1 && requestCode == 100 && intent != null && intent.getExtras().getBoolean("refresh")) {
            ((FragmentActivities) getParentFragment()).adapter.notifyPagesChanged();
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add_transaction:
                Intent intent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                intent.putExtra("transaction_type", 1);
                intent.putExtra("use_case", "pay");
                startActivityForResult(intent, 100);
                break;
            case R.id.btn_filter:
                FragmentFilter fragmentFilter = new FragmentFilter(this.filterListener);
                Bundle bundle = new Bundle();
                bundle.putString("amount", this.detailsTextData);
                bundle.putLong("account_id", this.selectedAccountId);
                bundle.putLong("category_id", this.selectedCategoryId);
                bundle.putString("type", selectedPositionText);
                bundle.putLong("event_id", this.selectedEventId);
                fragmentFilter.setArguments(bundle);
                BaseActivity.pushFragment(fragmentFilter);
                break;
            case R.id.btn_sort:
                showActivitySortMenu();
                break;
            case R.id.fab_borrow:
                Intent clickIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                clickIntent.putExtra("transaction_type", 3);
                clickIntent.putExtra("use_case", "borrow");
                startActivityForResult(clickIntent, 100);
                break;
            case R.id.fab_lend:
                Intent detailsIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                detailsIntent.putExtra("transaction_type", 3);
                detailsIntent.putExtra("use_case", "lend");
                startActivityForResult(detailsIntent, 100);
                break;
            case R.id.fab_pay:
                Intent clickValue = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                clickValue.putExtra("transaction_type", 3);
                clickValue.putExtra("use_case", "pay");
                startActivityForResult(clickValue, 100);
                break;
            case R.id.fab_receive:
                Intent transactionIntent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                transactionIntent.putExtra("transaction_type", 3);
                transactionIntent.putExtra("use_case", "receive");
                startActivityForResult(transactionIntent, 100);
                break;
            case R.id.icon_middle:
                BaseActivity.pushFragment(new FragmentTransactionSearch());
                break;
            case R.id.icon_right:
                selectedPagerIndex = ((FragmentActivities) getParentFragment()).viewPager.getCurrentItem() + 1;
                for (int index = 0; index < ((FragmentActivities) getParentFragment()).layoutActivitiesTabLayout.getTabCount() + 1; index++) {
                    if (index == selectedPagerIndex) {
                        FragmentActivities.hashMap.put(Integer.valueOf(index), Boolean.TRUE);
                    } else {
                        FragmentActivities.hashMap.put(Integer.valueOf(index), Boolean.FALSE);
                    }
                }
                ((FragmentActivities) getParentFragment()).adapter.notifyPagesChanged();
                break;
            case R.id.iv_clear_filter:
                resetActivityDetailsState();
                break;
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.categoryJson = getArguments().getString("category", "{id:0}");
            this.accountJson = getArguments().getString("account", "{id:0}");
            this.accountType = getArguments().getString("account_type", "Cash");
            this.budgetInterval = getArguments().getString("budget_interval");
            this.monthlyMonth = getArguments().getString("MONTHLY_MONTH");
            this.monthlyYear = getArguments().getString("MONTHLY_YEAR");
            this.selectedPosition = getArguments().getInt("position");
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_activities_details, viewGroup, false);
        bindViews(viewInflate);
        resetFilterUi();
        this.prefManager = new PrefManager(getActivity());
        onFilterChanged();
        updateDetailsHeaderText();
        setupClickListeners();
        this.adapter = new ActivitiesPaginationAdapter(getActivity(), new ArrayList<>(), this.budgetInterval, this, this.selectedAccountId);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        this.detailsLinearLayoutManager = linearLayoutManager;
        this.recyclerView.setLayoutManager(linearLayoutManager);
        this.recyclerView.setNestedScrollingEnabled(false);
        this.recyclerView.setAdapter(this.adapter);
        loadActivityDetailsForInterval();
        if (this.prefManager.getInterval() != null) {
            if (this.prefManager.getInterval().equalsIgnoreCase("ALL_TIME")) {
                if (this.prefManager.getAllTime().equalsIgnoreCase("income")) {
                    this.selectedTransactionType = 1;
                } else {
                    this.selectedTransactionType = 2;
                }
            }
            new LoadActivityDetailsTask().execute(new Void[0]);
        }
        this.recyclerView.addOnScrollListener(new ActivityDetailsPaginationListener(this.detailsLinearLayoutManager));
        return viewInflate;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            this.prefManager.registerPreferenceChangeListener(getActivity(), this);
            Disposable disposableLocal = this.disposable;
            if (disposableLocal != null) {
                disposableLocal.dispose();
            }
        } catch (Exception unused) {
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (grantResults.length <= 0) {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        } else if (requestCode == 101) {
            exportActivityDetailsExcel();
        }
    }

    @Override
    public void onResume() {
        DataSyncService.loadActivitiesModel(new PrefManager(getActivity()), this.monthlyMonth, this.monthlyYear, this.budgetInterval, String.valueOf(detailsValue), this.selectedEventId, this.selectedAccountId, this.selectedCategoryId, "", "", this.detailsTextData, this.detailsTextState, this.webServiceResponseHandler);
        super.onResume();
        try {
            loadActivityDetailsForInterval();
            setTransactionCountTextView();
        } catch (Exception exception) {
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
    }

    @Override
    public void onStart() {
        super.onStart();
        try {
            this.prefManager.initializePreferences(getActivity(), this);
        } catch (Exception unused) {
        }
    }


    private void setTransactionCountTextView() {
        TextView textView = (TextView) this.detailsView.findViewById(R.id.tv_transaction_count);
        textView.setText(this.transactionCountSummaryText);
    }
}
