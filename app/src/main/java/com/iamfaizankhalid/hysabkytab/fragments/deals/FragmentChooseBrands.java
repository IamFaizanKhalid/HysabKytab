package com.iamfaizankhalid.hysabkytab.fragments.deals;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.iamfaizankhalid.hysabkytab.services.DealWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.List;

public class FragmentChooseBrands extends BaseFragment implements SelectionListener {


    private SelectionListener selectionCallback;
    private RecyclerView recyclerView;
    private EditText editText;
    private DealWebService dealWebService;
    private ProgressBar progressBar;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();


    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentChooseBrands.this.progressBar.setVisibility(View.GONE);
            if (FragmentChooseBrands.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentChooseBrands.this.getActivity().findViewById(android.R.id.content), errorMessage, -1);
            }
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentChooseBrands.this.progressBar.setVisibility(View.GONE);
            FragmentChooseBrands.this.displayBankList((List) hkbCategory);
            return null;
        }
    }


    
    class BrandSearchTextWatcher implements TextWatcher {
        BrandSearchTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            if (charSequence.length() >= 3) {
                FragmentChooseBrands.this.progressBar.setVisibility(View.VISIBLE);
                FragmentChooseBrands.this.dealWebService.searchDealsByQuery(charSequence.toString(), FragmentChooseBrands.this.webServiceResponseHandler);
            } else if (charSequence.length() == 0) {
                FragmentChooseBrands.this.progressBar.setVisibility(View.VISIBLE);
                FragmentChooseBrands.this.dealWebService.searchDealsByQuery(charSequence.toString(), FragmentChooseBrands.this.webServiceResponseHandler);
            }
        }
    }

    @SuppressLint({"ValidFragment"})
    public FragmentChooseBrands(SelectionListener selectionCallback) {
        this.selectionCallback = selectionCallback;
    }

    private void applyChooseBrandsToolbar() {
        ToolbarController.configureToolbar(getActivity(), "choose_brand");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_bank);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_search);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
    }


    public void displayBankList(List<Hkb_account> list) {
        BrandAdapter brandAdapter = new BrandAdapter(getContext(), list, this);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(brandAdapter);
    }

    private void addSearchTextWatcher() {
        this.editText.addTextChangedListener(new BrandSearchTextWatcher());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_choose_brand, viewGroup, false);
        setRecyclerView(viewInflate);
        applyChooseBrandsToolbar();
        addSearchTextWatcher();
        DealWebService dealWebServiceLocal = new DealWebService(getActivity());
        this.dealWebService = dealWebServiceLocal;
        dealWebServiceLocal.searchDealsByQuery("", this.webServiceResponseHandler);
        return viewInflate;
    }

    @Override
    public void onItemSelected(String title) {
        this.selectionCallback.onItemSelected(title);
        getActivity().getSupportFragmentManager().popBackStack();
    }

    public FragmentChooseBrands() {
    }
}
