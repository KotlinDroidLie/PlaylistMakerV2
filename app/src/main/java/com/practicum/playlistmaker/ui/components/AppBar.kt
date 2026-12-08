package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.practicum.playlistmaker.ui.theme.LocalAppTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    stringRes: Int
){
    TopAppBar(
        title = {
            Text(
                text = stringResource(stringRes),
                color = MaterialTheme.colorScheme.onBackground,
                style = LocalAppTypography.current.medium22
            )
        },
        windowInsets = WindowInsets(0, 0, 0, 0)
    )
}