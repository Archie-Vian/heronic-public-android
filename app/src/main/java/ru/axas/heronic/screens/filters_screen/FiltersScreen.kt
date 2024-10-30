package ru.axas.heronic.screens.filters_screen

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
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
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class FiltersScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<FiltersScreenViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

//        Box(
//            modifier = Modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            CircularProgressIndicator()
//        }

        FiltersScreenContent(
            viewModel = viewModel,
            viewState = viewState
        )

        LaunchedEffect(key1 = Unit) {
            viewModel.getRegions()
        }
    }
}

@Composable
private fun FiltersScreenContent(
    viewModel: FiltersScreenViewModel,
    viewState: FiltersScreenState,
) {
    when (viewState.contentState) {
        FiltersContentState.FILTERS -> {
            FiltersScreenLocal(
                viewModel = viewModel,
                viewState = viewState,
            )
        }

        FiltersContentState.SENSES -> {
            SensesScreen(
                viewModel = viewModel,
                viewState = viewState,
//                senses = viewState.senseTags,
//                onSenseDelete = viewModel::selectSenseTag,
//                onBackClick = viewModel::prevState,
//                onSaveClick = viewModel::prevState,
//                searchSense = viewState.searchSenseTagValue,
//                onSearchSenseChange = viewModel::updateSearchValue
            )
        }
    }
}

@Composable
private fun FiltersScreenLocal(
    viewModel: FiltersScreenViewModel,
    viewState: FiltersScreenState,
) {
    val imeHelp = LocalFocusManager.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBackWithReset(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                titleText = stringResource(R.string.text_filters_title),
                onBackClick = viewModel::goBackStack,
                onResetClick = viewModel::clearScreenState
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = "Применить",
                onClick = { /*TODO*/ },
                backgroundColor = ThemeHeronic.colors.secondary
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
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    modifier = Modifier
                        .padding(
                            horizontal = dimensionResource(R.dimen.default_padding),
                            vertical = dimensionResource(R.dimen.small_def_padding)
                        ),
                    text = stringResource(R.string.text_filters_params),
                    color = ThemeHeronic.colors.onPrimary,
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
                                    text = stringResource(R.string.holder_filters_region),
                                    color = ThemeHeronic.colors.onPrimary.copy(alpha = .4f),
                                    style = ThemeHeronic.typography.bodyLarge
                                )
                            },
                            containerColor = ThemeHeronic.colors.primary,
                            isPlaceholderCollapse = false,
                            singleLine = true,
                            shape = ThemeHeronic.shape.smallAll,
                            textStyle = ThemeHeronic.typography.bodyLarge,
                            borderColor = ThemeHeronic.colors.primary,
                            noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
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
                            color = ThemeHeronic.colors.onPrimary,
                            text = it
                        )
                    }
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
                        textPlaceholder = stringResource(R.string.holder_filters_start_date),
                        dataB = viewState.startDate,
                        interDataB = viewModel::updateStartDate
                    )

                    ItemForeInterData(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_date),
                        dataB = viewState.endDate,
                        interDataB = viewModel::updateEndDate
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
                        textPlaceholder = stringResource(R.string.holder_filters_start_time),
                        timeB = viewState.startTime,
                        interTimeB = viewModel::updateStartTime
                    )

                    ItemForeInterTime(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_time),
                        timeB = viewState.endTime,
                        interTimeB = viewModel::updateEndTime
                    )
                }

                // Цена
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.weight(1f),
                        containerColor = ThemeHeronic.colors.primary,
                        value = viewState.startPrice,
                        onValueChange = viewModel::updateStartPrice,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.holder_filters_payment_from),
                                color = ThemeHeronic.colors.onPrimary.copy(.4f)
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
                        containerColor = ThemeHeronic.colors.primary,
                        value = viewState.endPrice,
                        onValueChange = viewModel::updateEndPrice,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.holder_filters_payment_to),
                                color = ThemeHeronic.colors.onPrimary.copy(.4f)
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
                    text = stringResource(R.string.text_filters_open),
                    style = ThemeHeronic.typography.bodyLarge
                )

                // Встречи с проверкой
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    isCheck = viewState.isMeetingsCheck,
                    onSwitch = viewModel::updateIsMeetingCheck,
                    text = stringResource(R.string.text_filters_examination),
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
                        text = stringResource(R.string.text_filters_values),
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.titleMedium
                    )

                    val senses by rememberUpdatedState(viewState.senses.filter { it.selected })

                    if (senses.isNotEmpty()) {
                        senses.forEach { sense ->
                            OutlinedTextFieldApp(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = ThemeHeronic.colors.primary,
                                value = TextFieldValue(sense.name),
                                onValueChange = {},
                                isEnabledBorder = false,
                                minLinesForeHeight = 2,
                                textColor = ThemeHeronic.colors.onPrimary,
                                trailingIcon = {
                                    Icon(
                                        modifier = Modifier
                                            .background(
                                                color = ThemeHeronic.colors.topBarIconBackground,
                                                shape = CircleShape
                                            )
                                            .clip(CircleShape)
                                            .clickableRipple { viewModel.selectSense(sense.code) }
                                            .padding(8.dp)
                                            .size(16.dp),
                                        painter = painterResource(R.drawable.ic_cross),
                                        contentDescription = "",
                                        tint = ThemeHeronic.colors.onPrimaryVariant
                                    )
                                },
                            )
                        }
                    } else {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.default_padding)),
                            text = stringResource(R.string.text_empty_values),
                            textAlign = TextAlign.Center,
                            color = ThemeHeronic.colors.onPrimaryVariant,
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
                            tint = ThemeHeronic.colors.secondary
                        )

                        Text(
                            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                            text = stringResource(R.string.button_add_value),
                            color = ThemeHeronic.colors.secondary,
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
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_senses),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = viewModel::prevState
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = viewModel::prevState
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
                value = viewState.searchSenseValue,
                onValueChange = viewModel::updateSearchSenseValue,
                placeholder = "Поиск",
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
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
                                .background(if (sense.selected) ThemeHeronic.colors.secondary else ThemeHeronic.colors.secondaryVariant)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clickableNoRipple { viewModel.selectSense(sense.code) },
                            text = sense.name,
                            color = if (sense.selected) ThemeHeronic.colors.primary else ThemeHeronic.colors.primaryVariant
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
            }
        }
    }
}