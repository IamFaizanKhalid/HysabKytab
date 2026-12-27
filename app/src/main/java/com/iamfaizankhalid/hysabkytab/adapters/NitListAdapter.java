package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentNitDetails;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.models.investment.InvestmentPlan;
import java.util.List;

public class NitListAdapter extends RecyclerView.Adapter<NitListAdapter.ViewHolder> {


    private List<InvestmentPlan> investmentPlanList;


    private Context nitContext;


    private void openNitDetails(InvestmentPlan investmentPlan) {
        FragmentNitDetails fragmentNitDetails = new FragmentNitDetails();
        Bundle bundle = new Bundle();
        bundle.putLong("nicDetails_id", investmentPlan.getValue());
        bundle.putString("nicDetails_title", investmentPlan.getInvAttributes().getText());
        bundle.putString("nicDetails_content", investmentPlan.getInvAttributes().getContent());
        fragmentNitDetails.setArguments(bundle);
        BaseActivity.pushFragment(fragmentNitDetails);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private ImageView imageView;


        private TextView textView;


        private TextView viewmoreTextView;

        public ViewHolder(NitListAdapter viewHolderNitListAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.nit_text);
            this.viewmoreTextView = (TextView) viewHolderView.findViewById(R.id.viewmore);
            this.imageView = (ImageView) viewHolderView.findViewById(R.id.nit_image);
        }
    }

    public NitListAdapter(Context context, List<InvestmentPlan> list) {
        this.nitContext = context;
        this.investmentPlanList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        InvestmentPlan investmentPlan = this.investmentPlanList.get(bindValue);
        if (Build.VERSION.SDK_INT >= 24) {
            viewHolder.textView.setText(Html.fromHtml(investmentPlan.getInvAttributes().getContent(), 63));
        } else {
            viewHolder.textView.setText(Html.fromHtml(investmentPlan.getInvAttributes().getContent()));
        }
        if (investmentPlan.getInvAttributes().getInvText() != null) {
            ImageCompat.Request imageRequest = ImageCompat.createRequestFromContext(this.nitContext).getRequest();
            imageRequest.createEmptyRequest(investmentPlan.getInvAttributes().getInvText());
            imageRequest.createRequestFromObject(null).loadInto(viewHolder.imageView);
        } else {
            viewHolder.imageView.setImageDrawable(this.nitContext.getResources().getDrawable(R.drawable.investments));
        }
        viewHolder.viewmoreTextView.setOnClickListener(clickedView -> openNitDetails(investmentPlan));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int nitListValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.nit_list_item, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.investmentPlanList.size();
    }
}
