package com.iamfaizankhalid.hysabkytab.activity;

import android.content.Intent;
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
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;

public class OnBoardActivity extends AppCompatActivity implements View.OnClickListener {


    private TextView textView;
    private ViewPager viewPager;
    private TabLayout tabLayout;

    class OnBoardPagerAdapter extends PagerAdapter {
        OnBoardPagerAdapter() {
        }

        @Override
        public void destroyItem(ViewGroup viewGroup, int destroyValue, Object destroyObject) {
            viewGroup.removeView((LinearLayout) destroyObject);
        }

        @Override
        public int getCount() {
            return 3;
        }

        @Override
        public Object instantiateItem(ViewGroup instantiateViewGroup, int instantiateValue) {
            int onBoardPagerValue;
            if (instantiateValue == 0) {
                onBoardPagerValue = R.id.wizard_step_one;
            } else if (instantiateValue != 1) {
                onBoardPagerValue = instantiateValue != 2 ? 0 : R.id.wizard_step_three;
            } else {
                onBoardPagerValue = R.id.wizard_step_two;
            }
            return OnBoardActivity.this.findViewById(onBoardPagerValue);
        }

        @Override
        public boolean isViewFromObject(View onBoardPagerView, Object onBoardPagerObject) {
            return onBoardPagerView == ((View) onBoardPagerObject);
        }
    }

    private void bindOnboardingViews() {
        this.textView = (TextView) findViewById(R.id.btn_next);
        this.viewPager = (ViewPager) findViewById(R.id.viewpager);
        this.tabLayout = (TabLayout) findViewById(R.id.tabDots);
    }

    private void setupSkipListener() {
        this.textView.setOnClickListener(this);
    }

    private void setupOnboardingPager() {
        this.viewPager.setAdapter(new OnBoardPagerAdapter());
        this.viewPager.setOffscreenPageLimit(3);
        this.tabLayout.setupWithViewPager(this.viewPager, true);
    }

    private void openMainActivity() {
        new PrefManager(getApplicationContext()).setHasRegistered(true);
        DataMaintenanceUtils.seedDefaultsIfEmpty(getApplicationContext());
        startActivity(new Intent(getBaseContext(), (Class<?>) MainActivity.class));
        finish();
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_next) {
            return;
        }
        openMainActivity();
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (new PrefManager(getApplicationContext()).isHasRegistered().booleanValue()) {
            openMainActivity();
            return;
        }
        setContentView(R.layout.activity_onboard);
        bindOnboardingViews();
        setupOnboardingPager();
        setupSkipListener();
    }
}
