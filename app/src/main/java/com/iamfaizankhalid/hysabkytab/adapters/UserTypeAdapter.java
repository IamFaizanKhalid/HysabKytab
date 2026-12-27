package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.models.DescribeModel;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class UserTypeAdapter extends RecyclerView.Adapter<UserTypeAdapter.ViewHolder> {


    private final Context userContext;


    private final List<DescribeModel> describeModelList;


    private int userValue;




    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final CircleImageView imageView;

        public ViewHolder(UserTypeAdapter viewHolderUserTypeAdapter, View viewHolderView) {
            super(viewHolderView);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_user_name);
            this.imageView = (CircleImageView) viewHolderView.findViewById(R.id.iv_user_image);
        }
    }

    public UserTypeAdapter(Context context, List<DescribeModel> list) {
        this.userContext = context;
        this.describeModelList = list;
    }

    public int getValue() {
        return this.userValue;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        DescribeModel describeModel = this.describeModelList.get(bindValue);
        viewHolder.textView.setText(describeModel.getText());
        viewHolder.imageView.setImageResource(Utils.hasDrawable(describeModel.getIconName(), this.userContext));
        if (this.userValue == describeModel.getValue()) {
            viewHolder.imageView.setBorderWidth(8);
            viewHolder.imageView.setBorderColor(ContextCompat.getColor(this.userContext, R.color.colorPrimaryDark));
        } else {
            viewHolder.imageView.setBorderWidth(0);
            viewHolder.imageView.setBorderColor(ContextCompat.getColor(this.userContext, R.color.colorPrimaryDark));
        }
        viewHolder.itemView.setOnClickListener(clickedView -> {
            this.userValue = describeModel.getValue();
            notifyDataSetChanged();
        });
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int userTypeValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_user_type, viewGroup, false));
    }

    public void setValue(int userTypeValue) {
        this.userValue = userTypeValue;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return this.describeModelList.size();
    }
}
