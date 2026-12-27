package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.NitListAdapter;
import com.iamfaizankhalid.hysabkytab.app.LegacyEndpointConfig;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.investment.InvAttributes;
import com.iamfaizankhalid.hysabkytab.models.investment.InvestmentPlan;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

public class FragmentNit extends BaseFragment {

    View nitView;
    TabLayout tabLayout;
    RecyclerView recyclerView;
    ProgressBar progressBar;
    public DataSyncService dataSyncService;
    List<InvestmentPlan> investmentPlanList = new ArrayList<>();
    Long partnerResponseIdArgumentText;

    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentNit.this.progressBar.setVisibility(View.GONE);
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            try {
                JSONObject jSONObject = (JSONObject) hkbCategory;
                if (jSONObject.getJSONArray("data") != null) {
                    for (int index = 0; index < jSONObject.getJSONArray("data").length(); index++) {
                        JSONObject jsonObject = new JSONObject(jSONObject.getJSONArray("data").get(index).toString());
                        InvestmentPlan investmentPlan = new InvestmentPlan();
                        investmentPlan.setValue(jsonObject.getInt("id"));
                        JSONObject jSonObject = new JSONObject(jsonObject.getJSONObject("attributes").toString());
                        JSONObject searchJsonObject = new JSONObject(new JSONObject(new JSONObject(jSonObject.getJSONObject("logo").toString()).getJSONObject("data").toString()).getJSONObject("attributes").toString());
                        InvAttributes invAttributes = new InvAttributes();
                        invAttributes.setText(jSonObject.getString("Title"));
                        invAttributes.setContent(jSonObject.getString("Content"));
                        invAttributes.setInvText(LegacyEndpointConfig.partnerImageBaseUrl + searchJsonObject.get("url").toString());
                        investmentPlan.setInvAttributes(invAttributes);
                        FragmentNit.this.investmentPlanList.add(investmentPlan);
                    }
                }
                FragmentNit.this.displayInvestmentPlans();
                return null;
            } catch (Exception exception) {
                return null;
            }
        }
    }

    public void loadInvestmentPlans() {
        this.investmentPlanList.clear();
        this.dataSyncService.loadDealsForPartner(new ResponseHandler(), this.partnerResponseIdArgumentText.intValue());
    }

    public void getPartnerResponseId() {
        ToolbarController.configureToolbar(getActivity(), "nit_details");
        this.tabLayout.setVisibility(View.GONE);
        this.partnerResponseIdArgumentText = Long.valueOf(getArguments().getLong("partnerResponse_id", 0L));
        ToolbarController.setTitle(getArguments().getString("partnerResponse_title", ""));
        this.progressBar.setVisibility(View.VISIBLE);
        this.dataSyncService = new DataSyncService();
    }

    public void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_nit_list);
        this.tabLayout = ToolbarController.getBottomTabLayout(getActivity());
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progress_circle);
    }

    public void displayInvestmentPlans() {
        if (getActivity() != null) {
            this.progressBar.setVisibility(View.GONE);
            NitListAdapter nitListAdapter = new NitListAdapter(getContext(), this.investmentPlanList);
            this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            this.recyclerView.setAdapter(nitListAdapter);
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_nit, viewGroup, false);
        this.nitView = viewInflate;
        setRecyclerView(viewInflate);
        getPartnerResponseId();
        loadInvestmentPlans();
        return this.nitView;
    }
}
