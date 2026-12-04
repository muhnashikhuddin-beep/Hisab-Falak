package com.alanwar.falak;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.SystemClock;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.util.Calendar;

public class FalakWidgetProvider extends AppWidgetProvider {

    public static final String PREFS_NAME = "falak_widget_prefs";
    public static final String KEY_PAYLOAD = "widget_json_payload";
    public static final String ACTION_REFRESH = "com.alanwar.falak.ACTION_REFRESH_WIDGET";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
        schedulePeriodicRefresh(context);
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        schedulePeriodicRefresh(context);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        cancelPeriodicRefresh(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_REFRESH.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)) {
            updateAllWidgets(context);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        ComponentName cn = new ComponentName(context, FalakWidgetProvider.class);
        int[] ids = mgr.getAppWidgetIds(cn);
        if (ids != null && ids.length > 0) {
            for (int id : ids) {
                updateAppWidget(context, mgr, id);
            }
        }
    }

    private static void schedulePeriodicRefresh(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent i = new Intent(context, FalakWidgetProvider.class);
            i.setAction(ACTION_REFRESH);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, 1001, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setInexactRepeating(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + AlarmManager.INTERVAL_FIFTEEN_MINUTES,
                    AlarmManager.INTERVAL_FIFTEEN_MINUTES,
                    pi);
        } catch (Exception ignored) {
        }
    }

    private static void cancelPeriodicRefresh(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent i = new Intent(context, FalakWidgetProvider.class);
            i.setAction(ACTION_REFRESH);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, 1001, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.cancel(pi);
        } catch (Exception ignored) {
        }
    }

    static void updateAppWidget(Context context, AppWidgetManager mgr, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_PAYLOAD, null);

        String todayIso = FalakMiniCalc.getTodayIso();
        String location = "Jepara (Markaz Kitab)";
        double latDeg = -6.6;
        double lonDeg = 110.6667;
        int tz = 7;
        String zonaStr = "WIB";
        boolean isWis = false;
        String unitLabel = "WIB";
        double korTotalHours = 0.0;
        int hijriCorr = 0;

        double hSubuh = -19.0;
        double hMaghrib = -(1.0 + 13.0 / 60.0);
        double hIsya = -18.0;
        int ihtSub = 120, ihtDzu = 120, ihtAsh = 120, ihtMag = 120, ihtIsy = 120;

        String hijriStr = null;
        String masehiStr = null;
        int[] prayerSecs = new int[5];
        String[] prayerStrs = new String[5];
        boolean usedSyncedToday = false;

        if (raw != null && !raw.isEmpty()) {
            try {
                JSONObject j = new JSONObject(raw);
                location = j.optString("location", location);
                latDeg = j.optDouble("latDeg", latDeg);
                lonDeg = j.optDouble("lonDeg", lonDeg);
                tz = j.optInt("tz", tz);
                zonaStr = j.optString("zonaStr", tz == 7 ? "WIB" : (tz == 8 ? "WITA" : "WIT"));
                isWis = "wis".equals(j.optString("mode", "zona"));
                unitLabel = isWis ? "WIS" : zonaStr;
                korTotalHours = j.optDouble("korTotalHours", 0.0);
                hijriCorr = j.optInt("hijriCorr", 0);

                hSubuh = j.optDouble("hSubuh", hSubuh);
                hMaghrib = j.optDouble("hMaghrib", hMaghrib);
                hIsya = j.optDouble("hIsya", hIsya);
                ihtSub = j.optInt("ihtSub", 120);
                ihtDzu = j.optInt("ihtDzu", 120);
                ihtAsh = j.optInt("ihtAsh", 120);
                ihtMag = j.optInt("ihtMag", 120);
                ihtIsy = j.optInt("ihtIsy", 120);

                if (todayIso.equals(j.optString("dateIso", ""))) {
                    hijriStr = j.optString("hijriStr", null);
                    masehiStr = j.optString("masehiStr", null);
                    prayerSecs[0] = j.optInt("subuhSec", 0);
                    prayerSecs[1] = j.optInt("dzuhurSec", 0);
                    prayerSecs[2] = j.optInt("asharSec", 0);
                    prayerSecs[3] = j.optInt("maghribSec", 0);
                    prayerSecs[4] = j.optInt("isyaSec", 0);

                    prayerStrs[0] = j.optString("subuhStr", FalakMiniCalc.formatHHMM(prayerSecs[0], isWis, korTotalHours));
                    prayerStrs[1] = j.optString("dzuhurStr", FalakMiniCalc.formatHHMM(prayerSecs[1], isWis, korTotalHours));
                    prayerStrs[2] = j.optString("asharStr", FalakMiniCalc.formatHHMM(prayerSecs[2], isWis, korTotalHours));
                    prayerStrs[3] = j.optString("maghribStr", FalakMiniCalc.formatHHMM(prayerSecs[3], isWis, korTotalHours));
                    prayerStrs[4] = j.optString("isyaStr", FalakMiniCalc.formatHHMM(prayerSecs[4], isWis, korTotalHours));
                    usedSyncedToday = (prayerSecs[1] > 0);
                }
            } catch (Exception ignored) {
            }
        }

        if (!usedSyncedToday) {
            FalakMiniCalc.DayData calc = FalakMiniCalc.computeToday(
                    latDeg, lonDeg, tz, hijriCorr,
                    hSubuh, hMaghrib, hIsya,
                    ihtSub, ihtDzu, ihtAsh, ihtMag, ihtIsy);
            hijriStr = calc.hijriStr;
            masehiStr = calc.masehiStr;
            korTotalHours = calc.korTotalHours;
            prayerSecs[0] = calc.subuhSec;
            prayerSecs[1] = calc.dzuhurSec;
            prayerSecs[2] = calc.asharSec;
            prayerSecs[3] = calc.maghribSec;
            prayerSecs[4] = calc.isyaSec;
            for (int i = 0; i < 5; i++) {
                prayerStrs[i] = FalakMiniCalc.formatHHMM(prayerSecs[i], isWis, korTotalHours);
            }
        }

        // Determine next prayer dynamically from current local time
        Calendar now = Calendar.getInstance();
        int nowSec = now.get(Calendar.HOUR_OF_DAY) * 3600
                + now.get(Calendar.MINUTE) * 60
                + now.get(Calendar.SECOND);

        String[] names = {"Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya'"};
        int nextIdx = -1;
        int diffSec = 0;
        for (int i = 0; i < 5; i++) {
            if (prayerSecs[i] > nowSec) {
                nextIdx = i;
                diffSec = prayerSecs[i] - nowSec;
                break;
            }
        }
        String nextDetail;
        if (nextIdx == -1) {
            nextIdx = 0;
            diffSec = (86400 - nowSec) + prayerSecs[0];
            nextDetail = "Menuju Subuh Besok • " + prayerStrs[0] + " " + unitLabel;
        } else {
            nextDetail = "Menuju " + names[nextIdx] + " • " + prayerStrs[nextIdx] + " " + unitLabel;
        }

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_falak);
        views.setTextViewText(R.id.tvWidgetLocation, location + " • " + unitLabel);
        views.setTextViewText(R.id.tvWidgetMasehi, masehiStr != null ? masehiStr : "");
        views.setTextViewText(R.id.tvWidgetHijri, hijriStr != null ? hijriStr : "");
        views.setTextViewText(R.id.tvWidgetNextDetail, nextDetail);
        views.setTextViewText(R.id.tvWidgetCountdown, FalakMiniCalc.formatCountdown(diffSec));

        int[] boxIds = {R.id.boxSubuh, R.id.boxDzuhur, R.id.boxAshar, R.id.boxMaghrib, R.id.boxIsya};
        int[] lblIds = {R.id.lblSubuh, R.id.lblDzuhur, R.id.lblAshar, R.id.lblMaghrib, R.id.lblIsya};
        int[] valIds = {R.id.valSubuh, R.id.valDzuhur, R.id.valAshar, R.id.valMaghrib, R.id.valIsya};

        for (int i = 0; i < 5; i++) {
            views.setTextViewText(valIds[i], prayerStrs[i]);
            boolean isNext = (i == nextIdx);
            views.setInt(boxIds[i], "setBackgroundResource",
                    isNext ? R.drawable.widget_tile_next_bg : R.drawable.widget_tile_bg);
            views.setTextColor(lblIds[i], isNext ? Color.parseColor("#FDE68A") : Color.parseColor("#CBE5D8"));
            views.setTextColor(valIds[i], isNext ? Color.parseColor("#FDE68A") : Color.WHITE);
        }

        // Tap widget -> Open MainActivity
        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPi = PendingIntent.getActivity(
                context, 2001, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widgetRoot, launchPi);

        // Tap refresh icon -> Immediate recalculation
        Intent refreshIntent = new Intent(context, FalakWidgetProvider.class);
        refreshIntent.setAction(ACTION_REFRESH);
        PendingIntent refreshPi = PendingIntent.getBroadcast(
                context, 2002, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.btnWidgetRefresh, refreshPi);

        mgr.updateAppWidget(appWidgetId, views);
    }
}
