package com.lichviet.calendar

import android.app.Application
import com.lichviet.calendar.notifications.NotificationHelper

class LichVietApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
    }
}
