package com.iamfaizankhalid.hysabkytab.activity;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;

public class WalkThroughActivity extends AppCompatActivity implements View.OnClickListener {


    private ViewPager viewPager;
    private TabLayout tabLayout;
    private TextView textView;
    private TextView skipTextView;
    private PrefManager prefManager;

    class WalkThroughPagerAdapter extends PagerAdapter {
        WalkThroughPagerAdapter() {
        }

        @Override
        public void destroyItem(ViewGroup viewGroup, int destroyValue, Object destroyObject) {
            viewGroup.removeView((LinearLayout) destroyObject);
        }

        @Override
        public int getCount() {
            return 4;
        }

        @Override
        public Object instantiateItem(ViewGroup instantiateViewGroup, int instantiateValue) {
            int walkThroughPagerValue;
            if (instantiateValue == 0) {
                walkThroughPagerValue = R.id.wizard_step_one;
            } else if (instantiateValue == 1) {
                walkThroughPagerValue = R.id.wizard_step_two;
            } else if (instantiateValue != 2) {
                walkThroughPagerValue = instantiateValue != 3 ? 0 : R.id.wizard_step_four;
            } else {
                walkThroughPagerValue = R.id.wizard_step_three;
            }
            return WalkThroughActivity.this.findViewById(walkThroughPagerValue);
        }

        @Override
        public boolean isViewFromObject(View walkThroughPagerView, Object walkThroughPagerObject) {
            return walkThroughPagerView == ((View) walkThroughPagerObject);
        }
    }

    private void bindWalkthroughViews() {
        this.viewPager = (ViewPager) findViewById(R.id.viewpager);
        this.tabLayout = (TabLayout) findViewById(R.id.tabDots);
        this.textView = (TextView) findViewById(R.id.btn_next);
        this.skipTextView = (TextView) findViewById(R.id.btn_skip);
    }

    private void setupWalkthroughPager() {
        this.viewPager.setOffscreenPageLimit(4);
        this.viewPager.setAdapter(new WalkThroughPagerAdapter());
        this.tabLayout.setupWithViewPager(this.viewPager);
    }

    private void setupSkipListener() {
        this.textView.setOnClickListener(this);
        this.skipTextView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id != R.id.btn_next) {
            if (id != R.id.btn_skip) {
                return;
            }
            this.prefManager.setWalkthrough(true);
            finish();
            return;
        }
        if (this.viewPager.getCurrentItem() == 1) {
            this.viewPager.setCurrentItem(2);
            return;
        }
        if (this.viewPager.getCurrentItem() == 2) {
            this.viewPager.setCurrentItem(3);
            return;
        }
        if (this.viewPager.getCurrentItem() == 0) {
            this.viewPager.setCurrentItem(1);
        } else if (this.viewPager.getCurrentItem() == 3) {
            this.prefManager.setWalkthrough(true);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_walkthrough);
        bindWalkthroughViews();
        this.prefManager = new PrefManager(this);
        setupWalkthroughPager();
        setupSkipListener();
    }
}
