package com.iamfaizankhalid.hysabkytab.fragments.flyers;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.FlyerDealsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddReminder;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.FlyerDealModel;
import com.iamfaizankhalid.hysabkytab.services.FlyerWebService;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.Date;
import java.util.List;

public class FragmentFlyerDeal extends BaseFragment implements View.OnClickListener, ButtonClickListener {
    private FlyerWebService flyerWebService;
    private View flyerView;
    private TextView textView;
    private ImageView imageView;
    private TextView titleTextView;
    private ProgressDialog dialog;
    private ImageView rightImageView;


    private RecyclerView recyclerView;
    private FlyerDealModel flyerDealModel;
    private TextView dealNameTextView;
    private TextView dealViewsTextView;
    private TextView dealExpiryTextView;
    private TextView dealDiscountPriceTextView;
    private TextView dealPriceTextView;
    private TextView dealCountTextView;
    private TextView flyerNameTextView;
    private TextView flyerDateTextView;
    private TextView flyerTitleTextView;
    private TextView flyerAddressTextView;
    private TextView directionTextView;
    private TextView contactTextView;
    private TextView wishlistTextView;
    private ImageView flyerImageImageView;
    private ImageView dealImageImageView;
    private RelativeLayout relativeLayout;
    private RelativeLayout shareRelativeLayout;
    private RatingBar ratingBar;
    WebServiceResponseInterface webServiceResponseHandler = new ResponseHandler();
    private String add = "add";
    WebServiceResponseInterface wishlistStatusResponseHandler = new WishlistStatusResponseHandler();
    WebServiceResponseInterface wishlistToggleResponseHandler = new WishlistToggleResponseHandler();


    class ResponseHandler implements WebServiceResponseInterface {
        ResponseHandler() {
        }

        @Override
        public void onWebServiceError(String errorMessage) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentFlyerDeal.this.displayFlyerDealList((List) hkbCategory);
            return null;
        }
    }


    class WishlistStatusResponseHandler implements WebServiceResponseInterface {
        WishlistStatusResponseHandler() {
        }

        @Override
        public void onWebServiceError(String wishlistStatusResponseText) {
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentFlyerDeal.this.imageView.setColorFilter(-65536, PorterDuff.Mode.SRC_IN);
            return null;
        }
    }


    class WishlistToggleResponseHandler implements WebServiceResponseInterface {
        WishlistToggleResponseHandler() {
        }

        @Override
        public void onWebServiceError(String wishlistToggleResponseText) {
            FragmentFlyerDeal.this.dialog.dismiss();
            if (FragmentFlyerDeal.this.getActivity() != null) {
                SnackBarUtils.showWarningSnackbar(FragmentFlyerDeal.this.getActivity().findViewById(android.R.id.content), wishlistToggleResponseText, -1);
            }
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            FragmentFlyerDeal.this.dialog.dismiss();
            if (FragmentFlyerDeal.this.add.equalsIgnoreCase("add")) {
                ViewUtils.tintTextViewBackground(FragmentFlyerDeal.this.wishlistTextView, -65536);
                FragmentFlyerDeal.this.wishlistTextView.setText("Remove from wishlist");
                FragmentFlyerDeal.this.add = "delete";
                return null;
            }
            ViewUtils.tintTextViewBackground(FragmentFlyerDeal.this.wishlistTextView, ContextCompat.getColor(FragmentFlyerDeal.this.getActivity(), R.color.colorPrimaryDark));
            FragmentFlyerDeal.this.wishlistTextView.setText("Add to wishlist");
            FragmentFlyerDeal.this.add = "add";
            return null;
        }
    }

    private void setTitle() {
        if (this.add.equalsIgnoreCase("add")) {
            Bundle bundle = new Bundle();
            bundle.putString("title", "Add to wishlist?");
            bundle.putString("desc", "This will add the following offer to your wishlist. From there you can track this offer to purchase later");
            bundle.putString("action", "ADD OFFER");
            OneButtonDialog oneButtonDialog = new OneButtonDialog(this);
            oneButtonDialog.setArguments(bundle);
            oneButtonDialog.show(getFragmentManager(), "");
            return;
        }
        Bundle flyerDealBundle = new Bundle();
        flyerDealBundle.putString("title", "Remove from wishlist?");
        flyerDealBundle.putString("desc", "This will remove the following offer to your wishlist. From there you can track this offer to purchase later");
        flyerDealBundle.putString("action", "REMOVE OFFER");
        OneButtonDialog oneButtonDialogLocal = new OneButtonDialog(this);
        oneButtonDialogLocal.setArguments(flyerDealBundle);
        oneButtonDialogLocal.show(getFragmentManager(), "");
    }

    private void getDeal() {
        if (getArguments() != null) {
            this.flyerDealModel = (FlyerDealModel) new Gson().fromJson(getArguments().getString("deal", ""), FlyerDealModel.class);
        }
    }

    private void loadFlyer() {
        FlyerWebService flyerWebServiceLocal = new FlyerWebService(getActivity(), this.webServiceResponseHandler);
        this.flyerWebService = flyerWebServiceLocal;
        flyerWebServiceLocal.loadFlyer(this.flyerDealModel.getText());
    }

    private void setRecyclerView(View flyerDealView) {
        this.recyclerView = (RecyclerView) flyerDealView.findViewById(R.id.rv_deals);
        this.dealImageImageView = (ImageView) flyerDealView.findViewById(R.id.iv_deal_image);
        this.dealNameTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_name);
        this.dealViewsTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_views);
        this.dealExpiryTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_expiry);
        this.dealDiscountPriceTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_discount_price);
        this.dealPriceTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_price);
        this.ratingBar = (RatingBar) flyerDealView.findViewById(R.id.rating_bar);
        this.dealCountTextView = (TextView) flyerDealView.findViewById(R.id.tv_deal_count);
        this.wishlistTextView = (TextView) flyerDealView.findViewById(R.id.btn_wishlist);
        this.relativeLayout = (RelativeLayout) flyerDealView.findViewById(R.id.rl_reminder);
        this.shareRelativeLayout = (RelativeLayout) flyerDealView.findViewById(R.id.rl_share);
        this.flyerImageImageView = (ImageView) flyerDealView.findViewById(R.id.iv_flyer_image);
        this.flyerNameTextView = (TextView) flyerDealView.findViewById(R.id.tv_flyer_name);
        this.flyerDateTextView = (TextView) flyerDealView.findViewById(R.id.tv_flyer_date);
        this.flyerTitleTextView = (TextView) flyerDealView.findViewById(R.id.tv_flyer_title);
        this.flyerAddressTextView = (TextView) flyerDealView.findViewById(R.id.tv_flyer_address);
        this.directionTextView = (TextView) flyerDealView.findViewById(R.id.tv_direction);
        this.contactTextView = (TextView) flyerDealView.findViewById(R.id.tv_contact);
        this.textView = (TextView) flyerDealView.findViewById(R.id.flyer_deals_section_title);
        this.imageView = (ImageView) flyerDealView.findViewById(R.id.iv_like);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.titleTextView = (TextView) getActivity().findViewById(R.id.toolbar_title);
    }

    private void loadFlyerDeal() {
        this.flyerWebService.loadFlyerDeal(this.flyerDealModel, this.wishlistStatusResponseHandler);
    }

    private void bindFlyerDealData() {
        this.dealNameTextView.setText(this.flyerDealModel.getTitle());
        this.dealPriceTextView.setText(FormatUtils.formatCurrencyAmount(this.flyerDealModel.getValue().intValue(), 0, true));
        this.dealDiscountPriceTextView.setText(FormatUtils.formatCurrencyAmount(this.flyerDealModel.getSalePrice().intValue(), 0, true));
        ImageCompat.createRequestForContext(getActivity()).createRequestFromText(this.flyerDealModel.getImageUrl()).loadInto(this.dealImageImageView);
        this.dealViewsTextView.setText("." + this.flyerDealModel.getTotalViews() + "Views");
        this.dealCountTextView.setText(this.flyerDealModel.getTotalRating());
        this.flyerNameTextView.setText(this.flyerDealModel.getFlyerModel().getTitle());
        this.flyerAddressTextView.setText(this.flyerDealModel.getRetailerModel().getAddress());
        ImageCompat.createRequestForContext(getActivity()).createRequestFromText(this.flyerDealModel.getRetailerModel().getImageUrl()).loadInto(this.flyerImageImageView);
        this.ratingBar.setRating(Float.parseFloat(this.flyerDealModel.getTotalRating()));
        this.flyerTitleTextView.setText(this.flyerDealModel.getRetailerModel().getTitle());
        this.textView.setText(this.flyerDealModel.getRetailerModel().getTitle());
        this.titleTextView.setText(this.flyerDealModel.getTitle());
        this.flyerDateTextView.setVisibility(View.GONE);
        Date date = new Date(this.flyerDealModel.getFlyerModel().getExpiry());
        this.dealExpiryTextView.setText(String.format("Valid until :%s", DateUtils.formatDateToDayMonthYear(DateUtils.formatDateDayMonthYear(new Date(this.flyerDealModel.getFlyerModel().getExpiry())))));
        if (date.before(DateUtils.getDate())) {
            this.dealExpiryTextView.setText("Expired");
            this.dealExpiryTextView.setTextColor(-65536);
        }
        if (this.flyerDealModel.isFlag()) {
            ViewUtils.tintTextViewBackground(this.wishlistTextView, -65536);
            this.wishlistTextView.setText("Remove from wishlist");
            this.add = "delete";
        }
    }

    private void setupClickListeners() {
        this.contactTextView.setOnClickListener(this);
        this.directionTextView.setOnClickListener(this);
        this.wishlistTextView.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.shareRelativeLayout.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
    }


    public void displayFlyerDealList(List<FlyerDealModel> list) {
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.recyclerView.setAdapter(new FlyerDealsAdapter(getActivity(), list));
    }

    @Override
    public void onClick(View clickedView) {
        String clickText;
        switch (clickedView.getId()) {
            case R.id.btn_wishlist:
                setTitle();
                break;
            case R.id.icon_left:
                getActivity().getSupportFragmentManager().popBackStack();
                break;
            case R.id.icon_right:
                BaseActivity.pushFragment(new FragmentWishList());
                break;
            case R.id.iv_like:
                loadFlyerDeal();
                break;
            case R.id.rl_reminder:
                FragmentAddReminder fragmentAddReminder = new FragmentAddReminder();
                Bundle bundle = new Bundle();
                bundle.putString("name", this.flyerDealModel.getTitle());
                fragmentAddReminder.setArguments(bundle);
                BaseActivity.pushFragment(fragmentAddReminder);
                break;
            case R.id.rl_share:
                Intent intent = new Intent();
                intent.setAction("android.intent.action.SEND");
                intent.putExtra("android.intent.extra.TEXT", "https://github.com/IamFaizanKhalid/HysabKytab");
                intent.setType("text/plain");
                startActivity(intent);
                break;
            case R.id.tv_contact:
                Intent clickIntent = new Intent("android.intent.action.DIAL");
                clickIntent.setData(Uri.parse("tel:" + this.flyerDealModel.getRetailerModel().getPhone()));
                startActivity(clickIntent);
                break;
            case R.id.tv_direction:
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://maps.google.co.in/maps?q=" + this.flyerDealModel.getRetailerModel().getAddress())));
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.flyerView == null) {
            this.flyerView = layoutInflater.inflate(R.layout.fragment_flyer_deals, viewGroup, false);
            getDeal();
            setRecyclerView(this.flyerView);
            ToolbarController.configureToolbar(getActivity(), "flyer_deal");
            bindFlyerDealData();
            loadFlyer();
            setupClickListeners();
        } else {
            ToolbarController.configureToolbar(getActivity(), "flyer_deal");
            this.titleTextView.setText(this.flyerDealModel.getTitle());
        }
        return this.flyerView;
    }

    @Override
    public void hasSaving() {
        this.dialog = ProgressDialog.show(getActivity(), "", "Adding to wishlist");
        this.flyerWebService.updateWishlistStatus(this.flyerDealModel.getText(), this.add, this.wishlistToggleResponseHandler);
    }
}
