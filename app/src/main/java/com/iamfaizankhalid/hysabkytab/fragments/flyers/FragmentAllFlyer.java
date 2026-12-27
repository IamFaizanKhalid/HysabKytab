package com.iamfaizankhalid.hysabkytab.fragments.flyers;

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
import com.iamfaizankhalid.hysabkytab.adapters.FlyerAllDealsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.PaginationScrollListener;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.FlyerFilterListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class FragmentAllFlyer extends BaseFragment implements View.OnClickListener, WebServiceResponseInterface {


    int allValue;
    private RecyclerView recyclerView;
    private ImageView imageView;
    private LinearLayout linearLayout;
    private TextView sortTextView;
    private TextView filterCountTextView;
    private ImageView filterImageView;
    private FlyerAllDealsAdapter adapter;
    private LinearLayoutManager allLinearLayoutManager;
    private FlyerWebService flyerWebService;
    private View allView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private String allText = "1";
    private int allFlyerValue = 1;
    private int currentPage = 1;
    private boolean allFlag = false;
    private int totalPages = 20;
    private boolean allFlyerFlag = false;
    private String allFlyerText = "";
    private String dealCategoryFilter = "";
    private String retailerFilter = "";
    private String flyerFilter = "0";
    FlyerFilterListener flyerFilterListener = new FlyerFilterListenerHandler();


    
    class FlyerFilterListenerHandler implements FlyerFilterListener {


        
        class FlyerFilterPaginationListener extends PaginationScrollListener {
            FlyerFilterPaginationListener(LinearLayoutManager linearLayoutManager) {
                super(linearLayoutManager);
            }

            @Override
            public boolean isPaginationComplete() {
                return FragmentAllFlyer.this.allFlag;
            }

            @Override
            public boolean isPaginationLoading() {
                return FragmentAllFlyer.this.allFlyerFlag;
            }

            @Override
            protected void loadNextPage() {
                FragmentAllFlyer.this.allFlyerFlag = true;
                FragmentAllFlyer.nextPaginationIndex(FragmentAllFlyer.this);
                FragmentAllFlyer.calculateFragmentAllFlyer(FragmentAllFlyer.this);
                FragmentAllFlyer.this.flyerWebService.loadAllFlyers(FragmentAllFlyer.this.allFlyerText, FragmentAllFlyer.this.retailerFilter, FragmentAllFlyer.this.dealCategoryFilter, FragmentAllFlyer.this.flyerFilter, FragmentAllFlyer.this.allText, "", FragmentAllFlyer.this.allFlyerValue);
            }
        }

        FlyerFilterListenerHandler() {
        }

        @Override
        public void onFlyerFilterChanged(String flyerFilterText, String dealCategoryText, String retailerText, String flyerText) {
            ViewUtils.tintLinearLayoutBackground(FragmentAllFlyer.this.linearLayout, -1);
            FragmentAllFlyer.this.filterCountTextView.setTextColor(ContextCompat.getColor(FragmentAllFlyer.this.getActivity(), R.color.colorPrimaryDark));
            FragmentAllFlyer.this.filterImageView.setColorFilter(ContextCompat.getColor(FragmentAllFlyer.this.getActivity(), R.color.colorPrimaryDark), PorterDuff.Mode.SRC_IN);
            FragmentAllFlyer.this.allFlyerText = flyerFilterText;
            FragmentAllFlyer.this.dealCategoryFilter = dealCategoryText;
            FragmentAllFlyer.this.retailerFilter = retailerText;
            FragmentAllFlyer.this.flyerFilter = flyerText;
            FragmentAllFlyer host = FragmentAllFlyer.this;
            host.adapter = new FlyerAllDealsAdapter(host.getActivity(), new ArrayList<>());
            FragmentAllFlyer fragmentAllFlyer = FragmentAllFlyer.this;
            fragmentAllFlyer.allLinearLayoutManager = new LinearLayoutManager(fragmentAllFlyer.getActivity());
            FragmentAllFlyer.this.recyclerView.setLayoutManager(FragmentAllFlyer.this.allLinearLayoutManager);
            FragmentAllFlyer.this.recyclerView.setAdapter(FragmentAllFlyer.this.adapter);
            FragmentAllFlyer.this.allFlyerValue = 1;
            FragmentAllFlyer.this.currentPage = 1;
            FragmentAllFlyer.this.allFlag = false;
            FragmentAllFlyer.this.totalPages = 20;
            FragmentAllFlyer.this.allFlyerFlag = false;
            FragmentAllFlyer flyerFilterFragmentAllFlyer = FragmentAllFlyer.this;
            flyerFilterFragmentAllFlyer.allValue = 0;
            flyerFilterFragmentAllFlyer.progressBar.setVisibility(View.VISIBLE);
            FragmentAllFlyer.this.flyerWebService.loadAllFlyers(FragmentAllFlyer.this.allFlyerText, FragmentAllFlyer.this.retailerFilter, FragmentAllFlyer.this.dealCategoryFilter, FragmentAllFlyer.this.flyerFilter, FragmentAllFlyer.this.allText, "", FragmentAllFlyer.this.allFlyerValue);
            FragmentAllFlyer.this.recyclerView.addOnScrollListener(new FlyerFilterPaginationListener(FragmentAllFlyer.this.allLinearLayoutManager));
        }
    }


    class FlyerPaginationListener extends PaginationScrollListener {
        FlyerPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllFlyer.this.allFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllFlyer.this.allFlyerFlag;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllFlyer.this.allFlyerFlag = true;
            FragmentAllFlyer.nextPaginationIndex(FragmentAllFlyer.this);
            FragmentAllFlyer.calculateFragmentAllFlyer(FragmentAllFlyer.this);
            FragmentAllFlyer.this.progressBar.setVisibility(View.VISIBLE);
            FragmentAllFlyer.this.flyerWebService.loadAllFlyers(FragmentAllFlyer.this.allFlyerText, FragmentAllFlyer.this.retailerFilter, FragmentAllFlyer.this.dealCategoryFilter, FragmentAllFlyer.this.flyerFilter, FragmentAllFlyer.this.allText, "", FragmentAllFlyer.this.allFlyerValue);
        }
    }




    class FlyerSecondaryPaginationListener extends PaginationScrollListener {
        FlyerSecondaryPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllFlyer.this.allFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllFlyer.this.allFlyerFlag;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllFlyer.this.allFlyerFlag = true;
            FragmentAllFlyer.nextPaginationIndex(FragmentAllFlyer.this);
            FragmentAllFlyer.calculateFragmentAllFlyer(FragmentAllFlyer.this);
            FragmentAllFlyer.this.flyerWebService.loadAllFlyers(FragmentAllFlyer.this.allFlyerText, FragmentAllFlyer.this.retailerFilter, FragmentAllFlyer.this.dealCategoryFilter, FragmentAllFlyer.this.flyerFilter, FragmentAllFlyer.this.allText, "", FragmentAllFlyer.this.allFlyerValue);
        }
    }


    private void handleSortMenuItem(MenuItem menuItem) {
        this.sortTextView.setText(menuItem.getTitle());
        if (menuItem.getItemId() == R.id.tv_date_dsc) {
            this.allText = "0";
        } else if (menuItem.getItemId() == R.id.tv_date_asc) {
            this.allText = "1";
        } else if (menuItem.getItemId() == R.id.tv_price_asc) {
            this.allText = "2";
        } else if (menuItem.getItemId() == R.id.tv_price_dsc) {
            this.allText = "3";
        }
        this.adapter = new FlyerAllDealsAdapter(getActivity(), new ArrayList<>());
        this.allLinearLayoutManager = new LinearLayoutManager(getActivity());
        this.recyclerView.setLayoutManager(this.allLinearLayoutManager);
        this.recyclerView.setAdapter(this.adapter);
        this.allFlyerValue = 1;
        this.currentPage = 1;
        this.allFlag = false;
        this.totalPages = 20;
        this.allFlyerFlag = false;
        this.allValue = 0;
        this.progressBar.setVisibility(View.VISIBLE);
        this.flyerWebService.loadAllFlyers(this.allFlyerText, this.retailerFilter, this.dealCategoryFilter, this.flyerFilter, this.allText, "", this.allFlyerValue);
        this.recyclerView.addOnScrollListener(new FlyerMenuItemPaginationListener(this.allLinearLayoutManager));
    }

    class FlyerMenuItemPaginationListener extends PaginationScrollListener {
        FlyerMenuItemPaginationListener(LinearLayoutManager linearLayoutManager) {
            super(linearLayoutManager);
        }

        @Override
        public boolean isPaginationComplete() {
            return FragmentAllFlyer.this.allFlag;
        }

        @Override
        public boolean isPaginationLoading() {
            return FragmentAllFlyer.this.allFlyerFlag;
        }

        @Override
        protected void loadNextPage() {
            FragmentAllFlyer.this.allFlyerFlag = true;
            FragmentAllFlyer.nextPaginationIndex(FragmentAllFlyer.this);
            FragmentAllFlyer.calculateFragmentAllFlyer(FragmentAllFlyer.this);
            FragmentAllFlyer.this.flyerWebService.loadAllFlyers(FragmentAllFlyer.this.allFlyerText, FragmentAllFlyer.this.retailerFilter, FragmentAllFlyer.this.dealCategoryFilter, FragmentAllFlyer.this.flyerFilter, FragmentAllFlyer.this.allText, "", FragmentAllFlyer.this.allFlyerValue);
        }
    }

    static int calculateFragmentAllFlyer(FragmentAllFlyer host) {
        int currentPageIndex = host.allFlyerValue;
        host.allFlyerValue = currentPageIndex + 1;
        return currentPageIndex;
    }

    static int nextPaginationIndex(FragmentAllFlyer host) {
        int nextValue = host.currentPage;
        host.currentPage = nextValue + 1;
        return nextValue;
    }

    private void configureToolbar() {
        ToolbarController.configureToolbar(getActivity(), "all_flyers");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_flyer_deals);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_filter);
        this.sortTextView = (TextView) viewInflate.findViewById(R.id.btn_sort);
        this.filterCountTextView = (TextView) viewInflate.findViewById(R.id.tv_filter_count);
        this.filterImageView = (ImageView) viewInflate.findViewById(R.id.btn_filter);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.swipeRefreshLayout = (SwipeRefreshLayout) viewInflate.findViewById(R.id.pull_down_refresh);
    }

    private void setFlag(List<FlyerDealModel> list) {
        if (this.currentPage != 1) {
            this.adapter.removeLoadingPlaceholder();
        }
        this.adapter.appendFlyerDealModels(list);
        if (this.currentPage < this.totalPages) {
            this.adapter.appendLoadingDeal();
        } else {
            this.allFlag = true;
        }
        this.allFlyerFlag = false;
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.linearLayout.setOnClickListener(this);
        this.sortTextView.setOnClickListener(this);
    }

    private void showSortMenu(TextView textView, Hkb_account hkb_account, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(getActivity(), this.sortTextView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_sort, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            handleSortMenuItem(menuItem);
            return true;
        });
        popupMenu.show();
    }

    @Override
    public void onWebServiceError(String webText) {
        this.progressBar.setVisibility(View.GONE);
        if (getActivity() != null) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), webText, -1);
        }
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_sort) {
            showSortMenu(this.sortTextView, null, null);
        } else if (id == R.id.icon_right) {
            BaseActivity.pushFragment(new FragmentFlyerSearch());
        } else {
            if (id != R.id.ll_filter) {
                return;
            }
            BaseActivity.pushFragment(new FragmentFlyerFilter(this.flyerFilterListener));
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.allView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_all_flyer, viewGroup, false);
            this.allView = viewInflate;
            setRecyclerView(viewInflate);
            configureToolbar();
            setupClickListeners();
            FlyerWebService flyerWebServiceLocal = new FlyerWebService(getContext(), this);
            this.flyerWebService = flyerWebServiceLocal;
            flyerWebServiceLocal.loadAllFlyers(this.allFlyerText, this.retailerFilter, this.dealCategoryFilter, this.flyerFilter, this.allText, "", this.allFlyerValue);
            this.adapter = new FlyerAllDealsAdapter(getActivity(), new ArrayList<>());
            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
            this.allLinearLayoutManager = linearLayoutManager;
            this.recyclerView.setLayoutManager(linearLayoutManager);
            this.recyclerView.setAdapter(this.adapter);
            this.recyclerView.addOnScrollListener(new FlyerPaginationListener(this.allLinearLayoutManager));
            this.swipeRefreshLayout.setOnRefreshListener(() -> {
            FragmentAllFlyer host = FragmentAllFlyer.this;
            this.adapter = new FlyerAllDealsAdapter(this.getActivity(), new ArrayList<>());
            FragmentAllFlyer fragmentAllFlyer = FragmentAllFlyer.this;
            this.allLinearLayoutManager = new LinearLayoutManager(this.getActivity());
            this.recyclerView.setLayoutManager(this.allLinearLayoutManager);
            this.recyclerView.setAdapter(this.adapter);
            this.allFlyerValue = 1;
            this.currentPage = 1;
            this.allFlag = false;
            this.totalPages = 20;
            this.allFlyerFlag = false;
            FragmentAllFlyer refreshFragmentAllFlyer = FragmentAllFlyer.this;
            this.allValue = 0;
            this.progressBar.setVisibility(View.VISIBLE);
            this.flyerWebService.loadAllFlyers(this.allFlyerText, this.retailerFilter, this.dealCategoryFilter, this.flyerFilter, this.allText, "", this.allFlyerValue);
        });
        } else {
            configureToolbar();
            this.recyclerView.addOnScrollListener(new FlyerSecondaryPaginationListener(this.allLinearLayoutManager));
        }
        return this.allView;
    }

    @Override
    public <T> T[] onWebServiceResult(T hkbCategory) {
        this.progressBar.setVisibility(View.GONE);
        this.swipeRefreshLayout.setRefreshing(false);
        setFlag((List) hkbCategory);
        return null;
    }
}
