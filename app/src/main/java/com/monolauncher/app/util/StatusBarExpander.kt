package com.monolauncher.app.util

import android.content.Context
import android.os.Build

/**
 * Abre o painel de notificações usando a API interna StatusBarManager.
 * A reflexão pode falhar em algumas ROMs; nesse caso retorna false em silêncio.
 */
object StatusBarExpander {

    fun expand(context: Context): Boolean {
        return try {
            val service = context.getSystemService("statusbar")
            val clazz = Class.forName("android.app.StatusBarManager")
            val method = clazz.getMethod("expandNotificationsPanel")
            method.invoke(service)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
