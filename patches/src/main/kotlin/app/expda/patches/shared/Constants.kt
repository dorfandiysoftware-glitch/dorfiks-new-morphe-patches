package app.expda.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** ProPDA (a ForPDA fork), the "parallel" build distributed from github.com/lenox108/ProPDA. */
    val COMPATIBILITY_PROPDA = Compatibility(
        name = "ProPDA",
        packageName = "ru.forpdateam.forpda.parallel",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(version = "4.9.3"),
        ),
    )
}
