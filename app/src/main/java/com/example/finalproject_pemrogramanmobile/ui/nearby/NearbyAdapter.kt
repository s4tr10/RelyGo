package com.example.finalproject_pemrogramanmobile.ui.nearby

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject_pemrogramanmobile.data.model.NearbyPlace
import com.example.finalproject_pemrogramanmobile.databinding.ItemNearbyPlaceBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import java.util.Locale

class NearbyAdapter(
    private val onDirectionsClick: (NearbyPlace) -> Unit,
    private val onCardClick: (NearbyPlace) -> Unit = {}
) : RecyclerView.Adapter<NearbyAdapter.PlaceViewHolder>() {

    private var places: List<NearbyPlace> = emptyList()

    fun submitList(list: List<NearbyPlace>) {
        places = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        val binding = ItemNearbyPlaceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        holder.bind(places[position])
    }

    override fun getItemCount(): Int = places.size

    inner class PlaceViewHolder(private val binding: ItemNearbyPlaceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.btnDirections.attachApplePress(0.96f)
        }

        fun bind(place: NearbyPlace) {
            binding.tvPlaceName.text = place.name
            val distText = if (place.distanceMeters < 1000.0) {
                "${place.distanceMeters.toInt()} m"
            } else {
                String.format(Locale.US, "%.1f km", place.distanceMeters / 1000.0)
            }
            binding.tvPlaceDistance.text = if (place.addressHint.isNotBlank()) {
                "$distText  |  ${place.addressHint}"
            } else {
                distText
            }
            binding.root.setOnClickListener {
                onCardClick(place)
            }
            binding.btnDirections.setOnClickListener {
                onDirectionsClick(place)
            }
        }
    }
}
