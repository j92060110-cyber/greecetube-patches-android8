package app.revanced.patches.youtube.general.navicons

import app.revanced.patcher.patch.PatchException
import app.revanced.patcher.patch.resourcePatch
import app.revanced.patches.youtube.utils.compatibility.Constants.COMPATIBLE_PACKAGE

@Suppress("unused")
val classicNavigationIconsPatch = resourcePatch(
    "Classic navigation icons",
    "Uses the classic filled icons for the selected bottom bar tab.",
) {
    compatibleWith(COMPATIBLE_PACKAGE)

    execute {
        val loader = object {}.javaClass.classLoader
        val res = get("res")

        listOf("home", "subscriptions", "youtube_shorts").forEach { tab ->
            listOf("yt_fill_${tab}_cairo_black_24", "yt_fill_${tab}_black_24").forEach { cairo ->
            res.listFiles()!!.filter { it.name.startsWith("drawable") }
                .flatMap { it.listFiles()!!.toList() }
                .filter { it.name.substringBefore('.') == cairo }
                .forEach { it.delete() }

            var copied = 0
            listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi").forEach { density ->
                loader.getResourceAsStream("youtube/navicons/drawable-$density/$tab.png")?.use { input ->
                    val folder = res.resolve("drawable-$density").apply { mkdirs() }
                    folder.resolve("$cairo.png").outputStream().use { input.copyTo(it) }
                    copied++
                }
            }
            if (copied == 0) throw PatchException("No bundled icon for $tab")
            }
        }

        listOf("library_fill", "library_outline").forEach { name ->
            listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi").forEach { density ->
                loader.getResourceAsStream("youtube/navicons/drawable-$density/$name.png")?.use { input ->
                    val folder = res.resolve("drawable-$density").apply { mkdirs() }
                    folder.resolve("gt_$name.png").outputStream().use { input.copyTo(it) }
                }
            }
        }
    }
}
