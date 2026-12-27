package com.iamfaizankhalid.hysabkytab.base;

import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.iamfaizankhalid.hysabkytab.R;

public abstract class BaseActivity extends AppCompatActivity {

    private static FragmentManager fragmentManager;
    private static Context host;

    public static void pushFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, fragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    public static void openFragmentWithBackStack(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.content_frame, fragment);
        fragmentTransaction.commit();
    }

    public static void replaceFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, fragment);
        fragmentTransaction.commitAllowingStateLoss();
    }

    public static void openFragmentAllowingStateLoss(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, fragment, "setting");
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    public static void replaceFragmentWithTag(Fragment fragment, String backup) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, fragment, backup);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    public static FragmentManager getAppFragmentManager() {
        return fragmentManager;
    }

    public static Context getAppContext() {
        return host;
    }

    public static void initializeFragmentManager(FragmentManager supportFragmentManager, Context context) {
        fragmentManager = supportFragmentManager;
        host = context;
    }

    public static void popFragmentBackStack() {
        fragmentManager.popBackStack();
    }

    @Override
    protected void onCreate(Bundle bundle) {
        try {
            super.onCreate(bundle);
            fragmentManager = getSupportFragmentManager();
            host = this;
        } catch (Exception exception) {
        }
    }
}
