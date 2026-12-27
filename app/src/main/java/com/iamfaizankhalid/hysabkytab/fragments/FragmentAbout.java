package com.iamfaizankhalid.hysabkytab.fragments;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.BuildConfig;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;

public class FragmentAbout extends BaseFragment {


    private TextView textView;
    private ImageView imageView;
    private TextView productTextView;

    private void bindAboutScreen() {
        ToolbarController.configureToolbar(getActivity(), "about");
        this.imageView.setVisibility(View.GONE);
        this.textView.setText(BuildConfig.VERSION_NAME);
        this.productTextView.setText(Html.fromHtml(getResources().getString(R.string.product)));
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_version_no);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.productTextView = (TextView) viewInflate.findViewById(R.id.tv_product);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_about, viewGroup, false);
        bindViews(viewInflate);
        bindAboutScreen();
        return viewInflate;
    }
}
