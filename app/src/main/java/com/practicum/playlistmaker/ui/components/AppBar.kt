package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    stringRes: Int? = null,
    navigationIcon: @Composable () -> Unit = {}
){
    TopAppBar(
        title = {
            stringRes?.let {
                Text(
                    text = stringResource(stringRes),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = LocalAppTypography.current.medium22
                )
            }
        },
        navigationIcon = navigationIcon
        )
}

@Composable
fun NavigationIcon(
    onBackClick: () -> Unit
){
    Icon(
        modifier = Modifier
            .padding(horizontal = LocalAppDimens.current.paddingStandard)
            .clickable(
                role = Role.Button,
                onClick = onBackClick
            ),
        painter = painterResource(R.drawable.ic_arrow_back_16),
        contentDescription = stringResource(R.string.back),
        tint = Color.Unspecified
    )
}