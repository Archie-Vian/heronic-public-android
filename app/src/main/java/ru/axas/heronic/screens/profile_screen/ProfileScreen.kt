package ru.axas.heronic.screens.profile_screen

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalContext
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
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.DropMenuProfileMy
import ru.axas.heronic.base.compose_items.DropMenuProfileNotMy
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.sendArgs
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.UserSenseTag
import ru.axas.heronic.models.local.ActivitiesType
import ru.axas.heronic.screens.main_home.maps.MeetingShortInfo
import ru.axas.heronic.ui.theme.ThemeHeronic
import java.io.ByteArrayOutputStream
import kotlin.math.max

class ProfileScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController,
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        private const val userIdName = "userId"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?, userId: String) {
            val routeArg = "$keyName?${sendArgs(userIdName, userId)}"
            host?.navigate(routeArg)
        }
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<ProfileScreenViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        when (val state = viewState) {
            ProfileScreenState.Init -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ProfileScreenState.Success -> {
                val user = state.userData
                ProfileContent(
                    onBackClick = viewModel::goBackStack,
                    onProfileEdit = viewModel::goToEditProfile,
                    onSettings = viewModel::goToSettings,
                    onNotification = viewModel::goToNotification,
                    status = user.status,
                    saveNewStatus = viewModel::newStatus,
                    nickname = user.username,
                    fullName = "${user.lastname} ${user.firstname} ${user.middlename}",
                    senseTags = user.senseTags,
                    meetings = user.meetings ?: emptyList(),
                )
            }
        }

        LaunchedEffect(key1 = Unit) {
            viewModel.getUserData(entry.arguments?.getString(userIdName) ?: "")
        }
    }
}

//private fun bitmapToBase64(filePath: String): String {
//    val bitmap = BitmapFactory.decodeFile(filePath)
//    val byteOutputStream = ByteArrayOutputStream()
//    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteOutputStream)
//    val byteArray = byteOutputStream.toByteArray()
//    return Base64.encodeToString(byteArray, Base64.DEFAULT)
//}

@Composable
private fun ProfileContent(
    isMy: Boolean = true,
    onBackClick: () -> Unit,
    avatarUrl: String? = null,
    nickname: String,
    fullName: String,
    status: String,
    senseTags: List<UserSenseTag>,
    meetings: List<Meeting>,
    onProfileEdit: () -> Unit,
    onSettings: () -> Unit,
    onNotification: () -> Unit,
    saveNewStatus: (String) -> Unit
) {
    var selectedActivityType by rememberState { ActivitiesType.CHOSEN }

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(avatarUrl ?: R.drawable.ic_avatar)
            .crossfade(true)
            .build()
    )

    var isExpandDropMenu by remember { mutableStateOf(false) }

    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            val iconId = if (isMy) R.drawable.ic_horiz else R.drawable.ic_plus

            val drawIconButton = @Composable {
                FilledTonalIconButton(
                    modifier = Modifier.size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = ThemeHeronic.colors.secondary,
                        contentColor = ThemeHeronic.colors.primary
                    ),
                    onClick = { isExpandDropMenu = !isExpandDropMenu }
                ) {
                    Icon(
                        modifier = Modifier.size(dimensionResource(R.dimen.profile_plus_size)),
                        painter = painterResource(iconId),
                        contentDescription = ""
                    )
                }
            }

            if (isMy) {
                CommonTopBar(
                    rightContent = {
                        DropMenuProfileMy(
                            modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
                            expanded = isExpandDropMenu,
                            onDismiss = { isExpandDropMenu = false },
                            onNotification = onNotification,
                            onProfileEdit = onProfileEdit,
                            onTracked = { /*TODO*/ },
                            onStatusEdit = { showBottomSheet = true },
                            onSettings = onSettings,
                            onShare = { /*TODO*/ },
                            content = { drawIconButton() }
                        )
                    }
                )
            } else {
                CommonTopBar(
                    leftContent = {
                        Icon(
                            modifier = Modifier
                                .clip(shape = CircleShape)
                                .background(color = ThemeHeronic.colors.secondary)
                                .clickableRipple(onClick = onBackClick)
                                .padding(8.dp),
                            painter = painterResource(iconId),
                            contentDescription = "Left icon click",
                            tint = ThemeHeronic.colors.onPrimary
                        )
                    },
                    rightContent = {
                        DropMenuProfileNotMy(
                            modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
                            expanded = isExpandDropMenu,
                            onDismiss = { isExpandDropMenu = false },
                            onTrack = {/*TODO*/ },
                            onAdd = {/*TODO*/ },
                            content = { drawIconButton() }
                        )
                    }
                )
            }
//            TopPanelWithDrop(
//                onBackClick = onBackClick,
//                content = {
//                    if (isMy) {
//                        DropMenuProfileMy(
//                            modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
//                            expanded = isExpandDropMenu,
//                            onDismiss = { isExpandDropMenu = false },
//                            onNotification = onNotification,
//                            onProfileEdit = onProfileEdit,
//                            onTracked = { /*TODO*/ },
//                            onStatusEdit = { showBottomSheet = true },
//                            onSettings = onSettings,
//                            onShare = { /*TODO*/ },
//                            content = { drawIconButton() }
//                        )
//                    } else {
//                        DropMenuProfileNotMy(
//                            modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
//                            expanded = isExpandDropMenu,
//                            onDismiss = { isExpandDropMenu = false },
//                            onTrack = {/*TODO*/ },
//                            onAdd = {/*TODO*/ },
//                            content = { drawIconButton() }
//                        )
//                    }
//                }
//            )
        },
        bottomBar = {
            BottomSheet(
                show = showBottomSheet,
                onDismiss = { showBottomSheet = false },
                saveNewStatus = saveNewStatus,
                currentStatus = status
            )
        }
    ) { innerPadding ->
        var isValuesExpanded by remember { mutableStateOf(true) }
        LazyColumn(
            modifier = Modifier
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            avatarSection(avatarPainter = avatarPainter)
            infoSection(
                nickname = nickname,
                fullName = fullName,
                status = status
            )
            sensesSection(
                senses = senseTags,
                isSensesExpanded = isValuesExpanded,
                onButtonClick = { isValuesExpanded = !isValuesExpanded },
            )
            activitySection(
                selectedActivityType = selectedActivityType,
                isMy = isMy,
                onTabSelect = { selectedActivityType = it },
                meetings = meetings
            )
        }
    }
}

private fun LazyListScope.avatarSection(avatarPainter: Painter) {
    item {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.profile_avatar_size))
                .clip(CircleShape)
                .background(color = ThemeHeronic.colors.secondary.copy(alpha = .15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .paint(
                        painter = avatarPainter,
                        sizeToIntrinsics = true,
                        alignment = Alignment.Center,
                        contentScale = ContentScale.Crop,
                    )
            )
        }
    }
}

private fun LazyListScope.infoSection(
    nickname: String,
    fullName: String,
    status: String
) {
    item {
        Column(
            modifier = Modifier
                .padding(vertical = dimensionResource(R.dimen.default_padding))
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                text = "@$nickname",
                color = ThemeHeronic.colors.secondary,
                style = ThemeHeronic.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = fullName,
                color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                style = ThemeHeronic.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                text = status,
                color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                style = ThemeHeronic.typography.titleSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//fun StockFlowRow(
//    isSensesExpanded: Boolean,
//    content: @Composable () -> Unit
//) {
//    FlowRow(
//        modifier = Modifier
//            .padding(vertical = dimensionResource(R.dimen.default_padding))
//            .fillMaxWidth()
//            .animateContentSize(),
//        verticalArrangement = Arrangement.spacedBy(4.dp),
//        horizontalArrangement = Arrangement.spacedBy(4.dp),
//        maxLines = if (isSensesExpanded) Int.MAX_VALUE else 1
//    ) {
//        content()
//    }
//}

@Composable
fun AnimateExpandableFlowRow(
    isSensesExpanded: Boolean,
    content: @Composable () -> Unit
) {
    var firstRowHeight by remember { mutableStateOf(0) }
    var totalHeight by remember { mutableStateOf(0) }

    Layout(
        modifier = Modifier
            .padding(vertical = dimensionResource(R.dimen.default_padding))
            .animateContentSize(),
        content = { content() },
    ) { measurables, constraints ->

        val rowSpacing = 4.dp.roundToPx() // Отступ между строками
        val itemSpacing = 4.dp.roundToPx() // Отступ между элементами

        var rowWidth = 0
        var rowHeight = 0
        var totalHeightTmp = 0
        var firstRowHeightTmp = 0
        var currentRowHeight = 0
        val placeables = mutableListOf<Placeable>()
        val rowHeights = mutableListOf<Int>()

        measurables.forEach { measurable ->
            // Измеряем каждый элемент
            val placeable = measurable.measure(constraints)
            val itemWidth = placeable.width
            val itemHeight = placeable.height

            // Если текущий элемент не помещается в строке, переносим на следующую строку
            if (rowWidth + itemWidth > constraints.maxWidth) {
                // Завершаем текущую строку
                totalHeightTmp += rowHeight + rowSpacing
                rowHeights.add(rowHeight)

                // Если это первая строка, запоминаем её высоту
                if (firstRowHeightTmp == 0) {
                    firstRowHeightTmp = rowHeight
                }

                // Начинаем новую строку
                rowWidth = 0
                rowHeight = 0
            }

            // Добавляем ширину текущего элемента к ширине строки
            rowWidth += itemWidth + itemSpacing
            // Обновляем высоту текущей строки
            rowHeight = max(rowHeight, itemHeight)

            // Добавляем элемент в список для размещения
            placeables.add(placeable)
        }

        // Завершаем последнюю строку
        totalHeightTmp += rowHeight
        rowHeights.add(rowHeight)

        // Сохраняем высоты
        totalHeight = totalHeightTmp
        firstRowHeight = firstRowHeightTmp

        layout(
            constraints.maxWidth,
            if (isSensesExpanded) totalHeightTmp else firstRowHeightTmp
        ) {
            var xPosition = 0
            var yPosition = 0

            rowHeight = 0

            // Размещаем каждый элемент на экране
            placeables.forEachIndexed { index, placeable ->
                if (xPosition + placeable.width > constraints.maxWidth) {
                    // Если элемент не помещается, переносим его на новую строку
                    xPosition = 0
                    yPosition += rowHeights.removeFirst() + rowSpacing
                }

                // Размещаем элемент
                placeable.placeRelative(x = xPosition, y = yPosition)
                // Обновляем позицию для следующего элемента
                xPosition += placeable.width + itemSpacing
            }
        }
    }
}

private fun LazyListScope.sensesSection(
    senses: List<UserSenseTag>,
    isSensesExpanded: Boolean,
    onButtonClick: () -> Unit,
) {
    item {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.text_filters_values),
            style = ThemeHeronic.typography.titleMedium
        )
    }

    if (senses.isNotEmpty()) {
        item {
            AnimateExpandableFlowRow(isSensesExpanded = isSensesExpanded) {
                senses.forEachIndexed { index, sense ->
                    Text(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeHeronic.colors.secondary)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        text = sense.name,
                        color = ThemeHeronic.colors.primary
                    )
                }
            }
        }

        if (!isSensesExpanded) {
            item {
                Text(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .clickableNoRipple(onClick = onButtonClick),
                    text = stringResource(R.string.button_profile_see_all),
                    color = ThemeHeronic.colors.secondary.copy(alpha = .5f),
                    style = ThemeHeronic.typography.button
                )
            }
        } else {
            item {
                Text(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .clickableNoRipple(onClick = onButtonClick),
                    text = stringResource(R.string.button_profile_hide),
                    color = ThemeHeronic.colors.secondary.copy(alpha = .5f),
                    style = ThemeHeronic.typography.button
                )
            }
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                text = stringResource(R.string.text_profile_empty_values),
                textAlign = TextAlign.Center,
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyLarge
            )
        }
    }
}

private fun LazyListScope.activitySection(
    selectedActivityType: ActivitiesType,
    isMy: Boolean,
    onTabSelect: (ActivitiesType) -> Unit,
    meetings: List<Meeting>
) {
    item {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_profile_activity),
            color = ThemeHeronic.colors.onPrimary,
            style = ThemeHeronic.typography.titleMedium
        )
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = ThemeHeronic.colors.profileTabsBackground,
                    shape = RoundedCornerShape(8.dp)
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            @Composable
            fun RowTab(
                @StringRes textResId: Int,
                type: ActivitiesType,
            ) {
                val getBackgroundColor =
                    @Composable { expected: ActivitiesType, actual: ActivitiesType ->
                        if (expected == actual) ThemeHeronic.colors.primary else ThemeHeronic.colors.profileTabsBackground
                    }
                val getContentColor =
                    @Composable { expected: ActivitiesType, actual: ActivitiesType ->
                        if (expected == actual) ThemeHeronic.colors.secondary else ThemeHeronic.colors.onPrimaryVariant
                    }

                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .clip(ThemeHeronic.shape.smallAll)
                        .background(getBackgroundColor(selectedActivityType, type))
                        .clickableNoRipple {
                            onTabSelect(type)
                        }
                        .padding(vertical = 8.dp)
                        .weight(1f)
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(textResId),
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        style = ThemeHeronic.typography.bodyLarge,
                        color = getContentColor(selectedActivityType, type)
                    )
                }
            }

            RowTab(
                textResId = R.string.button_profile_activity_chosen,
                type = ActivitiesType.CHOSEN
            )

            RowTab(
                textResId = R.string.button_profile_activity_recent,
                type = ActivitiesType.RECENT
            )

            if (isMy) {
                RowTab(
                    textResId = R.string.button_profile_activity_my,
                    type = ActivitiesType.MY
                )
            }
        }
    }

    when (selectedActivityType) {
        ActivitiesType.CHOSEN, ActivitiesType.RECENT -> {
            item {
                Text(
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    text = stringResource(R.string.text_profile_empty_activity),
                    textAlign = TextAlign.Center,
                    color = ThemeHeronic.colors.onPrimaryVariant,
                    style = ThemeHeronic.typography.bodyLarge
                )
            }
        }

        ActivitiesType.MY -> {
            if (meetings.isNotEmpty()) {
                items(meetings, key = { item -> item.id!! }) { meeting ->
                    MeetingShortInfo(
                        modifier = Modifier
                            .padding(vertical = dimensionResource(R.dimen.small_def_padding))
                            .shadow(
                                elevation = 3.dp,
                                shape = ThemeHeronic.shape.mediumAll
                            ),
                        meeting = meeting
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                        text = stringResource(R.string.text_profile_empty_activity),
                        textAlign = TextAlign.Center,
                        color = ThemeHeronic.colors.onPrimaryVariant,
                        style = ThemeHeronic.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheet(
    modifier: Modifier = Modifier,
    currentStatus: String,
    show: Boolean,
    onDismiss: () -> Unit,
    saveNewStatus: (String) -> Unit
) {
    if (!show) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newStatus by remember { mutableStateOf(TextFieldValue(currentStatus)) }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ThemeHeronic.colors.primary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .background(ThemeHeronic.colors.primary),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.text_profile_status_edit_tittle),
                    style = ThemeHeronic.typography.titleLarge,
                    textAlign = TextAlign.Center
                )

                Icon(
                    modifier = Modifier
                        .clickable {
                            onDismiss()
                            newStatus = TextFieldValue()
                        },
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = ThemeHeronic.colors.onPrimary
                )
            }

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                value = newStatus,
                isEnabledBorder = false,
                onValueChange = { newStatus = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                containerColor = ThemeHeronic.colors.primary,
                isPlaceholderCollapse = false,
                placeholder = {
                    Text(
                        text = stringResource(R.string.holder_inter_text),
                        color = ThemeHeronic.colors.onPrimaryVariant
                    )
                },
                trailingIcon = {
                    if (newStatus.text.isNotBlank()) Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .size(dimensionResource(R.dimen.icon_standard_size))
                            .paint(
                                painter = rememberVectorPainter(Icons.Filled.Clear),
                                colorFilter = ColorFilter.tint(ThemeHeronic.colors.onPrimaryVariant)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = { newStatus = TextFieldValue() }
                            )
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions.Default
            )

            ButtonApp(
                text = stringResource(R.string.button_ready),
                onClick = {
                    saveNewStatus(newStatus.text)
                    onDismiss()
                },
                contentColor = ThemeHeronic.colors.primary,
                backgroundColor = ThemeHeronic.colors.secondary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )
        }
    }
}