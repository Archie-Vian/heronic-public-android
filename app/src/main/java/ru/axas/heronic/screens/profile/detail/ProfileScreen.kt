package ru.axas.heronic.screens.profile.detail

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CircleIndicatorForeground
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.DropMenuProfileMy
import ru.axas.heronic.base.compose_items.DropMenuProfileNotMy
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.hiltViewModelProfile
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.shareData
import ru.axas.heronic.base.extensions.transformToRu
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.navigation.addArgs
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.api.UserSenseTag
import ru.axas.heronic.models.local.ActivitiesType
import ru.axas.heronic.models.ui.MeetingModelUi
import ru.axas.heronic.screens.main_home.map.MeetingShortInfo
import ru.axas.heronic.ui.theme.AppTheme
import kotlin.math.max

class ProfileScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        private const val USER_ID_KEY = "userId"

        // потому что иначе вместо userId = null придет userId = {userId}
        val defaultRoute = keyName
        override val route = keyName.addArgs(USER_ID_KEY)
        fun route(host: NavHostController?, userId: String) {
            val routeArg = keyName.addArgs(USER_ID_KEY to userId)
            host?.navigate(routeArg)
        }
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val userId = entry.arguments?.getString(USER_ID_KEY)
        val isMy = userId == null

        val viewModel = hiltViewModelProfile(userId ?: "")
        val viewState by viewModel.viewState.collectAsState()

        when (val state = viewState) {
            ProfileScreenState.Init -> {
                CircleIndicatorForeground()
            }

            is ProfileScreenState.Success -> {
                ProfileContent(
                    isMy = isMy,
                    onBackClick = { viewModel.popBackStack(navController) },
                    onProfileEdit = { viewModel.goToEditProfile(navController) },
                    onSettings = { viewModel.goToSettings(navController) },
                    onNotification = { viewModel.goToNotification(navController) },
                    saveNewStatus = viewModel::updateStatus,
                    addToContacts = viewModel::addOrRemoveContact,
                    trackEvents = viewModel::watchOrNoContact,
                    user = state.userData,
                    bitmap = state.bitmap,
                    favoriteMeetings = state.favoriteMeetings,
                    recentMeetings = state.recentMeetings,
                    myMeetings = state.myMeetings,
                )
            }
        }

//        LaunchedEffect(Unit) {
//            logE("userId = $userId")
//        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileContent(
    isMy: Boolean,
    onBackClick: () -> Unit,
    onProfileEdit: () -> Unit,
    onSettings: () -> Unit,
    onNotification: () -> Unit,
    saveNewStatus: (String) -> Unit,
    addToContacts: () -> Unit,
    trackEvents: () -> Unit,
    user: UserData,
    bitmap: ImageBitmap?,
    favoriteMeetings: List<Meeting>,
    recentMeetings: List<Meeting>,
    myMeetings: List<Meeting>,
) {
    var selectedActivityType by rememberState { ActivitiesType.FAVORITE }
    var isExpandDropMenu by rememberState { false }
    var showBottomSheet by rememberState { false }
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            val rightIconId = if (isMy) R.drawable.ic_horiz else R.drawable.ic_plus

            val drawRightIconButton = @Composable {
                FilledTonalIconButton(
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = AppTheme.colors.pink100,
                        contentColor = AppTheme.colors.onPink100
                    ),
                    onClick = { isExpandDropMenu = !isExpandDropMenu }
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(rightIconId),
                        contentDescription = ""
                    )
                }
            }

            val drawLeftIconButton = @Composable {
                FilledTonalIconButton(
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = AppTheme.colors.topIconBackground,
                        contentColor = AppTheme.colors.topIconTint
                    ),
                    onClick = onBackClick
                ) {
                    Icon(
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(180f),
                        painter = painterResource(R.drawable.ic_arrow),
                        contentDescription = ""
                    )
                }
            }

            if (isMy) {
                CommonTopBar(
                    rightContent = {
                        DropMenuProfileMy(
                            modifier = Modifier.clip(AppTheme.shape.mediumAll),
                            expanded = isExpandDropMenu,
                            onDismiss = { isExpandDropMenu = false },
                            onNotification = onNotification,
                            onProfileEdit = onProfileEdit,
                            onTracked = { }, // TODO
                            onStatusEdit = { showBottomSheet = true },
                            onSettings = onSettings,
                            onShare = { shareData(context = context) }, // TODO
                            content = { drawRightIconButton() }
                        )
                    }
                )
            } else {
                CommonTopBar(
                    leftContent = {
                        drawLeftIconButton()
                    },
                    rightContent = {
                        DropMenuProfileNotMy(
                            modifier = Modifier.clip(AppTheme.shape.mediumAll),
                            expanded = isExpandDropMenu,
                            onDismiss = { isExpandDropMenu = false },
                            onTrack = trackEvents,
                            onAdd = addToContacts,
                            inContacts = user.inContacts,
                            inWatches = user.inWatchList,
                            content = { drawRightIconButton() }
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        var isValuesExpanded by rememberState { true }

        LazyColumn(
            modifier = Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            avatarSection(bitmap)
            infoSection(
                nickname = user.username,
                fullName = user.run { "$lastname $firstname $middlename" },
                status = user.status
            )
            sensesSection(
                senses = user.senseTags,
                isSensesExpanded = isValuesExpanded,
                onButtonClick = { isValuesExpanded = !isValuesExpanded },
            )
            activitySection(
                selectedActivityType = selectedActivityType,
                isMy = isMy,
                onTabSelect = { selectedActivityType = it },
                favoriteMeetings = favoriteMeetings,
                recentMeetings = recentMeetings,
                myMeetings = myMeetings
            )
        }
    }

    BottomSheet(
        show = showBottomSheet,
        sheetState = sheetState,
        onDismiss = {
            scope.launch {
                sheetState.hide()
                showBottomSheet = false
            }
        },
        saveNewStatus = saveNewStatus,
        currentStatus = user.status
    )
}

private fun LazyListScope.avatarSection(bitmap: ImageBitmap?) {
    item {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.profile_avatar_size))
                .clip(CircleShape)
                .background(color = AppTheme.colors.pink20)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Avatar image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .paint(
                            painter = painterResource(R.drawable.ic_avatar),
                            sizeToIntrinsics = true,
                            alignment = Alignment.Center,
                            contentScale = ContentScale.Crop,
                        )
                )
            }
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
                color = AppTheme.colors.pink100,
                style = AppTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = fullName,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                text = status,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

// TODO - вынести как отдельный компонент
@Composable
fun AnimateExpandableFlowRow(
    isSensesExpanded: Boolean,
    content: @Composable () -> Unit
) {
    var firstRowHeight by remember { mutableStateOf(0) }
    var totalHeight by remember { mutableStateOf(0) }

    Layout(
        modifier = Modifier.animateContentSize(),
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
            modifier = Modifier
                .padding(bottom = dimensionResource(R.dimen.default_padding))
                .fillMaxWidth(),
            text = R.string.profile_screen_senses.asString(),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary
        )
    }

    if (senses.isNotEmpty()) {
        item {
            AnimateExpandableFlowRow(isSensesExpanded = isSensesExpanded) {
                senses.forEach { sense ->
                    Text(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppTheme.colors.pink100)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        text = sense.name,
                        color = AppTheme.colors.onPink100
                    )
                }
            }
        }

        if (!isSensesExpanded) {
            item {
                Text(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.small_def_padding))
                        .fillMaxWidth()
                        .clickableNoRipple(onClick = onButtonClick),
                    text = R.string.profile_screen_see_all_senses.asString(),
                    color = AppTheme.colors.pink50,
                    style = AppTheme.typography.button
                )
            }
        } else {
            item {
                Text(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.small_def_padding))
                        .fillMaxWidth()
                        .clickableNoRipple(onClick = onButtonClick),
                    text = R.string.profile_screen_hide_senses.asString(),
                    color = AppTheme.colors.pink50,
                    style = AppTheme.typography.button
                )
            }
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding)),
                text = R.string.profile_screen_empty_senses.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }
}

private fun LazyListScope.activitySection(
    selectedActivityType: ActivitiesType,
    isMy: Boolean,
    onTabSelect: (ActivitiesType) -> Unit,
    favoriteMeetings: List<Meeting>,
    recentMeetings: List<Meeting>,
    myMeetings: List<Meeting>,
) {
    item {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.default_padding)),
            text = R.string.profile_screen_activity.asString(),
            color = AppTheme.colors.textPrimary,
            style = AppTheme.typography.titleMedium
        )
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = AppTheme.colors.backgroundSecondary,
                    shape = RoundedCornerShape(8.dp)
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActivitySectionRowTab(
                textResId = R.string.profile_screen_favorite_meetings,
                activityType = ActivitiesType.FAVORITE,
                selectedActivityType = selectedActivityType,
                onTabSelect = onTabSelect

            )

            ActivitySectionRowTab(
                textResId = R.string.profile_screen_recent_meetings,
                activityType = ActivitiesType.RECENT,
                selectedActivityType = selectedActivityType,
                onTabSelect = onTabSelect
            )

            if (isMy) {
                ActivitySectionRowTab(
                    textResId = R.string.profile_screen_my_meetings,
                    activityType = ActivitiesType.MY,
                    selectedActivityType = selectedActivityType,
                    onTabSelect = onTabSelect
                )
            }
        }
    }

    when (selectedActivityType) {
        ActivitiesType.FAVORITE -> {
            activitySectionMeetings(favoriteMeetings, isMy)
        }

        ActivitiesType.RECENT -> {
            activitySectionMeetings(recentMeetings, isMy)
        }

        ActivitiesType.MY -> {
            activitySectionMeetings(myMeetings, isMy)
        }
    }
}

@Composable
private fun RowScope.ActivitySectionRowTab(
    @StringRes textResId: Int,
    activityType: ActivitiesType,
    selectedActivityType: ActivitiesType,
    onTabSelect: (ActivitiesType) -> Unit
) {
    @Composable
    fun getBackgroundColor(expected: ActivitiesType, actual: ActivitiesType): Color {
        return if (expected == actual) AppTheme.colors.backgroundPrimary
        else AppTheme.colors.backgroundSecondary
    }

    @Composable
    fun getContentColor(expected: ActivitiesType, actual: ActivitiesType): Color {
        return if (expected == actual) AppTheme.colors.pink100
        else AppTheme.colors.textSecondary
    }

    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(AppTheme.shape.smallAll)
            .background(getBackgroundColor(selectedActivityType, activityType))
            .clickableNoRipple { onTabSelect(activityType) }
            .padding(vertical = 8.dp)
            .weight(1f)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = textResId.asString(),
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = AppTheme.typography.bodyLarge,
            color = getContentColor(selectedActivityType, activityType)
        )
    }
}

private fun LazyListScope.activitySectionMeetings(meetings: List<Meeting>, isMy: Boolean) {
    if (meetings.isNotEmpty()) {
        items(meetings, key = { item -> item.id }) { meeting ->
            MeetingShortInfo(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.small_def_padding))
                    .shadow(
                        elevation = 3.dp,
                        shape = AppTheme.shape.mediumAll
                    ),
                meeting = MeetingModelUi(
                    id = meeting.id,
                    name = meeting.name,
                    description = meeting.description,
                    senseTags = meeting.senseTags,
                    author = meeting.author,
                    startDate = meeting.startDate.transformToRu(),
                    maxParticipants = meeting.maxParticipants,
                    currentParticipants = meeting.currentParticipants,
                    contactParticipants = meeting.contactParticipants,
                    isValidated = meeting.isValidated,
                    isContribution = meeting.isContribution,
                    coverUrl = meeting.coverUrl,
                    promoUrl = meeting.promoUrl,
                    avatarPreviewUrls = meeting.avatarPreviewUrls
                ),
                isMy = isMy,
                token = ""
            )
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                text = R.string.profile_screen_empty_meetings.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    currentStatus: String,
    show: Boolean,
    onDismiss: () -> Unit,
    saveNewStatus: (String) -> Unit
) {
    if (!show) return

    var newStatus by remember { mutableStateOf(TextFieldValue(currentStatus)) }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppTheme.colors.backgroundPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .background(AppTheme.colors.backgroundPrimary),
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
                    text = R.string.profile_screen_edit_status.asString(),
                    style = AppTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = AppTheme.colors.textPrimary
                )

                Icon(
                    modifier = Modifier.clickable {
                        onDismiss()
                        newStatus = TextFieldValue()
                    },
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = AppTheme.colors.textPrimary
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                color = AppTheme.colors.backgroundSecondary
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                value = newStatus,
                isEnabledBorder = false,
                onValueChange = { newStatus = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                containerColor = AppTheme.colors.backgroundPrimary,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = R.string.profile_screen_input_new_status.asString(),
                        color = AppTheme.colors.textSecondary
                    )
                },
                trailingIcon = {
//                    if (newStatus.text.isNotBlank()) {
//                        Box(modifier = Modifier
//                            .clip(CircleShape)
//                            .size(dimensionResource(R.dimen.icon_standard_size))
//                            .paint(
//                                painter = rememberVectorPainter(Icons.Filled.Clear),
//                                colorFilter = ColorFilter.tint(ThemeHeronic.colors.textSecondary)
//                            )
//                            .clickable(
//                                interactionSource = remember { MutableInteractionSource() },
//                                indication = ripple(),
//                                onClick = { newStatus = TextFieldValue() }
//                            )
//                        )
//                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            ButtonApp(
                text = R.string.profile_screen_done_status.asString(),
                onClick = {
                    saveNewStatus(newStatus.text)
                    onDismiss()
                },
                contentColor = AppTheme.colors.onPink100,
                backgroundColor = AppTheme.colors.pink100,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )
        }
    }
}