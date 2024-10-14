package ru.axas.heronic.screens.meeting.created

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.ignoreHorizontalParentPadding
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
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

        MeetingContent(
            viewModel = viewModel,
            onCloseClick = {},
            onShareClick = {},
            onDeclineMeetingClick = {},
            onAcceptMeetingClick = {},
            onBuyClick = {}
        )
    }
}

@Preview
@Composable
private fun MeetingContentPreview() {
    MeetingContent(
        viewModel = MeetingViewModel(), {}, {}, {}, {}, {}
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeetingContent(
    viewModel: MeetingViewModel,
    onCloseClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeclineMeetingClick: () -> Unit,
    onAcceptMeetingClick: () -> Unit,
    onBuyClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val headerImageDp = 250.dp
    val topBarHeightDp = dimensionResource(R.dimen.top_panel_height)
    val headerImageHeightPx = with(density) { headerImageDp.toPx() }
    val topBarHeightPx = with(density) { topBarHeightDp.toPx() }
    val scrollOffset = min(1f, (scrollState.value / (headerImageHeightPx - topBarHeightPx)))
    val topBarContainerColor = Color.White.copy(alpha = scrollOffset)
    val topBarIconBackground = if (scrollOffset == 1f)
        ThemeHeronic.colors.topBarIconBackground
    else
        Color.White.copy(0.59f)

    val tempState by remember { mutableStateOf(MeetingScreenState.mockState) }

    var isDescriptionHide by remember { mutableStateOf(true) }
    val maxDescriptionLines = 3
    var currentDescriptionLines by remember { mutableIntStateOf(0) }

    var isTagsHide by remember { mutableStateOf(true) }
    val maxTagsLines = 1
    var currentTagsLines by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            CommonTopBar(
                textTitle = "",
                leftIconId = R.drawable.ic_cross,
                rightIconId = R.drawable.ic_share,
                onLeftClick = onCloseClick,
                onRightClick = onShareClick,
                containerColor = topBarContainerColor,
                leftIconBackground = topBarIconBackground,
                rightIconBackground = topBarIconBackground,
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.decline_meeting_text),
                    backgroundColor = ThemeHeronic.colors.lightGrey,
                    onClick = onDeclineMeetingClick
                )
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.accept_meeting_text),
                    backgroundColor = ThemeHeronic.colors.secondary,
                    onClick = onAcceptMeetingClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(ThemeHeronic.colors.notificationsBackground)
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
                    style = ThemeHeronic.typography.titleMedium
                )
                ButtonApp(
                    text = tempState.price.toString(),
                    backgroundColor = ThemeHeronic.colors.secondary,
                    onClick = onBuyClick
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
                overflow = TextOverflow.Ellipsis
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickableNoRipple {
                        isDescriptionHide = !isDescriptionHide
                    },
                text = if (currentDescriptionLines > maxDescriptionLines)
                    stringResource(R.string.hide)
                else stringResource(R.string.show),
                color = ThemeHeronic.colors.secondary,
                style = ThemeHeronic.typography.button
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 16.dp,
                        bottom = 8.dp
                    ),
                text = stringResource(R.string.meetings_tags_title),
                style = ThemeHeronic.typography.titleMedium
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),

            ) {
                tempState.tags.forEach { tag ->
                    Text(
                        modifier = Modifier
                            .background(
                                color = ThemeHeronic.colors.secondary,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(
                                vertical = 8.dp,
                                horizontal = 12.dp
                            ),
                        text = tag,
                        style = ThemeHeronic.typography.span,
                        color = ThemeHeronic.colors.primary,
                    )
                }
            }

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickableNoRipple {
                        isTagsHide = !isTagsHide
                    },
                text = if (currentTagsLines > maxTagsLines)
                    stringResource(R.string.hide)
                else stringResource(R.string.show),
                color = ThemeHeronic.colors.secondary,
                style = ThemeHeronic.typography.button
            )

            Column(
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 28.dp)
                    .background(
                        color = ThemeHeronic.colors.textFieldColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

            }

            Spacer(Modifier.height(16.dp))

//            InputTextField(
//                value = tempTitle,
//                onValueChange = { tempTitle = it },
//                placeholder = stringResource(R.string.holder_title),
//                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
//                focusedContainerColor = ThemeHeronic.colors.primary,
//                disabledContainerColor = ThemeHeronic.colors.primary,
//                unfocusedContainerColor = ThemeHeronic.colors.primary,
//                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
//            )

//            InputTextField(
//                value = tempDescription,
//                onValueChange = {
//                    if (it.text.length <= descriptionLimiter) {
//                        tempDescription = it
//                    } else
//                        makeMessage(Resources.getSystem().getString(R.string.holder_symbol_limit))
//                },
//                supportingText = "${tempDescription.text.length}/$descriptionLimiter",
//                placeholder = stringResource(R.string.holder_description),
//                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
//                focusedContainerColor = ThemeHeronic.colors.primary,
//                disabledContainerColor = ThemeHeronic.colors.primary,
//                unfocusedContainerColor = ThemeHeronic.colors.primary,
//                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
//            )

//            if (headerBitmap != null) {
//                Box(
//                    modifier = Modifier
//                        .height(dimensionResource(R.dimen.gesture_photo_height))
//                        .fillMaxWidth()
//                        .clip(RoundedCornerShape(8.dp))
//                        .border(
//                            width = dimensionResource(R.dimen.line_height),
//                            color = ThemeHeronic.colors.secondary,
//                            shape = RoundedCornerShape(8.dp)
//                        )
//                ) {
//                    headerBitmap?.let {
//                        Image(
//                            modifier = Modifier.fillMaxSize(),
//                            bitmap = it,
//                            contentDescription = "Cropping image",
//                            contentScale = ContentScale.Crop
//                        )
//                    }
//                    Icon(
//                        modifier = Modifier
//                            .align(Alignment.TopEnd)
//                            .padding(dimensionResource(R.dimen.default_padding) / 2)
//                            .size(20.dp)
//                            .background(
//                                color = ThemeHeronic.colors.primary.copy(alpha = 0.8f),
//                                shape = CircleShape
//                            )
//                            .clip(CircleShape)
//                            .clickable {
//                                onDeleteHeader()
//                                headerBitmap = null
//                            }
//                            .padding(4.dp),
//                        painter = painterResource(R.drawable.ic_cross),
//                        tint = ThemeHeronic.colors.onPrimaryVariant,
//                        contentDescription = "remove gesture photo"
//                    )
//                }
//            } else {
//                Column(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .background(
//                            color = ThemeHeronic.colors.primary,
//                            shape = RoundedCornerShape(8.dp)
//                        )
//                        .clip(RoundedCornerShape(8.dp))
//                        .clickableRipple { alertGetImage = true }
//                        .padding(vertical = 12.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally
//                ) {
//                    Icon(
//                        painter = painterResource(R.drawable.ic_image),
//                        contentDescription = "add photo",
//                        tint = ThemeHeronic.colors.secondary
//                    )
//
//                    Text(
//                        modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
//                        text = stringResource(R.string.text_card_header),
//                        style = ThemeHeronic.typography.button,
//                        color = ThemeHeronic.colors.secondary
//                    )
//                }
//            }
        }
    }
}