package cz.workshop.adaptive.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.window.core.layout.WindowSizeClass
import cz.workshop.adaptive.views.data.Place
import cz.workshop.adaptive.views.data.PlaceRepository
import cz.workshop.adaptive.views.databinding.FragmentPlaceListBinding
import cz.workshop.adaptive.views.databinding.ItemPlaceBinding

class PlaceListFragment : Fragment(R.layout.fragment_place_list) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPlaceListBinding.bind(view)

        // Krok 04: počet sloupců podle window size class.
        val sizeClass = requireActivity().computeWindowSizeClass()
        val columns = when {
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 3
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 2
            else -> 1
        }
        binding.list.layoutManager = GridLayoutManager(requireContext(), columns)
        binding.list.adapter = PlaceAdapter(PlaceRepository.places) { place ->
            findNavController().navigate(
                R.id.action_places_to_detail,
                Bundle().apply {
                    putInt("placeId", place.id)
                    putString("placeName", place.name)
                },
            )
        }
    }
}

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
