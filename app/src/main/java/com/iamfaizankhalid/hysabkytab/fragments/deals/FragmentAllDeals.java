package com.iamfaizankhalid.hysabkytab.fragments.deals;

import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.SimilarDealPaginationAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.PaginationScrollListener;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.fragments.FragmentDealSearch;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.DealFilterListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.DealModel;
import com.iamfaizankhalid.hysabkytab.services.DealWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class FragmentAllDeals extends BaseFragment implements View.OnClickListener {
    private ImageView imageView;
    int allValue;
    private RecyclerView recyclerView;
    private SimilarDealPaginationAdapter adapter;
    private DealWebService dealWebService;
    private LinearLayoutManager allLinearLayoutManager;
    private LinearLayout linearLayout;
    private TextView sortTextView;
    private TextView filterCountTextView;
    private ImageView filterImageView;
    private View allView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;


    public String allText = "0";
    public String allDealsText = "";
    public String allDealsValue = "";
    int currentPage = 2;
    private int loadedDealCount = 1;
    private boolean allDealsFlag = false;
    private int maxDealCount = 20;
    private boolean loadingNextPage = false;
    private String sortOrderText = "0";
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    DealFilterListener dealFilterListener = new DealFilterListenerHandler();


    
    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentAllDeals.this.progressBar.setVisibility(View.GONE);
            FragmentAllDeals.this.swipeRefreshLayout.setRefreshing(false);
            if (FragmentAllDeals.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentAllDeals.this.getActivity().findViewById(android.R.id.content), errorMessage, -1);
            }
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentAllDeals.this.progressBar.setVisibility(View.GONE);
            FragmentAllDeals.this.swipeRefreshLayout.setRefreshing(false);
            FragmentAllDeals.this.displayDeals((List) hkbCategory);
            return null;
        }
    }


    class DealFilterListenerHandler implements DealFilterListener {
        DealFilterListenerHandler() {
        }

        @Override
        public void onDealFilterChanged(String brandNameText, String dealFilterText, String progressText) {
            ViewUtils.tintLinearLayoutBackground(FragmentAllDeals.this.linearLayout, -1);
            FragmentAllDeals.this.filterCountTextView.setTextColor(ContextCompat.getColor(FragmentAllDeals.this.getActivity(), R.color.colorPrimaryDark));
            FragmentAllDeals.this.filterImageView.setColorFilter(ContextCompat.getColor(FragmentAllDeals.this.getActivity(), R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            FragmentAllDeals.this.adapter = new SimilarDealPaginationAdapter(new ArrayList<>(), FragmentAllDeals.this.getActivity());
            FragmentAllDeals host = FragmentAllDeals.this;
            host.allLinearLayoutManager = new LinearLayoutManager(host.getActivity());
            FragmentAllDeals.this.recyclerView.setLayoutManager(FragmentAllDeals.this.allLinearLayoutManager);
            FragmentAllDeals.this.recyclerView.setAdapter(FragmentAllDeals.this.adapter);
            FragmentAllDeals.this.loadedDealCount = 1;
            FragmentAllDeals.this.allDealsFlag = false;
            FragmentAllDeals.this.maxDealCount = 20;
            FragmentAllDeals.this.loadingNextPage = false;
            FragmentAllDeals fragmentAllDeals = FragmentAllDeals.this;
            fragmentAllDeals.allValue = 0;
            fragmentAllDeals.currentPage = 1;
            fragmentAllDeals.allText = progressText;
            fragmentAllDeals.allDealsText = dealFilterText;
            fragmentAllDeals.allDealsValue = brandNameText;
            fragmentAllDeals.progressBar.setVisibility(View.VISIBLE);
            DealWebService dealWebServiceLocal = FragmentAllDeals.this.dealWebService;
            FragmentAllDeals dealFilterFragmentAllDeals = FragmentAllDeals.this;
            dealWebServiceLocal.loadDeals(dealFilterFragmentAllDeals.currentPage, dealFilterFragmentAllDeals.allText, dealFilterFragmentAllDeals.allDealsText, dealFilterFragmentAllDeals.allDealsValue, dealFilterFragmentAllDeals.sortOrderText, FragmentAllDeals.this.webServiceResponseHandler);
        }
    }


    class DealsPaginationScrollListener extends PaginationScrollListener {
        DealsPaginationScrollListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllDeals.this.allDealsFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllDeals.this.loadingNextPage;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllDeals.this.loadingNextPage = true;
            FragmentAllDeals.calculateFragmentAllDeals(FragmentAllDeals.this);
            FragmentAllDeals host = FragmentAllDeals.this;
            host.currentPage++;
            host.progressBar.setVisibility(View.VISIBLE);
            DealWebService dealWebServiceLocal = FragmentAllDeals.this.dealWebService;
            FragmentAllDeals fragmentAllDeals = FragmentAllDeals.this;
            dealWebServiceLocal.loadDeals(fragmentAllDeals.currentPage, fragmentAllDeals.allText, fragmentAllDeals.allDealsText, fragmentAllDeals.allDealsValue, fragmentAllDeals.sortOrderText, FragmentAllDeals.this.webServiceResponseHandler);
        }
    }




    class DealsSecondaryPaginationListener extends PaginationScrollListener {
        DealsSecondaryPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllDeals.this.allDealsFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllDeals.this.loadingNextPage;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllDeals.this.loadingNextPage = true;
            FragmentAllDeals.calculateFragmentAllDeals(FragmentAllDeals.this);
            FragmentAllDeals host = FragmentAllDeals.this;
            host.currentPage++;
            host.progressBar.setVisibility(View.VISIBLE);
            DealWebService dealWebServiceLocal = FragmentAllDeals.this.dealWebService;
            FragmentAllDeals fragmentAllDeals = FragmentAllDeals.this;
            dealWebServiceLocal.loadDeals(fragmentAllDeals.currentPage, fragmentAllDeals.allText, fragmentAllDeals.allDealsText, fragmentAllDeals.allDealsValue, fragmentAllDeals.sortOrderText, FragmentAllDeals.this.webServiceResponseHandler);
        }
    }


    private void handleSortMenuItem(MenuItem menuItem) {
        this.sortTextView.setText(menuItem.getTitle());
        if (menuItem.getItemId() == R.id.tv_date_dsc) {
            this.sortOrderText = "0";
        } else if (menuItem.getItemId() == R.id.tv_date_asc) {
            this.sortOrderText = "1";
        } else if (menuItem.getItemId() == R.id.tv_price_asc) {
            this.sortOrderText = "2";
        } else if (menuItem.getItemId() == R.id.tv_price_dsc) {
            this.sortOrderText = "3";
        }
        this.adapter = new SimilarDealPaginationAdapter(new ArrayList<>(), getActivity());
        this.allLinearLayoutManager = new LinearLayoutManager(getActivity());
        this.recyclerView.setLayoutManager(this.allLinearLayoutManager);
        this.recyclerView.setAdapter(this.adapter);
        this.loadedDealCount = 1;
        this.allDealsFlag = false;
        this.maxDealCount = 20;
        this.loadingNextPage = false;
        this.allValue = 0;
        this.currentPage = 2;
        this.progressBar.setVisibility(View.VISIBLE);
        this.dealWebService.loadDeals(this.currentPage, this.allText, this.allDealsText, this.allDealsValue, this.sortOrderText, this.webServiceResponseHandler);
        this.recyclerView.addOnScrollListener(new DealsMenuItemPaginationListener(this.allLinearLayoutManager));
    }

    class DealsMenuItemPaginationListener extends PaginationScrollListener {
        DealsMenuItemPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllDeals.this.allDealsFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllDeals.this.loadingNextPage;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllDeals.this.loadingNextPage = true;
            FragmentAllDeals.calculateFragmentAllDeals(FragmentAllDeals.this);
            FragmentAllDeals host = FragmentAllDeals.this;
            host.currentPage++;
            DealWebService dealWebServiceLocal = host.dealWebService;
            FragmentAllDeals fragmentAllDeals = FragmentAllDeals.this;
            dealWebServiceLocal.loadDeals(fragmentAllDeals.currentPage, fragmentAllDeals.allText, fragmentAllDeals.allDealsText, fragmentAllDeals.allDealsValue, fragmentAllDeals.sortOrderText, FragmentAllDeals.this.webServiceResponseHandler);
        }
    }

    static int calculateFragmentAllDeals(FragmentAllDeals host) {
        int previousCount = host.loadedDealCount;
        host.loadedDealCount = previousCount + 1;
        return previousCount;
    }

    private void configureToolbar() {
        ToolbarController.configureToolbar(getActivity(), "all_deals");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_deals);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_filter);
        this.sortTextView = (TextView) viewInflate.findViewById(R.id.btn_sort);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.filterCountTextView = (TextView) viewInflate.findViewById(R.id.tv_filter_count);
        this.filterImageView = (ImageView) viewInflate.findViewById(R.id.btn_filter);
        this.swipeRefreshLayout = (SwipeRefreshLayout) viewInflate.findViewById(R.id.pull_down_refresh);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
    }


    public void displayDeals(List<DealModel> list) {
        if (this.loadedDealCount != 1) {
            this.adapter.removeLoadingPlaceholder();
        }
        this.adapter.appendDealModels(list);
        if (this.loadedDealCount < this.maxDealCount) {
            this.adapter.appendLoadingDeal();
        } else {
            this.allDealsFlag = true;
        }
        this.loadingNextPage = false;
    }

    private void setupClickListeners() {
        this.linearLayout.setOnClickListener(this);
        this.sortTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    private void showSortMenu(TextView textView, Hkb_account hkb_account, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(getActivity(), this.sortTextView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_sort_deal, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            handleSortMenuItem(menuItem);
            return true;
        });
        popupMenu.show();
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_sort) {
            showSortMenu(this.sortTextView, null, null);
        } else if (id == R.id.icon_right) {
            BaseActivity.pushFragment(new FragmentDealSearch());
        } else {
            if (id != R.id.ll_filter) {
                return;
            }
            BaseActivity.pushFragment(new FragmentDealFilter(this.dealFilterListener));
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.allView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_all_deals, viewGroup, false);
            this.allView = viewInflate;
            setRecyclerView(viewInflate);
            configureToolbar();
            setupClickListeners();
            this.dealWebService = new DealWebService(getContext());
            this.progressBar.setVisibility(View.VISIBLE);
            this.dealWebService.loadDeals(this.currentPage, this.allText, this.allDealsText, this.allDealsValue, this.sortOrderText, this.webServiceResponseHandler);
            this.adapter = new SimilarDealPaginationAdapter(new ArrayList<>(), getActivity());
            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
            this.allLinearLayoutManager = linearLayoutManager;
            this.recyclerView.setLayoutManager(linearLayoutManager);
            this.recyclerView.setAdapter(this.adapter);
            this.recyclerView.addOnScrollListener(new DealsPaginationScrollListener(this.allLinearLayoutManager));
            this.swipeRefreshLayout.setOnRefreshListener(() -> {
            this.loadedDealCount = 1;
            this.allDealsFlag = false;
            this.maxDealCount = 20;
            this.loadingNextPage = false;
            FragmentAllDeals host = FragmentAllDeals.this;
            this.allValue = 0;
            this.currentPage = 2;
            this.adapter = new SimilarDealPaginationAdapter(new ArrayList<>(), this.getActivity());
            FragmentAllDeals fragmentAllDeals = FragmentAllDeals.this;
            this.allLinearLayoutManager = new LinearLayoutManager(this.getActivity());
            this.recyclerView.setLayoutManager(this.allLinearLayoutManager);
            this.recyclerView.setAdapter(this.adapter);
            
            FragmentAllDeals refreshFragmentAllDeals = FragmentAllDeals.this;
            this.dealWebService.loadDeals(this.currentPage, this.allText, this.allDealsText, this.allDealsValue, this.sortOrderText, this.webServiceResponseHandler);
        });
        } else {
            configureToolbar();
            this.recyclerView.addOnScrollListener(new DealsSecondaryPaginationListener(this.allLinearLayoutManager));
        }
        return this.allView;
    }
}
