package com.iamfaizankhalid.hysabkytab.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentNit;

public class NitActivity extends AppCompatActivity {
    public void showNitFragment() {
        BaseActivity.replaceFragment(new FragmentNit());
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_nit);
        showNitFragment();
    }
}
