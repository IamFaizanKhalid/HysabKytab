package com.iamfaizankhalid.hysabkytab.fragments.deals;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.DealsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.fragments.FragmentDealSearch;
import com.iamfaizankhalid.hysabkytab.fragments.flyers.FragmentWishList;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.DealClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.DealModel;
import com.iamfaizankhalid.hysabkytab.services.DealWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.List;

public class FragmentDealDetail extends BaseFragment implements View.OnClickListener {
    private RecyclerView recyclerView;
    private RecyclerView expireDealRecyclerView;
    private DealWebService dealWebService;
    private ImageView imageView;
    private ProgressBar progressBar;
    private TextView textView;
    private TextView viewAllEndingTextView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View dealView;
    private ImageView middleImageView;
    private DealsAdapter adapter;
    private LinearLayout linearLayout;
    private PrefManager prefManager;
    private RelativeLayout placeholderRelativeLayout;


    DealClickListener dealClickListener = itemView -> {
    };
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentDealDetail.this.progressBar.setVisibility(View.GONE);
            FragmentDealDetail.this.swipeRefreshLayout.setRefreshing(false);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentDealDetail.this.progressBar.setVisibility(View.GONE);
            FragmentDealDetail.this.setAdapter((List) hkbCategory);
            FragmentDealDetail.this.swipeRefreshLayout.setRefreshing(false);
            return null;
        }
    }


    class DealDetailResponseHandler implements WebServiceResponseInterface {
        DealDetailResponseHandler() {
        }

        @Override
        public void onWebServiceError(String dealDetailResponseText) {
            FragmentDealDetail.this.progressBar.setVisibility(View.GONE);
            if (FragmentDealDetail.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentDealDetail.this.getActivity().findViewById(android.R.id.content), dealDetailResponseText, -1);
            }
            FragmentDealDetail.this.swipeRefreshLayout.setRefreshing(false);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentDealDetail.this.progressBar.setVisibility(View.GONE);
            DealsAdapter dealsAdapter = new DealsAdapter(FragmentDealDetail.this.getContext(), (List) hkbCategory, null);
            FragmentDealDetail.this.expireDealRecyclerView.setLayoutManager(new LinearLayoutManager(FragmentDealDetail.this.getActivity(), 0, false));
            FragmentDealDetail.this.expireDealRecyclerView.setAdapter(dealsAdapter);
            FragmentDealDetail.this.swipeRefreshLayout.setRefreshing(false);
            FragmentDealDetail.this.expireDealRecyclerView.setNestedScrollingEnabled(false);
            return null;
        }
    }

    private void initializeDealDetailScreen() {
        ToolbarController.configureToolbar(getActivity(), "deal_detail");
        PrefManager prefManagerLocal = new PrefManager(getActivity());
        this.prefManager = prefManagerLocal;
        if (prefManagerLocal.getUserCountry().equalsIgnoreCase("PK")) {
            return;
        }
        this.swipeRefreshLayout.setVisibility(View.GONE);
        this.placeholderRelativeLayout.setVisibility(View.VISIBLE);
        this.imageView.setVisibility(View.INVISIBLE);
        this.middleImageView.setVisibility(View.INVISIBLE);
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_popular_deal);
        this.expireDealRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_expire_deal);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.middleImageView = (ImageView) getActivity().findViewById(R.id.icon_middle);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_view_all_popular);
        this.viewAllEndingTextView = (TextView) viewInflate.findViewById(R.id.tv_view_all_ending);
        this.swipeRefreshLayout = (SwipeRefreshLayout) viewInflate.findViewById(R.id.pull_down_refresh);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_deal);
        this.placeholderRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_placeholder);
    }


    public void loadDealDetail() {
        this.dealWebService.loadDealDetail(1, "0", "", "", "0", new DealDetailResponseHandler());
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.viewAllEndingTextView.setOnClickListener(this);
        this.middleImageView.setOnClickListener(this);
    }


    public void setAdapter(List<DealModel> list) {
        this.adapter = new DealsAdapter(getContext(), list, this.dealClickListener);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.recyclerView.setAdapter(this.adapter);
        this.recyclerView.setNestedScrollingEnabled(false);
    }

    private void showDealDetails(View dealDetailView) {
        this.recyclerView.setVisibility(View.GONE);
        this.linearLayout.setVisibility(View.VISIBLE);
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.icon_middle:
                BaseActivity.pushFragment(new FragmentDealSearch());
                break;
            case R.id.icon_right:
                BaseActivity.pushFragment(new FragmentWishList());
                break;
            case R.id.tv_view_all_ending:
                BaseActivity.pushFragment(new FragmentAllDeals());
                break;
            case R.id.tv_view_all_popular:
                BaseActivity.pushFragment(new FragmentAllDeals());
                break;
        }
    }

    private void refreshDeal() {
        this.dealWebService.loadDeals(1, "0", "", "", "0", this.webServiceResponseHandler);
        loadDealDetail();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.dealView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_deal_details, viewGroup, false);
            this.dealView = viewInflate;
            setRecyclerView(viewInflate);
            initializeDealDetailScreen();
            setupClickListeners();
            if (this.prefManager.getUserCountry().equalsIgnoreCase("PK")) {
                DealWebService dealWebServiceLocal = new DealWebService(getActivity());
                this.dealWebService = dealWebServiceLocal;
                dealWebServiceLocal.loadDeals(1, "0", "", "", "0", this.webServiceResponseHandler);
                loadDealDetail();
                this.swipeRefreshLayout.setOnRefreshListener(this::refreshDeal);
            } else {
                this.swipeRefreshLayout.setVisibility(View.GONE);
                this.placeholderRelativeLayout.setVisibility(View.VISIBLE);
                this.imageView.setVisibility(View.INVISIBLE);
                this.middleImageView.setVisibility(View.INVISIBLE);
            }
            if (Build.VERSION.SDK_INT > 19) {
                try {
                    showDealDetails(this.middleImageView);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        } else {
            this.swipeRefreshLayout.setOnRefreshListener(this::refreshDeal);
            setupClickListeners();
        }
        return this.dealView;
    }

    @Override
    public void onResume() {
        super.onResume();
        initializeDealDetailScreen();
    }
}
