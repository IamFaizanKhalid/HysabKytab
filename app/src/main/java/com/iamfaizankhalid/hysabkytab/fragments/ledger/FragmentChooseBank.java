package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.AllBanksAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import java.util.ArrayList;
import java.util.Collections;

public class FragmentChooseBank extends BaseFragment implements SelectionListener {


    private ArrayList<Hkb_account> accountList;
    private RecyclerView recyclerView;



    @SuppressLint({"ValidFragment"})
    public FragmentChooseBank(ArrayList<Hkb_account> arrayList) {
        this.accountList = arrayList;
    }

    private void applyChooseBankToolbar() {
        ToolbarController.configureToolbar(getActivity(), "choose_bank");
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_bank);
    }

    private void displayAccounts() {
        Collections.sort(this.accountList, (hkb_account, secondItem) -> hkb_account.getTitle().compareToIgnoreCase(secondItem.getTitle()));
        AllBanksAdapter allBanksAdapter = new AllBanksAdapter(getContext(), this.accountList, this);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(allBanksAdapter);
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_choose_bank, viewGroup, false);
        setRecyclerView(viewInflate);
        applyChooseBankToolbar();
        displayAccounts();
        return viewInflate;
    }

    @Override
    public void onItemSelected(String title) {
    }

    public FragmentChooseBank() {
    }
}
