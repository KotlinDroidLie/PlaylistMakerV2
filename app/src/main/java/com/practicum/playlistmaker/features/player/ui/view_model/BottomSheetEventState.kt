package com.practicum.playlistmaker.features.player.ui.view_model

sealed interface BottomSheetEventState {
    object Default: BottomSheetEventState
    data class SuccessAdded(val title: String): BottomSheetEventState
    data class AlreadyExists(val title: String) : BottomSheetEventState
    data class Error(val resMessage: Int): BottomSheetEventState
}