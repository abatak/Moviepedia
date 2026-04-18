package com.batakantonio.moviepedia.ui.home.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.batakantonio.moviepedia.R

@Composable
fun ThemeSwitcher(
    darkTheme: Boolean,
    onThemeChanged: () -> Unit
) {

    // Toggle switch button
    Switch(
        checked = darkTheme,
        onCheckedChange = {
            onThemeChanged()
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.LightGray,
            checkedTrackColor = Color(0xFF090909),
            uncheckedThumbColor = MaterialTheme.colorScheme.secondary,
            uncheckedTrackColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        thumbContent = {
            if (darkTheme) {
                Icon(
                    painter = painterResource(R.drawable.ic_dark_mode),
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                    tint = Color.Unspecified
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_light_mode),
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                    tint = Color.Unspecified
                )
            }
        }
    )
}