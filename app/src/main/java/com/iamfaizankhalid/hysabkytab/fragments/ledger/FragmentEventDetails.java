package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.EventAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.EventWebService;
import java.util.List;

public class FragmentEventDetails extends BaseFragment implements View.OnClickListener {

    private RecyclerView recyclerView;
    private TextView textView;
    private int eventValue;
    private RelativeLayout relativeLayout;
    private ProgressBar progressBar;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentEventDetails.this.progressBar.setVisibility(View.GONE);
            FragmentEventDetails.this.recyclerView.setVisibility(View.GONE);
            FragmentEventDetails.this.relativeLayout.setVisibility(View.VISIBLE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentEventDetails.this.progressBar.setVisibility(View.GONE);
            EventAdapter eventAdapter = new EventAdapter(FragmentEventDetails.this.getActivity(), (List) hkbCategory);
            FragmentEventDetails.this.recyclerView.setLayoutManager(new LinearLayoutManager(FragmentEventDetails.this.getActivity()));
            FragmentEventDetails.this.recyclerView.setAdapter(eventAdapter);
            return null;
        }
    }

    private void isActive() {
        if (getArguments() != null) {
            int isActiveValue = getArguments().getInt("is_active", 0);
            this.eventValue = isActiveValue;
        }
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_event);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_learn_more);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_bar);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_placeholder);
    }

    private void requestActiveEvents() {
        this.progressBar.setVisibility(View.VISIBLE);
        EventWebService.loadActiveEvents(new PrefManager(getActivity()), this.eventValue, new ResponseHandler());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.tv_learn_more) {
            return;
        }
        BaseActivity.pushFragment(new FragmentEventLearnMore());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_event_detail, viewGroup, false);
        isActive();
        setRecyclerView(viewInflate);
        requestActiveEvents();
        setupClickListeners();
        return viewInflate;
    }

}
