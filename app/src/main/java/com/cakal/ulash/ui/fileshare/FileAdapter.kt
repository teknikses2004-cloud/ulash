package com.cakal.ulash.ui.fileshare

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cakal.ulash.databinding.ItemFileBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileAdapter(
    private val onShareClick: (File) -> Unit
) : ListAdapter<File, FileAdapter.FileViewHolder>(FileDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FileViewHolder(binding, onShareClick)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FileViewHolder(
        private val binding: ItemFileBinding,
        private val onShareClick: (File) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(file: File) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("tr", "TR"))
            val date = Date(file.lastModified())
            val formattedDate = dateFormat.format(date)

            val sizeInMB = String.format("%.2f", file.length() / (1024.0 * 1024.0))

            binding.apply {
                tvFileName.text = file.name
                tvFileSize.text = "Boyut: $sizeInMB MB"
                tvFileDate.text = "Tarih: $formattedDate"
                btnShare.setOnClickListener {
                    onShareClick(file)
                }
            }
        }
    }

    private class FileDiffCallback : DiffUtil.ItemCallback<File>() {
        override fun areItemsTheSame(oldItem: File, newItem: File) =
            oldItem.absolutePath == newItem.absolutePath

        override fun areContentsTheSame(oldItem: File, newItem: File) =
            oldItem == newItem
    }
}
