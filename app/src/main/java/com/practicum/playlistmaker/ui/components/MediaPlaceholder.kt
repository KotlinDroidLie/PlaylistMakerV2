package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography


@Composable
fun MediaIsEmptyMessage(
    modifier: Modifier = Modifier,
    textRes: Int
){
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingStandard)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_search_nothing_120),
            contentDescription = null
        )
        Text(
            textAlign = TextAlign.Center,
            text = stringResource(textRes),
            style = LocalAppTypography.current.medium19,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
