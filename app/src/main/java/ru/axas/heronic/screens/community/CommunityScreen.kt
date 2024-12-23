package ru.axas.heronic.screens.community

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.IconButton
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.asVector
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.slideInTransition
import ru.axas.heronic.base.extensions.slideOutTransition
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.api.sense.Ideolog
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.screens.community.model.RegionHierarchy
import ru.axas.heronic.screens.community.model.User
import ru.axas.heronic.ui.theme.AppTheme

class CommunityScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<CommunityViewModel>()
        val viewState by viewModel.viewState.collectAsState()
        val contentState = viewState.contentState
        val nextDirection = viewState.nextDirection
        val enterTransition = slideInTransition(nextDirection)
        val exitTransition = slideOutTransition(nextDirection)

        AnimatedVisibility(
            visible = contentState == CommunityContentState.CONTACTS,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            ContactsScreenContent(
                viewModel = viewModel,
                users = viewState.contacts,
                search = TextFieldValue(),
                onSearchChange = {}, // TODO
                navController = navController,
                token = viewState.token
            )
        }

        AnimatedVisibility(
            visible = contentState == CommunityContentState.SENSES,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            SensesScreenContent(
                viewModel = viewModel,
                senses = viewState.senses,
                search = TextFieldValue(),
                onSearchChange = {}, // TODO
                regions = viewState.regions,
                savedRegion = viewState.savedRegion
            )
        }

        AnimatedVisibility(
            visible = contentState == CommunityContentState.IDEOLOGS,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            IdeologsScreenContent(
                viewModel = viewModel,
                ideologs = viewState.ideologs,
                ideologsRegionPath = viewState.ideologsRegionPath,
                ideologsSenseCode = viewState.ideologsSenseCode,
                search = TextFieldValue(),
                onSearchChange = {}, // TODO
                navController = navController,
                token = viewState.token
            )
        }
    }
}

@Composable
private fun ContactsScreenContent(
    viewModel: CommunityViewModel,
    users: List<User>,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit,
    navController: NavHostController,
    token: String
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = R.string.contacts_screen_title.asString(),
                    textStyle = AppTheme.typography.titleSmall,
                    rightContent = {
                        IconButton(
                            imageVector = R.drawable.ic_communities.asVector(),
                            tint = AppTheme.colors.topIconTint,
                            backgroundColor = AppTheme.colors.topIconBackground,
                            hasRipple = true,
                            contentPadding = PaddingValues(8.dp),
                            onClick = {
                                viewModel.setNextDirectionRight()
                                viewModel.setContentStateSenses()
                            }
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
                    placeholder = R.string.common_search.asString(),
                    textStyle = AppTheme.typography.bodyLarge,
                    containerColor = AppTheme.colors.backgroundSecondary,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = AppTheme.colors.textSecondary
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (users.isNotEmpty()) {
                items(users) { user ->
                    UserCard(
                        fullName = user.fullName,
                        status = user.status,
                        nickname = user.nickname,
                        avatarId = user.avatarId,
                        token = token,
                        onCardClick = { viewModel.goToProfile(user.id, navController) }
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.contacts_screen_not_found.asString(),
                        textAlign = TextAlign.Center,
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SensesScreenContent(
    viewModel: CommunityViewModel,
    senses: List<MarketSense>,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit,
    regions: List<RegionHierarchy>,
    savedRegion: RegionHierarchy?
) {
    var showRegionsBottomSheet by rememberState { false }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    BackHandler {
        viewModel.setNextDirectionLeft()
        viewModel.setContentStateContacts()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = savedRegion?.code
                        ?: R.string.senses_screen_all_regions.asString(),
                    textStyle = AppTheme.typography.titleSmall,
                    onTextClick = { showRegionsBottomSheet = true },
                    nearTextContent = {
                        val rotateValue by remember {
                            derivedStateOf { if (showRegionsBottomSheet) 0f else -90f }
                        }
                        val rotateValueAnimate by animateFloatAsState(rotateValue)
                        Icon(
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer { rotationZ = rotateValueAnimate },
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = AppTheme.colors.textPrimary
                        )
                    },
                    leftContent = {
                        IconButton(
                            modifier = Modifier.rotate(180f),
                            imageVector = R.drawable.ic_arrow.asVector(),
                            tint = AppTheme.colors.topIconTint,
                            backgroundColor = AppTheme.colors.topIconBackground,
                            hasRipple = true,
                            contentPadding = PaddingValues(8.dp),
                            onClick = {
                                viewModel.setNextDirectionLeft()
                                viewModel.setContentStateContacts()
                            }
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
                    placeholder = R.string.common_search.asString(),
                    textStyle = AppTheme.typography.bodyLarge,
                    containerColor = AppTheme.colors.backgroundSecondary,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = AppTheme.colors.textSecondary
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (senses.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = Modifier.weight(2f),
                            text = R.string.senses_screen_sense.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = R.string.senses_screen_score.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = R.string.senses_screen_dynamic.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1,
                            textAlign = TextAlign.End
                        )
                    }
                }
                items(senses) { sense ->
                    SenseCard(
                        code = sense.code,
                        name = sense.name,
                        rating = sense.rating,
                        dynamic = sense.dynamic,
                        onCardClick = {
                            viewModel.updateDataForContentStateIdeologs(
                                savedRegion?.let { "${it.code}:${it.path}" } ?: "",
                                sense.code
                            )
                            viewModel.setNextDirectionRight()
                            viewModel.setContentStateIdeologs()
                        }
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.senses_screen_not_found.asString(),
                        textAlign = TextAlign.Center,
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
                    )
                }
            }
        }
    }

    RegionsBottomSheet(
        viewModel = viewModel,
        regions = regions,
        savedRegion = savedRegion,
        search = TextFieldValue(),
        onSearchChange = {},
        show = showRegionsBottomSheet,
        onDismiss = {
            scope.launch {
                bottomSheetState.hide()
                showRegionsBottomSheet = false
            }
        },
        bottomSheetState = bottomSheetState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegionsBottomSheet(
    viewModel: CommunityViewModel,
    regions: List<RegionHierarchy>,
    savedRegion: RegionHierarchy?,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit,
    show: Boolean,
    onDismiss: () -> Unit,
    bottomSheetState: SheetState
) {
    if (!show) return

    var selectedRegion by rememberState { savedRegion }

    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = {
            onDismiss()
        },
        containerColor = AppTheme.colors.backgroundPrimary,
        contentColor = Color.Unspecified,
        scrimColor = Color.Transparent,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppTheme.colors.textPrimary) }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            containerColor = AppTheme.colors.backgroundPrimary,
            topBar = {
                Column {
                    CommonTopBar(
                        textTitle = selectedRegion?.code
                            ?: R.string.regions_screen_all_regions.asString(),
                        textStyle = AppTheme.typography.titleSmall,
                        leftContent = {
                            IconButton(
                                imageVector = R.drawable.ic_cross.asVector(),
                                tint = AppTheme.colors.topIconTint,
                                backgroundColor = AppTheme.colors.topIconBackground,
                                hasRipple = true,
                                contentPadding = PaddingValues(8.dp),
                                onClick = {
                                    onDismiss()
                                }
                            )
                        },
                        rightContent = {
                            IconButton(
                                imageVector = R.drawable.ic_add.asVector(),
                                tint = AppTheme.colors.topIconTint,
                                backgroundColor = AppTheme.colors.topIconBackground,
                                hasRipple = true,
                                contentPadding = PaddingValues(8.dp),
                                onClick = {
                                    onDismiss()
                                    viewModel.saveRegion(selectedRegion)
                                }
                            )
                        }
                    )
                    InputTextField(
                        modifier = Modifier.padding(16.dp),
                        value = search,
                        onValueChange = onSearchChange,
                        placeholder = R.string.common_search.asString(),
                        textStyle = AppTheme.typography.bodyLarge,
                        containerColor = AppTheme.colors.backgroundSecondary,
                        leadingIcon = {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = AppTheme.colors.textSecondary
                            )
                        }
                    )
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding()
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                if (regions.isNotEmpty()) {
                    regionsSection(
                        regions = regions,
                        selectedRegion = selectedRegion,
                        onRegionSelect = { selectedRegion = it }
                    ) { region, showDropdown ->
                        RegionsSection(
                            regions = region.subregions,
                            selectedRegion = selectedRegion,
                            onRegionSelect = { selectedRegion = it }
                        )
                    }
                } else {
                    item {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.default_padding)),
                            text = R.string.regions_screen_not_found.asString(),
                            textAlign = TextAlign.Center,
                            color = AppTheme.colors.textSecondary,
                            style = AppTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IdeologsScreenContent(
    viewModel: CommunityViewModel,
    ideologs: List<Ideolog>,
    ideologsRegionPath: String?,
    ideologsSenseCode: String?,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit,
    navController: NavHostController,
    token: String
) {
    LaunchedEffect(Unit) {
        viewModel.getIdeologs()
    }

    BackHandler {
        viewModel.setNextDirectionLeft()
        viewModel.setContentStateSenses()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = if (ideologsRegionPath.isNullOrEmpty()) R.string.ideologs_screen_all_regions.asString()
                    else ideologsRegionPath.split(":").first(),
                    textStyle = AppTheme.typography.titleSmall,
                    leftContent = {
                        IconButton(
                            modifier = Modifier.rotate(180f),
                            imageVector = R.drawable.ic_arrow.asVector(),
                            tint = AppTheme.colors.topIconTint,
                            backgroundColor = AppTheme.colors.topIconBackground,
                            hasRipple = true,
                            contentPadding = PaddingValues(8.dp),
                            onClick = {
                                viewModel.setNextDirectionLeft()
                                viewModel.setContentStateSenses()
                            }
                        )
                    },
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
                    placeholder = R.string.common_search.asString(),
                    textStyle = AppTheme.typography.bodyLarge,
                    containerColor = AppTheme.colors.backgroundSecondary,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = AppTheme.colors.textSecondary
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (ideologs.isNotEmpty()) {
                items(ideologs) { user ->
                    UserCard(
                        fullName = user.name,
                        status = user.status,
                        nickname = user.nickname,
                        rating = user.rating,
                        avatarId = user.avatarId,
                        token = token,
                        onCardClick = { viewModel.goToProfile(user.id, navController) }
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.ideologs_screen_not_found.asString(),
                        textAlign = TextAlign.Center,
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RegionItem(
    region: RegionHierarchy,
    selectedRegion: RegionHierarchy?,
    onRegionSelect: (RegionHierarchy) -> Unit,
    underContent: @Composable (showDropdown: Boolean) -> Unit
) {
    var showDropdown by rememberState {
        region.code in (selectedRegion?.path?.split(":") ?: emptyList())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RegionCard(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (selectedRegion?.id == region.id) Modifier.border(
                        width = 1.dp,
                        color = AppTheme.colors.pink100,
                        shape = RoundedCornerShape(8.dp)
                    ) else Modifier
                ),
            code = region.code,
            name = region.name,
            score = region.score,
            onCardClick = {
                onRegionSelect(region)
                showDropdown = !showDropdown
            }
        )
        if (region.subregions.isNotEmpty()) {
            val rotateValue by remember { derivedStateOf { if (showDropdown) 0f else -90f } }
            val rotateValueAnimate by animateFloatAsState(rotateValue)
            Icon(
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = rotateValueAnimate },
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = AppTheme.colors.pink100
            )
        }
    }
    underContent(showDropdown)
}

@Composable
private fun RegionsSection(
    regions: List<RegionHierarchy>,
    selectedRegion: RegionHierarchy?,
    onRegionSelect: (RegionHierarchy) -> Unit
) {
    regions.forEach { region ->
        RegionItem(region, selectedRegion, onRegionSelect) { showDropdown ->
            if (region.subregions.isNotEmpty()) {
                AnimatedVisibility(showDropdown) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RegionsSection(region.subregions, selectedRegion, onRegionSelect)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.regionsSection(
    regions: List<RegionHierarchy>,
    selectedRegion: RegionHierarchy?,
    onRegionSelect: (RegionHierarchy) -> Unit,
    content: @Composable LazyItemScope.(region: RegionHierarchy, showDropDown: Boolean) -> Unit
) {
    items(regions) { region ->
        RegionItem(region, selectedRegion, onRegionSelect) { showDropdown ->
            if (region.subregions.isNotEmpty()) {
                AnimatedVisibility(showDropdown) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        content(this@items, region, showDropdown)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserCard(
    status: String,
    fullName: String,
    nickname: String,
    avatarId: String,
    token: String,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Int? = null,
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            model = ImageRequest.Builder(context).apply {
                crossfade(true)
                addHeader(
                    "Authorization",
                    "Bearer $token"
                )
                data(R.string.api_file.asString(avatarId))
            }.build(),
            placeholder = R.drawable.ic_avatar.asPainter(),
            error = R.drawable.ic_avatar.asPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row {
                Text(
                    modifier = Modifier.weight(8f),
                    text = fullName,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                rating?.let {
                    Text(
                        modifier = Modifier.weight(2f),
                        text = rating.toString(),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.pink100,
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
            if (status.isNotBlank()) {
                Text(
                    text = status,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "@$nickname",
                style = AppTheme.typography.caption2,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SenseCard(
    code: String,
    name: String,
    rating: Int,
    dynamic: Double,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(2f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = code,
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
            Text(
                text = name,
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textPrimary,
                maxLines = 1
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = rating.toString(),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary,
            maxLines = 1
        )
        Text(
            modifier = Modifier.weight(1f),
            text = "${dynamic.toString().format("%.1f")}%",
            style = AppTheme.typography.titleMedium,
            color = if (dynamic >= 0.0) AppTheme.colors.green
            else AppTheme.colors.textSecondary,
            maxLines = 1,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun RegionCard(
    code: String,
    name: String,
    score: Int,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = code,
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
            Text(
                text = name,
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textPrimary,
                maxLines = 1
            )
        }
        Text(
            text = score.toString(),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary,
            maxLines = 1
        )
    }
}