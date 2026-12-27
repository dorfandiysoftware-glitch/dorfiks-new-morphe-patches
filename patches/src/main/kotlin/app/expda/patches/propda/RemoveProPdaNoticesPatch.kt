package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val removeProPdaNoticesPatch = patch(
    name = "Remove ProPDA notices from QMS",
    description = "Removes the \"ProPDA\" row from the QMS dialog list and stops every request to the " +
        "developer's notices server (the chat, attachments, unread checks and its notifications).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        // The row is never shown.
        NoticesRowVisibleFingerprint.method.returnEarly(false)

        // No request reaches the server: answer "503, {}" locally, which the client treats as a server error.
        val request = NoticesRequestFingerprint.method
        val pair = request.returnType
        request.addInstructions(
            0,
            """
                new-instance v0, $pair
                const/16 v1, 503
                invoke-static { v1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                new-instance v2, Lorg/json/JSONObject;
                invoke-direct { v2 }, Lorg/json/JSONObject;-><init>()V
                invoke-direct { v0, v1, v2 }, $pair-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                return-object v0
            """,
        )

        NoticesFileDownloadFingerprint.method.returnEarly(false)
    }
}
