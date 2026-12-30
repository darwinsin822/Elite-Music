package com.mochyy.mochymusic.ui.player.flagship

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.ElegantControls
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.ui.component.tapOrHold
import com.mochyy.mochymusic.ui.player.HoldFastFactor
import com.mochyy.mochymusic.ui.player.HoldSlowFactor
import com.mochyy.mochymusic.ui.player.HoldSpeed
import com.mochyy.mochymusic.ui.player.models.TransportState

// Layouts inspired by Elegant / Metrolist (PlayerPrimaryControls, VintagePlayerControls
// and VintageClassicControls), repainted with Elite's Material palette and playback state.
@Composable
internal fun ElegantTransport(
    style: ElegantControls,
    connection: PlayerConnection,
    state: TransportState,
    hold: HoldSpeed,
    onPlayPause: () -> Unit,
    compact: Boolean,
    modifier: Modifier,
) {
    val modern = style == ElegantControls.MODERN
    val vintage = style == ElegantControls.VINTAGE
    val classic = style == ElegantControls.CLASSIC
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    val onSurface = colors.onSurface
    val ink = if (accent.luminance() > .18f) Color.Black else Color.White
    val highlight = accent
    val playing = state.isPlaying && state.playbackState != Player.STATE_ENDED
    val height = if (compact) 48.dp else 64.dp
    val pill = RoundedCornerShape(if (compact) 22.dp else 28.dp)
    val rowModifier = when {
        vintage -> modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 8.dp else 12.dp)
            .clip(pill)
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.24f), pill)
            .padding(horizontal = 4.dp)
        modern -> modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 8.dp else 12.dp)
            .clip(pill)
            .background(colors.surfaceVariant.copy(alpha = 0.64f))
            .padding(horizontal = 4.dp)
        else -> modifier.fillMaxWidth().padding(horizontal = if (compact) 0.dp else 12.dp)
    }
    Row(
        rowModifier,
        horizontalArrangement = Arrangement.spacedBy(if (modern) 6.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (classic) {
            IconButton(onClick = connection::toggleRepeat, modifier = Modifier.weight(1f)) {
                Icon(
                    painterResource(if (state.repeatMode == Player.REPEAT_MODE_ONE) R.drawable.repeat_one else R.drawable.repeat),
                    stringResource(R.string.repeat),
                    Modifier.size(24.dp),
                    tint = if (state.repeatMode == Player.REPEAT_MODE_OFF) onSurface.copy(alpha = .45f) else highlight,
                )
            }
        }
        val side = Modifier.weight(1f).height(height)
        ElegantSkip(side, if (vintage) accent else if (modern) highlight else onSurface, modern, vintage, classic, true, state.canSkipPrevious, hold, connection::seekToPrevious)
        Box(Modifier.weight(if (modern || classic) 1.4f else 1f), contentAlignment = Alignment.Center) {
            val surface = when {
                modern -> Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(22.dp))
                vintage -> Modifier.size(height).clip(CircleShape).border(1.dp, accent.copy(alpha = 0.70f), CircleShape)
                else -> Modifier.size(height).clip(CircleShape)
            }
            val fill = when {
                modern || classic -> accent
                vintage -> accent.copy(alpha = 0.20f)
                else -> Color.Transparent
            }
            val playInk = when (style) {
                ElegantControls.MODERN, ElegantControls.CLASSIC -> ink
                ElegantControls.VINTAGE -> highlight
                ElegantControls.OFF -> onSurface
            }
            Box(
                surface.background(fill)
                    .clickable(role = Role.Button, onClick = onPlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(if (playing) R.drawable.pause else R.drawable.play),
                    stringResource(if (playing) R.string.pause else R.string.play),
                    Modifier.size(if (modern || classic) 36.dp else if (vintage) 32.dp else 56.dp),
                    tint = playInk,
                )
            }
        }
        ElegantSkip(side, if (vintage) accent else if (modern) highlight else onSurface, modern, vintage, classic, false, state.canSkipNext, hold, connection::seekToNext)
        if (classic) {
            val track by connection.uiState.trackInfo.collectAsState()
            IconButton(onClick = connection::toggleLike, modifier = Modifier.weight(1f)) {
                Icon(
                    painterResource(if (track.liked) R.drawable.ic_untitled_heart else R.drawable.ic_untitled_heart_unfill),
                    stringResource(R.string.like),
                    Modifier.size(24.dp),
                    tint = if (track.liked) highlight else onSurface,
                )
            }
        }
    }
}

@Composable
private fun ElegantSkip(
    modifier: Modifier,
    highlight: Color,
    modern: Boolean,
    vintage: Boolean,
    classic: Boolean,
    previous: Boolean,
    enabled: Boolean,
    hold: HoldSpeed,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    val background = when {
        modern -> highlight.copy(alpha = .18f)
        vintage -> highlight.copy(alpha = .08f)
        else -> Color.Transparent
    }
    Box(
        modifier.clip(shape)
            .background(background)
            .tapOrHold(
                enabled = enabled,
                onTap = onClick,
                onHoldStart = { hold.start(if (previous) HoldSlowFactor else HoldFastFactor) },
                onHoldEnd = hold::end,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(if (previous) R.drawable.skip_previous else R.drawable.skip_next),
            stringResource(if (previous) R.string.previous else R.string.next),
            Modifier.size(if (modern || classic) 32.dp else if (vintage) 30.dp else 48.dp),
            tint = highlight.copy(alpha = if (enabled) 1f else .36f),
        )
    }
}
