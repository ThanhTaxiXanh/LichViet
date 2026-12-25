package com.lichviet.calendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lichviet.calendar.LichVietApp
import com.lichviet.calendar.MainActivity
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.engine.VietnameseCalendar
import com.lichviet.calendar.notifications.ReminderScheduler
import com.lichviet.calendar.ui.theme.ThemePalette
import kotlinx.coroutines.flow.first

/** Home screen widget with today's solar date, lunar date, Can Chi and a holiday. */
class TodayGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? LichVietApp
        val container = app?.container
        val settings = container?.preferences?.settings?.first() ?: UserSettings()
        val today = ReminderScheduler.today()
        val info = VietnameseCalendar.dayInfo(today)
        val holidays = container?.holidayProvider?.holidaysOn(today).orEmpty()

        val openApp = Intent(context, MainActivity::class.java)
        provideContent {
            val background = ThemePalette.primary(settings.themeColor, dark = false)
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(background)
                    .padding(14.dp)
                    .clickable(actionStartActivity(openApp)),
            ) {
                Text(
                    text = "Hôm nay · ${info.weekdayLabel}",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp),
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = "${info.solar.day}/${info.solar.month}",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "Âm lịch: ${info.lunar.day}/${info.lunar.month}" +
                        if (info.isLeapMonth) " nhuận" else "",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp),
                )
                Text(
                    text = "${info.dayCanChi} · ${info.yearCanChi}",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp),
                )
                if (holidays.isNotEmpty()) {
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = holidays.first(),
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayGlanceWidget()
}
