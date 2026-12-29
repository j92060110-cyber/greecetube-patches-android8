package app.revanced.patches.youtube.utils.returnyoutubedislike

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.patch.PatchException
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.youtube.utils.compatibility.Constants.COMPATIBLE_PACKAGE
import app.revanced.patches.youtube.video.information.videoInformationPatch
import app.revanced.patches.shared.dislikeFingerprint
import app.revanced.patches.shared.likeFingerprint
import app.revanced.patches.shared.removeLikeFingerprint
import app.revanced.util.fingerprint.methodOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val shortsDislikePatch = bytecodePatch(
    "Shorts dislike",
    "Adds a dislike button to Shorts.",
) {
    compatibleWith(COMPATIBLE_PACKAGE)
    dependsOn(videoInformationPatch)

    execute {
        hookShortsDislike()
    }
}

private fun <T> Iterable<T>.only(what: String): T {
    val found = toList()
    return found.singleOrNull() ?: throw PatchException("$what matched ${found.size}: $found")
}

private fun BytecodePatchContext.hookShortsDislike() {
    val request = dislikeFingerprint.methodOrThrow().definingClass
    val chain = generateSequence(classes.first { it.type == request }) { c ->
        classes.firstOrNull { it.type == c.superclass }
    }.toList()

    val setVideo = chain[1].methods.filter { m ->
        m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.OR_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == 1
            } == true
    }.only("setVideo").name
    val setTracking = classes.asSequence()
        .flatMap { it.methods.asSequence() }
        .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { ref ->
            ref.definingClass == request && ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("[B")
        }
        .map { it.name }
        .toSet()
        .only("setTracking")

    val service = classes.filter { c ->
        c.methods.any { it.returnType == request && it.parameterTypes.isEmpty() }
    }.only("service")
    val create = service.methods.filter { it.returnType == request && it.parameterTypes.isEmpty() }.only("create").name
    val send = service.methods.filter { m ->
        m.parameterTypes.map { it.toString() } == listOf(request) && m.returnType.endsWith("ListenableFuture;")
    }.only("send").name

    val removeRequest = removeLikeFingerprint.methodOrThrow().definingClass
    val createRemove = service.methods.filter { it.returnType == removeRequest && it.parameterTypes.isEmpty() }
        .only("createRemove").name
    val sendRemove = service.methods.filter { m ->
        m.parameterTypes.map { it.toString() } == listOf(removeRequest) && m.returnType.endsWith("ListenableFuture;")
    }.only("sendRemove").name

    val likeRequest = likeFingerprint.methodOrThrow().definingClass
    proxy(service).mutableClass.methods
        .filter { m -> m.parameterTypes.any { it.toString() == likeRequest } }
        .forEach {
            it.addInstructions(0, "invoke-static {}, Lapp/revanced/extension/youtube/shorts/ShortsDislike;->onLike()V")
        }

    val extension = "Lapp/revanced/extension/youtube/shorts/ShortsDislike;"
    proxy(classes.single { it.type == extension }).mutableClass.methods
        .single { it.name == "methodNames" }
        .addInstructions(
            0,
            """
                const-string v0, "$create,$setTracking,$setVideo,$send,$createRemove,$sendRemove,${service.type.removeSurrounding("L", ";").replace("/", ".")}"
                return-object v0
            """
        )

    val needed = proxy(service).mutableClass.methods
        .filter { it.name == "<init>" && it.parameterTypes.size == 4 }
        .only("constructor")
        .parameterTypes.map { it.toString() }

    val targets = classes.toList().filter { classDef ->
        classDef.methods.any { m ->
            m.name == "<init>" && m.parameterTypes.map { it.toString() }.containsAll(needed)
        }
    }
    var hooked = 0
    targets.forEach { classDef ->
        proxy(classDef).mutableClass.methods.filter { it.name == "<init>" }.forEach constructors@{ constructor ->
            val types = constructor.parameterTypes.map { it.toString() }
            val body = constructor.implementation ?: return@constructors
            if (!types.containsAll(needed)) return@constructors

            val widths = types.map { if (it == "J" || it == "D") 2 else 1 }
            val p0 = body.registerCount - widths.sum() - 1
            val numbers = needed.map { type -> 1 + widths.take(types.indexOf(type)).sum() }
            if (numbers.any { p0 + it > 15 }) return@constructors

            constructor.addInstructions(
                0,
                "invoke-static {${numbers.joinToString { "p$it" }}}, $extension->capture(" +
                    "Ljava/lang/Object;".repeat(4) + ")V"
            )
            hooked++
        }
    }
    if (hooked == 0) throw PatchException("no constructors to capture from")
}
