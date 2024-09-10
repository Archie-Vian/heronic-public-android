package ru.axas.heronic.base.extensions

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.Date


@SuppressLint("Recycle")
fun Context.outputFile(uri: Uri): File? {
    val input = this.contentResolver.openInputStream(uri) ?: return null
    val dataName = System.currentTimeMillis().toTimeStringForeFile()
    val outputFile = this.filesDir.resolve("${dataName}_new_picture.jpg")
    input.copyTo(outputFile.outputStream())
    return outputFile
}

@Throws(IOException::class)
fun Context.createImageFile(): File {
    // Create an image file name
    val timeStamp = Date().toTimeStringForeFile()
    val storageDir = cacheDir
    return File.createTempFile(
        "JPEG_${timeStamp}_", /* prefix */
        ".jpg", /* suffix */
        storageDir /* directory */
    ).apply {
        deleteOnExit()
    }
}

fun Context.makeUri() = this.createImageFile().getUriForFile(this)

fun File.getUriForFile(context: Context): Uri {
    return FileProvider.getUriForFile(context,
        "${context.applicationInfo.packageName}.fileprovider",
        this)
}