package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.edit_playlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.features.main.BottomNavigationOwner
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.PlaylistEditorScreen
class EditPlaylistFragment: Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val onBackClick: () -> Unit = {
            findNavController().navigateUp()
        }
        val playlistId = requireArguments().getInt(ARGS_EDIT_PLAYLIST)
        return ComposeView(requireContext()).apply {
            setContent {
                PlaylistEditorScreen(
                    playlistId = playlistId,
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
    companion object{
        private const val ARGS_EDIT_PLAYLIST = "edit_playlist"
        fun createArgs(playlistId: Int) = Bundle().apply {
            putInt(ARGS_EDIT_PLAYLIST, playlistId)
        }
    }
}