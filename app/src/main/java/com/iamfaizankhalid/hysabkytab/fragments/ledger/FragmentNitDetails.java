package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;

public class FragmentNitDetails extends Fragment implements View.OnClickListener {


    TextView textView;
    TextView nitTextTextView;
    View nitView;
    Long nicDetailsIdArgumentText;
    String nicDetailsTitle;

    public void getNicDetailsId() {
        this.nicDetailsIdArgumentText = Long.valueOf(getArguments().getLong("nicDetails_id", 0L));
        this.nicDetailsTitle = getArguments().getString("nicDetails_title", "");
        String string = getArguments().getString("nicDetails_content", "");
        ToolbarController.configureToolbar(getActivity(), "nit_details");
        ToolbarController.setTitle(this.nicDetailsTitle);
        this.nitTextTextView.setText(string);
    }

    public void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.interested_btn);
        this.nitTextTextView = (TextView) viewInflate.findViewById(R.id.nit_text);
    }

    public void setupNitDetailsClickListener() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() == R.id.interested_btn) {
            FragmentNitForm fragmentNitForm = new FragmentNitForm();
            Bundle bundle = new Bundle();
            bundle.putLong("nicDetails_id", this.nicDetailsIdArgumentText.longValue());
            bundle.putString("nicDetails_title", this.nicDetailsTitle);
            fragmentNitForm.setArguments(bundle);
            BaseActivity.pushFragment(fragmentNitForm);
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_nit_details, viewGroup, false);
        this.nitView = viewInflate;
        bindViews(viewInflate);
        getNicDetailsId();
        setupNitDetailsClickListener();
        return this.nitView;
    }
}
