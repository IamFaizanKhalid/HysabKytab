package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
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
import com.iamfaizankhalid.hysabkytab.database.Hkb_notifications;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentInAppNotification;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.ViewHolder> {


    private List<Hkb_notifications> notificationList;


    private Context notificationsContext;


    private void openNotification(Hkb_notifications notifications) {
        Bundle bundle = new Bundle();
        bundle.putString("data", notifications.getFlex1());
        FragmentInAppNotification fragmentInAppNotification = new FragmentInAppNotification();
        fragmentInAppNotification.setArguments(bundle);
        BaseActivity.pushFragment(fragmentInAppNotification);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {


        private ImageView imageView;


        private TextView textView;


        private View viewHolderView;


        private TextView notificationTitleTextView;


        private TextView timeTextView;

        public ViewHolder(NotificationsAdapter viewHolderNotificationsAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.timeTextView = (TextView) viewHolderValue.findViewById(R.id.tv_time);
            this.notificationTitleTextView = (TextView) viewHolderValue.findViewById(R.id.tv_notification_title);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_title);
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_image);
        }
    }

    public NotificationsAdapter(Context context, List<Hkb_notifications> list) {
        this.notificationsContext = context;
        this.notificationList = list;
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        Hkb_notifications hkb_notifications = this.notificationList.get(bindValue);
        viewHolder.notificationTitleTextView.setText(Html.fromHtml(hkb_notifications.getMessage()));
        viewHolder.textView.setText(Html.fromHtml(hkb_notifications.getTitle()));
        try {
            viewHolder.timeTextView.setText(DateUtils.formatText(DateUtils.formatDate(DateUtils.getDate()), hkb_notifications.getCreatedOn(), 1));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        ImageCompat.createRequestFromContext(this.notificationsContext).createRequestFromText(hkb_notifications.getImageurl()).setPlaceholder(R.drawable.placeholder).createRequestFromState(true).loadInto(viewHolder.imageView);
        viewHolder.viewHolderView.setOnClickListener(clickedView -> openNotification(hkb_notifications));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int notificationsValue) {
        return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.single_item_notifications, viewGroup, false));
    }

    @Override
    public int getItemCount() {
        return this.notificationList.size();
    }
}
