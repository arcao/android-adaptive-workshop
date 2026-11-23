package cz.workshop.adaptive.views

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import cz.workshop.adaptive.views.data.PlaceRepository
import cz.workshop.adaptive.views.databinding.FragmentPlaceDetailBinding

class PlaceDetailFragment : Fragment(R.layout.fragment_place_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPlaceDetailBinding.bind(view)
        val place = PlaceRepository.byId(requireArguments().getInt("placeId")) ?: return
        binding.hero.setBackgroundColor(place.color)
        binding.region.text = place.region
        binding.description.text = place.description
    }
}
