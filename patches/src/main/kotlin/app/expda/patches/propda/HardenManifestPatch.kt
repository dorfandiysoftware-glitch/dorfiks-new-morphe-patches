package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/** Permissions of vendor launcher badges, which the patched app does not need. */
private val REMOVED_PERMISSIONS = setOf(
    "com.htc.launcher.permission.READ_SETTINGS",
    "com.htc.launcher.permission.UPDATE_SHORTCUT",
    "com.huawei.android.launcher.permission.CHANGE_BADGE",
    "com.huawei.android.launcher.permission.READ_SETTINGS",
    "com.huawei.android.launcher.permission.WRITE_SETTINGS",
    "com.oppo.launcher.permission.READ_SETTINGS",
    "com.oppo.launcher.permission.WRITE_SETTINGS",
    "com.sec.android.provider.badge.permission.READ",
    "com.sec.android.provider.badge.permission.WRITE",
    "com.sonyericsson.home.permission.BROADCAST_BADGE",
    "com.sonymobile.home.permission.PROVIDER_INSERT_BADGE",
    "me.everything.badger.permission.BADGE_COUNT_READ",
    "me.everything.badger.permission.BADGE_COUNT_WRITE",
    "android.permission.READ_APP_BADGE",
)

private const val RUSTORE_METRICS_SERVICE = "ru.rustore.sdk.metrics.internal.presentation.SendMetricsEventJobService"

@Suppress("unused")
val hardenManifestPatch = patch(
    name = "Harden manifest",
    description = "Disables app backups (cloud and adb), removes vendor launcher-badge permissions " +
        "and the leftover RuStore metrics job service.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList().forEach { permission ->
                if (permission.attribute("android:name") in REMOVED_PERMISSIONS) permission.remove()
            }

            manifest.elements("service").toList().forEach { service ->
                if (service.attribute("android:name") == RUSTORE_METRICS_SERVICE) service.remove()
            }

            val application = manifest.elements("application").first()
            application.setAttribute("android:allowBackup", "false")
            application.setAttribute("android:usesCleartextTraffic", "false")
        }
    }
}
