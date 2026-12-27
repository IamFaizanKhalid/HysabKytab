package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;

public class FragmentWishList extends BaseFragment {


    private TabLayout layoutTabLayout;
    private String[] wishTextArray = {"Active", "Expired"};


    class BaseOnTabSelectedListenerHandler implements TabLayout.BaseOnTabSelectedListener {
        BaseOnTabSelectedListenerHandler() {
        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {
        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_name);
            ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(FragmentWishList.this.getActivity(), R.color.tab_event_background));
            textView.setTextColor(ContextCompat.getColor(FragmentWishList.this.getActivity(), R.color.white));
        }

        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            TextView textView = (TextView) tab.getCustomView().findViewById(R.id.tv_tab_name);
            ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(FragmentWishList.this.getActivity(), R.color.white));
            textView.setTextColor(ContextCompat.getColor(FragmentWishList.this.getActivity(), R.color.colorPrimaryDark));
            if (tab.getPosition() == 0) {
                Bundle bundle = new Bundle();
                bundle.putInt("is_active", 0);
                FragmentWishListDetail fragmentWishListDetail = new FragmentWishListDetail();
                fragmentWishListDetail.setArguments(bundle);
                FragmentWishList.this.replaceChildFragment(fragmentWishListDetail);
                return;
            }
            Bundle tabBundle = new Bundle();
            tabBundle.putInt("is_active", 1);
            FragmentWishListDetail fragmentWishListDetailLocal = new FragmentWishListDetail();
            fragmentWishListDetailLocal.setArguments(tabBundle);
            FragmentWishList.this.replaceChildFragment(fragmentWishListDetailLocal);
        }
    }

    private View createViewFromValue(int wishListValue) {
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab_event, (ViewGroup) null);
        ((TextView) viewInflate.findViewById(R.id.tv_tab_name)).setText(this.wishTextArray[wishListValue]);
        return viewInflate;
    }

    private void applyWishListToolbar() {
        ToolbarController.configureToolbar(getActivity(), "wishlist");
    }

    private void bindTabLayout(View viewInflate) {
        this.layoutTabLayout = (TabLayout) viewInflate.findViewById(R.id.tab_layout);
    }


    private void setupTabSelectionListener() {
        this.layoutTabLayout.addOnTabSelectedListener(new BaseOnTabSelectedListenerHandler());
    }

    private void addWishListTabs() {
        TabLayout tabLayout = this.layoutTabLayout;
        TabLayout.Tab tab = tabLayout.newTab();
        tab.setCustomView(createViewFromValue(0));
        tabLayout.addTab(tab);
        TabLayout wishListTabLayout = this.layoutTabLayout;
        TabLayout.Tab zTab = wishListTabLayout.newTab();
        zTab.setCustomView(createViewFromValue(1));
        wishListTabLayout.addTab(zTab);
    }

    public void replaceChildFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.content, fragment);
        fragmentTransaction.commitAllowingStateLoss();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_wishlist, viewGroup, false);
        bindTabLayout(viewInflate);
        applyWishListToolbar();
        addWishListTabs();
        setupTabSelectionListener();
        Bundle wishListBundle = new Bundle();
        wishListBundle.putInt("is_active", 0);
        FragmentWishListDetail fragmentWishListDetail = new FragmentWishListDetail();
        fragmentWishListDetail.setArguments(wishListBundle);
        replaceChildFragment(fragmentWishListDetail);
        View childAt = ((ViewGroup) this.layoutTabLayout.getChildAt(0)).getChildAt(1);
        ((ViewGroup.MarginLayoutParams) childAt.getLayoutParams()).setMargins(50, 0, 0, 0);
        childAt.requestLayout();
        TextView textView = (TextView) this.layoutTabLayout.getTabAt(0).getCustomView().findViewById(R.id.tv_tab_name);
        ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(getActivity(), R.color.white));
        textView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
        return viewInflate;
    }
}
