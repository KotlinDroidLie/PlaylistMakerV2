package com.practicum.playlistmaker.ui.navigation

import android.net.Uri
import androidx.core.os.BundleCompat
import androidx.navigation.NavType
import androidx.savedstate.SavedState
import com.google.gson.Gson
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import org.koin.java.KoinJavaComponent.inject

val TrackNavType: NavType<TrackModel> = object : NavType<TrackModel>(isNullableAllowed = false) {
    private val gson: Gson by inject(clazz = Gson::class.java)
    override fun put(
        bundle: SavedState,
        key: String,
        value: TrackModel
    ) {
        bundle.putParcelable(key,value)
    }

    override fun get(
        bundle: SavedState,
        key: String
    ): TrackModel? {
        return BundleCompat.getParcelable(bundle, key, TrackModel::class.java)
    }

    override fun parseValue(value: String): TrackModel {
        return gson.fromJson(Uri.decode(value), TrackModel::class.java)
    }

}