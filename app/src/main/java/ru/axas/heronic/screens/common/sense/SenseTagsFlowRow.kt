package ru.axas.heronic.screens.common.sense

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.ui.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SensesFlowRow(
    senseTags: List<SenseTag>,
    onSelectSenseTag: (code: String) -> Unit,
    ) {
    FlowRow(
        modifier = Modifier
            .padding(vertical = dimensionResource(R.dimen.default_padding))
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        senseTags.forEach { sense ->
            Text(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (sense.selected) AppTheme.colors.pink100
                        else AppTheme.colors.pink20
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clickableNoRipple { onSelectSenseTag(sense.code) },
                text = sense.name,
                color = if (sense.selected) AppTheme.colors.onPink100
                else AppTheme.colors.onPink20
            )
        }
    }
}