package ru.axas.heronic.screens.meeting.detail

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.ignoreHorizontalParentPadding
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.meeting.detail.model.Member
import ru.axas.heronic.screens.profile.detail.AnimateExpandableFlowRow
import ru.axas.heronic.ui.theme.HeronicTheme
import ru.axas.heronic.ui.theme.ThemeHeronic
import kotlin.math.min

class MeetingScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<MeetingViewModel>(navController, entry)

//        MeetingContent(
//            viewModel = viewModel,
//            onCloseClick = {},
//            onShareClick = {},
//            onDeclineMeetingClick = {},
//            onAcceptMeetingClick = {},
//            onBuyClick = {}
//        )
    }
}

@Preview
@Composable
private fun MeetingContentPreview() {
    HeronicTheme {
        MeetingContent(isMy = true)
    }
}

@Composable
private fun MeetingContent(
//    viewModel: MeetingViewModel,
    isMy: Boolean,
    onCloseClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onDeclineMeetingClick: () -> Unit = {},
    onAcceptMeetingClick: () -> Unit = {},
    onBuyClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val headerImageDp = 250.dp
    val topBarHeightDp = dimensionResource(R.dimen.top_panel_height)
    val headerImageHeightPx = with(density) { headerImageDp.toPx() }
    val topBarHeightPx = with(density) { topBarHeightDp.toPx() }
    val scrollOffset = min(1f, (scrollState.value / (headerImageHeightPx - topBarHeightPx)))
    val topBarContainerColor = ThemeHeronic.colors.backgroundPrimary.copy(alpha = scrollOffset)
//    val topBarIconBackground = if (scrollOffset == 1f)
//        ThemeHeronic.colors.topIconBackground
//    else
//        Color.White.copy(0.59f)

    val tempState by remember { mutableStateOf(MeetingScreenState.mockState) }

    var isDescriptionHide by remember { mutableStateOf(true) }
    val maxDescriptionLines = 3
    var currentDescriptionLines by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            CommonTopBar(
                leftIconId = R.drawable.ic_cross,
                rightIconId = R.drawable.ic_share,
                onLeftClick = onCloseClick,
                onRightClick = onShareClick,
                containerColor = topBarContainerColor,
//                leftIconBackground = topBarIconBackground,
//                rightIconBackground = topBarIconBackground,
            )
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
                            backgroundColor = ThemeHeronic.colors.textSecondary,
                            contentColor = Color.White,
                            onClick = { willCome = !willCome } // TODO
                        )
                        ButtonApp(
                            modifier = Modifier.weight(1f),
                            text = R.string.meeting_screen_here.asString(),
                            onClick = { /* TODO */ },
                            backgroundColor = ThemeHeronic.colors.pink100,
                            contentColor = ThemeHeronic.colors.onPink100
                        )
                    }
                } else {
                    ButtonApp(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        text = R.string.meeting_screen_go.asString(),
                        backgroundColor = ThemeHeronic.colors.pink100,
                        contentColor = ThemeHeronic.colors.onPink100,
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
                painter = painterResource(R.drawable.meeting_header),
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
                    text = tempState.title,
                    style = ThemeHeronic.typography.titleMedium,
                    color = ThemeHeronic.colors.textPrimary
                )
                ButtonApp(
                    text = tempState.price.toString(),
                    enabled = false,
                    onClick = onBuyClick,
                    shape = CircleShape,
                    backgroundDisableColor = ThemeHeronic.colors.pink100,
                    contentDisableColor = ThemeHeronic.colors.onPink100,
                    backgroundColor = ThemeHeronic.colors.pink100,
                    contentColor = ThemeHeronic.colors.onPink100
                )
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = tempState.description,
                style = ThemeHeronic.typography.bodyLarge,
                maxLines = if (isDescriptionHide) maxDescriptionLines else Int.MAX_VALUE,
                onTextLayout = { result ->
                    currentDescriptionLines = result.lineCount
                },
                overflow = TextOverflow.Ellipsis,
                color = ThemeHeronic.colors.textPrimary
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
                color = ThemeHeronic.colors.pink100,
                style = ThemeHeronic.typography.button
            )

            SensesSection(senses = tempState.senses)

            Spacer(Modifier.height(16.dp))

            DateAndLocationSection(
                date = tempState.date,
                time = tempState.run { "$startTime-$endTime" },
                locationAddress = tempState.locationAddress,
                locationName = tempState.locationName
            )

            Spacer(Modifier.height(16.dp))

            if (isMy) {
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = R.string.meeting_screen_invite_members.asString(),
                    contentColor = ThemeHeronic.colors.pink100,
                    backgroundColor = ThemeHeronic.colors.backgroundPrimary,
                    onClick = { /*TODO*/ }
                )
            }

            MembersSection(
                sectionTitle = R.string.meeting_screen_members.asString(tempState.members.size + 1),
                organizer = tempState.organizer,
                isMy = isMy,
                members = tempState.members
            )

            if (isMy) {
                MembersSection(
                    sectionTitle = R.string.meeting_screen_expect_members.asString(tempState.expectMembers.size),
                    isExpect = true,
                    isMy = isMy,
                    members = tempState.expectMembers
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SensesSection(senses: List<SenseTag>) {
    var isSensesExpanded by remember { mutableStateOf(true) }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 16.dp,
                bottom = 8.dp
            ),
        text = R.string.meeting_screen_senses.asString(),
        style = ThemeHeronic.typography.titleMedium,
        color = ThemeHeronic.colors.textPrimary
    )

    AnimateExpandableFlowRow(isSensesExpanded = isSensesExpanded) {
        senses.forEach { sense ->
            Text(
                modifier = Modifier
                    .background(
                        color = ThemeHeronic.colors.pink100,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(
                        vertical = 8.dp,
                        horizontal = 12.dp
                    ),
                text = sense.name,
                style = ThemeHeronic.typography.span,
                color = ThemeHeronic.colors.onPink100,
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
        color = ThemeHeronic.colors.pink100,
        style = ThemeHeronic.typography.button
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
                    .background(ThemeHeronic.colors.pink20)
                    .padding(8.dp),
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = ThemeHeronic.colors.pink100
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = ThemeHeronic.typography.bodyMedium,
                    color = ThemeHeronic.colors.textSecondary,
                    maxLines = 1
                )
                Text(
                    text = description,
                    style = ThemeHeronic.typography.bodyMedium,
                    color = ThemeHeronic.colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ThemeHeronic.colors.backgroundSecondary)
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
    members: List<Member>,
    organizer: Member? = null,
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
        style = ThemeHeronic.typography.titleMedium,
        color = ThemeHeronic.colors.textPrimary
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        organizer?.let {
            InfoRow(
                fullName = organizer.run { "$lastName $firstName" },
                about = organizer.about,
                nickname = organizer.nickname,
                isOrganizer = true,
                isMy = isMy,
            )
            // TODO - Divider
        }
        members.forEach { member ->
            InfoRow(
                fullName = member.run { "$lastName $firstName" },
                about = member.about,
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
                style = ThemeHeronic.typography.titleSmall,
                color = ThemeHeronic.colors.textPrimary,
                maxLines = 1
            )
            if (about.isNotBlank()) {
                Text(
                    text = about,
                    style = ThemeHeronic.typography.caption,
                    color = ThemeHeronic.colors.textSecondary,
                    maxLines = 3
                )
            }
            Text(
                text = "@$nickname",
                style = ThemeHeronic.typography.caption2,
                color = ThemeHeronic.colors.pink100,
                maxLines = 1
            )
        }
        if (isOrganizer) {
            Text(
                text = R.string.meeting_screen_organizer.asString(),
                style = ThemeHeronic.typography.caption,
                color = ThemeHeronic.colors.pink100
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
                modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
                expanded = isExpandDropMenu,
                onDismiss = { isExpandDropMenu = false },
                actions = actions,
                content = {
                    FilledTonalIconButton(
                        modifier = Modifier.size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = ThemeHeronic.colors.backgroundSecondary,
                            contentColor = ThemeHeronic.colors.textPrimary
                        ),
                        onClick = { isExpandDropMenu = true }
                    ) {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_horiz),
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
                .background(ThemeHeronic.colors.backgroundPrimary)
                .clip(ThemeHeronic.shape.smallAll),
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
                                tint = ThemeHeronic.colors.pink100
                            )
                            Text(
                                text = title,
                                style = ThemeHeronic.typography.bodyMedium,
                                color = ThemeHeronic.colors.textPrimary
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