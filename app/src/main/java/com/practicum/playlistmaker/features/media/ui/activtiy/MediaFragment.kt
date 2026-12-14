package com.practicum.playlistmaker.features.media.ui.activtiy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayoutMediator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.FragmentMediaBinding
import com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail.PlaylistDetailFragment
import com.practicum.playlistmaker.features.player.ui.activity.AudioPlayerFragment
import com.practicum.playlistmaker.features.search.domain.model.TrackModel

class MediaFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val onTrackClick = { trackModel: TrackModel ->
            findNavController().navigate(
                R.id.action_mediaFragment_to_audioPlayerFragment,
                AudioPlayerFragment.Companion.createARgs(trackModel)
            )
        }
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
                MediaScreen(
                    onTrackClick = onTrackClick,
                    onPlaylistClick = onPlaylistClick,
                    onCreatePlaylistClick = onCreatePlaylistClick
                )
            }
        }
    }
}