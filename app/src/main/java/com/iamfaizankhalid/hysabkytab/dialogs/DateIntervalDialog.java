package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;

/* Local date interval dialog. The third-party calendar picker was removed. */
public class DateIntervalDialog extends DialogFragment {
    private void dismissIfShowing() {
        if (getDialog() != null) {
            getDialog().dismiss();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View dateIntervalView = layoutInflater.inflate(R.layout.dialog_custom_interval, viewGroup, false);
        TextView backTextView = (TextView) dateIntervalView.findViewById(R.id.btn_back);
        TextView textView = (TextView) dateIntervalView.findViewById(R.id.btn_apply);
        textView.setOnClickListener(clickedView -> dismissIfShowing());
        backTextView.setOnClickListener(clickedView -> dismissIfShowing());
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
            getDialog().getWindow().requestFeature(1);
        }
        return dateIntervalView;
    }
}
