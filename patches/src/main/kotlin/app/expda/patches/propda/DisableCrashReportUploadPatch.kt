package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val disableCrashReportUploadPatch = patch(
    name = "Disable crash report upload",
    description = "Stops ProPDA from sending crash reports (nickname, device model, Android version, " +
        "integrity data) to a server named by remote rules. Crash reports are still written locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        CrashReportUploadFingerprint.method.returnEarly()
    }
}
