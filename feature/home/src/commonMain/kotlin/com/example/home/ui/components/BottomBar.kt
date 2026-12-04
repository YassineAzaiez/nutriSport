package com.example.home.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.home.domain.enums.BottomBarDestination
import org.jetbrains.compose.resources.painterResource
import utils.noRippleClickable

@Composable
fun AppBottomBar(
    modifier: Modifier = Modifier,
    currentDestination: BottomBarDestination,
    hasItems: Boolean = false,
    onNavigateToDestination: (BottomBarDestination) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size = 12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(
                vertical = 24.dp,
                horizontal = 36.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BottomBarDestination.entries.forEach { destination ->
            val animatedTint by animateColorAsState(
                targetValue = if (currentDestination == destination) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.secondary
                },
                label = "BottomBarIconTint"
            )

            val iconContent = @Composable {
                Icon(
                    modifier = Modifier.noRippleClickable {
                        onNavigateToDestination(destination)
                    },
                    painter = painterResource(destination.icon),
                    contentDescription = destination.name,
                    tint = animatedTint
                )
            }

            if ((destination == BottomBarDestination.Cart) && hasItems) {
                BadgedBox(

                    badge = {
                        Badge(modifier = Modifier.offset(y = (-4).dp))
                    }
                ) {
                    iconContent()
                }
            } else {
                iconContent()
            }
        }
    }
}
