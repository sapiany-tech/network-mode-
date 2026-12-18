package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Safely opens cellular network mode menus using explicit ordered fallbacks.
 * All attempts execute silently inside try-catch blocks with zero crashes.
 */
object NetworkModeLauncher {

    private val radioInfoTargets = listOf(
        ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo"),
        ComponentName("com.android.settings", "com.android.settings.RadioInfo"),
        ComponentName("com.android.settings", "com.android.settings.TestingSettings"),
        ComponentName("com.android.settings", "com.android.settings.Settings\$RadioInfoActivity")
    )

    private val settingsFallbacks = listOf(
        Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
        Settings.ACTION_WIRELESS_SETTINGS,
        Settings.ACTION_SETTINGS
    )

    fun openNetworkMode(context: Context): LaunchResult {
        for (target in radioInfoTargets) {
            try {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    component = target
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return LaunchResult.OPENED_TESTING_MENU
            } catch (_: Throwable) {
                // Continue silently to next target
            }
        }

        for (action in settingsFallbacks) {
            try {
                val intent = Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return LaunchResult.OPENED_OFFICIAL_SETTINGS
            } catch (_: Throwable) {
                // Continue silently to next fallback
            }
        }

        return LaunchResult.FAILED
    }

    fun openDialerCode(context: Context): Boolean {
        return try {
            val encoded = Uri.encode("*#*#4636#*#*")
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun openAirplaneModeSettings(context: Context): Boolean {
        val actions = listOf(
            Settings.ACTION_AIRPLANE_MODE_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in actions) {
            try {
                val intent = Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return true
            } catch (_: Throwable) {
                // Try next
            }
        }
        return false
    }

    fun openMobileNetworkSettings(context: Context): Boolean {
        val actions = listOf(
            Settings.ACTION_DATA_ROAMING_SETTINGS,
            Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in actions) {
            try {
                val intent = Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return true
            } catch (_: Throwable) {
                // Try next
            }
        }
        return false
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
