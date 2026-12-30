// DiscCoverStack.kt

package com.mochyy.mochymusic.ui.player.customize

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.mochyy.mochymusic.ui.utils.stableStatusBars
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.mochyy.mochymusic.constants.EliteDiscmanKey
import com.mochyy.mochymusic.constants.VinylSpeedKey
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.rememberTextMeasurer
import com.mochyy.mochymusic.constants.DiscLabelContent
import com.mochyy.mochymusic.constants.DiscNameKey
import com.mochyy.mochymusic.constants.DiscRealisticModeKey
import com.mochyy.mochymusic.constants.DiscRotatingAnimationKey
import com.mochyy.mochymusic.constants.PlayerCoverStyle
import com.mochyy.mochymusic.ui.player.CarouselSong
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive

// on a tablet or an open foldable the turntable gets a narrower stage, so the record stays centred and clear of the status bar
internal fun turntableStageWidth(maxWidth: Float, maxHeight: Float, isWide: Boolean): Float =
    if (isWide) minOf(maxWidth * 0.58f, maxHeight * 0.70f) else minOf(maxWidth, maxHeight * 0.75f)

internal fun turntableLeftOffset(maxWidth: Float, stageWidth: Float, isWide: Boolean): Float =
    if (isWide) (maxWidth / 2f) - (0.162f * stageWidth) else (maxWidth - stageWidth) / 2f

internal fun turntableTopPadding(statusBarTop: Float, isWide: Boolean): Float =
    if (isWide) maxOf(statusBarTop + 16f, 36f) else maxOf(statusBarTop, 16f)

@Composable
fun DiscCoverStack(
    style: PlayerCoverStyle,
    artworkUrl: String?,
    mediaId: String,
    isPlaying: Boolean,
    spinActive: Boolean,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    // the player's row of songs the swipe and skips run along, without one in the editor and previews there's just the playing song's record still
    carousel: com.mochyy.mochymusic.ui.player.SongCarousel? = null,
    /** how much colour the records' pictures keep: greyer while paused */
    saturationProvider: () -> Float = { 1f },
) {
    val (rotatingEnabled) = rememberPreference(DiscRotatingAnimationKey, defaultValue = false)
    val (rpm) = rememberPreference(VinylSpeedKey, 5)
    val discman = style == PlayerCoverStyle.DISC_SMALL_FULL && rememberPreference(EliteDiscmanKey, false).value
    val (realistic) = rememberPreference(DiscRealisticModeKey, defaultValue = true)
    val (customName) = rememberPreference(DiscNameKey, defaultValue = "")
    val labelContent by com.mochyy.mochymusic.utils.rememberEnumPreference(
        com.mochyy.mochymusic.constants.DiscLabelContentKey,
        DiscLabelContent.CUSTOM,
    )
    val connection = com.mochyy.mochymusic.LocalPlayerConnection.current
    val track = connection?.uiState?.trackInfo?.collectAsState()?.value

    // what a record's label says, as chosen in the cover editor
    fun nameFor(slot: CarouselSong): String = when (labelContent) {
        DiscLabelContent.CUSTOM -> customName
        DiscLabelContent.MUSIC_NAME -> slot.title
        DiscLabelContent.ARTIST_NAME -> slot.artist
        DiscLabelContent.ALBUM_NAME -> slot.album
        DiscLabelContent.MUSIC_AND_ARTIST -> listOf(slot.title, slot.artist).filter { it.isNotBlank() }.joinToString(" · ")
        DiscLabelContent.NONE -> ""
    }

    // the row, the sogns either side of the playing one from the player's queue, one source for the records, cover, title and background so the record coming in is exactly the one that then plays
    val row = carousel?.takeIf { !editMode }?.slots.orEmpty()
    val candidates = row.ifEmpty {
        listOf(
            CarouselSong(
                uid = 0,
                mediaId = mediaId,
                artworkUrl = artworkUrl,
                title = track?.title.orEmpty(),
                artist = track?.artist.orEmpty(),
                album = track?.album.orEmpty(),
                step = carousel?.step ?: 0,
            )
        )
    }
    fun isCurrent(slot: CarouselSong) = carousel == null || slot.step == carousel.step

    // a record new to the row joins it once the row has come to rest and not while it slides, building it and drawing its surface into its layer is real work and done at rest off screen nothing waits for it
    val resting by remember(carousel) {
        derivedStateOf { carousel == null || carousel.position == carousel.step.toFloat() }
    }
    val shownBefore = remember { HashSet<Int>() }

    val angle = remember { mutableFloatStateOf(0f) }
    val lastFrameNanos = remember { mutableLongStateOf(0L) }
    val spinning = rotatingEnabled && isPlaying && spinActive
    LaunchedEffect(spinning, rpm) {
        if (!spinning) {
            lastFrameNanos.longValue = 0L
            return@LaunchedEffect
        }
        while (isActive) {
            withInfiniteAnimationFrameNanos { frameTimeNanos ->
                val previous = lastFrameNanos.longValue
                lastFrameNanos.longValue = frameTimeNanos
                if (previous != 0L) {
                    val deltaSeconds = (frameTimeNanos - previous) / 1_000_000_000f
                    angle.floatValue = (angle.floatValue + rpm.coerceIn(1, 45) * 6f * deltaSeconds).mod(360f)
                }
            }
        }
    }

    val measurer = rememberTextMeasurer(cacheSize = 96)

    BoxWithConstraints(modifier = modifier) {
        val wideTurntable = style == PlayerCoverStyle.TURNTABLE && maxWidth >= 500.dp
        // the wide stage only has room for the playing record, phones keep the row sliding in either side
        val slots = if (wideTurntable) {
            candidates.filter { isCurrent(it) }
        } else {
            candidates.filter { isCurrent(it) || it.uid in shownBefore || resting }
        }
        shownBefore.clear()
        slots.forEach { shownBefore += it.uid }

        val stageModifier = if (wideTurntable) {
            val statusBarTop = WindowInsets.stableStatusBars.asPaddingValues().calculateTopPadding()
            val stageWidth = turntableStageWidth(maxWidth.value, maxHeight.value, isWide = true).dp
            Modifier
                .offset(x = turntableLeftOffset(maxWidth.value, stageWidth.value, isWide = true).dp)
                .padding(top = turntableTopPadding(statusBarTop.value, isWide = true).dp)
                .width(stageWidth)
                .fillMaxHeight()
        } else {
            Modifier.fillMaxSize()
        }
        Box(modifier = stageModifier) {
            // the Turntable's arm stands on a slab the record sits over
            if (style == PlayerCoverStyle.TURNTABLE) TurntableBase(Modifier.fillMaxSize())

            for (slot in slots) {
                key(slot.uid) {
                    // a record keeps the picture it came in with, so it never reloads as it takes the middle
                    val art = remember { arrayOfNulls<String>(1) }
                    if (art[0] == null) art[0] = slot.artworkUrl
                    val shownArt = if (isCurrent(slot) && slot.mediaId == mediaId) artworkUrl ?: art[0] else art[0]
                    val placement = Modifier.fillMaxSize().then(
                        if (carousel == null || wideTurntable) Modifier else Modifier.graphicsLayer {
                            translationX = carousel.offsetOf(slot) * discSpacingPx(style, size)
                        },
                    )
                    if (discman) {
                        DiscmanCover(shownArt, placement, isPlaying && isCurrent(slot)) { angle.floatValue }
                    } else {
                        // the album card wants the album's cover, which isn't always the song's own picture
                        val albumArtwork = if (style.hasAlbumCard) rememberAlbumArtwork(slot.mediaId, shownArt) else shownArt
                        DiscCover(
                            style = style,
                            artworkUrl = shownArt,
                            discName = nameFor(slot),
                            albumArtworkUrl = albumArtwork,
                            realistic = realistic,
                            editMode = editMode && isCurrent(slot),
                            rotationProvider = { angle.floatValue },
                            textMeasurer = measurer,
                            saturationProvider = saturationProvider,
                            modifier = placement,
                        )
                    }
                }
            }

            if (style == PlayerCoverStyle.TURNTABLE) {
                TurntableArm(
                    active = spinActive,
                    interactive = !editMode,
                    awayProvider = { carousel?.away ?: 0f },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (style.hasTonearm) {
                DiscTonearm(
                    liftProvider = { ((carousel?.away ?: 0f) * 3f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun DiscmanCover(art: String?, modifier: Modifier, playing: Boolean, rotation: () -> Float) {
    val reflection = remember {
        Brush.sweepGradient(listOf(Color(0xFF554B83), Color(0xFFD4F8F7), Color(0xFF807C9B),
            Color(0xFFF5CEFF), Color(0xFF5D5B79), Color(0xFFC4B5FD), Color(0xFF554B83)))
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(Color(0xFF191921), r)
            drawCircle(Color(0xFF726A86), r * .985f, style = Stroke(r * .012f))
            drawCircle(reflection, r * .875f)
            drawCircle(Color.Black.copy(alpha = .42f), r * .805f, style = Stroke(r * .01f))
            drawArc(if (playing) Color(0xFF5EEAD4) else Color(0xFF79768D), 75f, 30f, false,
                center - androidx.compose.ui.geometry.Offset(r * .93f, r * .93f),
                androidx.compose.ui.geometry.Size(r * 1.86f, r * 1.86f), style = Stroke(r * .03f))
        }
        coil3.compose.AsyncImage(
            model = art, contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.aspectRatio(1f).graphicsLayer {
                scaleX = .72f
                scaleY = .72f
                shape = androidx.compose.foundation.shape.CircleShape
                clip = true
                rotationZ = rotation()
            },
        )
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(reflection, r * .19f)
            drawCircle(Color(0xFF09090D), r * .10f)
        }
    }
}

// how far apart the records in the row sit for a box, enough that at rest the ones either side are just past the screen's edges
internal fun discSpacingPx(style: PlayerCoverStyle, size: androidx.compose.ui.geometry.Size): Float {
    val (center, radius) = discCircleIn(style, size)
    val margin = size.width * 0.08f
    return kotlin.math.max(size.width - center.x + radius, center.x + radius) + margin
}

private val PlayerCoverStyle.hasAlbumCard: Boolean get() = discGeometryFor(this).albumCard != null

/** album covers already looked up, by song */
private val albumArtworkCache = java.util.concurrent.ConcurrentHashMap<String, String>()

// the cover of the album the song is on, from the library first then youtube's album page, falling back to the song's own artwork
@Composable
internal fun rememberAlbumArtwork(mediaId: String, fallback: String?): String? {
    val database = com.mochyy.mochymusic.LocalDatabase.current
    val found by androidx.compose.runtime.produceState(albumArtworkCache[mediaId], mediaId) {
        if (mediaId.isBlank() || albumArtworkCache.containsKey(mediaId)) {
            value = albumArtworkCache[mediaId]
            return@produceState
        }
        val url = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val song = database.song(mediaId).first()
                song?.album?.thumbnailUrl
                    ?: song?.song?.albumId?.let { albumId ->
                        database.album(albumId).first()?.album?.thumbnailUrl
                            ?: com.mochyy.mochymusic.backend.CatalogBackend.album(albumId, withSongs = false).getOrNull()?.album?.thumbnail
                    }
            }.getOrNull()
        }
        if (url != null) albumArtworkCache[mediaId] = url
        value = url
    }
    return found ?: fallback
}
