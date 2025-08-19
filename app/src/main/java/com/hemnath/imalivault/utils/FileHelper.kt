package com.hemnath.imalivault.utils

import android.webkit.MimeTypeMap
import java.io.File
import java.io.InputStream
import java.util.Locale

fun File.isImageFile(): Boolean {
    val mimeType = this.getMimeType()
    return mimeType.startsWith("image/")
}

fun File.isVideoFile(): Boolean {
    val mimeType = this.getMimeType()
    return mimeType.startsWith("video/")
}

fun File.isAudioFile(): Boolean {
    val mimeType = this.getMimeType()
    return mimeType.startsWith("audio/")
}

fun File.isDocFile(): Boolean {
    val extension = MimeTypeMap.getFileExtensionFromUrl(this.path)
    val mimeType = MimeTypeMap.getSingleton()
        .getMimeTypeFromExtension(extension.lowercase(Locale.getDefault()))
    return mimeType != null && mimeType.startsWith("text/")
}

fun File.getMimeType(): String {
    val extension = MimeTypeMap.getFileExtensionFromUrl(this.path)
    val mimeType = MimeTypeMap.getSingleton()
        .getMimeTypeFromExtension(extension.lowercase(Locale.getDefault()))

    return mimeType ?: "*/*"
}

fun File.copyInputStreamToFile(inputStream: InputStream) {
    this.outputStream().use { fileOut ->
        inputStream.copyTo(fileOut)
    }
}