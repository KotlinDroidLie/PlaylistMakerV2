package com.practicum.playlistmaker.features.media.ui.activtiy.playlists

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail.PlaylistDetailFragment

class PlaylistFragment(): Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val onPlaylistClick = { playlistId: Int ->
            findNavController().navigate(
                R.id.action_mediaFragment_to_playlistDetailFragment,
                PlaylistDetailFragment.Companion.createARgs(playlistId)
            )
        }
        val onCreatePlaylistClick = {
            findNavController().navigate(
                R.id.action_mediaFragment_to_createPlaylistFragment,
            )
        }
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                PlaylistsScreen(
                    onPlaylistClick = onPlaylistClick,
                    onCreatePlaylistClick = onCreatePlaylistClick
                )
            }
        }
    }

    companion object{
        fun newInstance() = PlaylistFragment()
    }
}