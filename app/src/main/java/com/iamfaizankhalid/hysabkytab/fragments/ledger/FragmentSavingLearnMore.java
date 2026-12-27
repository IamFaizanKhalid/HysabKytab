package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.CategoriesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import java.util.Arrays;

public class FragmentSavingLearnMore extends BaseFragment implements CategoriesAdapterNotifyOnClick, View.OnClickListener {


    String savingText = "[ {\"id\": 700,\"titile\": \"Personal\",\"box_icon\": \"personal_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 701,\"titile\": \"House\",\"box_icon\": \"home_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 702,\"titile\": \"Vehicle\",\"box_icon\": \"vehicle_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 703,\"titile\": \"Education\",\"box_icon\": \"education_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 704,\"titile\": \"Holiday Trip\",\"box_icon\": \"travel_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 705,\"titile\": \"Wedding\",\"box_icon\": \"wedding_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 706,\"titile\": \"Family\",\"box_icon\": \"family_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 707,\"titile\": \"Electronics\",\"box_icon\": \"electronics_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 708,\"titile\": \"Emergency\",\"box_icon\": \"emergency_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 709,\"titile\": \"Hajj/Umrah\",\"box_icon\": \"hajj_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 710,\"titile\": \"Business\",\"box_icon\": \"profit_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 711,\"titile\": \"Gifts\",\"box_icon\": \"gifts_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 712,\"titile\": \"Shopping\",\"box_icon\": \"shopping_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 713,\"titile\": \"Picnic/Party\",\"box_icon\": \"party_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 714,\"titile\": \"Home Appliances\",\"box_icon\": \"appliances_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"},\n  {\"id\": 715,\"titile\": \"Other\",\"box_icon\": \"other_inactive\",\"box_color\": \"#339b9c\",\"is_expense\": 0,\"balance_amount\": \"0.00\",\"user_id\": 0,\"budget_amount\": \"0.00\"}\n]";
    private RecyclerView recyclerView;
    private TextView textView;
    private CategoriesAdapter adapter;
    private String savingLearnMoreText;

    private void applySavingLearnMoreToolbar() {
        ToolbarController.configureToolbar(getActivity(), "savings_goals_info");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_category);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_add_goal);
    }

    private void displaySavingCategories() {
        this.adapter = new CategoriesAdapter(getActivity(), Arrays.asList((Hkb_category[]) new Gson().fromJson(this.savingText, Hkb_category[].class)), this, true);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), 0, false));
        this.recyclerView.setAdapter(this.adapter);
        this.adapter.setValue(700L);
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.btn_add_goal) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putString("name", this.adapter.getText());
        bundle.putString("icon", this.savingLearnMoreText);
        FragmentAddSaving fragmentAddSaving = new FragmentAddSaving();
        fragmentAddSaving.setArguments(bundle);
        BaseActivity.pushFragment(fragmentAddSaving);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_saving_learn_more, viewGroup, false);
        setRecyclerView(viewInflate);
        applySavingLearnMoreToolbar();
        displaySavingCategories();
        setupClickListeners();
        return viewInflate;
    }

    @Override
    public void setMonth(long monthValue, String boxIcon, String boxColor) {
        this.savingLearnMoreText = boxIcon;
    }

    @Override
    public void setPersonalInactive(String personalInactive) {
    }
}
