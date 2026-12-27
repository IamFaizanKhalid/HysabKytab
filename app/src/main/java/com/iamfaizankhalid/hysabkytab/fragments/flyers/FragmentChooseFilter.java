package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.BrandAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentChooseFilter extends BaseFragment implements WebServiceResponseInterface, SelectionListener {


    private SelectionListener selectionCallback;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    @SuppressLint({"ValidFragment"})
    public FragmentChooseFilter(SelectionListener selectionCallback) {
        this.selectionCallback = selectionCallback;
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_bank);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
    }

    private void displayBankList(List<Hkb_account> list) {
        BrandAdapter brandAdapter = new BrandAdapter(getActivity(), list, this);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(brandAdapter);
    }

    @Override
    public void onWebServiceError(String chooseFilterText) {
        this.progressBar.setVisibility(View.GONE);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_choose_filter, viewGroup, false);
        setRecyclerView(viewInflate);
        FlyerWebService flyerWebService = new FlyerWebService(getActivity(), this);
        this.progressBar.setVisibility(View.VISIBLE);
        flyerWebService.loadFilterOptions();
        ToolbarController.configureToolbar(getActivity(), "choose_option");
        return viewInflate;
    }

    @Override
    public void onItemSelected(String title) {
        this.selectionCallback.onItemSelected(title);
        getActivity().getSupportFragmentManager().popBackStack();
    }


    @Override
    public <T> T[] onWebServiceResult(T hkbCategory) {
        this.progressBar.setVisibility(View.GONE);
        try {
            JSONArray jSONArray = ((JSONObject) hkbCategory).getJSONObject("data").getJSONArray("categories");
            ArrayList<Hkb_account> arrayList = new ArrayList<>();
            for (int index = 0; index < jSONArray.length(); index++) {
                Hkb_account hkb_account = new Hkb_account();
                hkb_account.setTitle(jSONArray.getJSONObject(index).getString("category"));
                arrayList.add(hkb_account);
            }
            displayBankList(arrayList);
            return null;
        } catch (JSONException exception) {
            exception.printStackTrace();
            return null;
        }
    }

    public FragmentChooseFilter() {
    }
}
