package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableUpdateCheckPatch = patch(
    name = "Disable update check",
    description = "Stops ProPDA from asking github.com/lenox108/ProPDA for new releases. " +
        "A patched app is signed with a different key, so those releases could not be installed over it anyway.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        val method = UpdateFeedFingerprint.method
        val index = UpdateFeedFingerprint.instructionMatches.first().index
        val instruction = method.implementation!!.instructions.elementAt(index)
        check(((instruction as ReferenceInstruction).reference as StringReference).string.endsWith("releases.atom"))
        val register = (instruction as OneRegisterInstruction).registerA
        // An unresolvable host makes the request fail like any other network error.
        method.replaceInstruction(index, "const-string v$register, \"https://expda-update-check-disabled.invalid/releases.atom\"")
    }
}
