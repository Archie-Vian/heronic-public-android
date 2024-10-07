package ru.axas.heronic.screens.profile_screen

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.DropMenuProfileMy
import ru.axas.heronic.base.compose_items.DropMenuProfileNotMy
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelWithDrop
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.sendArgs
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.TagUserRenomme
import ru.axas.heronic.models.local.ActivitiesType
import ru.axas.heronic.screens.main_home.maps.MeetingShortInfo
import ru.axas.heronic.screens.main_home.maps.tempMeetings
import ru.axas.heronic.ui.theme.ThemeHeronic


class ProfileScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController,
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        private const val userIdName = "userId"
        val rote = keyName.setNameNavArguments()
        fun rote(host: NavHostController?, userId: String) {
            host ?: return
            val roteArg = "$keyName?${sendArgs(userIdName, userId)}"
            host.navigate(roteArg)
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val model = hiltViewModelApp<ProfileScreenViewModel>(navController, entry)
        val user by model.user.collectAsState()

        logE("asd")
        ProfileContent(
            onClickBack = model::goBackStack,
            onProfileEdit = model::goToEditProfile,
            onSettings = model::goToSettings,
            onNotification = model::goToNotification,
            status = user?.title ?: "",
            saveNewStatus = model::newStatus,
            nickname = user?.username ?: "",
            profileFullName = "${user?.lastname} ${user?.firstname} ${user?.middlename}",
            valueList = user?.senseTags
        )

        LaunchedEffect(key1 = user) {
            model.getUser(entry.arguments?.getString(userIdName) ?: "")
        }
    }
}

@Preview
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ProfileContent(
    isMy: Boolean = true,
    onClickBack: () -> Unit = {},
    avatar: Any? = null,
    nickname: String = "TestNickname",
    profileFullName: String = "ProfileFullName",
    status: String = "",
    valueList: List<TagUserRenomme>? = null,
    meetingList: List<Meeting> = tempMeetings,
    onProfileEdit: () -> Unit = {},
    onSettings: () -> Unit = {},
    onNotification: () -> Unit = {},
    saveNewStatus: (String) -> Unit = {}
) {
    var isChosen by rememberState { ActivitiesType.CHOSEN }

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(avatar ?: R.drawable.ic_avatar)
            .crossfade(true)
            .build()
    )
    var valueListLimit by rememberState { 7 }

    var isExpandDropMenu by remember { mutableStateOf(false) }

    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    var newStatus by remember { mutableStateOf(TextFieldValue()) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
    ) {
        TopPanelWithDrop(
            onClickBack = onClickBack,
            content = {
                if (isMy) {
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
                        content = {
                            FilledTonalIconButton(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = ThemeHeronic.colors.secondary,
                                    contentColor = ThemeHeronic.colors.primary
                                ),
                                onClick = { isExpandDropMenu = !isExpandDropMenu }
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.profile_plus_size)),
                                    painter = painterResource(R.drawable.ic_horiz),
                                    contentDescription = ""
                                )
                            }
                        }
                    )
                } else {
                    DropMenuProfileNotMy(
                        modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
                        expanded = isExpandDropMenu,
                        onDismiss = { isExpandDropMenu = false },
                        onTrack = {/*TODO*/ },
                        onAdd = {/*TODO*/ },
                        content = {
                            FilledTonalIconButton(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = ThemeHeronic.colors.secondary,
                                    contentColor = ThemeHeronic.colors.primary
                                ),
                                onClick = { isExpandDropMenu = !isExpandDropMenu }
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.profile_plus_size)),
                                    painter = painterResource(R.drawable.ic_plus),
                                    contentDescription = ""
                                )
                            }
                        }
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.top_panel_height),
                    bottom = dimensionResource(R.dimen.nav_bottom_bar_height)
                )
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Аватар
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

            //Ник, полное имя и статус
            item {
                Column(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        modifier = Modifier
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = "@$nickname",
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        modifier = Modifier
                            .padding(bottom = dimensionResource(R.dimen.default_padding)),
                        text = profileFullName,
                        color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                        style = ThemeHeronic.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        modifier = Modifier
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = status,
                        color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                        style = ThemeHeronic.typography.titleSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }


            //Ценности (вставить конкретные значения вместо рандомных, когда будет понятно откуда их брать)
            if (!valueList.isNullOrEmpty()) {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth(),
                        text = stringResource(R.string.text_filters_values),
                        style = ThemeHeronic.typography.titleMedium
                    )
                }

                item {
                    FlowRow(
                        modifier = Modifier
                            .padding(vertical = dimensionResource(R.dimen.default_padding))
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_def_padding) / 2)
                    ) {
                        valueList.take(valueListLimit).forEach {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = dimensionResource(R.dimen.small_def_padding) / 2)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeHeronic.colors.secondary)
                            ) {
                                Text(
                                    modifier = Modifier
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.small_def_padding),
                                            vertical = dimensionResource(R.dimen.small_def_padding) / 2
                                        ),
                                    text = "${it.rating} ${it.name}",
                                    color = ThemeHeronic.colors.primary
                                )
                            }
                        }
                    }
                }


                if (valueListLimit < valueList.size) {
                    item {
                        Text(
                            modifier = Modifier
                                .padding(bottom = dimensionResource(R.dimen.default_padding))
                                .fillMaxWidth()
                                .clickable(onClick = { valueListLimit = valueList.size }),
                            text = stringResource(R.string.button_profile_see_all),
                            color = ThemeHeronic.colors.secondary.copy(alpha = .5f),
                            style = ThemeHeronic.typography.button
                        )
                    }

                }
            }

            //Активность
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

                        ButtonApp(
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp),
                            text = stringResource(textResId),
                            onClick = { isChosen = type },
                            backgroundColor = getBackgroundColor(isChosen, type),
                            contentColor = getContentColor(isChosen, type),
                            textStyle = ThemeHeronic.typography.bodyLarge,
                            contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.small_def_padding))
                        )
                    }

                    Spacer(Modifier.width(4.dp))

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

                    Spacer(Modifier.width(4.dp))
                }
            }

            if (meetingList.isNotEmpty()) {
                items(meetingList, key = { item -> item.id!! }) { meeting ->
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
                        text = stringResource(R.string.text_profile_empty_activity),
                        textAlign = TextAlign.Center,
                        color = ThemeHeronic.colors.onPrimaryVariant,
                        style = ThemeHeronic.typography.bodyLarge
                    )
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                modifier = Modifier.fillMaxHeight(0.5f),
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = ThemeHeronic.colors.primary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .background(ThemeHeronic.colors.primary),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensionResource(R.dimen.default_padding)),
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
                                        showBottomSheet = false
                                        newStatus = TextFieldValue()
                                    },
                                painter = painterResource(R.drawable.ic_cross),
                                contentDescription = "",
                                tint = ThemeHeronic.colors.onPrimary
                            )
                        }



                        OutlinedTextFieldApp(
                            modifier = Modifier
                                .fillMaxWidth(),
                            value = newStatus,
                            isEnabledBorder = false,
                            onValueChange = { newStatus = it },
                            alignmentText = Alignment.Top,
                            alignmentTrailingIcon = Alignment.TopEnd,
                            minLinesForeHeight = 1,
                            maxLines = 3,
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
                                            indication = rememberRipple(),
                                            onClick = { newStatus = TextFieldValue() }
                                        )
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text
                            ),
                            keyboardActions = KeyboardActions.Default
                        )
                    }

                    ButtonApp(
                        text = stringResource(R.string.button_ready),
                        onClick = {
                            saveNewStatus(newStatus.text)
                            showBottomSheet = false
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
    }
}