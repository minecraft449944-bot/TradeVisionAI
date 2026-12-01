package com.tradevision.ai.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri

fun Context.copyToClipboard(label: String, text: String): Boolean {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
    return true
}

/** Reads an image URI from the clipboard if one was copied from a gallery/app. */
fun Context.readClipboardImageUri(): Uri? {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = manager.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    val item = clip.getItemAt(0)
    return item.uri?.takeIf { it.scheme == "content" || it.scheme == "file" }
}
