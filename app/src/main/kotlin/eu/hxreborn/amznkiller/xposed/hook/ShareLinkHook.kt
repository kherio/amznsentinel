package eu.hxreborn.amznkiller.xposed.hook

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import eu.hxreborn.amznkiller.util.LinkCleaner
import eu.hxreborn.amznkiller.util.Logger
import io.github.libxposed.api.XposedInterface
import java.lang.reflect.Method

/** Strips tracking from the Amazon links the app shares or copies. */
object ShareLinkHook {
    fun hook(xposed: XposedInterface) {
        for (method in Intent::class.java.declaredMethods.filter { it.name == "createChooser" }) {
            hookGuarded(method) {
                xposed.hook(method).intercept { chain ->
                    (chain.getArg(0) as? Intent)?.let(::cleanSharedText)
                    chain.proceed()
                }
            }
        }

        // share sheets built by the app send the intent without a chooser
        val start =
            Activity::class.java.getDeclaredMethod(
                "startActivityForResult",
                Intent::class.java,
                Int::class.javaPrimitiveType,
                Bundle::class.java,
            )
        hookGuarded(start) {
            xposed.hook(start).intercept { chain ->
                (chain.getArg(0) as? Intent)?.let(::cleanSharedText)
                chain.proceed()
            }
        }

        val copy =
            ClipboardManager::class.java.getDeclaredMethod(
                "setPrimaryClip",
                ClipData::class.java,
            )
        hookGuarded(copy) {
            xposed.hook(copy).intercept { chain ->
                val cleaned = (chain.getArg(0) as? ClipData)?.let(::cleanClip)
                if (cleaned == null) chain.proceed() else chain.proceed(arrayOf<Any?>(cleaned))
            }
        }
    }

    private fun cleanSharedText(intent: Intent) {
        if (!cleanShareLinks || intent.action != Intent.ACTION_SEND) return
        runCatching {
            val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString() ?: return
            val cleaned = LinkCleaner.clean(text)
            if (cleaned != text) intent.putExtra(Intent.EXTRA_TEXT, cleaned)
        }.onFailure { Logger.log(Log.ERROR, "share clean fail", it) }
    }

    /** Returns the replacement clip, or null when there is nothing to change. */
    private fun cleanClip(clip: ClipData): ClipData? {
        if (!cleanShareLinks || clip.itemCount != 1) return null
        return runCatching {
            val item = clip.getItemAt(0)
            val text = item.text?.toString() ?: item.uri?.toString() ?: return null
            val cleaned = LinkCleaner.clean(text)
            if (cleaned == text) null else ClipData.newPlainText(clip.description.label, cleaned)
        }.onFailure { Logger.log(Log.ERROR, "clip clean fail", it) }.getOrNull()
    }

    private inline fun hookGuarded(
        method: Method,
        install: () -> Unit,
    ) {
        try {
            install()
            Logger.debug { "hooked method=${method.name}" }
        } catch (e: Exception) {
            Logger.log(Log.ERROR, "hook fail method=${method.name}", e)
        } catch (e: LinkageError) {
            Logger.log(Log.ERROR, "hook fail method=${method.name}", e)
        }
    }
}
