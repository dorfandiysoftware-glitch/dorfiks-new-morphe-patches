package app.expda.patches.propda

import app.expda.patches.shared.Constants.COMPATIBILITY_PROPDA
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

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
        val instructions = method.implementation!!.instructions
        // Early in the method a static field of the return type is loaded: the default "nothing changed" result.
        val index = instructions.take(12).indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == method.returnType
        }
        check(index >= 0) { "Default result of the rules sync not found" }
        val register = (instructions[index] as OneRegisterInstruction).registerA
        // Return it before anything is fetched.
        method.addInstruction(index + 1, "return-object v$register")
    }
}
