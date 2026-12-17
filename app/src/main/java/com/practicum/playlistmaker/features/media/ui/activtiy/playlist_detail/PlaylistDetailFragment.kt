package com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.main.BottomNavigationOwner
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.edit_playlist.EditPlaylistFragment
import com.practicum.playlistmaker.features.player.ui.activity.AudioPlayerFragment
import com.practicum.playlistmaker.features.search.domain.model.TrackModel

class PlaylistDetailFragment: Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val playlistId = requireArguments().getInt(ARGS_PLAYLIST)
        val onBackClick: () -> Unit = {
            findNavController().navigateUp()
        }
        val onEditClick = {
            findNavController().navigate(
                R.id.action_playlistDetailFragment_to_editPlaylistFragment,
                EditPlaylistFragment.createArgs(playlistId)
            )
        }
        val onTrackClick = { track: TrackModel ->
            findNavController().navigate(
                R.id.action_playlistDetailFragment_to_audioPlayerFragment2,
                AudioPlayerFragment.createARgs(track)
            )
        }
        return ComposeView(requireContext()).apply {
           setContent {
               PlaylistDetailScreen(
                   playlistId = playlistId,
                   onBackClick = onBackClick,
                   onEditClick = onEditClick,
                   onTrackClick = onTrackClick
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
        private const val ARGS_PLAYLIST = "playlist"
        fun createARgs(playlistId: Int) = Bundle().apply {
            putInt(ARGS_PLAYLIST, playlistId)
        }
    }
}