package com.devdesk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.devdesk.data.AppDatabase
import com.devdesk.data.ThemePreferences
import com.devdesk.ui.DevDeskApp
import com.devdesk.widget.DevDeskWidget
import kotlinx.coroutines.launch
import androidx.glance.appwidget.updateAll

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var themePreferences: ThemePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = AppDatabase.get(this)
        themePreferences = ThemePreferences(this)

        setContent {
            val darkMode by themePreferences.darkMode.collectAsState(initial = true)
            DevDeskApp(
                database = database,
                darkMode = darkMode,
                onDarkModeChange = { enabled ->
                    lifecycleScope.launch {
                        themePreferences.setDarkMode(enabled)
                        DevDeskWidget().updateAll(this@MainActivity)
                    }
                }
            )
        }
    }
}
