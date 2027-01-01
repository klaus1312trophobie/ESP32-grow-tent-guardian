package com.example.pflanzenwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

open class PflanzenWidget : AppWidgetProvider() {

    // the Nothing theme subclass overrides these
    protected open val layoutRes = R.layout.widget_layout
    protected open val nothing = false
    private val dimColor get() = if (nothing) "#8A8A8A" else "#7A8F7A"
    private val errColor get() = if (nothing) "#D71921" else "#FF5252"

    // address of the camera hub, set with hub.url in local.properties (see README.md)
    private val hubUrl = BuildConfig.HUB_URL.trimEnd('/')

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        thread {
            try {
                for (appWidgetId in appWidgetIds) updateWidget(context, appWidgetManager, appWidgetId)
            } finally {
                pending.finish()
            }
        }
    }

    private fun clickIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, this::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
        }
        return PendingIntent.getBroadcast(
            context, appWidgetId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openDashboardIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(hubUrl))
        return PendingIntent.getActivity(context, appWidgetId + 1000, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutRes)
        // tap anywhere -> open the web dashboard; tap the time/status (top right) -> refresh
        views.setOnClickPendingIntent(R.id.widget_root, openDashboardIntent(context, appWidgetId))
        views.setOnClickPendingIntent(R.id.tv_status, clickIntent(context, appWidgetId))

        // Weak ESP32 WiFi: allow slow replies and retry once before flagging an error
        var lastError = "?"
        for (attempt in 1..2) {
            try {
                val conn = URL("$hubUrl/data").openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                try {
                    if (conn.responseCode != 200) {
                        lastError = "HTTP ${conn.responseCode}"
                        continue
                    }
                    val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                    bind(context, views, json)
                } finally {
                    conn.disconnect()
                }
                views.setTextViewText(
                    R.id.tv_status,
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + (if (nothing) " ⟳" else " ↻")
                )
                views.setTextColor(R.id.tv_status, Color.parseColor(dimColor))
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            } catch (e: Exception) {
                lastError = when (e) {
                    is java.net.SocketTimeoutException -> context.getString(R.string.err_timeout)
                    is java.net.ConnectException, is java.net.NoRouteToHostException -> context.getString(R.string.err_unreachable)
                    is java.io.IOException -> context.getString(R.string.err_network)
                    is org.json.JSONException -> context.getString(R.string.err_data)
                    else -> e.javaClass.simpleName
                }
            }
        }
        showError(appWidgetManager, appWidgetId, views, lastError)
    }

    // keep the last values on screen, only flag the problem
    private fun showError(mgr: AppWidgetManager, id: Int, views: RemoteViews, msg: String) {
        val v = RemoteViews(views.`package`, layoutRes)
        v.setTextViewText(R.id.tv_status, "⚠ $msg")
        v.setTextColor(R.id.tv_status, Color.parseColor(errColor))
        mgr.partiallyUpdateAppWidget(id, v)
    }

    private fun num(json: JSONObject, key: String): Double? =
        if (json.has(key) && !json.isNull(key)) json.optDouble(key).takeUnless { it.isNaN() } else null

    private fun bind(context: Context, views: RemoteViews, json: JSONObject) {
        // --- soil moisture (hero) ---
        val moisture = json.optInt("moisture", -1)
        val threshold = json.optInt("threshold", 40)
        val (color, bar, state) = if (nothing) when {
            moisture < 0 -> Triple("#8A8A8A", R.id.bar_green, "NO DATA")
            moisture < threshold -> Triple("#D71921", R.id.bar_red, "DRY / WATER NOW")
            moisture < threshold + 15 -> Triple("#FFFFFF", R.id.bar_orange, "WATER SOON")
            else -> Triple("#FFFFFF", R.id.bar_green, "SOIL OK")
        } else when {
            moisture < 0 -> Triple("#9E9E9E", R.id.bar_green, context.getString(R.string.soil_no_data))
            moisture < threshold -> Triple("#FF5252", R.id.bar_red, context.getString(R.string.soil_dry))
            moisture < threshold + 15 -> Triple("#FFAB00", R.id.bar_orange, context.getString(R.string.soil_soon))
            else -> Triple("#76FF03", R.id.bar_green, context.getString(R.string.soil_ok))
        }
        views.setTextViewText(R.id.tv_moisture, if (moisture < 0) "-- %" else "$moisture %")
        views.setTextColor(R.id.tv_moisture, Color.parseColor(color))
        views.setTextViewText(R.id.tv_soil_state, state)
        for (b in intArrayOf(R.id.bar_green, R.id.bar_orange, R.id.bar_red)) {
            views.setViewVisibility(b, if (b == bar) View.VISIBLE else View.GONE)
        }
        views.setProgressBar(bar, 100, moisture.coerceIn(0, 100), false)

        // --- temp / humidity / vpd ---
        val temp = num(json, "temp")
        val hum = num(json, "humidity")
        val vpd = num(json, "vpd")
        views.setTextViewText(R.id.tv_temp, temp?.let { String.format(Locale.getDefault(), "%.1f °C", it) } ?: "-- °C")
        views.setTextViewText(R.id.tv_humidity, hum?.let { String.format(Locale.getDefault(), "%.0f %%", it) } ?: "-- %")
        views.setTextViewText(R.id.tv_vpd, vpd?.let { String.format(Locale.getDefault(), "%.2f kPa", it) } ?: "-- kPa")
        views.setTextViewText(
            R.id.tv_vpd_stage,
            json.optString("vpdStage", "").replace("vegetative", "veg.").replace("flowering", "flower")
                .let { if (nothing) it.uppercase() else it }
        )

        // --- 24 h soil range ---
        val mm = json.optJSONObject("minmax")
        val lo = mm?.let { num(it, "soilMin") }
        val hi = mm?.let { num(it, "soilMax") }
        fun range(lo: String, hi: String, fmt: String): String {
            val a = mm?.let { num(it, lo) }
            val b = mm?.let { num(it, hi) }
            return if (a == null || b == null) "" else
                String.format(Locale.getDefault(), fmt, a) + "–" + String.format(Locale.getDefault(), fmt, b)
        }
        views.setTextViewText(R.id.tv_temp_mm, range("tempMin", "tempMax", "%.0f°"))
        views.setTextViewText(R.id.tv_hum_mm, range("humMin", "humMax", "%.0f%%"))
        val soilRange = if (lo != null && hi != null) String.format(Locale.getDefault(), " · %.0f–%.0f%%", lo, hi) else ""

        // --- last watered (device clock) ---
        val watered = json.optLong("lastWatered", 0)
        val now = json.optLong("now", 0)
        views.setTextViewText(R.id.tv_watered, (if (nothing) "WATERED " else "🚿 ") + timeAgo(context, watered, now) + soilRange)
    }

    private fun timeAgo(context: Context, t: Long, now: Long): String {
        if (nothing) {
            if (t <= 0 || now <= 0) return "NEVER"
            val s = now - t
            return when {
                s < 60 -> "JUST NOW"
                s < 3600 -> "${s / 60}MIN AGO"
                s < 86400 -> "${s / 3600}H AGO"
                else -> "${s / 86400}D ${s % 86400 / 3600}H AGO"
            }
        }
        if (t <= 0 || now <= 0) return context.getString(R.string.ago_never)
        val s = now - t
        return when {
            s < 60 -> context.getString(R.string.ago_now)
            s < 3600 -> context.getString(R.string.ago_min, s / 60)
            s < 86400 -> context.getString(R.string.ago_hours, s / 3600)
            else -> context.getString(R.string.ago_days, s / 86400, s % 86400 / 3600)
        }
    }
}
