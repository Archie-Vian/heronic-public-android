package ru.axas.heronic.screens.meeting.create.content

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.ui.theme.ThemeHeronic

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewMeetingSensesScreen(
    senseTags: List<SenseTag>,
    onDeleteSenseTag: (code: String) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    searchSenseTag: TextFieldValue,
    onSearchSenseTagChange: (TextFieldValue) -> Unit
) {
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = R.string.new_meeting_screen_senses.asString(),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = R.string.new_meeting_screen_save.asString(),
                onClick = onSaveClick,
                backgroundColor = ThemeHeronic.colors.pink100,
                contentColor = ThemeHeronic.colors.onPink100
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
        ) {
            InputTextField(
                modifier = Modifier.padding(top = 16.dp),
                value = searchSenseTag,
                onValueChange = onSearchSenseTagChange,
                placeholder = R.string.new_meeting_screen_search_senses.asString(),
                textStyle = ThemeHeronic.typography.bodyLarge,
                containerColor = ThemeHeronic.colors.backgroundSecondary,
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = ThemeHeronic.colors.textSecondary
                    )
                }
            )
            if (senseTags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    senseTags.forEach { value ->
                        Text(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (value.selected) ThemeHeronic.colors.pink100
                                    else ThemeHeronic.colors.pink20
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clickableNoRipple { onDeleteSenseTag(value.code) },
                            text = value.name,
                            color = if (value.selected) ThemeHeronic.colors.onPink100
                            else ThemeHeronic.colors.onPink20
                        )
                    }
                }
            } else {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = R.string.new_meeting_screen_senses_not_found.asString(),
                    textAlign = TextAlign.Center,
                    color = ThemeHeronic.colors.textSecondary,
                    style = ThemeHeronic.typography.bodyLarge
                )
            }
        }
    }
}