package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.create_playlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.features.main.BottomNavigationOwner
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.PlaylistEditorScreen

open class CreatePlaylistFragment: Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val onBackClick: () -> Unit = {
            findNavController().navigateUp()
        }
        return ComposeView(requireContext()).apply {
            setContent {
                PlaylistEditorScreen(
                    playlistId = null,
                    onBackClick = onBackClick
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
}