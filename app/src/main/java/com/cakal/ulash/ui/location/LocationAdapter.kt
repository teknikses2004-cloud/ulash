package com.cakal.ulash.ui.location

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cakal.ulash.data.LocationData
import com.cakal.ulash.databinding.ItemLocationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationAdapter : ListAdapter<LocationData, LocationAdapter.LocationViewHolder>(LocationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LocationViewHolder(private val binding: ItemLocationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(location: LocationData) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("tr", "TR"))
            val date = Date(location.timestamp)
            val formattedDate = dateFormat.format(date)

            binding.apply {
                tvLatitude.text = "Enlem: ${String.format("%.6f", location.latitude)}"
                tvLongitude.text = "Boylam: ${String.format("%.6f", location.longitude)}"
                tvAccuracy.text = "Doğruluk: ${String.format("%.2f", location.accuracy)} m"
                tvTimestamp.text = "Zaman: $formattedDate"
                tvAddress.text = "Adres: ${location.address}"
            }
        }
    }

    private class LocationDiffCallback : DiffUtil.ItemCallback<LocationData>() {
        override fun areItemsTheSame(oldItem: LocationData, newItem: LocationData) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: LocationData, newItem: LocationData) =
            oldItem == newItem
    }
}
