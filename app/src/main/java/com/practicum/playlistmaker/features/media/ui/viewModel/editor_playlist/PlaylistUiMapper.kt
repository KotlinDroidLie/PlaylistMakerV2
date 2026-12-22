package com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist

import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel

fun PlaylistEditorUiModel.toDomain(): PlaylistModel{
    return PlaylistModel(
        title = this.title,
        description = this.description.ifBlank { null },
        uri = this.coverImagePath,
    )
}

fun PlaylistModel.toCreateUiModel(): PlaylistEditorUiModel {
    return PlaylistEditorUiModel(
        title = this.title,
        description = this.description ?: "",
        coverImagePath = this.uri,
        isButtonEnable = true
    )
}