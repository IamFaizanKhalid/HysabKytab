package com.iamfaizankhalid.hysabkytab.fragments.deals;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.DealFilterListener;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;

public class FragmentDealFilter extends BaseFragment implements View.OnClickListener {


    private DealFilterListener dealFilterListener;
    private SeekBar seekbar;
    private EditText editText;
    private EditText amountToEditText;
    private TextView textView;
    SelectionListener selectionCallback = title -> new Handler().postDelayed(() -> this.textView.setText(title), 100L);
    private TextView applyTextView;
    private View dealView;
    private View dealFilterView;


    class SeekBarChangeListener implements SeekBar.OnSeekBarChangeListener {
        SeekBarChangeListener() {
        }

        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            seekBar.setThumb(FragmentDealFilter.this.createDrawableFromValue(progress));
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    @SuppressLint({"ValidFragment"})
    public FragmentDealFilter(DealFilterListener dealFilterListener) {
        this.dealFilterListener = dealFilterListener;
    }

    private void applyDealFilterToolbar() {
        ToolbarController.configureToolbar(getActivity(), "apply_filter");
    }

    private void bindViews(View viewInflate) {
        this.seekbar = (SeekBar) viewInflate.findViewById(R.id.seekbar);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount_from);
        this.amountToEditText = (EditText) viewInflate.findViewById(R.id.et_amount_to);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_brand_name);
        this.applyTextView = (TextView) viewInflate.findViewById(R.id.btn_apply);
    }

    private void setupClickListeners() {
        this.applyTextView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
    }

    private String buildFilterAmount() {
        if (this.editText.getText().toString().length() <= 0 || this.amountToEditText.getText().toString().length() <= 0) {
            return "1";
        }
        Double dealFilterAmount = FormatUtils.parseAmount(this.editText.getText().toString());
        Double dealFilterValue = FormatUtils.parseAmount(this.amountToEditText.getText().toString());
        if (dealFilterValue.doubleValue() <= dealFilterAmount.doubleValue()) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Account to must be greater than account from", 0);
            return null;
        }
        return dealFilterAmount + "~" + dealFilterValue;
    }

    public Drawable createDrawableFromValue(int progress) {
        ((TextView) this.dealFilterView.findViewById(R.id.tvProgress)).setText(progress + "");
        this.dealFilterView.measure(0, 0);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(this.dealFilterView.getMeasuredWidth(), this.dealFilterView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        View dealFilterValue = this.dealFilterView;
        dealFilterValue.layout(0, 0, dealFilterValue.getMeasuredWidth(), this.dealFilterView.getMeasuredHeight());
        this.dealFilterView.draw(canvas);
        return new BitmapDrawable(getResources(), bitmapCreateBitmap);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_apply) {
            this.dealFilterListener.onDealFilterChanged(this.textView.getText().toString(), buildFilterAmount(), String.valueOf(this.seekbar.getProgress()));
            getActivity().getSupportFragmentManager().popBackStack();
        } else {
            if (id != R.id.tv_brand_name) {
                return;
            }
            BaseActivity.pushFragment(new FragmentChooseBrands(this.selectionCallback));
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.dealView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_deal_filter, viewGroup, false);
            this.dealView = viewInflate;
            bindViews(viewInflate);
            applyDealFilterToolbar();
            setupClickListeners();
            this.dealFilterView = LayoutInflater.from(getActivity()).inflate(R.layout.layout_seekbar_thumb, (ViewGroup) null, false);
            this.seekbar.setThumb(createDrawableFromValue(0));
            this.seekbar.setOnSeekBarChangeListener(new SeekBarChangeListener());
        } else {
            applyDealFilterToolbar();
        }
        return this.dealView;
    }

    public FragmentDealFilter() {
    }
}
