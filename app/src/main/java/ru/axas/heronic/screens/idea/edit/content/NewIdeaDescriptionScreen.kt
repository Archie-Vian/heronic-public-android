package ru.axas.heronic.screens.idea.edit.content

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.idea.edit.NewIdeaScreenState
import ru.axas.heronic.screens.idea.edit.NewIdeaViewModel
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun NewIdeaDescriptionScreen(
    viewModel: NewIdeaViewModel,
    viewState: NewIdeaScreenState,
    makeMessage: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val descriptionLimiter = 500
    val context = LocalContext.current
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = R.string.new_meeting_screen_title.asString(),
                textStyle = AppTheme.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = R.string.new_meeting_screen_record_promo.asString(),
                onClick = onNextClick,
                backgroundColor = AppTheme.colors.pink100,
                contentColor = AppTheme.colors.onPink100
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
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = R.string.new_meeting_screen_think.asString(),
                textAlign = TextAlign.Center,
                style = AppTheme.typography.titleMedium,
                color = AppTheme.colors.textPrimary
            )

            InputTextField(
                value = viewState.title,
                onValueChange = viewModel::updateTitle,
                placeholder = R.string.new_meeting_screen_meeting_title.asString(),
                containerColor = AppTheme.colors.backgroundSecondary,
                textStyle = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            InputTextField(
                value = viewState.description,
                onValueChange = {
                    if (it.text.length <= descriptionLimiter) {
                        viewModel.updateDescription(it)
                    } else {
                        makeMessage(context.getString(R.string.holder_symbol_limit))
                    }
                },
                singleLine = false,
                supportingText = "${viewState.description.text.length}/$descriptionLimiter",
                placeholder = R.string.new_meeting_screen_meeting_description.asString(),
                containerColor = AppTheme.colors.backgroundSecondary,
                textStyle = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            // Ценности
            SensesSection(
                senseTags = viewState.senseTags.filter { it.selected },
                onSelectSenseTag = viewModel::selectSenseTag,
                onOpenSenses = viewModel::nextState
            )
        }
    }

}

@Composable
private fun SensesSection(
    onOpenSenses: () -> Unit,
    senseTags: List<SenseTag>,
    onSelectSenseTag: (code: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = R.string.new_meeting_screen_senses.asString(),
            color = AppTheme.colors.textPrimary,
            style = AppTheme.typography.titleMedium
        )

        if (senseTags.isNotEmpty()) {
            senseTags.forEach { sense ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppTheme.colors.backgroundSecondary,
                        value = TextFieldValue(sense.name),
                        readOnly = true,
                        onValueChange = {},
                        isEnabledBorder = false,
                        minLinesForeHeight = 2,
                        textColor = AppTheme.colors.textPrimary,
                        trailingIcon = {
                            Icon(
                                modifier = Modifier
                                    .background(
                                        color = AppTheme.colors.topIconBackground,
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickableRipple { onSelectSenseTag(sense.code) }
                                    .padding(8.dp)
                                    .size(16.dp),
                                painter = painterResource(R.drawable.ic_cross),
                                contentDescription = "",
                                tint = AppTheme.colors.topIconTint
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
                text = R.string.new_meeting_screen_empty_senses.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.default_padding))
            .clip(RoundedCornerShape(8.dp))
            .clickableRipple(onClick = onOpenSenses)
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
            text = R.string.new_meeting_screen_add_sense.asString(),
            color = AppTheme.colors.pink100,
            style = AppTheme.typography.button
        )
    }
}