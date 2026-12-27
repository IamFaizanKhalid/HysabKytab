package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.listeners.SelectionListener;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class BrandAdapter extends RecyclerView.Adapter<BrandAdapter.ViewHolder> {


    private final SelectionListener selectionCallback;


    private List<Hkb_account> accountList;


    private Context brandContext;


    public class ViewHolder extends RecyclerView.ViewHolder {


        private final CircleImageView imageView;


        private TextView textView;


        private View viewHolderView;

        public ViewHolder(BrandAdapter brandAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_bank_name);
            this.imageView = (CircleImageView) viewHolderValue.findViewById(R.id.iv_bank_icon);
        }
    }

    public BrandAdapter(Context context, List<Hkb_account> list, SelectionListener selectionCallback) {
        this.brandContext = context;
        this.accountList = list;
        this.selectionCallback = selectionCallback;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        viewHolder.textView.setText(this.accountList.get(bindValue).getTitle());
        viewHolder.imageView.setImageResource(Utils.hasDrawable(this.accountList.get(bindValue).getBoxicon(), this.brandContext));
        viewHolder.viewHolderView.setOnClickListener(clickedView -> this.selectionCallback.onItemSelected(this.accountList.get(bindValue).getTitle()));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int brandValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_abank, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.accountList.size();
    }
}
