package com.hemnath.imalivault.ui.adapters

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.util.Size
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hemnath.imalivault.R
import com.hemnath.imalivault.utils.FileUtils.getDefaultThumbnail
import com.hemnath.imalivault.utils.isDocFile
import com.hemnath.imalivault.utils.isImageFile
import com.hemnath.imalivault.utils.isVideoFile
import java.io.File

class CustomMediaItemAdapter(
    private val mediaItemList: List<File>,
    private val onItemClick: (position: Int, action: Int) -> Unit
) :
    RecyclerView.Adapter<CustomMediaItemAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mediaNameView: TextView
        val btnUnHideView: TextView
        val mediaImageView: ImageView

        init {
            // Define click listener for the ViewHolder's View
            mediaNameView = view.findViewById(R.id.media_item)
            btnUnHideView = view.findViewById(R.id.btn_un_hide)
            mediaImageView = view.findViewById(R.id.media_image)
        }
    }

    // Create new views (invoked by the layout manager)
    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        // Create a new view, which defines the UI of the list item
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.file_items, viewGroup, false)

        return ViewHolder(view)
    }

    // Replace the contents of a view (invoked by the layout manager)
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val mediaItem = mediaItemList[position]

        viewHolder.mediaNameView.text = mediaItem.name

        val thumbnail = getThumbnail(viewHolder.itemView.context, mediaItem)
        viewHolder.mediaImageView.setImageBitmap(thumbnail)

        viewHolder.itemView.setOnClickListener {
            onItemClick(position, 1)
        }

        viewHolder.btnUnHideView.setOnClickListener {
            onItemClick(position, 2)
        }
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = mediaItemList.size


    private fun getThumbnail(context: Context, file: File): Bitmap? {
        return when {
            file.isFile -> {
                if (file.isVideoFile()) {
                    ThumbnailUtils.createVideoThumbnail(file, Size(280, 280), null)
                } else if (file.isImageFile()) {
                    ThumbnailUtils.extractThumbnail(BitmapFactory.decodeFile(file.path), 280, 280)
                } else if (file.isDocFile()) {
                    BitmapFactory.decodeResource(context.resources, R.drawable.ic_doc)
                } else {
                    BitmapFactory.decodeResource(context.resources, R.drawable.ic_pdf)
                }
            }

            file.isDirectory -> {
                val files = file.listFiles()
                if (!files.isNullOrEmpty()) {
                    getThumbnail(context, files.first())
                } else {
                    getDefaultThumbnail(context)
                }
            }

            else -> getDefaultThumbnail(context)
        }
    }
}