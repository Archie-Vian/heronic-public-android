package ru.axas.heronic.screens.filters_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import ru.axas.heronic.base.compose_items.ItemForeInterData
import ru.axas.heronic.base.compose_items.ItemForeInterTime
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TextDropMenu
import ru.axas.heronic.base.compose_items.TopPanelBackWithReset
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.ui.theme.ThemeHeronic

class FiltersScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()
        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote)
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val viewModel = hiltViewModelApp<FiltersScreenViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        when (val state = viewState) {
            FiltersScreenState.Init -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is FiltersScreenState.Success -> {
                FiltersScreenContent(
                    onClickBack = viewModel::goBackStack,
                    regions = state.regions
                )
            }
        }

        LaunchedEffect(key1 = viewState) { // viewState.regions
            viewModel.getRegions()
        }
    }
}

//@Preview(showBackground = true)
@Composable
private fun FiltersScreenContent(
    matchCounter: Int = 10,
    onClickBack: () -> Unit = {},
    regions: List<Region>
) {
    val imeHelp = LocalFocusManager.current

    var region by rememberState { TextFieldValue() }
    var dateStart by rememberState<Long?> { null }
    var dateEnd by rememberState<Long?> { null }
    var timeStart by rememberState<Long?> { null }
    var timeEnd by rememberState<Long?> { null }
    var priceFrom by rememberState { TextFieldValue() }
    var priceTo by rememberState { TextFieldValue() }
    var isOpenMeetings by rememberState { false }
    var isExamMeetings by rememberState { false }
    var valuesList = remember { mutableStateListOf(TextFieldValue("sadq"), TextFieldValue("1234")) }

//    var tempValue by rememberState {TextFieldValue()}
//
//    var showValueDialog by rememberState {false}

    fun allClear() {
        region = TextFieldValue()
        dateStart = null
        dateEnd = null
        timeStart = null
        timeEnd = null
        priceFrom = TextFieldValue()
        priceTo = TextFieldValue()
        isOpenMeetings = false
        isExamMeetings = false
        valuesList = mutableStateListOf<TextFieldValue>()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBackWithReset(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                titleText = stringResource(R.string.text_filters_title),
                onClickBack = onClickBack,
                onClickReset = { allClear() }
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_filters_apply, matchCounter),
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

                /*Регионы*/
                TextDropMenu(
                    items = regions.map { it.name },
                    fieldHolder = { item, expanded ->
                        OutlinedTextFieldApp(
                            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                            value = region,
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
                    checkItem = { region = TextFieldValue(it) },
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

                /*Даты начала и конца*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemForeInterData(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_start_date),
                        dataB = dateStart,
                        interDataB = { dateStart = it }
                    )

                    ItemForeInterData(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_date),
                        dataB = dateEnd,
                        interDataB = { dateEnd = it }
                    )
                }

                /*Время начала и конца*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemForeInterTime(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_start_time),
                        timeB = timeStart,
                        interTimeB = { timeStart = it }
                    )

                    ItemForeInterTime(
                        modifier = Modifier.weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_time),
                        timeB = timeEnd,
                        interTimeB = { timeEnd = it }
                    )
                }

                /*Цена*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.weight(1f),
                        containerColor = ThemeHeronic.colors.primary,
                        value = priceFrom,
                        onValueChange = { priceFrom = it },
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
                        value = priceTo,
                        onValueChange = { priceTo = it },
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

                /*Открытые встречи*/
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(
                            top = dimensionResource(R.dimen.default_padding),
                            bottom = dimensionResource(R.dimen.small_def_padding)
                        ),
                    isCheck = isOpenMeetings,
                    onSwitch = { isOpenMeetings = it },
                    text = stringResource(R.string.text_filters_open),
                    style = ThemeHeronic.typography.bodyLarge
                )

                /*Встречи с проверкой*/
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    isCheck = isExamMeetings,
                    onSwitch = { isExamMeetings = it },
                    text = stringResource(R.string.text_filters_examination),
                    style = ThemeHeronic.typography.bodyLarge
                )

                /*Ценности*/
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

                    if (valuesList.isNotEmpty()) {
                        valuesList.forEachIndexed { index, value ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedTextFieldApp(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = ThemeHeronic.colors.primary,
                                    value = value,
                                    onValueChange = { currentValue ->
                                        valuesList[index] = currentValue
                                    },
                                    isEnabledBorder = false,
                                    minLinesForeHeight = 2,
                                    textColor = ThemeHeronic.colors.onPrimaryVariant,
                                    trailingIcon = {
                                        Icon(
                                            modifier = Modifier
                                                .background(
                                                    color = ThemeHeronic.colors.arrowIconBackground,
                                                    shape = CircleShape
                                                )
                                                .clip(CircleShape)
                                                .clickableRipple {
                                                    valuesList.remove(value)
                                                }
                                                .padding(8.dp)
                                                .size(16.dp),
                                            painter = painterResource(R.drawable.ic_cross),
                                            contentDescription = "",
                                            tint = ThemeHeronic.colors.onPrimaryVariant
                                        )
                                    },
                                )
                            }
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
                }

                /*Добавить ценность.*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding))
                        .clip(RoundedCornerShape(8.dp))
                        .clickableRipple {
                            valuesList.add(TextFieldValue())
                        }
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
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                        text = stringResource(R.string.button_add_value),
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.button
                    )
                }
            }
        }
    }
}