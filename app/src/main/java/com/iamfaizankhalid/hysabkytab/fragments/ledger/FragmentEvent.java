package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class FragmentEvent extends BaseFragment implements View.OnClickListener {


    private TabLayout tabLayout;
    private String[] eventTextArray = {"Active", "History"};
    private TextView textView;
    private View indicatorView;
    private ViewPager viewPager;
    private int eventValue;




    class PageChangeListener implements ViewPager.OnPageChangeListener {
        PageChangeListener() {
        }

        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentEvent.this.indicatorView.getLayoutParams();
            layoutParams.leftMargin = (int) ((positionOffset + position) * FragmentEvent.this.eventValue);
            FragmentEvent.this.indicatorView.setLayoutParams(layoutParams);
            FragmentEvent.this.setActive(position);
        }

        @Override
        public void onPageSelected(int pageValue) {
        }

        @Override
        public void onPageScrollStateChanged(int pageValue) {
        }
    }


    public class EventPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> fragmentList;
        private final List<String> textList;

        public EventPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
            this.fragmentList = new ArrayList<>();
            this.textList = new ArrayList<>();
        }

        @Override
        public int getCount() {
            return this.fragmentList.size();
        }

        @Override
        public CharSequence getPageTitle(int pageValue) {
            return FragmentEvent.this.eventTextArray[pageValue];
        }

        @Override
        public Fragment getItem(int position) {
            return this.fragmentList.get(position);
        }

        public void addPagerFragment(Fragment fragment, String eventPagerText) {
            this.fragmentList.add(fragment);
            this.textList.add(eventPagerText);
        }
    }

    private void applyEventToolbar() {
        ToolbarController.configureToolbar(getActivity(), "events");
    }

    private void setTabLayout(View viewInflate) {
        this.tabLayout = (TabLayout) viewInflate.findViewById(R.id.tab_layout);
        this.viewPager = (ViewPager) viewInflate.findViewById(R.id.content);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_event);
        this.indicatorView = viewInflate.findViewById(R.id.indicator);
    }


    public void setActive(int position) {
        if (position != 1) {
            this.textView.setVisibility(View.VISIBLE);
            return;
        }
        this.textView.setVisibility(View.GONE);
        Bundle bundle = new Bundle();
        bundle.putInt("is_active", 1);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }


    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_event) {
            return;
        }
        BaseActivity.pushFragment(new FragmentAddEvent());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_event, viewGroup, false);
        setTabLayout(viewInflate);
        applyEventToolbar();
        setupClickListeners();
        Bundle eventBundle = new Bundle();
        eventBundle.putInt("is_active", 0);
        FragmentEventDetails fragmentEventDetails = new FragmentEventDetails();
        fragmentEventDetails.setArguments(eventBundle);
        Bundle arguments = new Bundle();
        arguments.putInt("is_active", 1);
        FragmentEventDetails eventFragmentEventDetails = new FragmentEventDetails();
        eventFragmentEventDetails.setArguments(arguments);
        EventPagerAdapter eventPagerAdapter = new EventPagerAdapter(getChildFragmentManager());
        eventPagerAdapter.addPagerFragment(fragmentEventDetails, "Tab 1");
        eventPagerAdapter.addPagerFragment(eventFragmentEventDetails, "Tab 2");
        this.viewPager.setAdapter(eventPagerAdapter);
        this.tabLayout.setupWithViewPager(this.viewPager);
        this.tabLayout.post(() -> {
            FragmentEvent.this.eventValue = FragmentEvent.this.tabLayout.getWidth() / FragmentEvent.this.tabLayout.getTabCount();
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) FragmentEvent.this.indicatorView.getLayoutParams();
            layoutParams.width = FragmentEvent.this.eventValue;
            FragmentEvent.this.indicatorView.setLayoutParams(layoutParams);
        });
        this.viewPager.addOnPageChangeListener(new PageChangeListener());
        ViewUtils.applyTabTypeface(this.tabLayout);
        return viewInflate;
    }
}
