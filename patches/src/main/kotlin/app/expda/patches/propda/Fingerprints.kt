package app.expda.patches.propda

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string

// ProPDA is shrunk by R8, so class and method names change between versions.
// Every fingerprint therefore matches on string constants, which survive shrinking.

/**
 * Uploads the last crash report (user nickname, device model, Android version, integrity data)
 * to a relay URL that is read from the remotely synced "rules".
 */
internal object CrashReportUploadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("not configured (no relay url in rules)"),
    ),
)

/**
 * Fetches the developer's signed remote "rules" and stores them under `sync.rules.*`
 * (allow list, mode, minimum version, tags, the crash relay URL, ...).
 * Its first instruction loads the default "nothing changed" result, which is returned instead.
 */
internal object RemoteRulesSyncFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Z"),
    filters = listOf(
        string("sync.rules.cross_at"),
        string("sync.rules.diag_dst"),
    ),
)

/** Reads the GitHub releases feed of the upstream ProPDA repository. */
internal object UpdateFeedFingerprint : Fingerprint(
    filters = listOf(
        string("https://github.com/lenox108/ProPDA/releases.atom"),
    ),
)

/**
 * The "ProPDA notices" row on top of the QMS dialog list (a chat with the developer).
 * It is shown when this predicate is true; 1303224 is a magic number inside it.
 */
internal object NoticesRowVisibleFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        literal(1303224),
    ),
)

/** Single HTTP helper of the notices client: POST <developer server>/notices/..., header X-Box, returns (code, json). */
internal object NoticesRequestFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lorg/json/JSONObject;", "[B"),
    filters = listOf(
        string("/notices/"),
        string("X-Box"),
    ),
)

/** Downloads a notice attachment from the developer server. */
internal object NoticesFileDownloadFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("/notices/file"),
    ),
)

/** Asks Google Play services for a push registration token (hand-written C2DM request, no Firebase SDK). */
internal object GmsPushTokenRequestFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    filters = listOf(
        string("com.google.iid.TOKEN_REQUEST"),
    ),
)

/**
 * Fallback host list for the 4PDA instant channel, downloaded from a third party's GitHub gist
 * when the direct connection to app.4pda.to:993 fails.
 */
internal object AppChannelProvisionFingerprint : Fingerprint(
    filters = listOf(
        string("https://gist.githubusercontent.com/aigilea/152b043823de7cfeacd06f348b78ec25/raw/provision.json"),
    ),
)
