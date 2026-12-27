package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class FragmentCategory extends BaseFragment {


    private TabLayout tabLayout;
    private String[] categoryTextArray = {"Expense", "Income"};
    private ViewPager viewPager;
    private int categoryValue;
    private View indicatorView;




    class PageChangeListener implements ViewPager.OnPageChangeListener {
        PageChangeListener() {
        }

        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentCategory.this.indicatorView.getLayoutParams();
            layoutParams.leftMargin = (int) ((positionOffset + position) * FragmentCategory.this.categoryValue);
            FragmentCategory.this.indicatorView.setLayoutParams(layoutParams);
        }

        @Override
        public void onPageSelected(int pageValue) {
        }

        @Override
        public void onPageScrollStateChanged(int pageValue) {
        }
    }


    public class CategoryPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> fragmentList;

        public CategoryPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
            this.fragmentList = new ArrayList<>();
        }

        @Override
        public int getCount() {
            return this.fragmentList.size();
        }

        @Override
        public CharSequence getPageTitle(int pageValue) {
            return FragmentCategory.this.categoryTextArray[pageValue];
        }

        @Override
        public Fragment getItem(int position) {
            return this.fragmentList.get(position);
        }

        public void addPagerFragment(Fragment fragment) {
            this.fragmentList.add(fragment);
        }
    }

    private void applyCategoryToolbar() {
        ToolbarController.configureToolbar(getActivity(), "manage_categories");
    }

    private void setTabLayout(View viewInflate) {
        this.tabLayout = (TabLayout) viewInflate.findViewById(R.id.tab_layout);
        this.viewPager = (ViewPager) viewInflate.findViewById(R.id.content);
        this.indicatorView = viewInflate.findViewById(R.id.indicator);
    }


    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_category, viewGroup, false);
        setTabLayout(viewInflate);
        applyCategoryToolbar();
        Bundle categoryBundle = new Bundle();
        categoryBundle.putInt("is_active", 1);
        FragmentCategoryDetails fragmentCategoryDetails = new FragmentCategoryDetails();
        fragmentCategoryDetails.setArguments(categoryBundle);
        Bundle arguments = new Bundle();
        arguments.putInt("is_active", 0);
        FragmentCategoryDetails fragmentCategoryDetailsLocal = new FragmentCategoryDetails();
        fragmentCategoryDetailsLocal.setArguments(arguments);
        CategoryPagerAdapter categoryPagerAdapter = new CategoryPagerAdapter(getChildFragmentManager());
        categoryPagerAdapter.addPagerFragment(fragmentCategoryDetails);
        categoryPagerAdapter.addPagerFragment(fragmentCategoryDetailsLocal);
        this.viewPager.setAdapter(categoryPagerAdapter);
        this.tabLayout.setupWithViewPager(this.viewPager);
        this.tabLayout.post(() -> {
            FragmentCategory.this.categoryValue = FragmentCategory.this.tabLayout.getWidth() / FragmentCategory.this.tabLayout.getTabCount();
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentCategory.this.indicatorView.getLayoutParams();
            layoutParams.width = FragmentCategory.this.categoryValue;
            FragmentCategory.this.indicatorView.setLayoutParams(layoutParams);
        });
        this.viewPager.addOnPageChangeListener(new PageChangeListener());
        ViewUtils.applyTabTypeface(this.tabLayout);
        return viewInflate;
    }
}
