package app.revanced.patches.youtube.misc.cairo

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.revanced.patcher.extensions.InstructionExtensions.getInstruction
import app.revanced.patcher.extensions.InstructionExtensions.replaceInstruction
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patcher.util.smali.ExternalLabel
import app.revanced.patches.youtube.utils.compatibility.Constants.YOUTUBE_PACKAGE_NAME
import app.revanced.patches.youtube.utils.extension.Constants.MISC_PATH
import app.revanced.patches.youtube.utils.missingresources.iconTypeForNumberFingerprint
import app.revanced.patches.youtube.utils.missingresources.navigationBarGetDrawableFingerprint
import app.revanced.patches.youtube.utils.patch.PatchList.DISABLE_CAIRO_ICONS
import app.revanced.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.revanced.patches.youtube.utils.settings.settingsPatch
import app.revanced.util.addInstructionsAtControlFlowLabel
import app.revanced.util.findInstructionIndicesReversedOrThrow
import app.revanced.util.fingerprint.methodOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$MISC_PATH/DisableCairoIconsPatch;"

@Suppress("unused")
val disableCairoIconsPatch = bytecodePatch(
    name = DISABLE_CAIRO_ICONS.title,
    description = DISABLE_CAIRO_ICONS.summary,
) {
    compatibleWith(YOUTUBE_PACKAGE_NAME("20.26.46"))

    dependsOn(settingsPatch)

    execute {
        val iconEnumMethod = iconTypeForNumberFingerprint.methodOrThrow()
        val iconEnumType = iconEnumMethod.definingClass
        val iconEnumFromIntName = iconEnumMethod.name

        iconEnumMethod.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION_CLASS_DESCRIPTOR->remapIconType(I)I
                move-result p0
            """
        )

        navigationBarGetDrawableFingerprint.methodOrThrow().addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION_CLASS_DESCRIPTOR->remapDrawableId(I)I
                move-result p1
            """
        )

        // 1. Dynamically find Litho Elements getIdentifier wrapper (calls Resources.getIdentifier with "drawable")
        classes.filterNot { it.type.startsWith("Lapp/revanced/") }.forEach { classDef ->
            classDef.methods.forEach { method ->
                val insns = method.implementation?.instructions ?: return@forEach
                val callsGetIdentifier = insns.any {
                    it is ReferenceInstruction &&
                            (it.reference as? MethodReference)?.toString() ==
                            "Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I"
                }
                if (callsGetIdentifier && method.returnType == "I" && method.parameterTypes.size == 3) {
                    proxy(classDef).mutableClass.methods.first {
                        it.name == method.name && it.parameterTypes == method.parameterTypes
                    }.apply {
                        findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
                            val register = getInstruction<OneRegisterInstruction>(index).registerA
                            addInstructionsAtControlFlowLabel(
                                index,
                                """
                                    invoke-static {v$register}, $EXTENSION_CLASS_DESCRIPTOR->remapDrawableId(I)I
                                    move-result v$register
                                """
                            )
                        }
                    }
                }
            }
        }

        // 2. Dynamically find PivotBar tab holder constructor (17 params starting with PivotBar;) and null out p8 & p9 when p4 != null
        classes.firstOrNull { classDef ->
            classDef.methods.any {
                it.name == "<init>" &&
                        it.parameterTypes.size == 17 &&
                        it.parameterTypes.firstOrNull() == "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"
            }
        }?.let { holderClass ->
            proxy(holderClass).mutableClass.methods.first {
                it.name == "<init>" && it.parameterTypes.size == 17
            }.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        if-eqz p4, :skip_lottie_disable
                        invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->isCairoIconsDisabled()Z
                        move-result v0
                        if-eqz v0, :skip_lottie_disable
                        const/4 v0, 0x0
                        move-object/from16 p8, v0
                        move-object/from16 p9, v0
                    """,
                    ExternalLabel("skip_lottie_disable", getInstruction(0))
                )
            }
        }

        // 3. Dynamically find IconType -> R.drawable EnumMap classes containing 0x7f080d91 or 0x7f080fdb
        val cairoToClassicLiterals = mapOf(
            0x7f080d91 to 0x7f080d90, // yt_fill_home_cairo_black_24 -> yt_fill_home_black_24
            0x7f080fdb to 0x7f080fda, // yt_outline_home_cairo_black_24 -> yt_outline_home_black_24
            0x7f080e13 to 0x7f080e12, // yt_fill_subscriptions_cairo_black_24 -> yt_fill_subscriptions_black_24
            0x7f0810d1 to 0x7f0810d0, // yt_outline_subscriptions_cairo_black_24 -> yt_outline_subscriptions_black_24
            0x7f080e32 to 0x7f080e31, // yt_fill_youtube_shorts_cairo_black_24 -> yt_fill_youtube_shorts_black_24
            0x7f08112a to 0x7f081129, // yt_outline_youtube_shorts_cairo_black_24 -> yt_outline_youtube_shorts_black_24
            0x7f080e8e to 0x7f080e8d, // yt_outline_bell_cairo_black_24 -> yt_outline_bell_black_24
        )
        classes.filter { classDef ->
            classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    it is WideLiteralInstruction && it.wideLiteral.toInt() in setOf(0x7f080d91, 0x7f080fdb)
                } == true
            }
        }.forEach { mapClass ->
            val mutableMapClass = proxy(mapClass).mutableClass
            mutableMapClass.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                impl.instructions.forEachIndexed { index, insn ->
                    if (insn is WideLiteralInstruction) {
                        val replacement = cairoToClassicLiterals[insn.wideLiteral.toInt()]
                        if (replacement != null && insn is OneRegisterInstruction) {
                            method.replaceInstruction(index, "const v${insn.registerA}, 0x${replacement.toString(16)}")
                        }
                    }
                }
                if (method.parameterTypes.firstOrNull() == iconEnumType && method.returnType == "I") {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            if-eqz p1, :skip_remap
                            invoke-virtual {p1}, $iconEnumType->getNumber()I
                            move-result v0
                            invoke-static {v0}, $EXTENSION_CLASS_DESCRIPTOR->remapIconType(I)I
                            move-result v1
                            if-eq v0, v1, :skip_remap
                            invoke-static {v1}, $iconEnumType->$iconEnumFromIntName(I)$iconEnumType
                            move-result-object v1
                            if-eqz v1, :skip_remap
                            move-object p1, v1
                        """,
                        ExternalLabel("skip_remap", method.getInstruction(0))
                    )
                    method.findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
                        val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                        method.addInstructionsAtControlFlowLabel(
                            index,
                            """
                                invoke-static {v$register}, $EXTENSION_CLASS_DESCRIPTOR->remapDrawableId(I)I
                                move-result v$register
                            """
                        )
                    }
                }
            }
        }

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: SPOOFING",
                "SETTINGS: DISABLE_CAIRO_ICONS"
            ),
            DISABLE_CAIRO_ICONS
        )
    }
}
