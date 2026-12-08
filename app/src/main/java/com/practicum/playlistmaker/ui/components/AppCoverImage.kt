package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun AppCoverImage(
    modifier: Modifier = Modifier,
    model: Any?,
    placeholderRes: Int
){
    GlideImage(
        modifier = modifier,
        model = model,
        contentScale = ContentScale.Crop,
        loading = placeholder(placeholderRes),
        failure = placeholder(placeholderRes),
        contentDescription = null
    )
}