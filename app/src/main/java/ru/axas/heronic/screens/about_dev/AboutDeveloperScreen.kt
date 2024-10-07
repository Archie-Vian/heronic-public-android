package ru.axas.heronic.screens.about_dev

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.BuildConfig
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonRowOutLine
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.rememberOpenIntentUrl
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.AboutDevGrey
import ru.axas.heronic.ui.theme.BorderWhite
import ru.axas.heronic.ui.theme.ThemeHeronic

class AboutDeveloperScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()
        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote)
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val model = hiltViewModelApp<AboutDeveloperViewModel>(navController, entry)
        val context = LocalContext.current
        val uriHandler = rememberOpenIntentUrl()
        AboutDeveloperContent(
            clickBack = model::goBackStack,
            clickOnContactDeveloper = {
                if (!uriHandler.invoke(
                        context.getString(R.string.intent_link_tg),
                        context.getString(R.string.iAXAS)
                    )
                ) {
                    uriHandler.invoke(
                        context.getString(R.string.intent_link_tg_https),
                        context.getString(R.string.iAXAS)
                    )
                }
            },
            clickOnLeaveComment = {
//                if (!uriHandler.invoke(context.getString(R.string.intent_link_market), context.packageName))
//                    uriHandler.invoke(context.getString(R.string.intent_link_market_https), context.packageName)
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutDeveloperContent(
    clickBack: () -> Unit = {},
    clickOnContactDeveloper: () -> Unit = {},
    clickOnLeaveComment: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .background(ThemeHeronic.colors.primary)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopPanelBack(
            text = stringResource(R.string.text_settings_about_dev),
            containerColor = ThemeHeronic.colors.primary,
            onClick = clickBack
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ThemeHeronic.colors.secondary)
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(dimensionResource(R.dimen.dev_heronic_logo_size))
                    .padding(vertical = 8.dp),
                painter = painterResource(R.drawable.ic_heronic_logo),
                contentDescription = "",
                tint = ThemeHeronic.colors.primary
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.bodyMedium,
                color = AboutDevGrey,
                text = stringResource(R.string.text_application_developed)
            )

            // image
            Box(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.default_padding))
                    .height(dimensionResource(R.dimen.axas_logo_height))
                    .width(dimensionResource(R.dimen.axas_logo_width))
                    .align(Alignment.CenterHorizontally)
                    .paint(
                        painter = painterResource(R.drawable.logo_axas),
                        colorFilter = ColorFilter.tint(ThemeHeronic.colors.onPrimary)
                    )
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.bodyMedium,
                color = AboutDevGrey,
                text = stringResource(R.string.text_app_version, BuildConfig.VERSION_NAME)
            )

            RowButtonDev(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding))
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_contact_dev),
                onClick = clickOnContactDeveloper,
                image = painterResource(R.drawable.ic_email_info),
            )

            RowButtonDev(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_leave_comment),
                onClick = clickOnLeaveComment,
                image = painterResource(R.drawable.ic_like),
                contentColor = ThemeHeronic.colors.secondary,
                borderColor = ThemeHeronic.colors.secondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    style = ThemeHeronic.typography.bodyMedium,
                    color = AboutDevGrey,
                    text = stringResource(R.string.settings_privacy_policy),
                    textDecoration = TextDecoration.Underline
                )

                Text(
                    modifier = Modifier.fillMaxWidth(),
                    style = ThemeHeronic.typography.bodyMedium,
                    color = AboutDevGrey,
                    text = stringResource(R.string.settings_terms_of_use),
                    textDecoration = TextDecoration.Underline
                )
            }
        }
    }
}

@Composable
private fun RowButtonDev(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    image: Painter,
    imageSize: Dp = dimensionResource(R.dimen.button_text_icon_size),
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    borderColor: Color = BorderWhite
) {
    ButtonRowOutLine(
        modifier = modifier,
        onClick = onClick,
        text = text,
        contentColor = contentColor,
        borderColor = borderColor,
        contentStart = {
            Icon(
                modifier = Modifier
                    .size(imageSize)
                    .padding(start = dimensionResource(R.dimen.default_padding)),
                painter = image,
                contentDescription = "",
                tint = contentColor
            )
        },
        textAlign = TextAlign.Start,
        styleContent = ThemeHeronic.typography.bodyLarge,
        containerColor = ThemeHeronic.colors.primary
    )
}
