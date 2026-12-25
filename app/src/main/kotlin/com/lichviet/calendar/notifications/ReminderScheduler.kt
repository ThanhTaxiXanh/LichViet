package com.lichviet.calendar.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.lichviet.calendar.data.local.EventDao
import com.lichviet.calendar.data.preferences.UserPreferencesRepository
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.domain.events.RecurrenceEngine
import com.lichviet.calendar.domain.events.toDomain
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone

/**
 * Schedules reminders with AlarmManager.
 *
 * Android rules handled here:
 * - exact alarms are used only when the system grants the permission, otherwise
 *   an inexact alarm is used (no crash, no silent loss);
 * - every pending intent has a unique request code and data URI, so reminders
 *   are never duplicated;
 * - reminders are rebuilt after boot, app update and event changes.
 */
class ReminderScheduler(
    private val context: Context,
    private val eventDao: EventDao,
    private val preferences: UserPreferencesRepository,
) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return alarmManager?.canScheduleExactAlarms() == true
    }

    suspend fun rescheduleAll(today: SolarDate = today()) {
        cancelAll()
        val settings = preferences.settings.first()
        scheduleEvents(today)
        if (settings.notifyFirstDay || settings.notifyFullMoon || settings.notifyNewYear) {
            scheduleLunarReminders(today, settings)
        }
    }

    suspend fun scheduleEvent(event: CalendarEvent, today: SolarDate = today()) {
        cancelEvent(event.id)
        if (!event.reminderEnabled) return
        val next = RecurrenceEngine.nextOccurrence(event, today) ?: return
        val reminderDate = next.plusDays(-event.reminderDaysBefore.coerceAtLeast(0))
        schedule(
            requestCode = requestCodeFor(event.id),
            fireAtMillis = millisOf(reminderDate, event.reminderHour, event.reminderMinute),
            title = event.title,
            text = reminderText(event, next),
            channel = NotificationHelper.CHANNEL_REMINDERS,
            id = event.id,
        )
    }

    private suspend fun scheduleEvents(today: SolarDate) {
        eventDao.getAll().map { it.toDomain() }.forEach { scheduleEvent(it, today) }
    }

    private suspend fun scheduleLunarReminders(today: SolarDate, settings: UserSettings) {
        val hour = settings.notificationReminderHour
        val minute = settings.notificationReminderMinute
        val lunar = LunarCalendar.fromSolar(today)

        if (settings.notifyFirstDay) {
            for (month in 0..5) {
                nextLunarDay(today, lunar, 1, month)?.let { date ->
                    schedule(
                        requestCode = LUNAR_FIRST_DAY_BASE + month,
                        fireAtMillis = millisOf(date, hour, minute),
                        title = "Hôm nay là mùng 1",
                        text = "Mùng 1 tháng ${lunarMonthFor(today, month)} âm lịch. Chúc bạn một tháng mới bình an.",
                        channel = NotificationHelper.CHANNEL_LUNAR,
                        id = (LUNAR_FIRST_DAY_BASE + month).toLong(),
                    )
                }
            }
        }
        if (settings.notifyFullMoon) {
            for (month in 0..5) {
                nextLunarDay(today, lunar, 15, month)?.let { date ->
                    schedule(
                        requestCode = LUNAR_FULL_MOON_BASE + month,
                        fireAtMillis = millisOf(date, hour, minute),
                        title = "Hôm nay là ngày rằm",
                        text = "Ngày rằm tháng ${lunarMonthFor(today, month)} âm lịch.",
                        channel = NotificationHelper.CHANNEL_LUNAR,
                        id = (LUNAR_FULL_MOON_BASE + month).toLong(),
                    )
                }
            }
        }
        if (settings.notifyNewYear) {
            val nextYear = LunarCalendar.toSolar(LunarDate(1, 1, lunar.year + 1, false))
                ?: LunarCalendar.toSolar(LunarDate(1, 1, lunar.year + 2, false))
            if (nextYear != null) {
                schedule(
                    requestCode = LUNAR_NEW_YEAR,
                    fireAtMillis = millisOf(nextYear, 0, 0),
                    title = "Giao thừa",
                    text = "Chúc mừng năm mới ${lunar.year + 1}.",
                    channel = NotificationHelper.CHANNEL_LUNAR,
                    id = LUNAR_NEW_YEAR.toLong(),
                )
            }
        }
    }

    private fun nextLunarDay(
        today: SolarDate,
        todayLunar: LunarDate,
        day: Int,
        monthOffset: Int,
    ): SolarDate? {
        var month = todayLunar.month + monthOffset
        var year = todayLunar.year
        while (month > 12) {
            month -= 12
            year += 1
        }
        val target = LunarCalendar.toSolar(LunarDate(day, month, year, false)) ?: return null
        if (target >= today) return target
        return nextLunarDay(today, todayLunar, day, monthOffset + 1)
    }

    private fun lunarMonthFor(today: SolarDate, monthOffset: Int): Int {
        val lunar = LunarCalendar.fromSolar(today)
        var month = lunar.month + monthOffset
        while (month > 12) month -= 12
        return month
    }

    private fun reminderText(event: CalendarEvent, date: SolarDate): String {
        val lunar = LunarCalendar.fromSolar(date)
        val prefix = when (event.reminderDaysBefore) {
            0 -> "Hôm nay"
            1 -> "Ngày mai"
            else -> "Còn ${event.reminderDaysBefore} ngày"
        }
        return "$prefix: ${event.title} (${lunar.day}/${lunar.month} âm lịch)"
    }

    private fun schedule(
        requestCode: Int,
        fireAtMillis: Long,
        title: String,
        text: String,
        channel: String,
        id: Long,
    ) {
        val manager = alarmManager ?: return
        if (fireAtMillis <= System.currentTimeMillis()) return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            data = android.net.Uri.parse("lichviet://reminder/$requestCode")
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_TEXT, text)
            putExtra(ReminderReceiver.EXTRA_ID, id)
            putExtra(ReminderReceiver.EXTRA_CHANNEL, channel)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAtMillis, pendingIntent)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAtMillis, pendingIntent)
        }
    }

    fun cancelAll() {
        val manager = alarmManager ?: return
        val ids = ArrayList<Int>()
        for (i in 0 until WINDOW) ids.add(LUNAR_FIRST_DAY_BASE + i)
        for (i in 0 until WINDOW) ids.add(LUNAR_FULL_MOON_BASE + i)
        ids.add(LUNAR_NEW_YEAR)
        ids.forEach { requestCode ->
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                data = android.net.Uri.parse("lichviet://reminder/$requestCode")
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun cancelEvent(eventId: Long) {
        val manager = alarmManager ?: return
        val requestCode = requestCodeFor(eventId)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            data = android.net.Uri.parse("lichviet://reminder/$requestCode")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun millisOf(date: SolarDate, hour: Int, minute: Int): Long {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            clear()
            set(date.year, date.month - 1, date.day, hour, minute, 0)
        }
        return calendar.timeInMillis
    }

    companion object {
        private const val WINDOW = 6
        private const val LUNAR_FIRST_DAY_BASE = 10_000
        private const val LUNAR_FULL_MOON_BASE = 20_000
        private const val LUNAR_NEW_YEAR = 30_000

        fun requestCodeFor(eventId: Long): Int = (eventId % 9_000).toInt() + 100

        fun today(): SolarDate {
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
            return SolarDate(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH),
            )
        }
    }
}
