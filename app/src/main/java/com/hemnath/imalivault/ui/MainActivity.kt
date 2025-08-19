package com.hemnath.imalivault.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hemnath.imalivault.R
import com.hemnath.imalivault.ui.adapters.CustomMediaItemAdapter
import com.hemnath.imalivault.utils.FileUtils.getFileDirectory
import com.hemnath.imalivault.utils.FileUtils.getFileUri
import com.hemnath.imalivault.utils.FileUtils.moveFile
import com.hemnath.imalivault.utils.FileUtils.openFile
import com.hemnath.imalivault.utils.FileUtils.queryFileName
import com.hemnath.imalivault.utils.getMimeType
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var filesListView: RecyclerView

    private var launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            if (data?.clipData != null) {
                repeat(data.clipData?.itemCount ?: 0) {
                    val fileUri = data.clipData?.getItemAt(it)?.uri
                    fileUri?.let { it1 -> hideFile(it1) }
                }
            } else if (data?.data != null) {
                val fileUri = data.data
                fileUri?.let { it1 -> hideFile(it1) }
            }
        }
    }

    var fileMutableList: MutableList<File> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)

        wireClick(R.id.choose_vault_file, mClickListener)
        wireClick(R.id.btnBack, mClickListener)

        filesListView = findViewById(R.id.media_list_view)

        val mediaListAdapter = CustomMediaItemAdapter(fileMutableList) { position, action ->
            val item = fileMutableList[position]
            if (action == 1) {
                val fileUri = getFileUri(this, item)
                openFile(this, fileUri, item.getMimeType())
            } else {
                unHideFile(item)
            }
        }
        filesListView.layoutManager = GridLayoutManager(this, 3)
        filesListView.adapter = mediaListAdapter

        listFolderContents()

    }

    private fun wireClick(viewId: Int, clickListener: View.OnClickListener) {
        findViewById<View>(viewId).setOnClickListener(clickListener)
    }

    private val mClickListener = View.OnClickListener { view: View ->
        val id = view.id
        if (id == R.id.choose_vault_file) {
            getFileToHide()
        } else if (id == R.id.btnBack) {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun getFileToHide() {
        when {
            checkPermissions() -> {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    putExtra(
                        Intent.EXTRA_MIME_TYPES, arrayOf(
                            "image/*",
                            "video/*",
                            "audio/*",
                            "application/pdf", //pdf
                            "application/vnd.oasis.opendocument.text", // .odt
                            "text/plain" // .txt
                        )
                    )
                }
                launcher.launch(intent)
            }

            else -> {
                requestPermissions()
            }
        }
    }

    private fun checkPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val result1 = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED
            val result2 = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_MEDIA_VIDEO
            ) == PackageManager.PERMISSION_GRANTED
            val result3 = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_MEDIA_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            return result1 && result2 && result3
        } else {
            arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )

            val result1 = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            val result2 = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            return result1 && result2
        }
    }

    private fun requestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
        ActivityCompat.requestPermissions(this, permissions, 201)
    }

    private fun hideFile(file: Uri) {
        val folder = getFileDirectory(this)
        val fileName = queryFileName(this, file)
        fileName?.let {
            val newFile = File(folder, fileName)

            val result = moveFile(this, file, newFile)

            if (result) {
                listFolderContents()
                deleteDocuments(file)
                Log.d("MainActivity", "moveFile: ${newFile.path}")
            }
        }
    }

    private fun unHideFile(file: File) {
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

        val fileUri = getFileUri(this, file)
        val fileName = file.name

        val newFile = File(folder, fileName)
        val result = moveFile(this, fileUri, newFile)

        if (result) {
            file.delete()
            listFolderContents()
            Log.d("MainActivity", "moveFile: ${newFile.path}")
        }
    }

    private fun deleteDocuments(file: Uri) {
        DocumentsContract.deleteDocument(applicationContext.contentResolver, file)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            201 -> if (grantResults.isNotEmpty()) {
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(applicationContext, "Permission granted", Toast.LENGTH_LONG)
                        .show()
                } else {
                    Toast.makeText(applicationContext, "Permission denied", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }


    private fun listFolderContents() {
        val folder = getFileDirectory(this)
        if (folder.exists() && folder.isDirectory) {
            val newFileList = folder.listFiles()?.toMutableList() ?: arrayListOf()
            Log.d("MainActivity", "listFolderContents: ${fileMutableList.size}")
            fileMutableList.clear()
            fileMutableList.addAll(newFileList)
            filesListView.adapter?.notifyDataSetChanged()
        } else {
            println("Folder does not exist or is not a directory")
        }
    }

}
