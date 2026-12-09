package com.practicum.playlistmaker.features.player.ui.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.main.BottomNavigationOwner
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
class AudioPlayerFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View?{
        val onBackClick: () -> Unit = {
            findNavController().navigateUp()
        }
        val onAddNewPlaylist: () -> Unit = {
            findNavController().navigate(
                R.id.action_audioPlayerFragment_to_createPlaylistFragment
            )
        }
        val track = requireArguments().getParcelable<TrackModel>(ARGS_TRACK)
        if(track == null){
            findNavController().navigateUp()
            return null
        }
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                AudioPlayerScreen(
                    track = track,
                    onBackClick = onBackClick,
                    onAddNewPlaylist = onAddNewPlaylist
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideBottomNav()
    }

    override fun onPause() {
        super.onPause()
        showBottomNav()
    }
    private fun hideBottomNav(){
        (requireActivity() as? BottomNavigationOwner)?.hideBottomNav()
    }
    private fun showBottomNav(){
        (requireActivity() as? BottomNavigationOwner)?.showBottomNav()
    }

    companion object{
        private const val ARGS_TRACK = "track"

        fun createARgs(model: TrackModel) = Bundle().apply {
                putParcelable(ARGS_TRACK, model)
        }
    }
}