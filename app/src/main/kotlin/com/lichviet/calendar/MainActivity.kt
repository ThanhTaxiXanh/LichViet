package com.lichviet.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.ui.LichVietAppRoot
import com.lichviet.calendar.ui.theme.LichVietTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as LichVietApp).container
        setContent {
            val settings by container.preferences.settings
                .collectAsStateWithLifecycle(initialValue = UserSettings())
            LichVietTheme(settings = settings) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    LichVietAppRoot(container = container, settings = settings)
                }
            }
        }
    }
}
