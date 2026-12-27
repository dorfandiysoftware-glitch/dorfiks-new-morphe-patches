package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private val PUSH_RECEIVERS = setOf(
    "forpdateam.ru.forpda.notifications.push.FcmMessagingReceiver",
    "forpdateam.ru.forpda.notifications.push.HmsPushReceiver",
)

@Suppress("unused")
val disableGooglePushPatch = patch(
    name = "Disable Google and Huawei push",
    description = "Stops ProPDA from requesting a push token from Google Play services and turns off " +
        "its FCM and Huawei push receivers. 4PDA's server is the sender of those pushes and cannot use " +
        "UnifiedPush, so notifications then come from the instant channel (app.4pda.to) and the " +
        "background check. Set the delivery method in the app's notification settings accordingly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        GmsPushTokenRequestFingerprint.method.returnEarly()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("receiver").toList().forEach { receiver ->
                if (receiver.attribute("android:name") in PUSH_RECEIVERS) {
                    receiver.setAttribute("android:enabled", "false")
                    receiver.setAttribute("android:exported", "false")
                }
            }
            manifest.elements("uses-permission").toList().forEach { permission ->
                if (permission.attribute("android:name") == "com.google.android.c2dm.permission.RECEIVE") permission.remove()
            }
        }
    }
}
