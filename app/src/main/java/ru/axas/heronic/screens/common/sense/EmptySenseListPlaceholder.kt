package ru.axas.heronic.screens.common.sense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun EmptySenseListPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.backgroundPrimary)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                modifier = Modifier.fillMaxWidth(),
                model = R.drawable.heronic_call_to_action,
                contentDescription = null,
                contentScale = ContentScale.FillWidth
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = R.string.filters_screen_senses_not_found_line1.asString(),
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = R.string.filters_screen_senses_not_found_line2.asString(),
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}