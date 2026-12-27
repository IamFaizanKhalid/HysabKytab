package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CurrencyAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.CurrencyListener;
import com.iamfaizankhalid.hysabkytab.models.CurrencyModel;
import com.iamfaizankhalid.hysabkytab.utilities.FileUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentCurrency extends BaseFragment implements CurrencyListener, View.OnClickListener {

    int currencyValue;
    private CurrencyListener currencyListener;
    private RecyclerView recyclerView;
    private TextView textView;
    private String currencyText;
    private String currencySymbol;
    private String currencyCode;
    private String countryCode;
    private ImageView imageView;
    EditText editText;
    List<CurrencyModel> currencyModelList;

    class CurrencyFilterTextWatcher implements TextWatcher {

        final CurrencyAdapter adapter;

        CurrencyFilterTextWatcher(CurrencyAdapter currencyAdapter) {
            this.adapter = currencyAdapter;
        }

        @Override
        public void afterTextChanged(Editable editable) {
            ArrayList<CurrencyModel> arrayList = new ArrayList<>();
            for (CurrencyModel currencyModel : FragmentCurrency.this.getCountryName()) {
                if (currencyModel.getText().toLowerCase().contains(editable.toString().toLowerCase())) {
                    arrayList.add(currencyModel);
                }
            }
            this.adapter.setCurrencyModelList(arrayList);
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
        }
    }

    @SuppressLint({"ValidFragment"})
    public FragmentCurrency(CurrencyListener currencyListener) {
        this.currencyListener = currencyListener;
    }

    public List<CurrencyModel> getCountryName() {
        this.currencyModelList.clear();
        try {
            JSONArray jSONArray = new JSONArray(FileUtils.readUtf8(getResources().getAssets().open("core/core_country.json")));
            for (int index = 0; index < jSONArray.length(); index++) {
                JSONObject jSONObject = jSONArray.getJSONObject(index);
                CurrencyModel currencyModel = new CurrencyModel(jSONObject.getString("country_name"), jSONObject.getString("iso_code_3dg"), jSONObject.getString("country_iso_code_2dg"), "", "", jSONObject.getInt("currency_precision"));
                this.currencyModelList.add(currencyModel);
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        } catch (JSONException exceptionJsonException) {
            exceptionJsonException.printStackTrace();
        }
        return this.currencyModelList;
    }

    private void applyCurrencyToolbar() {
        ToolbarController.configureToolbar(getActivity(), "choose_currency");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_currency);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_currency);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_search);
    }

    private void displayCurrencies() {
        CurrencyAdapter currencyAdapter = new CurrencyAdapter(getContext(), getCountryName(), this);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(currencyAdapter);
        this.editText.addTextChangedListener(new CurrencyFilterTextWatcher(currencyAdapter));
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_add_currency) {
            this.currencyListener.onCurrencySelected(this.currencyCode, this.currencySymbol, this.currencyText, this.currencyValue, this.countryCode);
            getActivity().getSupportFragmentManager().popBackStack();
        } else {
            if (id != R.id.icon_right) {
                return;
            }
            BaseActivity.popFragmentBackStack();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_currency, viewGroup, false);
        this.currencyModelList = new ArrayList<>();
        setRecyclerView(viewInflate);
        applyCurrencyToolbar();
        displayCurrencies();
        setupClickListeners();
        return viewInflate;
    }

    @Override
    public void onCurrencySelected(String currencyCode, String clickValue, String countryName, int precision, String countryCode) {
        this.textView.setEnabled(true);
        this.currencyCode = currencyCode;
        this.currencyValue = precision;
        this.currencySymbol = clickValue;
        this.countryCode = countryCode;
        this.currencyText = countryName;
    }

    public FragmentCurrency() {
    }
}
