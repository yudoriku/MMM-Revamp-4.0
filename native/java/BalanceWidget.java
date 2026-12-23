package com.mmm.moneymanager;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class BalanceWidget extends AppWidgetProvider {
  @Override
  public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
    SharedPreferences prefs = context.getSharedPreferences("MMMWidgetPrefs", Context.MODE_PRIVATE);
    String bal = prefs.getString("balance", "₱0.00");
    for (int id : ids) {
      RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_balance);
      views.setTextViewText(R.id.widget_balance_val, bal);

      Intent openIntent = new Intent(context, MainActivity.class);
      openIntent.putExtra("openTab", "overview");
      PendingIntent piOpen = PendingIntent.getActivity(context, 1, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      views.setOnClickPendingIntent(R.id.widget_root, piOpen);

      Intent addIntent = new Intent(context, MainActivity.class);
      addIntent.putExtra("openTab", "new_entry");
      PendingIntent piAdd = PendingIntent.getActivity(context, 4, addIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      views.setOnClickPendingIntent(R.id.widget_new_entry_btn, piAdd);

      mgr.updateAppWidget(id, views);
    }
  }
}
