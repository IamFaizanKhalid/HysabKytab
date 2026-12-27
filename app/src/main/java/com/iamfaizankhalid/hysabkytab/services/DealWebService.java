package com.iamfaizankhalid.hysabkytab.services;

import android.content.Context;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;

/** Deal web service: remote calls removed, local app works offline. */
public class DealWebService {
    public DealWebService(Context context) {
    }

    public void searchDealsByQuery(String webText, WebServiceResponseInterface webServiceResponseHandler) {
    }

    public void searchDeals(String searchText, int dealWebValue, WebServiceResponseInterface webServiceResponseHandler) {
    }

    public void loadDeals(int currentPage, String allText, String allDealsText, String allDealsValue, String sortOrderText, WebServiceResponseInterface webServiceResponseHandler) {
    }

    public void loadDealDetail(int dealWebValue, String dealWebText, String detailText, String detailValue, String detailTag, WebServiceResponseInterface dealDetailResponseHandler) {
    }
}
