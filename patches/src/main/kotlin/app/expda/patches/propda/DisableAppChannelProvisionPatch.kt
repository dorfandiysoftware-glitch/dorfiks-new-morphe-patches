package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableAppChannelProvisionPatch = patch(
    name = "Disable third-party channel provisioning",
    description = "ProPDA downloads fallback hosts for the 4PDA instant channel from a stranger's GitHub gist " +
        "when app.4pda.to:993 is unreachable, which lets the gist owner point the channel (and its login key) " +
        "to any host. This keeps the built-in 4PDA hosts only. The fallback route is lost, then " +
        "notifications use the background check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        val method = AppChannelProvisionFingerprint.method
        val index = AppChannelProvisionFingerprint.instructionMatches.first().index
        val register = (method.implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "const-string v$register, \"https://expda-provision-disabled.invalid/provision.json\"")
    }
}
