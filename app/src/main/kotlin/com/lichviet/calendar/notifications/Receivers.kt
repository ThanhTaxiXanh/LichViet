package com.lichviet.calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.lichviet.calendar.LichVietApp

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val text = intent.getStringExtra(EXTRA_TEXT) ?: ""
        val id = intent.getLongExtra(EXTRA_ID, 0L)
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_REMINDERS
        NotificationHelper.show(context, id.coerceAtLeast(1).toInt(), title, text, channel)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TEXT = "extra_text"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_CHANNEL = "extra_channel"
    }
}

/**
 * After a reboot or an app update all alarms are gone. WorkManager rebuilds
 * them from the Room database, so no event is lost.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        NotificationHelper.createChannels(context)
        WorkManager.getInstance(context).enqueueUniqueWork(
            ReminderRescheduleWorker.NAME,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ReminderRescheduleWorker>().build(),
        )
    }
}

class ReminderRescheduleWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? LichVietApp ?: return Result.failure()
        return runCatching {
            NotificationHelper.createChannels(applicationContext)
            app.container.notificationScheduler.rescheduleAll()
            Result.success()
        }.getOrElse { Result.retry() }
    }

    companion object {
        const val NAME = "lichviet-reschedule-reminders"
    }
}
