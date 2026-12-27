package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;

/* Location entry screen. Map and network-based place lookup were removed. */
public class FragmentLocation extends BaseFragment {
    View locationView;
    EditText editText;
    Button button;
    ImageButton currentlocImageButton;

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.locationView = layoutInflater.inflate(R.layout.fragment_transaction_maps, viewGroup, false);
        ToolbarController.configureToolbar(getActivity(), "places");
        this.editText = (EditText) this.locationView.findViewById(R.id.et_placeAutoComplete);
        this.button = (Button) this.locationView.findViewById(R.id.selectLoc);
        this.currentlocImageButton = (ImageButton) this.locationView.findViewById(R.id.currentloc);
        this.editText.setFocusable(true);
        this.editText.setFocusableInTouchMode(true);
        this.button.setOnClickListener(clickedView -> {
            String string = this.editText.getText().toString().trim();
            if (string.isEmpty()) {
                Toast.makeText(getActivity(), "Select a location !", 0).show();
                return;
            }
            getActivity().getSupportFragmentManager().popBackStack();
        });
        this.currentlocImageButton.setOnClickListener(clickedView -> Toast.makeText(getContext(), "Location services are unavailable", 0).show());
        return this.locationView;
    }
}
