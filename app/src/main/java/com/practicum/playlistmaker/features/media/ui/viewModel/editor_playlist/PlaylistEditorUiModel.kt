package com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist

import java.io.File

data class PlaylistEditorUiModel(
    val title: String = "",
    val description: String = "",
    val coverImagePath: String? = null,
    val isButtonEnable: Boolean = false
)

fun String?.toValidPath(): String?{
    return when{
        this.isNullOrBlank() -> null
        File(this).exists() -> "file://$this"
        else -> this
    }
}