package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.Credit
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.PlaceWeather
import io.github.information89.solstice.weather.ageOf

@Composable
internal fun RetryButton(onRetry: () -> Unit) {
    Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
}

/** What to say about an old forecast. Offline gives the time it is from, when that was today. */
@Composable
internal fun oldForecast(forecast: Forecast, about: PlaceWeather): String {
    val zone = forecast.place.zone
    val now = forecast.valid
    val from = about.fetchedAt?.takeIf {
        about.offline && now != null && ageOf(it, now) != null && it.atZone(zone).toLocalDate() == now.atZone(zone).toLocalDate()
    }
    return if (from == null) stringResource(R.string.stale)
    else stringResource(R.string.offline_from, formatting().time(from, zone))
}

/** How long ago the data was fetched, while that's under an hour. */
internal fun minutesOld(about: PlaceWeather): Long? {
    val from = about.fetchedAt ?: return null
    val at = about.readAt ?: return null
    return ageOf(from, at)?.toMinutes()?.coerceAtLeast(0)?.takeIf { it < 60 }
}

/** The data's age, then who it's from with a link to them and to their licence. */
@Composable
internal fun DataCredits(minutes: Long?, credits: List<Credit>, modifier: Modifier = Modifier) {
    val age = minutes?.let {
        if (it == 0L) stringResource(R.string.updated_now) else stringResource(R.string.updated, formatting().whole(it.toInt()))
    }
    if (age == null && credits.isEmpty()) return
    val uri = LocalUriHandler.current
    val styles = TextLinkStyles(SpanStyle(color = LocalContentColor.current, textDecoration = TextDecoration.Underline))
    // Without a browser the link does nothing.
    fun link(url: String) = LinkAnnotation.Url(url, styles) { runCatching { uri.openUri(url) } }
    val text = buildAnnotatedString {
        age?.let { append(it) }
        credits.forEach {
            if (length > 0) append(" · ")
            withLink(link(it.url)) { append(it.text) }
            append(", ")
            withLink(link(it.licenceUrl)) { append(it.licence) }
        }
    }
    Box(modifier.fillMaxWidth().heightIn(min = Layout.linkRow), Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
