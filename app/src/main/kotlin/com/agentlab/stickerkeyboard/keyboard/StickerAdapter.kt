package com.agentlab.stickerkeyboard.keyboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.agentlab.stickerkeyboard.R
import com.agentlab.stickerkeyboard.data.model.Sticker
import java.io.File

class StickerAdapter(
    private val onStickerClick: (Sticker) -> Unit
) : ListAdapter<Sticker, StickerAdapter.ViewHolder>(DIFF_CALLBACK) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.sticker_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sticker, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sticker = getItem(position)
        holder.imageView.load(File(sticker.filePath)) {
            crossfade(true)
        }
        holder.itemView.setOnClickListener { onStickerClick(sticker) }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Sticker>() {
            override fun areItemsTheSame(oldItem: Sticker, newItem: Sticker) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Sticker, newItem: Sticker) = oldItem == newItem
        }
    }
}
