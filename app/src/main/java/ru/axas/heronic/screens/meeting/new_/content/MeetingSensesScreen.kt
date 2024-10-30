package ru.axas.heronic.screens.meeting.new_.content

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.screens.filters_screen.model.SenseTag
import ru.axas.heronic.ui.theme.ThemeHeronic

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeetingSensesScreen(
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
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_senses),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onSaveClick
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
                .background(ThemeHeronic.colors.notificationsBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
        ) {
            InputTextField(
                modifier = Modifier.padding(top = 16.dp),
                value = searchSenseTag,
                onValueChange = onSearchSenseTagChange,
                placeholder = "Поиск",
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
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
                                .background(if (value.selected) ThemeHeronic.colors.secondary else ThemeHeronic.colors.secondaryVariant)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clickableNoRipple { onDeleteSenseTag(value.code) },
                            text = value.name,
                            color = if (value.selected) ThemeHeronic.colors.primary else ThemeHeronic.colors.primaryVariant
                        )
                    }
                }
            } else {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = "Ценности не найдены",
                    textAlign = TextAlign.Center,
                    color = ThemeHeronic.colors.onPrimaryVariant,
                    style = ThemeHeronic.typography.bodyLarge
                )
//                CircularProgressIndicator(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(16.dp)
//                )
            }
        }
    }
}