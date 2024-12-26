package ru.axas.heronic.screens.meeting.detail

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CircleIndicatorForeground
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.CustomScrollBehavior
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.hiltViewModelMeeting
import ru.axas.heronic.base.extensions.ignoreHorizontalParentPadding
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.addArgs
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.api.MeetingDetails
import ru.axas.heronic.models.api.Participant
import ru.axas.heronic.models.api.sense.Sense
import ru.axas.heronic.screens.profile.detail.AnimateExpandableFlowRow
import ru.axas.heronic.ui.theme.AppTheme
import kotlin.math.abs

class MeetingScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        private const val MEETING_ID_KEY = "userId"
        override val route = keyName.addArgs(MEETING_ID_KEY)
        fun route(host: NavHostController?, meetingId: String) {
            val routeArg = keyName.addArgs(MEETING_ID_KEY to meetingId)
            host?.navigate(routeArg)
        }
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val meetingId = entry.arguments?.getString(MEETING_ID_KEY)
        val viewModel = hiltViewModelMeeting(meetingId ?: "")
        val viewState by viewModel.viewState.collectAsStateWithLifecycle()
        val meeting = viewState.meeting

        if (meeting == null) {
            CircleIndicatorForeground()
        } else {
            MeetingContent(
                viewModel = viewModel,
                viewState = viewState,
                meeting = meeting,
                isMy = viewModel.isMe(),
                onBackClick = {},
                onShareClick = {},
                onDeclineMeetingClick = {},
                onAcceptMeetingClick = {},
                onBuyClick = {}
            )
        }
    }
}

//@Preview
//@Composable
//private fun MeetingContentPreview() {
//    AppTheme {
//        MeetingContent(isMy = true)
//    }
//}

private enum class ScrollDirection {
    UP, DOWN
}

@Composable
private fun MeetingContent(
    viewModel: MeetingViewModel,
    viewState: MeetingScreenState,
    meeting: MeetingDetails,
    isMy: Boolean,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onDeclineMeetingClick: () -> Unit = {},
    onAcceptMeetingClick: () -> Unit = {},
    onBuyClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var lastScrollOffset by rememberState { 0 }
    var scrollDirection by rememberState { ScrollDirection.UP }
//    val density = LocalDensity.current
    val headerImageDp = 250.dp
//    val topBarHeightDp = dimensionResource(R.dimen.top_panel_height)
//    val headerImageHeightPx = with(density) { headerImageDp.toPx() }
//    val topBarHeightPx = with(density) { topBarHeightDp.toPx() }
//    val scrollOffset = min(1f, (scrollState.value / (headerImageHeightPx - topBarHeightPx)))
//    val topBarContainerColor = AppTheme.colors.backgroundPrimary.copy(alpha = scrollOffset)

    var isDescriptionHide by rememberState { true }
    val maxDescriptionLines = 3
    var currentDescriptionLines by rememberState { 0 }
    val statusBarHeightPx = with(LocalDensity.current) {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
    }
    val topBarHeightPx = with(LocalDensity.current) { 56.dp.toPx() }

    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.value }
            .collect { currentOffset ->
                val diff = currentOffset - lastScrollOffset
                if (abs(diff) > 64) {
                    scrollDirection = if (diff > 0) ScrollDirection.DOWN else ScrollDirection.UP
                    lastScrollOffset = currentOffset
                }
            }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            AnimatedVisibility(scrollDirection == ScrollDirection.UP) {
                CommonTopBar(
                    leftIconId = R.drawable.ic_arrow,
                    rightIconId = R.drawable.ic_share,
                    onLeftClick = onBackClick,
                    onRightClick = onShareClick,
                    containerColor = Color.Transparent,
                    leftIconModifier = Modifier.rotate(180f)
                )
            }
        },
        bottomBar = {
            if (!isMy) {
                // Приду / Не приду
                var willCome by rememberState { false }
                if (willCome) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ButtonApp(
                            modifier = Modifier.weight(1f),
                            text = R.string.meeting_screen_not_go.asString(),
                            backgroundColor = AppTheme.colors.textSecondary,
                            contentColor = Color.White,
                            onClick = { willCome = !willCome } // TODO
                        )
                        ButtonApp(
                            modifier = Modifier.weight(1f),
                            text = R.string.meeting_screen_here.asString(),
                            onClick = { }, // TODO
                            backgroundColor = AppTheme.colors.pink100,
                            contentColor = AppTheme.colors.onPink100
                        )
                    }
                } else {
                    ButtonApp(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        text = R.string.meeting_screen_go.asString(),
                        backgroundColor = AppTheme.colors.pink100,
                        contentColor = AppTheme.colors.onPink100,
                        onClick = { willCome = !willCome }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .verticalScroll(scrollState)
        ) {
            Image(
                modifier = Modifier
                    .ignoreHorizontalParentPadding(dimensionResource(R.dimen.default_padding))
                    .height(headerImageDp)
                    .fillMaxWidth(),
                painter = R.drawable.meeting_header.asPainter(),
                contentDescription = "Meeting header",
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier.padding(top = 16.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = meeting.name,
                    style = AppTheme.typography.titleMedium,
                    color = AppTheme.colors.textPrimary
                )
                ButtonApp(
                    text = meeting.fee.toString(),
                    enabled = false,
                    onClick = onBuyClick,
                    shape = CircleShape,
                    backgroundDisableColor = AppTheme.colors.pink100,
                    contentDisableColor = AppTheme.colors.onPink100,
                    backgroundColor = AppTheme.colors.pink100,
                    contentColor = AppTheme.colors.onPink100
                )
            }

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                text = meeting.description,
                style = AppTheme.typography.bodyLarge,
                maxLines = if (isDescriptionHide) maxDescriptionLines else Int.MAX_VALUE,
                onTextLayout = { result -> currentDescriptionLines = result.lineCount },
                overflow = TextOverflow.Ellipsis,
                color = AppTheme.colors.textPrimary
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickableNoRipple { isDescriptionHide = !isDescriptionHide },
                text = if (currentDescriptionLines > maxDescriptionLines)
                    R.string.meeting_screen_collapse_description.asString()
                else
                    R.string.meeting_screen_expand_description.asString(),
                color = AppTheme.colors.pink100,
                style = AppTheme.typography.button
            )

            SensesSection(senses = meeting.senseTags)

            Spacer(Modifier.height(16.dp))

            // TODO
//            DateAndLocationSection(
//                date = meeting.startDate,
//                time = meeting.run { "$startTime-$endTime" },
//                locationAddress = viewState.meeting?.locationAddress,
//                locationName = meeting.place
//            )

            Spacer(Modifier.height(16.dp))

            if (isMy) {
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = R.string.meeting_screen_invite_members.asString(),
                    contentColor = AppTheme.colors.pink100,
                    backgroundColor = AppTheme.colors.backgroundPrimary,
                    onClick = { /*TODO*/ }
                )
            }

            MembersSection(
                sectionTitle = R.string.meeting_screen_members.asString(meeting.participants.size + 1),
                organizer = meeting.author,
                isMy = isMy,
                members = meeting.participants
            )

            if (isMy) {
                MembersSection(
                    sectionTitle = R.string.meeting_screen_expect_members.asString(meeting.invited.size),
                    isExpect = true,
                    isMy = isMy,
                    members = meeting.invited
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SensesSection(senses: List<Sense>) {
    var isSensesExpanded by remember { mutableStateOf(true) }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 16.dp,
                bottom = 8.dp
            ),
        text = R.string.meeting_screen_senses.asString(),
        style = AppTheme.typography.titleMedium,
        color = AppTheme.colors.textPrimary
    )

    AnimateExpandableFlowRow(isSensesExpanded = isSensesExpanded) {
        senses.forEach { sense ->
            Text(
                modifier = Modifier
                    .background(
                        color = AppTheme.colors.pink100,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(
                        vertical = 8.dp,
                        horizontal = 12.dp
                    ),
                text = sense.name,
                style = AppTheme.typography.span,
                color = AppTheme.colors.onPink100,
            )
        }
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clickableNoRipple {
                isSensesExpanded = !isSensesExpanded
            },
        text = if (isSensesExpanded)
            R.string.meeting_screen_hide_senses.asString()
        else
            R.string.meeting_screen_see_all_senses.asString(),
        color = AppTheme.colors.pink100,
        style = AppTheme.typography.button
    )
}

@Composable
private fun DateAndLocationSection(
    date: String,
    time: String,
    locationAddress: String,
    locationName: String,
) {
    @Composable
    fun InfoRow(
        @DrawableRes iconResId: Int,
        title: String,
        description: String
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppTheme.colors.pink20)
                    .padding(8.dp),
                painter = iconResId.asPainter(),
                contentDescription = null,
                tint = AppTheme.colors.pink100
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 1
                )
                Text(
                    text = description,
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InfoRow(
            iconResId = R.drawable.ic_event_in_meeting,
            title = date,
            description = time
        )
        InfoRow(
            iconResId = R.drawable.ic_location_in_meeting,
            title = locationAddress,
            description = locationName
        )
    }
}

@Composable
private fun MembersSection(
    isMy: Boolean,
    sectionTitle: String,
    members: List<Participant>,
    organizer: Participant? = null,
    isExpect: Boolean = false,
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 16.dp,
                bottom = 8.dp
            ),
        text = sectionTitle,
        style = AppTheme.typography.titleMedium,
        color = AppTheme.colors.textPrimary
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        organizer?.let {
            InfoRow(
                fullName = organizer.fullName,
                about = organizer.status,
                nickname = organizer.nickname,
                isOrganizer = true,
                isMy = isMy,
            )
            // TODO - Divider
        }
        members.forEach { member ->
            InfoRow(
                fullName = member.fullName,
                about = member.status,
                nickname = member.nickname,
                isExpect = isExpect,
                isMy = isMy,
            )
        }
    }
}

@Composable
private fun InfoRow(
    fullName: String,
    about: String,
    nickname: String,
    isMy: Boolean,
    isOrganizer: Boolean = false,
    isExpect: Boolean = false,
    action1: () -> Unit = {},
    action2: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
            painter = painterResource(R.drawable.ic_avatar),
            contentDescription = null
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = fullName,
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.textPrimary,
                maxLines = 1
            )
            if (about.isNotBlank()) {
                Text(
                    text = about,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3
                )
            }
            Text(
                text = "@$nickname",
                style = AppTheme.typography.caption2,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
        }
        if (isOrganizer) {
            Text(
                text = R.string.meeting_screen_organizer.asString(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.pink100
            )
        } else if (isMy) {
            var isExpandDropMenu by rememberState { false }
            val actions = if (isExpect) {
                listOf(
                    DropMenuAction(
                        iconResId = R.drawable.ic_like_in_meeting,
                        title = R.string.meeting_screen_confirm.asString(),
                        action = action1
                    ),
                    DropMenuAction(
                        iconResId = R.drawable.ic_dislike_in_meeting,
                        title = R.string.meeting_screen_decline.asString(),
                        action = action2
                    )
                )
            } else {
                listOf(
                    DropMenuAction(
                        iconResId = R.drawable.ic_person_in_meeting,
                        title = R.string.meeting_screen_make_responsible.asString(),
                        action = action1
                    ),
                    DropMenuAction(
                        iconResId = R.drawable.ic_trash_in_meeting,
                        title = R.string.meeting_screen_delete_member.asString(),
                        action = action2
                    )
                )
            }

            CommonDropMenu(
                modifier = Modifier.clip(AppTheme.shape.mediumAll),
                expanded = isExpandDropMenu,
                onDismiss = { isExpandDropMenu = false },
                actions = actions,
                content = {
                    FilledTonalIconButton(
                        modifier = Modifier.size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = AppTheme.colors.backgroundSecondary,
                            contentColor = AppTheme.colors.textPrimary
                        ),
                        onClick = { isExpandDropMenu = true }
                    ) {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = R.drawable.ic_horiz.asPainter(),
                            contentDescription = ""
                        )
                    }
                }
            )
        }
    }
}

// TODO - унести в общие компоненты класс и функцию
@Stable
private data class DropMenuAction(
    @DrawableRes val iconResId: Int,
    val title: String,
    val action: () -> Unit
)

@Composable
private fun CommonDropMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismiss: () -> Unit,
    actions: List<DropMenuAction>,
    content: @Composable() (BoxScope.() -> Unit),
) {
    Box(modifier = modifier) {
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(AppTheme.colors.backgroundPrimary)
                .clip(AppTheme.shape.smallAll),
            expanded = expanded,
            onDismissRequest = onDismiss,
            properties = PopupProperties(securePolicy = SecureFlagPolicy.SecureOff),
            offset = DpOffset(x = (-16).dp, y = (-16).dp)
        ) {
            actions.forEach { (iconResId, title, action) ->
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(iconResId),
                                contentDescription = null,
                                tint = AppTheme.colors.pink100
                            )
                            Text(
                                text = title,
                                style = AppTheme.typography.bodyMedium,
                                color = AppTheme.colors.textPrimary
                            )
                        }
                    },
                    onClick = {
                        action()
                        onDismiss()
                    },
                    contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
                )
            }
        }
    }
}