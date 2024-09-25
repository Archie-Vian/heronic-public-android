package ru.axas.heronic.screens.filters_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import ru.axas.heronic.base.compose_items.TopPanelBackWithReset
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.local.regionsList
import ru.axas.heronic.screens.main_home.MainHomeScreenViewModel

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
        val model = hiltViewModelApp<FiltersScreenViewModel>(navController, entry )

        FiltersScreenContent(
            onClickBack = model::goBackStack
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FiltersScreenContent(
    matchCounter: Int = 10,
    onClickBack: () -> Unit = {}
){

    val imeHelp = LocalFocusManager.current

    var region by rememberState {TextFieldValue()}
    var dateStart by rememberState<Long?> { null }
    var dateEnd by rememberState<Long?> { null }
    var timeStart by rememberState<Long?> { null }
    var timeEnd by rememberState<Long?> { null }
    var priceFrom by rememberState {TextFieldValue()}
    var priceTo by rememberState {TextFieldValue()}
    var isOpenMeetings by rememberState { false }
    var isExamMeetings by rememberState { false }
    var valuesList = remember{ mutableStateListOf(TextFieldValue("sadq"),TextFieldValue("1234")) }

//    var tempValue by rememberState {TextFieldValue()}
//
//    var showValueDialog by rememberState {false}

    fun allClear(){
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .background(ThemeHeronic.colors.primary)
                .verticalScroll(
                    rememberScrollState()
                )
        ){
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ){
                Text(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding), vertical = dimensionResource(R.dimen.small_def_padding)),
                    text = stringResource(R.string.text_filters_params),
                    color = ThemeHeronic.colors.onPrimary,
                    style = ThemeHeronic.typography.titleMedium
                )

                /*Регионы*/
                TextDropMenu(
                    items = regionsList,
                    fieldHolder = { item, expanded ->
                        OutlinedTextFieldApp(
                            modifier = Modifier
                                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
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
                    checkItem = {region = TextFieldValue(it ?: "")},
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
                ) {
                    ItemForeInterData(
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_start_date),
                        dataB = dateStart,
                        interDataB = {dateStart = it}
                    )

                    ItemForeInterData(
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_date),
                        dataB = dateEnd,
                        interDataB = {dateEnd = it}
                    )
                }

                /*Время начала и конца*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                ) {
                    ItemForeInterTime(
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_start_time),
                        timeB = timeStart,
                        interTimeB = {timeStart = it}
                    )

                    ItemForeInterTime(
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        textPlaceholder = stringResource(R.string.holder_filters_end_time),
                        timeB = timeEnd,
                        interTimeB = {timeEnd = it}
                    )
                }

                /*Цена*/
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        value = priceFrom,
                        onValueChange = {priceFrom = it},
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
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.small_def_padding))
                            .weight(1f),
                        value = priceTo,
                        onValueChange = {priceTo = it},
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
                    onSwitch = {isOpenMeetings = it},
                    text = stringResource(R.string.text_filters_open),
                    style =ThemeHeronic.typography.bodyLarge
                )

                /*Встречи с проверкой*/
                SwitchRow(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    isCheck = isExamMeetings,
                    onSwitch = {isExamMeetings = it},
                    text = stringResource(R.string.text_filters_examination),
                    style =ThemeHeronic.typography.bodyLarge
                )

                /*Ценности*/
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.default_padding),
                            vertical = dimensionResource(R.dimen.small_def_padding)
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.text_filters_values),
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.titleMedium
                    )

                    if (!valuesList.isNullOrEmpty()){
                        valuesList.forEach { it ->
                            var value = it
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = dimensionResource(R.dimen.small_def_padding)
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                OutlinedTextFieldApp(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    value = value,
                                    onValueChange = {currentValue ->
                                        val index = valuesList.indexOf(value)
                                        if (index in (0..<valuesList.size)){
                                            valuesList[index] = currentValue
                                        }
                                                    },
                                    isEnabledBorder = false,
                                    minLinesForeHeight = 2,
                                    textColor = ThemeHeronic.colors.onPrimaryVariant,
                                    trailingIcon ={
                                        Icon(
                                            modifier = Modifier
                                                .size(dimensionResource(R.dimen.trailing_cross_size))
                                                .clickableRipple {
                                                    valuesList.remove(value)
                                                },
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
                        .clickableRipple {
                             valuesList.add( TextFieldValue())
                        }
                    ,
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

            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_filters_apply, matchCounter),
                onClick = { /*TODO*/ },
                backgroundColor = ThemeHeronic.colors.secondary
            )
        }

//        if (showValueDialog){
//           Dialog(
//               properties = DialogProperties(
//                   dismissOnBackPress = true,
//                   dismissOnClickOutside = true
//               ),
//               onDismissRequest = {
//                   showValueDialog = false
//                   tempValue = TextFieldValue()
//               }
//           ) {
//               Column(
//                   modifier = Modifier
//                       .padding(horizontal = dimensionResource(R.dimen.default_padding))
//               ) {
//                   InputTextField(
//                       modifier = Modifier
//                           .fillMaxWidth(.6f)
//                           .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
//                       value = tempValue,
//                       onValueChange = {tempValue = it},
//                       onClickNext = {
//                           imeHelp.clearFocus()
//                       }
//                   )
//                   ButtonApp(
//                       modifier = Modifier
//                           .fillMaxWidth(.6f)
//                           .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
//                       text = stringResource(R.string.button_add),
//                       onClick = {
//                           valuesList = valuesList?.plusElement(tempValue.text)
//                           showValueDialog = false
//                           tempValue = TextFieldValue()
//                       }
//                   )
//               }
//           }
//        }

        TopPanelBackWithReset(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            titleText = stringResource(R.string.text_filters_title),
            onClickBack = onClickBack,
            onClickReset = { allClear() }
        )

    }
}


