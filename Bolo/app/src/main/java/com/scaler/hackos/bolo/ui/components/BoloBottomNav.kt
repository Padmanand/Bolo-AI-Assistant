package com.scaler.hackos.bolo.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import kotlin.collections.listOf

enum class BoloNavDestination {
    HOME, SHOP, CIVIC, LEARN, MORE
}

@Composable
fun BoloBottomNav(
    currentDestination: BoloNavDestination,
    currentLanguage: Language,
    onNavigate: (BoloNavDestination) -> Unit
) {
    NavigationBar(
        containerColor = DeepBluePrimary,
        contentColor = Color.White
    ) {
        val items = listOf(
            Triple(BoloNavDestination.HOME, Icons.Default.Home, BoloStrings.navHome(currentLanguage)),
            Triple(BoloNavDestination.SHOP, Icons.Default.ShoppingCart, BoloStrings.navShop(currentLanguage)),
            Triple(BoloNavDestination.CIVIC, Icons.Default.LocationCity, BoloStrings.navCivic(currentLanguage)),
            Triple(BoloNavDestination.LEARN, Icons.Default.School, BoloStrings.navLearn(currentLanguage)),
            Triple(BoloNavDestination.MORE, Icons.Default.MoreHoriz, BoloStrings.navMore(currentLanguage))
        )

        for (item in items) {
            val dest = item.first
            val icon = item.second
            val label = item.third
            val isSelected = currentDestination == dest

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(dest) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) SaffronSecondary else Color.White.copy(alpha = 0.7f)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = if (isSelected) SaffronSecondary else Color.White.copy(alpha = 0.7f)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.White.copy(alpha = 0.15f)
                )
            )
        }
    }
}
