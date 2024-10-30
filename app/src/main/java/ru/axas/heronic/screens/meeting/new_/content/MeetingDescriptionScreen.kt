package ru.axas.heronic.screens.meeting.new_.content

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CropCamera
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.screens.meeting.new_.NewMeetingScreenState
import ru.axas.heronic.screens.meeting.new_.NewMeetingViewModel
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun MeetingDescriptionScreen(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val descriptionLimiter = 500
    var alertGetImage by remember { mutableStateOf(false) }
    var headerBitmap: ImageBitmap? by remember { mutableStateOf(null) }
    val context = LocalContext.current

    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_new_meeting),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_record_promo),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onNextClick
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
                .background(ThemeHeronic.colors.notificationsBackground)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.title_new_meeting_desc),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.titleMedium
            )

            InputTextField(
                value = viewState.title,
                onValueChange = viewModel::updateTitle,
                placeholder = stringResource(R.string.holder_title),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                focusedContainerColor = ThemeHeronic.colors.primary,
                disabledContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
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
                placeholder = stringResource(R.string.holder_description),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                focusedContainerColor = ThemeHeronic.colors.primary,
                disabledContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            if (headerBitmap != null) {
                Box(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.gesture_photo_height))
                        .fillMaxWidth()
                        .clip(ThemeHeronic.shape.smallAll)
                        .border(
                            width = dimensionResource(R.dimen.line_height),
                            color = ThemeHeronic.colors.secondary,
                            shape = ThemeHeronic.shape.smallAll
                        )
                ) {
                    headerBitmap?.let {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            bitmap = it,
                            contentDescription = "Cropping image",
                            contentScale = ContentScale.Crop
                        )
                    }
                    Icon(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(dimensionResource(R.dimen.default_padding) / 2)
                            .size(20.dp)
                            .background(
                                color = ThemeHeronic.colors.primary.copy(alpha = 0.8f),
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                onDeleteHeader()
                                headerBitmap = null
                            }
                            .padding(4.dp),
                        painter = painterResource(R.drawable.ic_cross),
                        tint = ThemeHeronic.colors.onPrimaryVariant,
                        contentDescription = "remove gesture photo"
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = ThemeHeronic.colors.primary,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .clickableRipple { alertGetImage = true }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_image),
                        contentDescription = "add photo",
                        tint = ThemeHeronic.colors.secondary
                    )

                    Text(
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
                        text = stringResource(R.string.text_card_header),
                        style = ThemeHeronic.typography.button,
                        color = ThemeHeronic.colors.secondary
                    )
                }
            }
        }
    }

    if (alertGetImage) {
        CropCamera(
            onCropBitmap = { headerBitmap = it },
            onCropFilePath = { /*TODO*/ },
            onDismiss = { alertGetImage = false }
        )
    }
}
