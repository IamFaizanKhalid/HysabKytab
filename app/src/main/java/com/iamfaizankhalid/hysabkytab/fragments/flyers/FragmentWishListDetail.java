package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.WishListAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.WishListOfferAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.WishlistDealModel;
import com.iamfaizankhalid.hysabkytab.models.WishlistModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.Arrays;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentWishListDetail extends BaseFragment implements WebServiceResponseInterface {


    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private RecyclerView wishlistOffersRecyclerView;


    public class WishlistDataBundle {


        List<WishlistDealModel> wishlistDealModelList;


        List<WishlistModel> wishlistModelList;

        public WishlistDataBundle(FragmentWishListDetail fragmentWishListDetail, WishlistDealModel[] wishlistDealModels, WishlistModel[] wishlistModels) {
            this.wishlistDealModelList = Arrays.asList(wishlistDealModels);
            this.wishlistModelList = Arrays.asList(wishlistModels);
        }

        public List<WishlistDealModel> getWishlistDealModelList() {
            return this.wishlistDealModelList;
        }

        public List<WishlistModel> getWishlistModelList() {
            return this.wishlistModelList;
        }
    }

    private void loadWishlist() {
        this.progressBar.setVisibility(View.VISIBLE);
        new FlyerWebService(getActivity(), this).loadWishlist();
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_wishlist);
        this.wishlistOffersRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_wishlist_offers);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
    }

    private void displayWishList(WishlistDataBundle wishlistDataBundle) {
        WishListAdapter wishListAdapter = new WishListAdapter(getActivity(), wishlistDataBundle.getWishlistModelList());
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(wishListAdapter);
        this.recyclerView.setNestedScrollingEnabled(false);
        WishListOfferAdapter wishListOfferAdapter = new WishListOfferAdapter(getActivity(), wishlistDataBundle.getWishlistDealModelList());
        this.wishlistOffersRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.wishlistOffersRecyclerView.setAdapter(wishListOfferAdapter);
        this.wishlistOffersRecyclerView.setNestedScrollingEnabled(false);
    }

    @Override
    public void onWebServiceError(String wishListDetailText) {
        this.progressBar.setVisibility(View.GONE);
        if (getActivity() != null) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), wishListDetailText, -1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_wishlist_detail, viewGroup, false);
        setRecyclerView(viewInflate);
        loadWishlist();
        return viewInflate;
    }


    @Override
    public <T> T[] onWebServiceResult(T hkbCategory) {
        this.progressBar.setVisibility(View.GONE);
        JSONObject jSONObject = (JSONObject) hkbCategory;
        try {
            displayWishList(new WishlistDataBundle(this, (WishlistDealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("offers"), WishlistDealModel[].class), (WishlistModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("flyers"), WishlistModel[].class)));
            return null;
        } catch (JSONException exception) {
            exception.printStackTrace();
            return null;
        }
    }
}
