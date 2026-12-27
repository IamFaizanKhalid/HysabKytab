package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import java.util.Calendar;
import java.util.HashMap;

public class FragmentInAppNotification extends BaseFragment implements View.OnClickListener {


    private TextView textView;
    private TextView messageTextView;
    private TextView nextTextView;
    private TextView finishTextView;
    private ImageView imageView;
    private HashMap<String, String> inAppNotificationMap;
    private ImageView rightImageView;

    private void setExpense() {
        HashMap<String, String> map = this.inAppNotificationMap;
        if (map.get("action_type").equalsIgnoreCase("c0")) {
            BaseActivity.replaceFragment(new FragmentPfmDashboard());
            return;
        }
        if (map.get("action_type").equalsIgnoreCase("c1")) {
            BaseActivity.replaceFragment(new FragmentPfmDashboard());
            return;
        }
        if (map.get("action_type").equalsIgnoreCase("c2")) {
            Intent intent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
            intent.putExtra("transaction_type", 1);
            intent.putExtra("use_case", "pay");
            startActivityForResult(intent, 100);
            return;
        }
        if (map.get("action_type").equalsIgnoreCase("c3")) {
            BaseActivity.replaceFragment(new FragmentChart());
            return;
        }
        if (map.get("action_type").equalsIgnoreCase("c4")) {
            BaseActivity.pushFragment(new FragmentSavingDetail());
            return;
        }
        if (map.get("action_type").equalsIgnoreCase("c5")) {
            Bundle bundle = new Bundle();
            bundle.putLong("is_expense", 1L);
            FragmentAddCategory fragmentAddCategory = new FragmentAddCategory();
            fragmentAddCategory.setArguments(bundle);
            BaseActivity.openFragmentWithBackStack(fragmentAddCategory);
            return;
        }
        if (!map.get("action_type").equalsIgnoreCase("c6")) {
            if (map.get("action_type").equalsIgnoreCase("c7")) {
                BaseActivity.pushFragment(new FragmentAddSaving());
                return;
            } else {
                map.get("action_type").equalsIgnoreCase("c8");
                return;
            }
        }
        Bundle expenseBundle = new Bundle();
        Calendar calendar = Calendar.getInstance();
        int expenseValue = calendar.get(1);
        expenseBundle.putString("month", String.valueOf(calendar.get(2)));
        expenseBundle.putString("year", String.valueOf(expenseValue));
        FragmentAddBudget fragmentAddBudget = new FragmentAddBudget();
        fragmentAddBudget.setArguments(expenseBundle);
        BaseActivity.pushFragment(fragmentAddBudget);
    }

    private void getData() {
        if (getArguments() != null) {
            this.inAppNotificationMap = (HashMap) new Gson().fromJson(getArguments().getString("data"), HashMap.class);
        }
    }

    private void bindNotificationContent() {
        ToolbarController.configureToolbar(getActivity(), "in_app_notification");
        HashMap<String, String> map = this.inAppNotificationMap;
        if (map != null) {
            if (map.get("image_link") != null && !this.inAppNotificationMap.get("image_link").isEmpty()) {
                ImageCompat.createRequestForContext(getActivity()).createRequestFromText(this.inAppNotificationMap.get("image_link")).loadInto(this.imageView);
            }
            if (this.inAppNotificationMap.get("title") != null && !this.inAppNotificationMap.get("title").isEmpty()) {
                this.textView.setText(Html.fromHtml(this.inAppNotificationMap.get("title")));
            }
            if (this.inAppNotificationMap.get("body") != null && !this.inAppNotificationMap.get("title").isEmpty()) {
                this.messageTextView.setText(Html.fromHtml(this.inAppNotificationMap.get("body")));
            }
        }
        this.nextTextView.setText("Go Now");
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.messageTextView = (TextView) viewInflate.findViewById(R.id.tv_message);
        this.nextTextView = (TextView) viewInflate.findViewById(R.id.tv_next);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_image);
        this.finishTextView = (TextView) viewInflate.findViewById(R.id.btn_finish);
    }

    private void setupClickListeners() {
        this.nextTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.finishTextView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_finish) {
            getActivity().getSupportFragmentManager().popBackStack();
            return;
        }
        if (id == R.id.icon_right) {
            getActivity().getSupportFragmentManager().popBackStack();
            return;
        }
        if (id != R.id.tv_next) {
            return;
        }
        try {
            getActivity().getSupportFragmentManager().popBackStack();
            setExpense();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_in_app_notification, viewGroup, false);
        getData();
        bindViews(viewInflate);
        bindNotificationContent();
        setupClickListeners();
        this.messageTextView.setMovementMethod(new ScrollingMovementMethod());
        return viewInflate;
    }
}
