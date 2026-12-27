package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CurrencyAdapter;
import com.iamfaizankhalid.hysabkytab.listeners.CountryListener;
import com.iamfaizankhalid.hysabkytab.listeners.CurrencyListener;
import com.iamfaizankhalid.hysabkytab.models.CurrencyModel;
import com.iamfaizankhalid.hysabkytab.utilities.FileUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DialogCountry extends DialogFragment implements CurrencyListener, TextWatcher {


    private RecyclerView recyclerView;
    private List<CurrencyModel> currencyModelList;
    private CountryListener countryListener;
    private CurrencyAdapter adapter;
    private EditText editText;
    private TextView textView;
    private TextView selectCategoryTextView;

    @SuppressLint({"ValidFragment"})
    public DialogCountry(CountryListener countryListener) {
        this.countryListener = countryListener;
    }

    private void getCountryName() {
        try {
            JSONArray jSONArray = new JSONArray(FileUtils.readUtf8(getResources().getAssets().open("core/country_list.json")));
            for (int index = 0; index < jSONArray.length(); index++) {
                JSONObject jSONObject = jSONArray.getJSONObject(index);
                this.currencyModelList.add(new CurrencyModel(jSONObject.getString("country_name"), jSONObject.getString("country_iso_code_2dg"), jSONObject.getString("country_iso_code_3dg"), ""));
            }
            setAdapter(this.currencyModelList);
        } catch (IOException exception) {
            exception.printStackTrace();
        } catch (JSONException exceptionJsonException) {
            exceptionJsonException.printStackTrace();
        }
    }

    private void bindCountryDialog() {
        getDialog().getWindow().requestFeature(1);
        this.editText.addTextChangedListener(this);
        this.selectCategoryTextView.setText("Select Country");
    }

    private void loadCountryList() {
        this.currencyModelList = new ArrayList<>();
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.recycler_view);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_search);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_no_currency_found);
        this.selectCategoryTextView = (TextView) viewInflate.findViewById(R.id.tv_select_category);
    }

    private void setAdapter(List<CurrencyModel> list) {
        if (list != null) {
            this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
            CurrencyAdapter currencyAdapter = new CurrencyAdapter(getActivity(), list, this);
            this.adapter = currencyAdapter;
            this.recyclerView.setAdapter(currencyAdapter);
        }
    }

    @Override
    public void afterTextChanged(Editable editable) {
    }

    @Override
    public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_currency, viewGroup, false);
        loadCountryList();
        setRecyclerView(viewInflate);
        bindCountryDialog();
        getCountryName();
        return viewInflate;
    }

    @Override
    public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
        if (charSequence.length() <= 1) {
            if (charSequence.length() == 0) {
                this.adapter.replaceCurrencyList(this.currencyModelList);
                return;
            }
            return;
        }
        List<CurrencyModel> matches = new ArrayList<>();
        for (CurrencyModel currencyModel : this.currencyModelList) {
            if ((currencyModel.getText() != null && currencyModel.getText().toLowerCase().contains(charSequence.toString().toLowerCase())) || (currencyModel.getCurrencyCode() != null && currencyModel.getCurrencyCode().toLowerCase().contains(charSequence.toString().toLowerCase()))) {
                matches.add(new CurrencyModel(currencyModel.getText(), currencyModel.getCurrencyCode(), currencyModel.getCountryCode(), currencyModel.getCurrencyName(), currencyModel.getCurrencySymbol(), currencyModel.getValue()));
            }
        }
        if (matches.size() == 0) {
            this.textView.setVisibility(View.VISIBLE);
            this.textView.setText(String.format("No search results for %s", charSequence.toString()));
        } else {
            this.textView.setVisibility(View.GONE);
        }
        setAdapter(matches);
    }

    @Override
    public void onCurrencySelected(String currencyCode, String clickValue, String countryName, int precision, String countryCode) {
        this.countryListener.onCountrySelected(countryName, currencyCode, clickValue, countryCode);
        getDialog().dismiss();
    }

    public DialogCountry() {
    }
}
