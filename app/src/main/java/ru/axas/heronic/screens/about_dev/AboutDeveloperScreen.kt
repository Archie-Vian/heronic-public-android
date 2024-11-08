package ru.axas.heronic.screens.about_dev

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class AboutDeveloperScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<AboutDeveloperViewModel>(navController, entry)
        val context = LocalContext.current
        val uriHandler = rememberOpenIntentUrl()

        AboutDeveloperContent(
            onBackClick = viewModel::goBackStack,
            onContactDeveloperClick = {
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
            onLeaveCommentClick = {
//                if (!uriHandler.invoke(context.getString(R.string.intent_link_market), context.packageName))
//                    uriHandler.invoke(context.getString(R.string.intent_link_market_https), context.packageName)
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutDeveloperContent(
    onBackClick: () -> Unit = {},
    onContactDeveloperClick: () -> Unit = {},
    onLeaveCommentClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .background(ThemeHeronic.colors.backgroundPrimary)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopPanelBack(
            text = R.string.about_developer_title.asString(),
            containerColor = ThemeHeronic.colors.backgroundPrimary,
            onBackClick = onBackClick
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ThemeHeronic.colors.pink100)
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(dimensionResource(R.dimen.dev_heronic_logo_size))
                    .padding(vertical = 8.dp),
                painter = painterResource(R.drawable.ic_heronic_logo),
                contentDescription = "",
                tint = ThemeHeronic.colors.onPink100
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.bodyMedium,
                color = ThemeHeronic.colors.textSecondary,
                text = R.string.about_developer_developed.asString()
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
                        colorFilter = ColorFilter.tint(ThemeHeronic.colors.textPrimary)
                    )
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.bodyMedium,
                color = ThemeHeronic.colors.textSecondary,
                text = R.string.about_developer_version.asString(BuildConfig.VERSION_NAME)
            )

            RowButtonDev(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding))
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = R.string.about_developer_contact.asString(),
                onClick = onContactDeveloperClick,
                image = painterResource(R.drawable.ic_email_info),
                borderColor = ThemeHeronic.colors.textSecondary
            )

            RowButtonDev(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                text = R.string.about_developer_feedback.asString(),
                onClick = onLeaveCommentClick,
                image = painterResource(R.drawable.ic_like),
                contentColor = ThemeHeronic.colors.pink100,
                borderColor = ThemeHeronic.colors.pink100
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
                    color = ThemeHeronic.colors.textSecondary,
                    text = R.string.about_developer_privacy_policy.asString(),
                    textDecoration = TextDecoration.Underline
                )

                Text(
                    modifier = Modifier.fillMaxWidth(),
                    style = ThemeHeronic.typography.bodyMedium,
                    color = ThemeHeronic.colors.textSecondary,
                    text = R.string.about_developer_terms_of_use.asString(),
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
    borderColor: Color,
    imageSize: Dp = dimensionResource(R.dimen.button_text_icon_size),
    contentColor: Color = ThemeHeronic.colors.textPrimary,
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
        containerColor = ThemeHeronic.colors.backgroundPrimary
    )
}