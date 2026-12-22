package org.polyfrost.polyplus.client.gui

import net.minecraft.client.resources.language.I18n

internal fun tr(key: String, fallback: String): String {
    val translated = runCatching { I18n.get(key) }.getOrNull() ?: return fallback
    return if (translated.isBlank() || translated == key) fallback else translated
}
