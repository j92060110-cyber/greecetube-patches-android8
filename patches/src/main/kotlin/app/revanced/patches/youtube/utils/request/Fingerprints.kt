package app.revanced.patches.youtube.utils.request

import app.revanced.util.fingerprint.legacyFingerprint
import app.revanced.util.getReference
import app.revanced.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val buildRequestFingerprint = legacyFingerprint(
    name = "buildRequestFingerprint",
    returnType = "Lorg/chromium/net/UrlRequest${'$'}Builder;",
    customFingerprint = { method, _ ->
        method.implementation != null &&
                !method.definingClass.startsWith("Lorg/") &&
                indexOfNewUrlRequestBuilderInstruction(method) >= 0 &&
                indexOfAllowDirectExecutorInstruction(method) >= 0 &&
                (indexOfEntrySetInstruction(method) >= 0 ||
                        (method.parameters.size > 1 && method.parameters[1].type == "Ljava/util/Map;"))
    }
)

internal fun indexOfAllowDirectExecutorInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "allowDirectExecutor"
    }

internal fun indexOfNewUrlRequestBuilderInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>().toString() == "Lorg/chromium/net/CronetEngine;->newUrlRequestBuilder(Ljava/lang/String;Lorg/chromium/net/UrlRequest${'$'}Callback;Ljava/util/concurrent/Executor;)Lorg/chromium/net/UrlRequest${'$'}Builder;"
    }

internal fun indexOfEntrySetInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_INTERFACE &&
                getReference<MethodReference>().toString() == "Ljava/util/Map;->entrySet()Ljava/util/Set;"
    }
