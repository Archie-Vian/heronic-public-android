package ru.axas.heronic.screens.idea.edit.content

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.api.idea.IdeaContact
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.models.local.IdeaDetailsType
import ru.axas.heronic.screens.common.DismissibleItem
import ru.axas.heronic.screens.common.user.UserCardWithEditableTitle
import ru.axas.heronic.screens.idea.IdeaPrincipleItem
import ru.axas.heronic.screens.idea.IdeaResourceItem
import ru.axas.heronic.screens.idea.edit.NewIdeaScreenState
import ru.axas.heronic.screens.idea.edit.NewIdeaViewModel
import ru.axas.heronic.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewIdeaDetailsScreen(
    viewModel: NewIdeaViewModel,
    viewState: NewIdeaScreenState,
    navController: NavHostController,
    makeMessage: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val selectedDetailsType by rememberUpdatedState(viewState.selectedDetailsType)
    var showBottomSheet by rememberState { false }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = R.string.new_idea_screen_title.asString(),
                textStyle = AppTheme.typography.titleSmall,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .padding(dimensionResource(R.dimen.default_padding)),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = AppTheme.colors.backgroundSecondary,
                        shape = RoundedCornerShape(8.dp)
                    ),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DetailSectionRowTab(
                    textResId = R.string.idea_screen_principles_section,
                    detailsType = IdeaDetailsType.PRINCIPLES,
                    selectedDetailsType = selectedDetailsType,
                    onTabSelect = {
                        viewModel.selectDetailsType(it)
                        scope.launch {
                            sheetState.hide()
                            showBottomSheet = false
                        }
                    }
                )
                DetailSectionRowTab(
                    textResId = R.string.idea_screen_resources_section,
                    detailsType = IdeaDetailsType.RESOURCES,
                    selectedDetailsType = selectedDetailsType,
                    onTabSelect = {
                        viewModel.selectDetailsType(it)
                        scope.launch {
                            sheetState.hide()
                            showBottomSheet = false
                        }
                    }
                )
                DetailSectionRowTab(
                    textResId = R.string.idea_screen_contacts_section,
                    detailsType = IdeaDetailsType.CONTACTS,
                    selectedDetailsType = selectedDetailsType,
                    onTabSelect = {
                        viewModel.selectDetailsType(it)
                        scope.launch {
                            sheetState.hide()
                            showBottomSheet = false
                        }
                    }
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.default_padding))
            ) {
                detailsSection(
                    selectedActivityType = selectedDetailsType,
                    principles = viewState.principles,
                    resources = viewState.resources,
                    contacts = viewState.contacts,
                    navController = navController,
                    viewModel = viewModel,
                    token = viewState.token,
                    onItemEdit = {
                        scope.launch {
                            sheetState.show()
                            showBottomSheet = true
                        }
                    },
                    onItemSave = {
                        scope.launch {
                            sheetState.hide()
                            showBottomSheet = false
                        }
                    }
                )
            }
        }
    }
}

private fun LazyListScope.detailsSection(
    selectedActivityType: IdeaDetailsType,
    principles: List<IdeaPrinciple>,
    resources: List<IdeaResource>,
    contacts: List<IdeaContact>,
    navController: NavHostController,
    viewModel: NewIdeaViewModel,
    token: String,
    onItemEdit: () -> Unit,
    onItemSave: () -> Unit
) {
    when (selectedActivityType) {
        IdeaDetailsType.PRINCIPLES -> {
            ideaSectionPrinciples(viewModel, principles)
        }

        IdeaDetailsType.RESOURCES -> {
            ideaSectionResources(viewModel, resources, token)
        }

        IdeaDetailsType.CONTACTS -> {
            ideaSectionContacts(contacts, navController, viewModel, token)
        }
    }
}

@Composable
private fun RowScope.DetailSectionRowTab(
    @StringRes textResId: Int,
    detailsType: IdeaDetailsType,
    selectedDetailsType: IdeaDetailsType,
    onTabSelect: (IdeaDetailsType) -> Unit
) {
    @Composable
    fun getBackgroundColor(expected: IdeaDetailsType, actual: IdeaDetailsType): Color {
        return if (expected == actual) AppTheme.colors.backgroundPrimary
        else AppTheme.colors.backgroundSecondary
    }

    @Composable
    fun getContentColor(expected: IdeaDetailsType, actual: IdeaDetailsType): Color {
        return if (expected == actual) AppTheme.colors.pink100
        else AppTheme.colors.textSecondary
    }

    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(AppTheme.shape.smallAll)
            .background(getBackgroundColor(selectedDetailsType, detailsType))
            .clickableNoRipple { onTabSelect(detailsType) }
            .padding(vertical = 8.dp)
            .weight(1f)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = textResId.asString(),
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = AppTheme.typography.bodyLarge,
            color = getContentColor(selectedDetailsType, detailsType)
        )
    }
}

private fun LazyListScope.ideaSectionPrinciples(
    viewModel: NewIdeaViewModel,
    principles: List<IdeaPrinciple>
) {
    if (principles.isNotEmpty()) {
        items(principles) { principle ->
            // Обёртка для свайпа
            DismissibleItem(
                item = principle,
                onDelete = { deletedPrinciple ->
                    viewModel.removePrinciple(deletedPrinciple.id)
                },
                content = {
                    IdeaPrincipleItem(
                        principle = principle,
                        onEdit = { name, description ->
                            viewModel.updatePrinciple(
                                principle.copy(name = name, description = description)
                            )
                        }
                    )
                }
            )
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = R.string.idea_screen_empty_principles.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.default_padding))
                .clip(RoundedCornerShape(8.dp))
                .clickableRipple(onClick = {
                    viewModel.addPrinciple()
                })
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.values_cross_size))
                    .rotate(45f),
                painter = painterResource(R.drawable.ic_cross),
                contentDescription = "",
                tint = AppTheme.colors.pink100
            )

            Text(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                text = R.string.new_meeting_screen_add_principle.asString(),
                color = AppTheme.colors.pink100,
                style = AppTheme.typography.button
            )
        }
    }
}

private fun LazyListScope.ideaSectionResources(
    viewModel: NewIdeaViewModel,
    resources: List<IdeaResource>,
    token: String,
) {
    if (resources.isNotEmpty()) {
        items(resources) { resource ->
            val context = LocalContext.current
            // Обёртка для свайпа
            DismissibleItem(
                item = resource,
                onDelete = { deletedPrinciple ->
                    viewModel.removeResource(deletedPrinciple.id)
                },
                content = {
                    IdeaResourceItem(
                        resource = resource,
                        onEdit = { name, link ->
                            viewModel.updateResource(
                                resource.copy(name = name, link = link)
                            )
                        },
                        uploadResource = { path, resourceId ->
                            viewModel.uploadResource(
                                path,
                                resourceId,
                                context,
                            )
                        },
                        token = token
                    )
                }
            )
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = R.string.idea_screen_empty_principles.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.default_padding))
                .clip(RoundedCornerShape(8.dp))
                .clickableRipple(onClick = { viewModel.addResource() })
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.values_cross_size))
                    .rotate(45f),
                painter = painterResource(R.drawable.ic_cross),
                contentDescription = "",
                tint = AppTheme.colors.pink100
            )
            Text(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                text = R.string.new_meeting_screen_add_resource.asString(),
                color = AppTheme.colors.pink100,
                style = AppTheme.typography.button
            )
        }
    }
}

private fun LazyListScope.ideaSectionContacts(
    contacts: List<IdeaContact>,
    navController: NavHostController,
    viewModel: NewIdeaViewModel,
    token: String
) {
    if (contacts.isNotEmpty()) {
        items(contacts) { contact ->

            DismissibleItem(
                item = contact,
                onDelete = { deletedPrinciple ->
                    viewModel.selectUser(deletedPrinciple.user.id)
                },
                content = {
                    UserCardWithEditableTitle(
                        fullName = contact.user.fullName,
                        status = contact.title.ifEmpty { contact.user.status },
                        nickname = contact.user.nickname,
                        avatarId = contact.user.avatarId,
                        token = token,
                        onCardClick = { viewModel.goToProfile(contact.user.id, navController) },
                        assignNewTitle = { title -> viewModel.updateContact(contact.copy(title = title)) }
                    )
                }
            )
        }
    } else {
        item {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = R.string.idea_screen_empty_contacts.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.default_padding))
                .clip(RoundedCornerShape(8.dp))
                .clickableRipple(onClick = {
                    viewModel.nextState()
                })
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.values_cross_size))
                    .rotate(45f),
                painter = painterResource(R.drawable.ic_cross),
                contentDescription = "",
                tint = AppTheme.colors.pink100
            )

            Text(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                text = R.string.new_meeting_screen_add_contact.asString(),
                color = AppTheme.colors.pink100,
                style = AppTheme.typography.button
            )
        }
    }
}