package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.FlyerDetailAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.FlyerModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.List;

public class FragmentFlyerDetails extends BaseFragment implements View.OnClickListener {


    private RecyclerView recyclerView;
    private String flyerId;
    private TextView textView;
    private ProgressBar progressBar;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private TextView titleTextView;
    private String flyerName;
    private ImageView imageView;


    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentFlyerDetails.this.progressBar.setVisibility(View.GONE);
            if (FragmentFlyerDetails.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentFlyerDetails.this.getActivity().findViewById(android.R.id.content), errorMessage, -1);
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentFlyerDetails.this.progressBar.setVisibility(View.GONE);
            List<FlyerModel> list = (List<FlyerModel>) hkbCategory;
            FragmentFlyerDetails.this.displayFlyerGrid(list);
            FragmentFlyerDetails.this.textView.setText(String.format("%d Flyer(s)", Integer.valueOf(list.size())));
            return null;
        }
    }

    private void loadArguments() {
        if (getArguments() != null) {
            this.flyerId = getArguments().getString("id", "");
            this.flyerName = getArguments().getString("name", "");
        }
    }

    private void loadFlyerDetails() {
        this.progressBar.setVisibility(View.VISIBLE);
        new FlyerWebService(getActivity(), this.webServiceResponseHandler).loadFlyerDetailsById(this.flyerId);
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_flyer);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_flyer_count);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }


    public void displayFlyerGrid(List<FlyerModel> list) {
        FlyerDetailAdapter flyerDetailAdapter = new FlyerDetailAdapter(getActivity(), list);
        this.recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        this.recyclerView.setAdapter(flyerDetailAdapter);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.icon_right) {
            return;
        }
        BaseActivity.pushFragment(new FragmentFlyerSearch());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_flyer_details, viewGroup, false);
        loadArguments();
        setRecyclerView(viewInflate);
        setupClickListeners();
        ToolbarController.configureToolbar(getActivity(), "flyer_details");
        loadFlyerDetails();
        this.titleTextView.setText(this.flyerName);
        return viewInflate;
    }
}
