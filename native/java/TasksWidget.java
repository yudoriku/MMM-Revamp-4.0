package com.mmm.moneymanager;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class TasksWidget extends AppWidgetProvider {
  private static final String CHECK = "com.mmm.moneymanager.CHECK_TASK";
  private static final int[] ROWS = { R.id.widget_row1, R.id.widget_row2, R.id.widget_row3, R.id.widget_row4 };
  private static final int[] CHECKS = { R.id.widget_check1, R.id.widget_check2, R.id.widget_check3, R.id.widget_check4 };
  private static final int[] LABELS = { R.id.widget_label1, R.id.widget_label2, R.id.widget_label3, R.id.widget_label4 };

  // Redraw when the widget is resized, so the row count follows its height
  @Override
  public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, Bundle options) {
    onUpdate(context, mgr, new int[] { id });
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    if (!CHECK.equals(intent.getAction())) { super.onReceive(context, intent); return; }
    SharedPreferences prefs = context.getSharedPreferences("MMMWidgetPrefs", Context.MODE_PRIVATE);
    try {
      JSONArray done = new JSONArray(prefs.getString("done", "[]"));
      done.put(intent.getStringExtra("key"));
      prefs.edit().putString("done", done.toString()).apply();
    } catch (Exception ignored) {}
    AppWidgetManager m = AppWidgetManager.getInstance(context);
    onUpdate(context, m, m.getAppWidgetIds(new ComponentName(context, TasksWidget.class)));
  }

  @Override
  public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
    SharedPreferences prefs = context.getSharedPreferences("MMMWidgetPrefs", Context.MODE_PRIVATE);
    for (int id : ids) {
      RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_tasks);
      int shown = 0;
      int height = mgr.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
      int fit = height > 0 ? Math.max(1, Math.min(ROWS.length, (height - 66) / 44)) : ROWS.length;
      try {
        String done = new JSONArray(prefs.getString("done", "[]")).join("\n");
        JSONArray tasks = new JSONArray(prefs.getString("tasksJson", "[]"));
        for (int i = 0; i < tasks.length() && shown < fit; i++) {
          JSONObject t = tasks.getJSONObject(i);
          String key = t.getString("key");
          if (done.contains(JSONObject.quote(key))) continue;
          Intent check = new Intent(context, TasksWidget.class).setAction(CHECK);
          check.setData(Uri.parse("mmm://task/" + Uri.encode(key)));
          check.putExtra("key", key);
          views.setTextViewText(LABELS[shown], t.getString("label"));
          views.setViewVisibility(ROWS[shown], View.VISIBLE);
          views.setOnClickPendingIntent(CHECKS[shown], PendingIntent.getBroadcast(context, 0, check, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
          shown++;
        }
      } catch (Exception ignored) {}
      for (int i = shown; i < ROWS.length; i++) views.setViewVisibility(ROWS[i], View.GONE);
      views.setTextViewText(R.id.widget_tasks_val, shown > 0 ? "Open Tasks" : "All caught up!");
      Intent intent = new Intent(context, MainActivity.class);
      intent.putExtra("openTab", "tasks");
      PendingIntent pi = PendingIntent.getActivity(context, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      views.setOnClickPendingIntent(R.id.widget_root, pi);
      mgr.updateAppWidget(id, views);
    }
  }
}
