package com.monolauncher.app.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import android.provider.Settings

/**
 * Executa as ações rápidas dos gestos e das configurações.
 */
object QuickActions {

    const val NOTIFICATIONS = "notificacoes"
    const val FOCUS = "foco"
    const val NONE = "nada"
    const val CAMERA = "camera"
    const val PHONE = "telefone"
    const val APP_PREFIX = "app:"

    fun runDownAction(context: Context, action: String, onFocus: () -> Unit): Boolean {
        return when (action) {
            NOTIFICATIONS -> StatusBarExpander.expand(context)
            FOCUS -> {
                onFocus()
                true
            }

            else -> false
        }
    }

    fun runShortcut(context: Context, action: String): Boolean {
        return try {
            when {
                action == CAMERA -> {
                    context.startActivity(
                        Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    true
                }

                action == PHONE -> {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    true
                }

                action.startsWith(APP_PREFIX) -> {
                    val pkg = action.removePrefix(APP_PREFIX)
                    val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                    if (intent != null) {
                        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        true
                    } else {
                        false
                    }
                }

                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun accessibilityEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expected = ComponentName(context, com.monolauncher.app.service.LockAccessibilityService::class.java)
            .flattenToString()
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    fun openAccessibilitySettings(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            // sem configurações de acessibilidade disponíveis
        }
    }
}
