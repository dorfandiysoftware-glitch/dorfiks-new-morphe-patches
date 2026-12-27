package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableRemoteRulesSyncPatch = patch(
    name = "Disable remote rules sync",
    description = "Stops ProPDA from downloading the developer's signed remote rules, which can set " +
        "the crash report destination, an allow list and other remote switches. " +
        "Experimental: behaviour with no rules was not verified on a device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROPDA)

    execute {
        val method = RemoteRulesSyncFingerprint.method
        val first = method.getInstruction(0)
        check(first.opcode == Opcode.SGET_OBJECT) { "Unexpected first instruction of the rules sync: ${first.opcode}" }
        val register = (first as OneRegisterInstruction).registerA
        // The first instruction loads the default result, return it before anything is fetched.
        method.addInstruction(1, "return-object v$register")
    }
}
