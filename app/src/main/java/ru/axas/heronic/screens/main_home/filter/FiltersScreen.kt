package ru.axas.heronic.screens.main_home.filter

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.ItemForeInterData
import ru.axas.heronic.base.compose_items.ItemForeInterTime
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TextDropMenu
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.TopPanelBackWithReset
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.ui.theme.ThemeHeronic

//@Deprecated("")
//private class FiltersScreen(
//    private val navBuilder: NavGraphBuilder,
//    private val navController: NavHostController
//) {
//    companion object {
//        private val keyName = object {}::class.getQualifiedName + "/"
//        val route = keyName.setNameNavArguments()
//        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
//    }
//
//    fun addRoute() = navBuilder.composable(route = route) { entry ->
//        val viewModel = hiltViewModelApp<FiltersScreenViewModel>(navController, entry)
//        val viewState by viewModel.viewState.collectAsState()
//
//        FiltersScreenContent(
//            viewModel = viewModel,
//            viewState = viewState
//        )
//    }
//}

@Composable
fun FiltersScreenContent(
    viewModel: FiltersScreenViewModel,
    onBackClick: () -> Unit
) {
    val viewState by viewModel.viewState.collectAsState()

    when (viewState.contentState) {
        FiltersContentState.FILTERS -> {
            FiltersScreenLocal(
                viewModel = viewModel,
                viewState = viewState,
                onBackClick = onBackClick
            )
        }

        FiltersContentState.SENSES -> {
            SensesScreen(
                viewModel = viewModel,
                viewState = viewState
            )
        }
    }
}

@Composable
private fun FiltersScreenLocal(
    viewModel: FiltersScreenViewModel,
    viewState: FiltersScreenState,
    onBackClick: () -> Unit
) {
    val imeHelp = LocalFocusManager.current

    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBackWithReset(
                modifier = Modifier.padding(horizontal = 16.dp),
                titleText = R.string.filters_screen_title.asString(),
                onBackClick = onBackClick,
                onResetClick = viewModel::clearScreenState
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                text = R.string.filters_screen_apply.asString(),
                onClick = onBackClick,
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
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    modifier = Modifier
                        .padding(
                            horizontal = dimensionResource(R.dimen.default_padding),
                            vertical = dimensionResource(R.dimen.small_def_padding)
                        ),
                    text = R.string.filters_screen_parameters.asString(),
                    color = ThemeHeronic.colors.textPrimary,
                    style = ThemeHeronic.typography.titleMedium
                )

                // Регионы
                TextDropMenu(
                    items = viewState.regions.map { it.name },
                    fieldHolder = { _, _ ->
                        OutlinedTextFieldApp(
                            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                            value = viewState.currentRegion,
                            onValueChange = {},
                            readOnly = true,
                            minLinesForeHeight = 1,
                            maxLines = 1,
                            placeholder = {
                                Text(
                                    text = R.string.filters_screen_region.asString(),
                                    color = ThemeHeronic.colors.textSecondary,
                                    style = ThemeHeronic.typography.bodyLarge
                                )
                            },
                            containerColor = ThemeHeronic.colors.backgroundSecondary,
                            isPlaceholderCollapse = false,
                            singleLine = true,
                            shape = ThemeHeronic.shape.smallAll,
                            textStyle = ThemeHeronic.typography.bodyLarge,
                            borderColor = ThemeHeronic.colors.backgroundSecondary,
                            noActiveBorderColor = ThemeHeronic.colors.backgroundSecondary.copy(0f),
                            sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
                        )
                    },
                    checkItem = viewModel::updateCurrentRegion,
                    itemDropMenu = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start,
                            softWrap = false,
                            style = ThemeHeronic.typography.bodyLarge,
                            color = ThemeHeronic.colors.textPrimary,
                            text = it
                        )
                    },
                    backgroundColor = ThemeHeronic.colors.backgroundTertiary
                )

                // Даты начала и конца
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemForeInterData(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = R.string.filters_screen_start_date.asString(),
                        dataB = viewState.startDate,
                        interDataB = viewModel::updateStartDate,
                        backgroundColor = ThemeHeronic.colors.backgroundSecondary
                    )

                    ItemForeInterData(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = R.string.filters_screen_end_date.asString(),
                        dataB = viewState.endDate,
                        interDataB = viewModel::updateEndDate,
                        backgroundColor = ThemeHeronic.colors.backgroundSecondary
                    )
                }

                // Время начала и конца
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemForeInterTime(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = R.string.filters_screen_start_time.asString(),
                        timeB = viewState.startTime,
                        interTimeB = viewModel::updateStartTime,
                        backgroundColor = ThemeHeronic.colors.backgroundSecondary
                    )

                    ItemForeInterTime(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = R.string.filters_screen_end_time.asString(),
                        timeB = viewState.endTime,
                        interTimeB = viewModel::updateEndTime,
                        backgroundColor = ThemeHeronic.colors.backgroundSecondary
                    )
                }

                // Взнос
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.weight(1f),
                        containerColor = ThemeHeronic.colors.backgroundSecondary,
                        value = viewState.startPrice,
                        onValueChange = viewModel::updateStartPrice,
                        placeholder = {
                            Text(
                                text = R.string.filters_screen_start_fee.asString(),
                                color = ThemeHeronic.colors.textSecondary
                            )
                        },
                        minLinesForeHeight = 1,
                        maxLines = 1,
                        isPlaceholderCollapse = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(onSend = {
                            imeHelp.clearFocus()
                        }),
                        isEnabledBorder = false
                    )

                    OutlinedTextFieldApp(
                        modifier = Modifier.weight(1f),
                        containerColor = ThemeHeronic.colors.backgroundSecondary,
                        value = viewState.endPrice,
                        onValueChange = viewModel::updateEndPrice,
                        placeholder = {
                            Text(
                                text = R.string.filters_screen_end_fee.asString(),
                                color = ThemeHeronic.colors.textSecondary
                            )
                        },
                        minLinesForeHeight = 1,
                        maxLines = 1,
                        isPlaceholderCollapse = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(onSend = {
                            imeHelp.clearFocus()
                        }),
                        isEnabledBorder = false
                    )
                }

                // Открытые встречи
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(
                            top = dimensionResource(R.dimen.default_padding),
                            bottom = dimensionResource(R.dimen.small_def_padding)
                        ),
                    isCheck = viewState.isMeetingsOpen,
                    onSwitch = viewModel::updateIsMeetingOpen,
                    text = R.string.filters_screen_open_meetings.asString(),
                    style = ThemeHeronic.typography.bodyLarge
                )

                // Встречи с проверкой
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    isCheck = viewState.isMeetingsCheck,
                    onSwitch = viewModel::updateIsMeetingCheck,
                    text = R.string.filters_screen_meetings_with_check.asString(),
                    style = ThemeHeronic.typography.bodyLarge
                )

                // Ценности
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.default_padding),
                            vertical = dimensionResource(R.dimen.small_def_padding)
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = R.string.filters_screen_senses.asString(),
                        color = ThemeHeronic.colors.textPrimary,
                        style = ThemeHeronic.typography.titleMedium
                    )

                    val senses by rememberUpdatedState(viewState.senses.filter { it.selected })

                    if (senses.isNotEmpty()) {
                        senses.forEach { sense ->
                            OutlinedTextFieldApp(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = ThemeHeronic.colors.backgroundSecondary,
                                value = TextFieldValue(sense.name),
                                onValueChange = {},
                                isEnabledBorder = false,
                                minLinesForeHeight = 2,
                                textColor = ThemeHeronic.colors.textPrimary,
                                trailingIcon = {
                                    Icon(
                                        modifier = Modifier
                                            .background(
                                                color = ThemeHeronic.colors.deleteIconBackground,
                                                shape = CircleShape
                                            )
                                            .clip(CircleShape)
                                            .clickableRipple { viewModel.selectSense(sense.code) }
                                            .padding(8.dp)
                                            .size(16.dp),
                                        painter = painterResource(R.drawable.ic_cross),
                                        contentDescription = "",
                                        tint = ThemeHeronic.colors.deleteIconTint
                                    )
                                },
                            )
                        }
                    } else {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.default_padding)),
                            text = R.string.filters_screen_empty_senses.asString(),
                            textAlign = TextAlign.Center,
                            color = ThemeHeronic.colors.textSecondary,
                            style = ThemeHeronic.typography.bodyLarge
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickableRipple(viewModel::nextState)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.values_cross_size))
                                .rotate(45f),
                            painter = painterResource(R.drawable.ic_cross),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )

                        Text(
                            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                            text = R.string.filters_screen_add_sense.asString(),
                            color = ThemeHeronic.colors.pink100,
                            style = ThemeHeronic.typography.button
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SensesScreen(
    viewModel: FiltersScreenViewModel,
    viewState: FiltersScreenState
) {
    val senses by rememberUpdatedState(viewState.senses)

    BackHandler(onBack = viewModel::prevState)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = R.string.filters_screen_senses.asString(),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = viewModel::prevState
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = R.string.filters_screen_save.asString(),
                onClick = viewModel::prevState,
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
                value = viewState.searchSenseValue,
                onValueChange = viewModel::updateSearchSenseValue,
                placeholder = R.string.filters_screen_search_senses.asString(),
                textStyle = ThemeHeronic.typography.bodyLarge,
                textColor = ThemeHeronic.colors.textPrimary,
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
            if (senses.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    senses.forEach { sense ->
                        Text(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (sense.selected) ThemeHeronic.colors.pink100
                                    else ThemeHeronic.colors.pink20
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clickableNoRipple { viewModel.selectSense(sense.code) },
                            text = sense.name,
                            color = if (sense.selected) ThemeHeronic.colors.onPink100
                            else ThemeHeronic.colors.onPink20
                        )
                    }
                }
            } else {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = R.string.filters_screen_senses_not_found.asString(),
                    textAlign = TextAlign.Center,
                    color = ThemeHeronic.colors.textSecondary,
                    style = ThemeHeronic.typography.bodyLarge
                )
            }
        }
    }
}