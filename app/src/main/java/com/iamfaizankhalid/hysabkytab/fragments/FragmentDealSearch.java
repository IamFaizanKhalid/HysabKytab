package com.iamfaizankhalid.hysabkytab.fragments;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.RecentSearchAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.SimilarDealAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.DealModel;
import com.iamfaizankhalid.hysabkytab.services.DealWebService;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentDealSearch extends BaseFragment implements View.OnClickListener {


    private RecyclerView recyclerView;
    private RecyclerView dealsRecyclerView;
    private EditText editText;
    private DealWebService dealWebService;
    private LinearLayout linearLayout;
    private TextView titleTextView;
    private ProgressBar progressBar;
    IntervalListener intervalListener = (clickValue, intervalText) -> {
        this.editText.setText(intervalText);
        searchDeals();
    };
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private ImageView imageView;



    
    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentDealSearch.this.progressBar.setVisibility(View.GONE);
        }


        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentDealSearch.this.progressBar.setVisibility(View.GONE);
            JSONObject jSONObject = (JSONObject) hkbCategory;
            try {
                if (FragmentDealSearch.this.editText.getText().length() >= 3) {
                    FragmentDealSearch.this.showDealSearchResults((DealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("search"), DealModel[].class));
                } else {
                    FragmentDealSearch.this.showDealSearchResults((DealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("liked_deals"), DealModel[].class));
                }
                JSONArray jSONArray = jSONObject.getJSONObject("data").getJSONArray("previous_searches");
                ArrayList<String> recentSearches = new ArrayList<>();
                for (int index = 0; index < jSONArray.length(); index++) {
                    recentSearches.add(jSONArray.getJSONObject(index).getString("query"));
                }
                FragmentDealSearch.this.showRecentSearches(recentSearches);
                return null;
            } catch (JSONException exception) {
                exception.printStackTrace();
                return null;
            }
        }
    }


    private boolean handleEditorAction(TextView textView, int editorValue, KeyEvent keyEvent) {
        if (editorValue != 3) {
            return false;
        }
        this.searchDeals();
        ViewUtils.hideSoftKeyboard(this.getActivity());
        return true;
    }

    private void setupSearchToolbar() {
        ToolbarController.configureToolbar(getActivity(), "overview_search");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_recent_search);
        this.dealsRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_deals);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_search);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_recent_result);
        this.titleTextView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.icon_left);
    }


    public void searchDeals() {
        if (this.editText.getText().length() >= 3) {
            this.progressBar.setVisibility(View.VISIBLE);
            this.linearLayout.setVisibility(View.GONE);
            this.dealWebService.searchDeals(this.editText.getText().toString(), 1, this.webServiceResponseHandler);
        } else if (this.editText.getText().length() == 0) {
            this.titleTextView.setText("Recently liked Deal");
            showDealSearchResults(new DealModel[0]);
            this.progressBar.setVisibility(View.VISIBLE);
            this.dealWebService.searchDeals(this.editText.getText().toString(), 1, this.webServiceResponseHandler);
        }
    }


    public void showDealSearchResults(DealModel[] dealModels) {
        if (this.editText.getText().length() >= 3) {
            this.titleTextView.setText(String.format("%d Deals found", Integer.valueOf(dealModels.length)));
        }
        SimilarDealAdapter similarDealAdapter = new SimilarDealAdapter(Arrays.asList(dealModels), getActivity());
        this.dealsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.dealsRecyclerView.setAdapter(similarDealAdapter);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }


    public void showRecentSearches(ArrayList<String> arrayList) {
        RecentSearchAdapter recentSearchAdapter = new RecentSearchAdapter(getActivity(), arrayList, this.intervalListener);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.recyclerView.setAdapter(recentSearchAdapter);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.icon_left) {
            return;
        }
        getActivity().getSupportFragmentManager().popBackStack();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_deal_search, viewGroup, false);
        setRecyclerView(viewInflate);
        setupClickListeners();
        DealWebService dealWebServiceLocal = new DealWebService(getContext());
        this.dealWebService = dealWebServiceLocal;
        dealWebServiceLocal.searchDeals("", 1, this.webServiceResponseHandler);
        setupSearchToolbar();
        this.editText.setOnEditorActionListener(this::handleEditorAction);
        return viewInflate;
    }
}
