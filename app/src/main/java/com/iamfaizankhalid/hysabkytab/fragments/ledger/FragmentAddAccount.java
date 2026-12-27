package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.AccountsAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.SelectedAccountActionListener;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;

public class FragmentAddAccount extends BaseFragment implements SelectedAccountActionListener, View.OnClickListener {

    String addText = "[{\n\t\t\"title\": \"Bank Al-Habib\",\n\t\t\"box_icon\": \"alhbabib_bank\"\n\t},\n\t{\n\t\t\"title\": \"Allied Bank\",\n\t\t\"box_icon\": \"allied_bank\"\n\t},\n\t{\n\t\t\"title\": \"Dubai Islamic Bank\",\n\t\t\"box_icon\": \"dib\"\n\t},\n\t{\n\t\t\"title\": \"Habib Bank Limited\",\n\t\t\"box_icon\": \"hbl_bank\"\n\t},\n\t{\n\t\t\"title\": \"Meezan Bank\",\n\t\t\"box_icon\": \"meezan_bank\"\n\t},\n\t{\n\t\t\"title\": \"JS Bank\",\n\t\t\"box_icon\": \"js_bank\"\n\t},\n\t{\n\t\t\"title\": \"Samba Bank\",\n\t\t\"box_icon\": \"samba_bank\"\n\t},\n\t{\n\t\t\"title\": \"Standard Chartered Bank\",\n\t\t\"box_icon\": \"sc_bank\"\n\t},\n\t{\n\t\t\"title\": \"State Bank of Pakistan\",\n\t\t\"box_icon\": \"state_bank\"\n\t},\n\t{\n\t\t\"title\": \"Telenor Microfinance Bank\",\n\t\t\"box_icon\": \"telenor_bank\"\n\t},\n\t{\n\t\t\"title\": \"United Bank Limited\",\n\t\t\"box_icon\": \"ubl_bank\"\n\t},\n\t{\n\t\t\"title\": \"Al Baraka Bank\",\n\t\t\"box_icon\": \"albaraka_bank\"\n\t},\n\t{\n\t\t\"title\": \"Bank Alfalah\",\n\t\t\"box_icon\": \"alfalah_bank\"\n\t},\n\t{\n\t\t\"title\": \"Askari Bank\",\n\t\t\"box_icon\": \"askari_bank\"\n\t},\n\t{\n\t\t\"title\": \"National Bank of Pakistan\",\n\t\t\"box_icon\": \"national_bank\"\n\t},\n\t{\n\t\t\"title\": \"Sindh Bank\",\n\t\t\"box_icon\": \"sindh_bank\"\n\t},\n\t{\n\t\t\"title\": \"Zarai Taraqiati Bank\",\n\t\t\"box_icon\": \"zarai_bank\"\n\t},\n\t{\n\t\t\"title\": \"Summit Bank\",\n\t\t\"box_icon\": \"summit_bank\"\n\t},\n\t{\n\t\t\"title\": \"Habib Metropolitan Bank\",\n\t\t\"box_icon\": \"hmbl_bank\"\n\t},\n\t{\n\t\t\"title\": \"Soneri Bank\",\n\t\t\"box_icon\": \"soneri_bank\"\n\t},\n\t{\n\t\t\"title\": \"Faysal Bank\",\n\t\t\"box_icon\": \"faysal_bank\"\n\t},\n\t{\n\t\t\"title\": \"First Women Bank\",\n\t\t\"box_icon\": \"firstwomen_bank\"\n\t},\n\n\t{\n\t\t\"title\": \"MCB Bank\",\n\t\t\"box_icon\": \"mcb\"\n\t},\n\t{\n\t\t\"title\": \"Silk Bank\",\n\t\t\"box_icon\": \"silk\"\n\t},\n\t{\n\t\t\"title\": \"Finca Microfinace Bank\",\n\t\t\"box_icon\": \"finca_bank\"\n\t},\n\t{\n\t\t\"title\": \"Bank Islami\",\n\t\t\"box_icon\": \"bank_islami\"\n\t},\n\t{\n\t\t\"title\": \"Bank of Punjab\",\n\t\t\"box_icon\": \"bop\"\n\t},\n\t{\n\t\t\"title\": \"EasyPaisa\",\n\t\t\"box_icon\": \"easypaisa\"\n\t},\n\t{\n\t\t\"title\": \"Jazz Cash\",\n\t\t\"box_icon\": \"jazz_cash\"\n\t},\n\t{\n\t\t\"title\": \"UPaisa\",\n\t\t\"box_icon\": \"upaisa\"\n\t},\n\t{\n\t\t\"title\": \"PayMax\",\n\t\t\"box_icon\": \"paymax\"\n\t},\n\t{\n\t\t\"title\": \"UBL Omni\",\n\t\t\"box_icon\": \"ubl_omni\"\n\t},\n\t{\n\t\t\"title\": \"HBL Konnect\",\n\t\t\"box_icon\": \"konnect\"\n\t},\n\t{\n\t\t\"title\": \"Bank of Khyber\",\n\t\t\"box_icon\": \"bok\"\n\t},\n\t{\n\t\t\"title\": \"APNA Micro Finance Bank Limited\",\n\t\t\"box_icon\": \"amfbl\"\n\t},\n\t{\n\t\t\"title\": \"Bank Alfalah Islamic\",\n\t\t\"box_icon\": \"bai\"\n\t},\n\t{\n\t\t\"title\": \"Bank of China Limited Pakistan\nOperations\",\n\t\t\"box_icon\": \"boc\"\n\t},\n\t{\n\t\t\"title\": \"Citi Bank N.A.\",\n\t\t\"box_icon\": \"citi_bank\"\n\t},\n\t{\n\t\t\"title\": \"Deutsche Bank A.G.\",\n\t\t\"box_icon\": \"deutsche_bank\"\n\t},\n\t{\n\t\t\"title\": \"Emaan Islamic Banking\",\n\t\t\"box_icon\": \"emaan_bank\"\n\t},\n\t{\n\t\t\"title\": \"Industrial Development Bank\nof Pakistan.\",\n\t\t\"box_icon\": \"idbp\"\n\t},\n\t{\n\t\t\"title\": \"Industrial and Commercial Bank\nof China\",\n\t\t\"box_icon\": \"icbc\"\n\t},\n\t{\n\t\t\"title\": \"Khushhali Bank Limited\",\n\t\t\"box_icon\": \"kmf\"\n\t},\n\t{\n\t\t\"title\": \"Mobilink Microfinance Bank Limited\",\n\t\t\"box_icon\": \"mmfbl\"\n\t},\n\t{\n\t\t\"title\": \"Nayapay\",\n\t\t\"box_icon\": \"nayapay\"\n\t},\n\t{\n\t\t\"title\": \"NRSP Micro Finance Bank Limited\",\n\t\t\"box_icon\": \"nrsp\"\n\t},\n\t{\n\t\t\"title\": \"Sadapay\",\n\t\t\"box_icon\": \"sadapay\"\n\t},\n\t{\n\t\t\"title\": \"Soneri Mustaqeem Islamic Bank\",\n\t\t\"box_icon\": \"sm_bank\"\n\t},\n\t{\n\t\t\"title\": \"TAG\",\n\t\t\"box_icon\": \"tag_bank\"\n\t},\n\t{\n\t\t\"title\": \"The First Micro Finance Bank Limited\",\n\t\t\"box_icon\": \"tfmfbl\"\n\t},\n\t{\n\t\t\"title\": \"Allied Aitebar Islamic Banking\",\n\t\t\"box_icon\": \"allied_bank\"\n\t},\n\t{\n\t\t\"title\": \"MCB Islamic Bank Limited.\",\n\t\t\"box_icon\": \"mcb\"\n\t},\n\t{\n\t\t\"title\": \"Bank of Azad Jammu & Kashmir\",\n\t\t\"box_icon\": \"bajk\"\n\t},\n\t{\n\t\t\"title\": \"Faysal Bank Islamic\",\n\t\t\"box_icon\": \"fbi_bank\"\n\t}\n]";
    private RecyclerView recyclerView;
    private LinearLayout linearLayout;
    private LinearLayout personLinearLayout;
    private ArrayList<Hkb_account> accountList;
    private TextView textView;
    private PrefManager prefManager;
    private LinearLayout bankLinearLayout;
    private int accountType;
    private int isCategoryMode;
    private int isAccountMode;

    private void configureAccountScreen() {
        ToolbarController.configureToolbar(getActivity(), "add_account");
        if (this.accountType != 3) {
            this.recyclerView.setVisibility(View.VISIBLE);
            this.linearLayout.setVisibility(View.VISIBLE);
            return;
        }
        if (this.isAccountMode == 1) {
            this.recyclerView.setVisibility(View.GONE);
            this.linearLayout.setVisibility(View.GONE);
            this.textView.setVisibility(View.GONE);
        }
        if (this.isCategoryMode == 1) {
            this.recyclerView.setVisibility(View.GONE);
            this.linearLayout.setVisibility(View.GONE);
            this.textView.setVisibility(View.GONE);
        }
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_account_bank);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_cash);
        this.personLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_person);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.bankLinearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_bank);
    }

    private void getTitle() {
        this.accountList = new ArrayList<>();
        try {
            JSONArray jSONArray = new JSONArray(this.addText);
            for (int index = 0; index < jSONArray.length(); index++) {
                Hkb_account hkb_account = new Hkb_account();
                hkb_account.setTitle(jSONArray.getJSONObject(index).getString("title"));
                hkb_account.setBoxicon(jSONArray.getJSONObject(index).getString("box_icon"));
                this.accountList.add(hkb_account);
            }
        } catch (JSONException exception) {
            exception.printStackTrace();
        }
        Hkb_account account = new Hkb_account();
        account.setTitle("Other Bank");
        account.setBoxicon("other_bank");
        this.accountList.add(account);
        AccountsAdapter accountsAdapter = new AccountsAdapter(getActivity(), this.accountList.subList(0, 6), this, null, 1, null);
        this.recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 4));
        this.recyclerView.setAdapter(accountsAdapter);
        accountsAdapter.setSelectedAccountId(0L);
    }

    private void setupAccountTypeListeners() {
        this.linearLayout.setOnClickListener(this);
        this.personLinearLayout.setOnClickListener(this);
        this.bankLinearLayout.setOnClickListener(this);
    }

    @Override
    public void setAccTypePerson(String accText, String title, int clickValue, Boolean bool) {
        if (accText.equals("0")) {
            BaseActivity.pushFragment(new FragmentChooseBank(this.accountList));
        }
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.ll_bank) {
            FragmentOpeningBalance fragmentOpeningBalance = new FragmentOpeningBalance();
            Bundle bundle = new Bundle();
            bundle.putString("acc_type", "Bank");
            bundle.putString("bank_name", "Other Bank");
            bundle.putString("box_icon", "other_bank");
            fragmentOpeningBalance.setArguments(bundle);
            BaseActivity.pushFragment(fragmentOpeningBalance);
            return;
        }
        if (id != R.id.ll_cash) {
            if (id != R.id.ll_person) {
                return;
            }
            BaseActivity.pushFragment(new FragmentReceiveablePayable());
        } else {
            FragmentOpeningBalance clickFragmentOpeningBalance = new FragmentOpeningBalance();
            Bundle clickBundle = new Bundle();
            clickBundle.putString("acc_type", "Cash");
            clickFragmentOpeningBalance.setArguments(clickBundle);
            BaseActivity.pushFragment(clickFragmentOpeningBalance);
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_add_account, viewGroup, false);
        if (getArguments() != null) {
            this.accountType = getArguments().getInt("accountType", 0);
            this.isAccountMode = getArguments().getInt("is_Account", 0);
            this.isCategoryMode = getArguments().getInt("is_Category", 0);
        }
        setRecyclerView(viewInflate);
        configureAccountScreen();
        this.prefManager = new PrefManager(getActivity());
        getTitle();
        setupAccountTypeListeners();
        if (!this.prefManager.getUserCountry().equalsIgnoreCase("pk")) {
            this.bankLinearLayout.setVisibility(View.VISIBLE);
            this.recyclerView.setVisibility(View.GONE);
            this.textView.setVisibility(View.GONE);
        }
        return viewInflate;
    }
}
