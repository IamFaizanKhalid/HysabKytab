package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;

/* Offline replacement for FragmentFlyerWebView. Remote WebView loading was removed. */
public class FragmentFlyerWebViewCompat extends BaseFragment {
    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        TextView textView = new TextView(getActivity());
        textView.setText("This feature requires an internet connection and is unavailable in the offline build.");
        textView.setGravity(Gravity.CENTER);
        textView.setTextSize(16.0f);
        int padding = (int) (24.0f * getResources().getDisplayMetrics().density);
        textView.setPadding(padding, padding, padding, padding);
        return textView;
    }
}
