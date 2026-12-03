package com.monolauncher.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.monolauncher.app.model.AppEntry
import java.text.Normalizer

class AppRepository(private val context: Context) {

    fun loadApps(): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        return resolved.asSequence()
            .mapNotNull { info -> info.activityInfo }
            .filter { activity -> activity.packageName != context.packageName }
            .distinctBy { activity -> activity.packageName }
            .map { activity ->
                AppEntry(
                    packageName = activity.packageName,
                    label = activity.loadLabel(pm).toString()
                )
            }
            .sortedBy { entry -> normalize(entry.label) }
            .toList()
    }

    fun launch(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        fun normalize(value: String): String {
            val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
            return decomposed.replace(Regex("\\p{Mn}+"), "").lowercase()
        }
    }
}
