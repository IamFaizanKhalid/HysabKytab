package com.iamfaizankhalid.hysabkytab.fragments.flyers;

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
import com.iamfaizankhalid.hysabkytab.adapters.FlyerAllDealsAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.RecentSearchAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.IntervalListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentFlyerSearch extends BaseFragment implements IntervalListener, WebServiceResponseInterface, View.OnClickListener {


    private RecyclerView recyclerView;
    private RecyclerView dealsRecyclerView;
    private EditText editText;
    private LinearLayout linearLayout;
    private TextView titleTextView;
    private ProgressBar progressBar;
    private FlyerWebService flyerWebService;
    private String searchQuery = "";
    private ImageView imageView;


    class OnEditorActionListenerHandler implements TextView.OnEditorActionListener {
        OnEditorActionListenerHandler() {
        }

        @Override
        public boolean onEditorAction(TextView textView, int editorValue, KeyEvent keyEvent) {
            if (editorValue != 3) {
                return false;
            }
            FragmentFlyerSearch.this.searchFlyers();
            ViewUtils.hideSoftKeyboard(FragmentFlyerSearch.this.getActivity());
            return true;
        }
    }

    private void loadArguments() {
        if (getArguments() != null) {
            this.searchQuery = getArguments().getString("search", "");
        }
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


    public void searchFlyers() {
        if (this.editText.getText().length() >= 3) {
            this.progressBar.setVisibility(View.VISIBLE);
            this.linearLayout.setVisibility(View.GONE);
            this.flyerWebService.searchFlyers(String.valueOf(this.editText.getText()), 1);
        } else if (this.editText.getText().length() == 0) {
            this.titleTextView.setText("Recently liked Deal");
            showFlyerSearchResults(new FlyerDealModel[0]);
            this.progressBar.setVisibility(View.VISIBLE);
            this.flyerWebService.searchFlyers(String.valueOf(this.editText.getText()), 1);
        }
    }

    private void showFlyerSearchResults(FlyerDealModel[] flyerDealModels) {
        if (this.editText.getText().length() >= 3) {
            this.titleTextView.setText(String.format("%d Deals found", Integer.valueOf(flyerDealModels.length)));
        }
        FlyerAllDealsAdapter flyerAllDealsAdapter = new FlyerAllDealsAdapter(getActivity(), Arrays.asList(flyerDealModels));
        this.dealsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.dealsRecyclerView.setAdapter(flyerAllDealsAdapter);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }

    private void showRecentSearches(ArrayList<String> arrayList) {
        RecentSearchAdapter recentSearchAdapter = new RecentSearchAdapter(getActivity(), arrayList, this);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.recyclerView.setAdapter(recentSearchAdapter);
    }

    @Override
    public void onWebServiceError(String flyerSearchText) {
        this.progressBar.setVisibility(View.GONE);
    }

    @Override
    public void onIntervalSelected(int clickValue, String flyerSearchText) {
        this.editText.setText(flyerSearchText);
        searchFlyers();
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
        View viewInflate = layoutInflater.inflate(R.layout.fragment_flyer_search, viewGroup, false);
        loadArguments();
        setRecyclerView(viewInflate);
        setupClickListeners();
        this.editText.setText(this.searchQuery);
        FlyerWebService flyerWebServiceLocal = new FlyerWebService(getActivity(), this);
        this.flyerWebService = flyerWebServiceLocal;
        flyerWebServiceLocal.searchFlyers(this.searchQuery, 1);
        ToolbarController.configureToolbar(getActivity(), "overview_search");
        this.editText.setOnEditorActionListener(new OnEditorActionListenerHandler());
        return viewInflate;
    }


    @Override
    public <T> T[] onWebServiceResult(T hkbCategory) {
        this.progressBar.setVisibility(View.GONE);
        JSONObject jSONObject = (JSONObject) hkbCategory;
        try {
            if (this.editText.getText().length() >= 3) {
                showFlyerSearchResults((FlyerDealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("search"), FlyerDealModel[].class));
            } else {
                showFlyerSearchResults((FlyerDealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("liked_deals"), FlyerDealModel[].class));
            }
            JSONArray jSONArray = jSONObject.getJSONObject("data").getJSONArray("previous_searches");
            ArrayList<String> arrayList = new ArrayList<>();
            for (int index = 0; index < jSONArray.length(); index++) {
                arrayList.add(jSONArray.getJSONObject(index).getString("query"));
            }
            showRecentSearches(arrayList);
            return null;
        } catch (JSONException exception) {
            exception.printStackTrace();
            return null;
        }
    }
}
