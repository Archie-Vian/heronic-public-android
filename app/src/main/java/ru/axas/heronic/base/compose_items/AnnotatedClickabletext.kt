package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.axas.heronic.R
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun AnnotatedClickableTextAgree(
    modifier: Modifier = Modifier
) {
    val agreementUrl = "https://example.com/terms"
    val uriHandler = LocalUriHandler.current

    val annotatedText = buildAnnotatedString {
        withStyle(style = SpanStyle(color = ThemeHeronic.colors.onPrimaryVariant)){
            append(
                stringResource(R.string.text_agreement_start)
            )
        }
        withStyle(style = SpanStyle(color = ThemeHeronic.colors.secondary)) {
            appendLink(stringResource(R.string.text_agreement), agreementUrl)
        }
        withStyle(style = SpanStyle(color = ThemeHeronic.colors.onPrimaryVariant)){
            append(
                stringResource(R.string.text_agreement_end)
            )
        }
    }

    ClickableText(
        modifier = modifier,
        text = annotatedText,
        style = TextStyle(
            color = ThemeHeronic.colors.onPrimaryVariant,
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 12.sp,
            fontWeight = FontWeight.W400
        ),
        onClick = { offset ->
            annotatedText.onLinkClick(offset) { link ->
                println("Clicked URL: $link")
                uriHandler.openUri(link)
            }
        }
    )
}


fun AnnotatedString.Builder.appendLink(linkText: String, linkUrl: String) {
    pushStringAnnotation(tag = linkUrl, annotation = linkUrl)
    append(linkText)
    pop()
}

fun AnnotatedString.onLinkClick(offset: Int, onClick: (String) -> Unit) {
    getStringAnnotations(start = offset, end = offset).firstOrNull()?.let {
        onClick(it.item)
    }
}