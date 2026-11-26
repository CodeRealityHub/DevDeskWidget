
package com.devdesk.widget

import android.annotation.SuppressLint
import android.content.Context

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

import com.devdesk.MainActivity
import com.devdesk.data.AppDatabase
import com.devdesk.data.ThemePreferences

import kotlinx.coroutines.flow.first

class DevDeskWidget : GlanceAppWidget() {

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {

        // Read theme preference
        val dark = ThemePreferences(context)
            .darkMode.first()

        // Load saved commands
        val commands = AppDatabase.get(context)
            .dao()
            .observeCommands()
            .first()
            .take(20)

        // Theme colors
        val bg = if (dark)
            Color(0xFF1C1728)
        else
            Color(0xFFFFFFFF)

        val fg = if (dark)
            Color(0xFFF7F3FF)
        else
            Color(0xFF211A30)

        val muted = if (dark)
            Color(0xFFBDB2CF)
        else
            Color(0xFF6F657E)

        val accent = if (dark)
            Color(0xFFC5ADFF)
        else
            Color(0xFF7650C7)

        // Color providers
        val bgProvider = ColorProvider(bg)
        val fgProvider = ColorProvider(fg)
        val mutedProvider = ColorProvider(muted)
        val accentProvider = ColorProvider(accent)

        provideContent {

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(bgProvider)
                    .padding(12.dp),

                verticalAlignment = Alignment.Vertical.Top,
                horizontalAlignment = Alignment.Horizontal.Start
            ) {

                // Header
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(
                            actionStartActivity<MainActivity>()
                        ),

                    verticalAlignment =
                        Alignment.Vertical.CenterVertically
                ) {

                    Text(
                        "DevDesk",
                        style = TextStyle(
                            color = accentProvider
                        )
                    )

                    Spacer(
                        GlanceModifier.width(6.dp)
                    )

                    Text(
                        "Developer commands",
                        style = TextStyle(
                            color = mutedProvider
                        )
                    )
                }

                Spacer(
                    GlanceModifier.height(12.dp)
                )

                // Empty state
                if (commands.isEmpty()) {

                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),

                        horizontalAlignment =
                            Alignment.Horizontal.CenterHorizontally,

                        verticalAlignment =
                            Alignment.Vertical.CenterVertically
                    ) {

                        // Terminal symbol
                        Text(
                            "⌘",
                            style = TextStyle(
                                color = accentProvider
                            )
                        )

                        Spacer(
                            GlanceModifier.height(10.dp)
                        )

                        Text(
                            "No commands yet",
                            style = TextStyle(
                                color = fgProvider
                            )
                        )

                        Spacer(
                            GlanceModifier.height(5.dp)
                        )

                        Text(
                            "Your developer toolkit starts here.",
                            style = TextStyle(
                                color = mutedProvider
                            )
                        )

                        Spacer(
                            GlanceModifier.height(12.dp)
                        )

                        // Open application
                        Text(
                            "+ Add your first command",

                            modifier = GlanceModifier
                                .clickable(
                                    actionStartActivity<MainActivity>()
                                )
                                .background(accentProvider)
                                .padding(
                                    horizontal = 14.dp,
                                    vertical = 8.dp
                                ),

                            style = TextStyle(
                                color = bgProvider
                            )
                        )
                    }

                } else {

                    // Saved commands
                    commands.forEach { command ->

                        Column(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable(
                                    actionStartActivity<MainActivity>()
                                )
                        ) {

                            Text(
                                command.title,
                                style = TextStyle(
                                    color = fgProvider
                                )
                            )

                            Spacer(
                                GlanceModifier.height(3.dp)
                            )

                            Text(
                                "${command.category} • ${command.command}",
                                style = TextStyle(
                                    color = mutedProvider
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
