package com.iamfaizankhalid.hysabkytab.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.SplashActivity;

public class ExpenseSmallWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] expenseSmallWidgetValueArray) {
        for (int expenseSmallWidgetValue : expenseSmallWidgetValueArray) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.layout_expense_widget_small);
            Intent intent = new Intent(context, (Class<?>) SplashActivity.class);
            intent.putExtra("WIDGET_OPEN", true);
            remoteViews.setOnClickPendingIntent(R.id.iv_add, PendingIntent.getActivity(context, 0, intent, 134217728));
            appWidgetManager.updateAppWidget(expenseSmallWidgetValueArray, remoteViews);
        }
    }
}
