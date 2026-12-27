package com.iamfaizankhalid.hysabkytab.components;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public abstract class PaginationScrollActivityListener extends RecyclerView.OnScrollListener {


    LinearLayoutManager paginationLinearLayoutManager;

    public PaginationScrollActivityListener(LinearLayoutManager linearLayoutManager) {
        this.paginationLinearLayoutManager = linearLayoutManager;
    }

    public abstract boolean isFlag();

    public abstract boolean isPaginationComplete();

    protected abstract void loadNextPage();

    @Override
    public void onScrolled(RecyclerView recyclerView, int scrolledValue, int paginationScrollActivityValue) {
        super.onScrolled(recyclerView, scrolledValue, paginationScrollActivityValue);
        int childCount = this.paginationLinearLayoutManager.getChildCount();
        int itemCount = this.paginationLinearLayoutManager.getItemCount();
        int firstVisibleItem = this.paginationLinearLayoutManager.findFirstVisibleItemPosition();
        if (isPaginationComplete() || isFlag() || childCount + firstVisibleItem < itemCount || firstVisibleItem < 0 || itemCount < 50) {
            return;
        }
        loadNextPage();
    }
}
