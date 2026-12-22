package com.practicum.playlistmaker.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.practicum.playlistmaker.ui.theme.AppTypography
import com.practicum.playlistmaker.ui.theme.LocalAppTypography

@Composable
fun BottomBar(
    navController: NavHostController,
    bottomBarItems: List<BottomNavItem> = BottomNavItem.items
){
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStack?.destination?.route
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background
    ){
        bottomBarItems.forEach { item ->
            val selected = currentDestination == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route){
                        popUpTo(navController.graph.startDestinationId){
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = stringResource(item.labelRes),
                        style = LocalAppTypography.current.regular12
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    unselectedTextColor = MaterialTheme.colorScheme.onBackground,
                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                    unselectedIconColor = MaterialTheme.colorScheme.onBackground,
                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                    indicatorColor = Color.Transparent,
                )
            )
        }
    }
}