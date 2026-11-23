package cz.workshop.adaptive.views

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cz.workshop.adaptive.views.data.Place
import cz.workshop.adaptive.views.databinding.ItemPlaceBinding

class PlaceAdapter(
    private val places: List<Place>,
    private val onClick: (Place) -> Unit,
) : RecyclerView.Adapter<PlaceAdapter.Holder>() {

    class Holder(val binding: ItemPlaceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemPlaceBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = places.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val place = places[position]
        holder.binding.name.text = place.name
        holder.binding.region.text = place.region
        holder.binding.color.setBackgroundColor(place.color)
        holder.binding.root.setOnClickListener { onClick(place) }
    }
}
