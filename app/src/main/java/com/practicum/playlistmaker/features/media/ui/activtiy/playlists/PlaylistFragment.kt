package com.practicum.playlistmaker.features.media.ui.activtiy.playlists

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.FragmentPlaylistBinding
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail.PlaylistDetailFragment
import com.practicum.playlistmaker.features.media.ui.viewModel.playlists.PlaylistViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.playlists.PlaylistsState
import org.koin.androidx.viewmodel.ext.android.viewModel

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