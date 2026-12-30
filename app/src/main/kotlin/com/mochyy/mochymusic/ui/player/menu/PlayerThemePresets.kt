package com.mochyy.mochymusic.ui.player.menu

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.DefaultPlayerCoverStyle
import com.mochyy.mochymusic.constants.DiscRotatingAnimationKey
import com.mochyy.mochymusic.constants.ElegantControls
import com.mochyy.mochymusic.constants.ElegantControlsKey
import com.mochyy.mochymusic.constants.EliteDiscmanKey
import com.mochyy.mochymusic.constants.PlayerCoverStyle
import com.mochyy.mochymusic.constants.PlayerCoverStyleKey
import com.mochyy.mochymusic.constants.PlayerStyle
import com.mochyy.mochymusic.constants.PlayerStyleKey
import com.mochyy.mochymusic.constants.VinylSpeedKey
import com.mochyy.mochymusic.ui.component.AppSwitch
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.player.PressScaleActionButton
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference

internal enum class PlayerPreset(
    @StringRes val title: Int,
    val style: PlayerStyle = PlayerStyle.FLAGSHIP,
    val cover: PlayerCoverStyle? = null,
    val controls: ElegantControls = ElegantControls.OFF,
    val discman: Boolean = false,
) {
    ORIGINAL(R.string.final_player_style_flagship),
    MODERN(R.string.elegant_modern, cover = PlayerCoverStyle.SQUARED, controls = ElegantControls.MODERN),
    VINTAGE(R.string.elegant_vintage, cover = PlayerCoverStyle.SQUARED, controls = ElegantControls.VINTAGE),
    CLASSIC(R.string.elegant_classic, cover = PlayerCoverStyle.SQUARED, controls = ElegantControls.CLASSIC),
    VINYL(R.string.elite_vinyl, cover = PlayerCoverStyle.DISC_SMALL_LABEL),
    PICTURE(R.string.elite_picture, cover = PlayerCoverStyle.DISC_SMALL_FULL),
    POSTER(R.string.final_player_style_poster, style = PlayerStyle.POSTER),
    DISCMAN(R.string.elite_discman, cover = PlayerCoverStyle.DISC_SMALL_FULL, discman = true),
}

/** Shortcut beside the player's heart: opens the Elite-themed player selector straight over the player. */
@Composable
internal fun PlayerPresetsButton(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.primary
    PressScaleActionButton(
        icon = R.drawable.palette,
        tint = accent,
        containerColor = accent.copy(alpha = 0.16f),
        onClick = { open = true },
        hasShadow = false,
        modifier = modifier,
    )
    if (open) {
        PlayerPresetsDialog(onDismiss = { open = false })
    }
}

@Composable
internal fun PlayerPresetsDialog(
    onDismiss: () -> Unit,
    onPick: () -> Unit = {},
) {
    var style by rememberEnumPreference(PlayerStyleKey, PlayerStyle.FLAGSHIP)
    var cover by rememberEnumPreference(PlayerCoverStyleKey, DefaultPlayerCoverStyle)
    var discman by rememberPreference(EliteDiscmanKey, false)
    var controls by rememberEnumPreference(ElegantControlsKey, ElegantControls.OFF)
    var spin by rememberPreference(DiscRotatingAnimationKey, false)
    var rpm by rememberPreference(VinylSpeedKey, 5)
    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onSurface
    val card = MaterialTheme.colorScheme.surfaceVariant

    fun isSelected(preset: PlayerPreset): Boolean =
        if (preset.style == PlayerStyle.POSTER) {
            style == PlayerStyle.POSTER
        } else {
            style == PlayerStyle.FLAGSHIP &&
                controls == preset.controls &&
                cover == (preset.cover ?: DefaultPlayerCoverStyle) &&
                discman == preset.discman
        }

    fun pick(preset: PlayerPreset) {
        discman = preset.discman
        controls = preset.controls
        cover = preset.cover ?: DefaultPlayerCoverStyle
        style = preset.style
        onPick()
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(card)
                .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(28.dp))
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.palette),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.elite_players),
                    color = ink,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close), color = accent, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlayerPreset.entries.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { preset ->
                            PresetCard(
                                preset = preset,
                                selected = isSelected(preset),
                                accent = accent,
                                ink = ink,
                                onClick = { pick(preset) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.ps_cover_rotating),
                        color = ink.copy(alpha = 0.86f),
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (spin) {
                        TextButton(onClick = {
                            rpm = when (rpm) {
                                5 -> 33
                                33 -> 45
                                else -> 5
                            }
                        }) {
                            Text(stringResource(R.string.elite_rpm, rpm), color = accent, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    AppSwitch(
                        checked = spin,
                        onCheckedChange = { spin = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: PlayerPreset,
    selected: Boolean,
    accent: Color,
    ink: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(
                if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
            )
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.07f),
                shape = shape,
            )
            .clickable(indication = RemoteFocus, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        PresetPreview(preset = preset, accent = accent)
        Spacer(Modifier.width(9.dp))
        Text(
            text = stringResource(preset.title),
            color = if (selected) accent else ink,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun PresetPreview(preset: PlayerPreset, accent: Color) {
    val disc = preset.cover == PlayerCoverStyle.DISC_SMALL_LABEL || preset.cover == PlayerCoverStyle.DISC_SMALL_FULL
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.12f)),
    ) {
        when {
            preset == PlayerPreset.POSTER -> Box(
                Modifier
                    .size(width = 20.dp, height = 30.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent.copy(alpha = 0.62f)),
            )
            disc -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = if (preset == PlayerPreset.DISCMAN) 0.25f else 0.62f))
                        .border(
                            width = if (preset == PlayerPreset.DISCMAN) 2.dp else 0.dp,
                            color = if (preset == PlayerPreset.DISCMAN) accent.copy(alpha = 0.8f) else Color.Transparent,
                            shape = CircleShape,
                        ),
                ) {
                    Box(
                        Modifier
                            .size(if (preset == PlayerPreset.VINYL) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (preset == PlayerPreset.VINYL) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.8f)),
                    )
                }
            }
            preset == PlayerPreset.VINTAGE -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
            ) {
                Icon(
                    painter = painterResource(R.drawable.play),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp),
                )
            }
            else -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(if (preset == PlayerPreset.ORIGINAL) 9.dp else 6.dp))
                    .background(accent.copy(alpha = if (preset == PlayerPreset.ORIGINAL) 0.42f else 0.62f)),
            ) {
                Icon(
                    painter = painterResource(R.drawable.play),
                    contentDescription = null,
                    tint = if (preset == PlayerPreset.CLASSIC || preset == PlayerPreset.MODERN) Color.Black else Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}
