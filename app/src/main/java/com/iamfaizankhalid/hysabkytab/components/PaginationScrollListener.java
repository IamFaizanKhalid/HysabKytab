package com.iamfaizankhalid.hysabkytab.components;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public abstract class PaginationScrollListener extends RecyclerView.OnScrollListener {


    LinearLayoutManager paginationLinearLayoutManager;

    public PaginationScrollListener(LinearLayoutManager linearLayoutManager) {
        this.paginationLinearLayoutManager = linearLayoutManager;
    }

    public abstract boolean isPaginationComplete();

    public abstract boolean isPaginationLoading();

    protected abstract void loadNextPage();

    @Override
    public void onScrolled(RecyclerView recyclerView, int scrolledValue, int paginationScrollValue) {
        super.onScrolled(recyclerView, scrolledValue, paginationScrollValue);
        int childCount = this.paginationLinearLayoutManager.getChildCount();
        int itemCount = this.paginationLinearLayoutManager.getItemCount();
        int firstVisibleItem = this.paginationLinearLayoutManager.findFirstVisibleItemPosition();
        if (isPaginationLoading() || isPaginationComplete() || childCount + firstVisibleItem < itemCount || firstVisibleItem < 0 || itemCount < 20) {
            return;
        }
        loadNextPage();
    }
}
