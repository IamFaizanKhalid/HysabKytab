package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ActivitiesAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ActivityLongPressListener;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import com.orm.SugarRecord;
import java.util.List;

public class FragmentTransactionSearch extends BaseFragment implements ActivityLongPressListener, View.OnClickListener {

    private EditText editText;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private TextView titleTextView;
    private String transactionText = "vchyear desc,month DESC,vchday desc,id desc";
    private ImageView imageView;
    private TextView transactionTextView;

    private boolean handleEditorAction(TextView textView, int editorValue, KeyEvent keyEvent) {
        if (editorValue != 3) {
            return false;
        }
        this.hasValue();
        ViewUtils.hideSoftKeyboard(this.getActivity());
        return true;
    }

    private void initializeTransactionSearch() {
        this.titleTextView.setText("Recent Transactions");
        this.progressBar.setVisibility(View.GONE);
        this.editText.setHint("Search transaction");
        this.transactionTextView.setVisibility(View.GONE);
    }

    private void setEditText(View viewInflate) {
        this.editText = (EditText) viewInflate.findViewById(R.id.et_search);
        this.progressBar = (ProgressBar) viewInflate.findViewById(R.id.progressBar);
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_deals);
        this.titleTextView = (TextView) viewInflate.findViewById(R.id.tv_title);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.icon_left);
        this.transactionTextView = (TextView) viewInflate.findViewById(R.id.recent_search_title);
    }

    public void hasValue() {
        String string = this.editText.getText().toString();
        if (string.contains("'")) {
            string = string.replaceAll("'", "''");
        }
        String transactionSearchText = "select * from hkbvoucher where active =1 and (description like '%" + string + "%' or tag like '%" + string + "%' or categroryname like '%" + string + "%' or accountname like '%" + string + "%') order by " + this.transactionText;
        List<Hkb_voucher> listFindWithQuery = SugarRecord.findWithQuery(Hkb_voucher.class, transactionSearchText, new String[0]);
        if (listFindWithQuery.size() <= 0) {
            Toast.makeText(getActivity(), "No transaction found", 0).show();
        }
        displayTransactionList(listFindWithQuery);
    }

    private void displayTransactionList(List<Hkb_voucher> list) {
        ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(getContext(), list, "YEARLY", this, 0L);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        this.recyclerView.setAdapter(activitiesAdapter);
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        if (clickedView.getId() != R.id.icon_left) {
            return;
        }
        getActivity().getSupportFragmentManager().popBackStack();
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_deal_search, viewGroup, false);
        setEditText(viewInflate);
        initializeTransactionSearch();
        setupClickListeners();
        ToolbarController.configureToolbar(getActivity(), "overview_search");
        this.editText.setOnEditorActionListener(this::handleEditorAction);
        return viewInflate;
    }
}
