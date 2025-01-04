package ru.axas.heronic.screens.meeting.create.content

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.screens.common.sense.EmptySenseListPlaceholder
import ru.axas.heronic.screens.common.sense.SensesFlowRow
import ru.axas.heronic.screens.meeting.create.NewMeetingScreenState
import ru.axas.heronic.screens.meeting.create.NewMeetingViewModel
import ru.axas.heronic.ui.theme.AppTheme

/*
TODO:
    Объедини с
    ru.axas.heronic.screens.main_home.filter.FiltersScreenKt.SensesScreen,
    используя общий интерфейс, камон
    В релизе этот экран существет как минимум трижды
    Текстовки для каждого клона этого иэкрана излишни
    ru.axas.heronic.screens.common.sense Ждет этот код
*/
@Composable
fun NewMeetingSensesScreen(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    onSelectSenseTag: (code: String) -> Unit
) {
    BackHandler(onBack = viewModel::prevState)
    val senseTags by rememberUpdatedState(viewState.senseTags)
    val isAddMode =
        viewState.searchSenseTagValue.text.isNotEmpty() && viewState.isSensesSearchResultEmpty
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = R.string.new_meeting_screen_senses.asString(),
                textStyle = AppTheme.typography.titleSmall,
                onBackClick = viewModel::prevState
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = if (isAddMode)
                    R.string.new_meeting_screen_create_sense.asString()
                else
                    R.string.new_meeting_screen_save.asString(),
                onClick = {
                    if (isAddMode)
                        viewModel.createSense(viewState.searchSenseTagValue.text)
                    else
                        viewModel.prevState()
                },
                backgroundColor = AppTheme.colors.pink100,
                contentColor = AppTheme.colors.onPink100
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
                value = viewState.searchSenseTagValue,
                onValueChange = viewModel::updateSearchValue,
                placeholder = R.string.common_search.asString(),
                textStyle = AppTheme.typography.bodyLarge,
                textColor = AppTheme.colors.textPrimary,
                containerColor = AppTheme.colors.backgroundSecondary,
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = AppTheme.colors.textSecondary
                    )
                }
            )
            if (viewState.isSensesSearchResultEmpty.not()) {
                SensesFlowRow(senseTags, onSelectSenseTag)
            } else {
                EmptySenseListPlaceholder()
            }
        }
    }
}