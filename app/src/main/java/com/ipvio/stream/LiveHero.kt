package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Big picture of the start page in the IBO arrangement: the selected channel with its name, category, running show and the
 * "Watch now" action, plus the way to the favorites. The picture of the channel fills the whole area (the last frame seen of
 * the channel, otherwise its logo on a colour glow), so the start page reads like a dashboard and not like a poster wall.
 *
 * [focused] is read here and not in the caller, so a focus change in the rows rebuilds only this block (not the whole screen).
 */
@Composable
fun LiveHero(
    live: List<Item>,
    focused: State<Item?>,
    heroH: Dp,
    header: @Composable (Modifier) -> Unit,
    onPlay: (Item) -> Unit,
    onFavorites: () -> Unit,
    onFocusTop: () -> Unit
) {
    val ctx = LocalContext.current
    val ch = HomeHeroLogic.pick(focused.value, History.ids, Library.favs, live) ?: return
    // Running show of the channel: the cached program is shown at once, the lookup runs in the background
    val epg by produceState(Epg.peek(ch), ch.id) {
        if (value == null) value = withContext(Dispatchers.Default) { Epg.now(ch) }
    }
    val now = Epg.current(epg ?: emptyList())
    val still = remember(ch.id, LiveStills.version) { LiveStills.model(ctx, ch) }
    val logo = Xmltv.logoFor(ch)
    val fav = Library.isFav(ch.id)
    Box(
        Modifier.fillMaxWidth().height(heroH).background(Bg).clipToBounds()
            .onFocusChanged { if (it.hasFocus) Billboard.cardFocus = false }
    ) {
        // Picture: the last frame of the channel fills the area; without one the logo on a colour glow of the channel
        if (still != null) {
            AsyncImage(still, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(colorFor(ch).copy(alpha = .55f), Bg), radius = 1700f)))
            if (logo != null) AsyncImage(
                logo, null,
                Modifier.align(Alignment.CenterEnd).padding(end = dpx(150)).fillMaxSize(0.42f),
                contentScale = ContentScale.Fit
            )
        }
        // Readability: dark on the left behind the text, dark at the top behind the header, dark at the bottom
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Bg, 0.3f to Bg.copy(alpha = .92f), 0.55f to Bg.copy(alpha = .5f), 0.8f to Color.Transparent)))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Bg.copy(alpha = .55f), 0.22f to Color.Transparent, 0.6f to Color.Transparent, 0.9f to Bg.copy(alpha = .85f), 1f to Bg)))
        header(Modifier.align(Alignment.TopStart))
        // As in the reference: the way to the favorites at the top right
        Box(Modifier.align(Alignment.TopEnd).padding(top = dpx(78), end = dpx(40))) {
            SmallPill(Lang.tr("Favoriten"), icon = AIcon.Heart) { onFavorites() }
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = dpx(39), bottom = dpx(30)).widthIn(max = dpx(920)),
            verticalArrangement = Arrangement.spacedBy(dpx(10))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                LiveBadge()
                if (ch.group.isNotBlank()) Text(
                    raw = true, text = ch.group.uppercase(), color = Tok.TextMid, fontSize = spx(17),
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            // Channel name, one line, smaller for long names (same steps as the title of the movie hero)
            val nameSp = BillboardLogic.titleSp(ch.title.length)
            Text(
                raw = true, text = ch.title, color = Tok.TextHi, fontSize = spx(nameSp), lineHeight = spx(nameSp + 8),
                fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            // Running show with its time and a progress line
            if (now != null) {
                Text(raw = true, text = now.title, color = Tok.TextMid, fontSize = spx(24), lineHeight = spx(30), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                    Text(raw = true, text = hhmm(now.start), color = Muted, fontSize = spx(16))
                    val frac = BillboardLogic.progress(System.currentTimeMillis() / 1000, now.start, now.end)
                    Box(Modifier.widthIn(max = dpx(420)).weight(1f).height(DS.ProgressHeight).background(DS.Overlay2)) {
                        Box(Modifier.fillMaxWidth(frac).height(DS.ProgressHeight).background(AccentMark))
                    }
                    Text(raw = true, text = hhmm(now.end), color = Muted, fontSize = spx(16))
                }
            }
            Row(
                Modifier.padding(top = dpx(10)).onFocusChanged { if (it.hasFocus) onFocusTop() },
                horizontalArrangement = Arrangement.spacedBy(dpx(16))
            ) {
                HeroButton(Lang.tr("Jetzt ansehen"), AIcon.Play, true, Modifier.focusRequester(ContentFocus.req), 52) { onPlay(ch) }
                HeroButton(
                    Lang.tr(if (fav) "Aus Favoriten entfernen" else "Zu Favoriten hinzufügen"),
                    if (fav) AIcon.HeartFilled else AIcon.Heart, false,
                    Modifier.focusRequester(HeroFocus.second), 52
                ) { Library.toggleFav(ctx, ch.id) }
            }
        }
    }
}
