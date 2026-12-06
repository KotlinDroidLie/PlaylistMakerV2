package com.practicum.playlistmaker.features.settings.ui.activity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.settings.ui.view_model.SettingsViewModel
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import org.koin.androidx.compose.koinViewModel


@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel()
) {
    val isDarkTheme by viewModel.themeSwitcher.observeAsState(initial = false)
    AppTheme {
        SettingsContent(
            isDarkTheme = isDarkTheme,
            onThemeToggle = viewModel::switchTheme,
            onShareClick = viewModel::shareApp,
            onSupportClick = viewModel::openSupport,
            onUserAgreementClick = viewModel::openTerms
        )
    }
}

@Composable
private fun SettingsContent(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onShareClick: () -> Unit,
    onSupportClick: () -> Unit,
    onUserAgreementClick: () -> Unit,
    ){
    Scaffold(
        topBar = {SettingsAppBar()},
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = LocalAppDimens.current.paddingLarge)
        ){
            ThemeSwitcher(
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle
            )
            SettingsItem(
                titleRes = R.string.share_app,
                iconRes = R.drawable.ic_share_24,
                onClick = onShareClick
            )
            SettingsItem(
                titleRes = R.string.write_to_support,
                iconRes = R.drawable.ic_support_24,
                onClick = onSupportClick
            )
            SettingsItem(
                titleRes = R.string.user_agreement,
                iconRes = R.drawable.ic_arrow_forward_24,
                onClick = onUserAgreementClick
            )
        }
    }
}

@Composable
private fun ThemeSwitcher(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit
){
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .settingsItemPadding()
    ){
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.themes_dark),
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalAppTypography.current.regular16
        )
        Switch(
            checked = isDarkTheme,
            onCheckedChange = onThemeToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.secondary,
                checkedBorderColor = Color.Transparent,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun SettingsItem(
    titleRes: Int,
    iconRes: Int,
    onClick: () -> Unit
){
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .settingsItemPadding()
    ){
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(titleRes),
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalAppTypography.current.regular16
        )
        IconButton(
            onClick = onClick
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsAppBar(){
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.text_settings),
                color = MaterialTheme.colorScheme.onBackground,
                style = LocalAppTypography.current.medium22
            )
        },
        windowInsets = WindowInsets(0, 0, 0, 0)
    )
}

@Composable
private fun Modifier.settingsItemPadding(): Modifier{
    return this.padding(
        horizontal = LocalAppDimens.current.paddingStandard,
        vertical = LocalAppDimens.current.paddingSmall
    )
}


@Preview
@Composable
private fun SettingsPreview(){
    AppTheme {
        SettingsContent(
            false,
            {},
            {},
            {},
            {}
        )
    }
}
