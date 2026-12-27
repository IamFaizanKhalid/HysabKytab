package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.FlyerAdapter;
import com.iamfaizankhalid.hysabkytab.adapters.FlyerDealsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.BannerModel;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.models.RetailerModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import java.util.Arrays;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

public class FragmentFlyer extends BaseFragment implements View.OnClickListener {


    private ViewPager viewPager;
    private RecyclerView recyclerView;
    private ImageView rightImageView;
    private ProgressBar progressBar;
    private RecyclerView flyerDealsRecyclerView;
    private TextView textView;
    private SwipeRefreshLayout swipeRefreshLayout;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private View flyerView;
    private RelativeLayout relativeLayout;
    private PrefManager prefManager;
    private ImageView middleImageView;


    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentFlyer.this.progressBar.setVisibility(View.GONE);
            if (FragmentFlyer.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentFlyer.this.getActivity().findViewById(android.R.id.content), errorMessage, -1);
            }
        }


        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentFlyer.this.progressBar.setVisibility(View.GONE);
            FragmentFlyer.this.swipeRefreshLayout.setRefreshing(false);
            JSONObject jSONObject = (JSONObject) hkbCategory;
            try {
                List<RetailerModel> listAsList = Arrays.asList((RetailerModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("retailers"), RetailerModel[].class));
                List<BannerModel> searchList = Arrays.asList((BannerModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("banners"), BannerModel[].class));
                List<FlyerDealModel> searchValue = Arrays.asList((FlyerDealModel[]) new Gson().fromJson(jSONObject.getJSONObject("data").getString("trending"), FlyerDealModel[].class));
                FragmentFlyer.this.displayFlyerList(listAsList);
                FragmentFlyer.this.displayFlyerDeals(searchValue);
                FragmentFlyer.this.viewPager.setAdapter(FragmentFlyer.this.new BannerPagerAdapter(searchList));
                return null;
            } catch (JSONException exception) {
                exception.printStackTrace();
                return null;
            }
        }
    }




    public class BannerPagerAdapter extends PagerAdapter {


        private List<BannerModel> bannerModelList;




        public BannerPagerAdapter(List<BannerModel> list) {
            this.bannerModelList = list;
        }

        @Override
        public int getCount() {
            return this.bannerModelList.size();
        }

        @Override
        public boolean isViewFromObject(View bannerPagerView, Object bannerPagerObject) {
            return bannerPagerView == bannerPagerObject;
        }

        @Override
        public Object instantiateItem(ViewGroup viewGroup, int instantiateValue) {
            ImageView imageView = new ImageView(viewGroup.getContext());
            ImageCompat.createRequestFromContext(viewGroup.getContext()).createRequestFromText(this.bannerModelList.get(instantiateValue).getImageUrl()).loadInto(imageView);
            imageView.setScaleType(ImageView.ScaleType.FIT_XY);
            imageView.setOnClickListener(clickedView -> {
                if (((BannerModel) BannerPagerAdapter.this.bannerModelList.get(instantiateValue)).getText().equalsIgnoreCase("url")) {
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setData(Uri.parse(((BannerModel) BannerPagerAdapter.this.bannerModelList.get(instantiateValue)).getClickUrl()));
                    FragmentFlyer.this.startActivity(intent);
                } else {
                    FragmentFlyerSearch fragmentFlyerSearch = new FragmentFlyerSearch();
                    Bundle bundle = new Bundle();
                    bundle.putString("search", ((BannerModel) BannerPagerAdapter.this.bannerModelList.get(instantiateValue)).getBannerSearch());
                    fragmentFlyerSearch.setArguments(bundle);
                    BaseActivity.pushFragment(fragmentFlyerSearch);
                }
            });
            imageView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            viewGroup.addView(imageView);
            return imageView;
        }

        @Override
        public void destroyItem(ViewGroup viewGroup, int destroyValue, Object destroyObject) {
            viewGroup.removeView((View) destroyObject);
        }
    }


    public void loadFlyers() {
        this.progressBar.setVisibility(View.VISIBLE);
        FlyerWebService flyerWebServiceLocal = new FlyerWebService(getActivity(), this.webServiceResponseHandler);
        flyerWebServiceLocal.loadHomeFlyers();
    }

    private void configureToolbarAndPrefs() {
        ToolbarController.configureToolbar(getActivity(), "flyers");
        this.prefManager = new PrefManager(getActivity());
    }

    private void setViewPager(View viewInflate) {
        this.viewPager = (ViewPager) viewInflate.findViewById(R.id.rollPagerView);
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_flyer);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.middleImageView = (ImageView) getActivity().findViewById(R.id.icon_middle);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.flyerDealsRecyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_flyer_deals);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_view_more);
        this.swipeRefreshLayout = (SwipeRefreshLayout) viewInflate.findViewById(R.id.pull_down_refresh);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_placeholder);
    }


    public void displayFlyerList(List<RetailerModel> list) {
        FlyerAdapter flyerAdapter = new FlyerAdapter(getActivity(), list);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.recyclerView.setAdapter(flyerAdapter);
        this.recyclerView.setNestedScrollingEnabled(false);
    }


    public void displayFlyerDeals(List<FlyerDealModel> list) {
        FlyerDealsAdapter flyerDealsAdapter = new FlyerDealsAdapter(getActivity(), list);
        this.flyerDealsRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.flyerDealsRecyclerView.setAdapter(flyerDealsAdapter);
        this.flyerDealsRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        this.rightImageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.middleImageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.icon_middle) {
            BaseActivity.pushFragment(new FragmentFlyerSearch());
        } else if (id == R.id.icon_right) {
            BaseActivity.pushFragment(new FragmentWishList());
        } else {
            if (id != R.id.tv_view_more) {
                return;
            }
            BaseActivity.pushFragment(new FragmentAllFlyer());
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.flyerView == null) {
            View viewInflate = layoutInflater.inflate(R.layout.fragment_flyer, viewGroup, false);
            this.flyerView = viewInflate;
            setViewPager(viewInflate);
            configureToolbarAndPrefs();
            setupClickListeners();
            if (this.prefManager.getUserCountry().equalsIgnoreCase("PK")) {
                loadFlyers();
            } else {
                this.swipeRefreshLayout.setVisibility(View.GONE);
                this.relativeLayout.setVisibility(View.VISIBLE);
                this.rightImageView.setVisibility(View.INVISIBLE);
                this.middleImageView.setVisibility(View.INVISIBLE);
            }
            this.swipeRefreshLayout.setOnRefreshListener(() -> {
            this.loadFlyers();
        });
        } else {
            configureToolbarAndPrefs();
            setupClickListeners();
        }
        return this.flyerView;
    }
}
