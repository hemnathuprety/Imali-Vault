package com.hemnath.imalivault.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import com.hemnath.imalivault.R
import java.io.File

object FileUtils {
    fun getDefaultThumbnail(context: Context): Bitmap {
        // Provide a default thumbnail image if no thumbnail is available
        return BitmapFactory.decodeResource(context.resources, R.drawable.ic_doc_other)
    }

    fun getFileDirectory(context: Context): File {
        val folder = context.filesDir
        val f = File(folder, ".nomedia")
        if (!f.isDirectory) {
            f.mkdir()
        }
        return f
    }

    fun queryFileName(context: Context, uri: Uri): String? {
        val returnCursor = context.contentResolver.query(uri, null, null, null, null)!!
        val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor.moveToFirst()
        val name = returnCursor.getString(nameIndex)
        returnCursor.close()
        return name
    }

    fun openFile(context: Context, fileUri: Uri, mimeType: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(fileUri, mimeType)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(Intent.createChooser(intent, "Choose an application"))
        } else {
            Toast.makeText(context, "No application can handle this request", Toast.LENGTH_SHORT)
                .show()
        }
    }

    fun moveFile(context: Context, file: Uri, newFile: File): Boolean {
        context.contentResolver.openInputStream(file)?.use { inputStream ->
            newFile.copyInputStreamToFile(inputStream)
        }
        return newFile.isFile
    }

    fun getFileUri(context: Context, file: File): Uri {
       return FileProvider.getUriForFile(
            context.applicationContext,
            "${context.applicationContext.packageName}.provider",
            file
        )
    }
}

