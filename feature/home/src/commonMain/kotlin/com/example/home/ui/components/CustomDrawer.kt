package com.example.home.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.home.domain.enums.DrawerItem
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.app_name
import nutrisport.core.systemdesign.generated.resources.healthy_lifestyle_text
import org.jetbrains.compose.resources.stringResource

@Composable
fun CustomDrawer(
    modifier: Modifier = Modifier,
    onClick: (DrawerItem) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .fillMaxWidth(0.6f)
            .padding(horizontal = 12.dp)
    ) {
        Spacer(modifier = Modifier.height(50.dp))
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.app_name),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayLarge
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.healthy_lifestyle_text),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(50.dp))
        DrawerItem.entries.take(5).forEach { item ->
            DrawerItemCard(
                drawerItem = item,
                onClick = onClick
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        Spacer(modifier = Modifier.weight(1f))

        DrawerItemCard(
            drawerItem = DrawerItem.Admin,
            onClick = onClick
        )

    }
    Spacer(modifier = Modifier.height(24.dp))
}
