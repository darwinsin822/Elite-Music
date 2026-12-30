package com.mochyy.mochymusic.ui.player.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.*
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.playback.ListeningPoints
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.utils.OfflineMode
import com.mochyy.mochymusic.utils.SongVersions
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ElitePlayerActions(id: String, connection: PlayerConnection, dismissMenu: () -> Unit) {
    val pinned by rememberEnumPreference(EliteQuickActionKey, EliteAction.POINTS)
    var active by rememberSaveable { mutableStateOf<EliteAction?>(null) }
    var versions by rememberSaveable(id) { mutableStateOf(false) }
    val offline by OfflineMode.state.collectAsState()
    val guest by connection.service.roomGuestMode.collectAsState()
    val casting = connection.service.castConnectionHandler?.isCasting?.collectAsState()?.value == true
    val loop by connection.service.listeningLoop.collectAsState()
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (action in remember(pinned) { listOf(pinned) + (EliteAction.entries - pinned) }) {
            FilterChip(
                selected = action == EliteAction.POINTS && loop != null,
                onClick = { active = action },
                label = { Text(stringResource(action.label)) },
            )
        }
        if (!guest && !casting && !offline && !id.startsWith("LOCAL_")) {
            AssistChip(onClick = { versions = true }, label = { Text(stringResource(R.string.elite_versions)) })
        }
    }
    if (versions && !guest && !casting && !offline) {
        OtherVersions(id, connection, close = { versions = false }, onPick = dismissMenu)
    }
    when (active) {
        EliteAction.POINTS -> ListeningPointsDialog(id, connection) { active = null }
        EliteAction.PLAYERS -> PlayerPresetsDialog(onDismiss = { active = null }, onPick = dismissMenu)
        EliteAction.DRIVE, EliteAction.FOCUS -> QuietPlayer(connection, active == EliteAction.DRIVE) { active = null }
        null -> Unit
    }
}

@Composable
private fun OtherVersions(id: String, connection: PlayerConnection, close: () -> Unit, onPick: () -> Unit) {
    val track = connection.mediaMetadata.value?.takeIf { it.id == id } ?: return
    val candidates by produceState<List<SongItem>?>(null, id) {
        value = try {
            withContext(Dispatchers.IO) {
                SongVersions.otherUploads(id, track.title, track.artists.joinToString { it.name }, track.duration).take(6)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyList()
        }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.elite_versions)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when {
                    candidates == null -> CircularProgressIndicator()
                    candidates.isNullOrEmpty() -> Text(stringResource(R.string.no_results_found))
                    else -> {
                        Text(stringResource(R.string.elite_version_hint))
                        for (song in candidates.orEmpty()) {
                            TextButton(onClick = {
                                connection.service.playAlternative(id, song.toMediaItem())
                                onPick()
                            }) {
                                Text(listOfNotNull(song.title, song.album?.name,
                                    song.duration?.let { makeTimeString(it * 1000L) }).joinToString(" · "))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.close)) } },
    )
}

@Composable
private fun ListeningPointsDialog(id: String, connection: PlayerConnection, close: () -> Unit) {
    val service = connection.service
    val loop by service.listeningLoop.collectAsState()
    var saved by rememberPreference(bookmarksKey(id), "")
    val points = remember(saved) { ListeningPoints.decode(saved) }
    var invalid by remember(id) { mutableStateOf(false) }
    val local = service.player.currentMediaItem?.mediaId == id && service.player.isCurrentMediaItemSeekable &&
        service.castConnectionHandler?.isCasting?.collectAsState()?.value != true && !service.roomGuestMode.collectAsState().value
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.elite_points)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!local) Text(stringResource(R.string.elite_local_only))
                loop?.let {
                    Text("A  ${formatTimestamp(it.start)}     B  ${it.end?.let(::formatTimestamp) ?: "—"}")
                }
                Row {
                    if (loop?.end == null) {
                        TextButton(enabled = local, onClick = { invalid = !service.markLoopPoint(id) }) {
                            Text(stringResource(if (loop == null) R.string.elite_set_a else R.string.elite_set_b))
                        }
                    }
                    if (loop != null) {
                        TextButton(onClick = { service.clearLoop(); invalid = false }) {
                            Text(stringResource(R.string.elite_clear_loop))
                        }
                    }
                }
                if (invalid) Text(stringResource(R.string.elite_loop_error))
                HorizontalDivider()
                TextButton(enabled = local && points.size < ListeningPoints.Limit, onClick = {
                    if (service.player.currentMediaItem?.mediaId == id) {
                        saved = ListeningPoints.add(saved, service.player.currentPosition)
                    }
                }) { Text(stringResource(R.string.elite_save_mark)) }
                for (point in points) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(enabled = local, modifier = Modifier.weight(1f), onClick = {
                            if (service.player.currentMediaItem?.mediaId == id) {
                                service.clearLoop()
                                connection.seekTo(point)
                            }
                        }) { Text(makeTimeString(point)) }
                        IconButton(onClick = { saved = (points - point).joinToString(",") }) {
                            Icon(painterResource(R.drawable.delete), stringResource(R.string.delete))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.done)) } },
    )
}

@Composable
private fun QuietPlayer(connection: PlayerConnection, drive: Boolean, close: () -> Unit) {
    val track by connection.uiState.trackInfo.collectAsState()
    val transport by connection.uiState.transportState.collectAsState()
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            IconButton(close, Modifier.align(Alignment.End)) {
                Icon(painterResource(R.drawable.close), stringResource(R.string.close), tint = Color.White)
            }
            if (!drive) {
                AsyncImage(track.thumbnailUrl, null, Modifier.weight(1f).fillMaxWidth(), contentScale = ContentScale.Fit)
            }
            Text(track.title, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Color.LightGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                val button = Modifier.weight(1f).height(if (drive) 112.dp else 76.dp)
                val icon = Modifier.size(if (drive) 58.dp else 40.dp)
                IconButton({ connection.skipToPreviousSong() }, button) {
                    Icon(painterResource(R.drawable.skip_previous), stringResource(R.string.previous), icon, Color.White)
                }
                IconButton({ connection.togglePlayPause() }, button) {
                    Icon(painterResource(if (transport.isPlaying) R.drawable.pause else R.drawable.play),
                        stringResource(if (transport.isPlaying) R.string.pause else R.string.play), icon, MaterialTheme.colorScheme.primary)
                }
                IconButton({ connection.seekToNext() }, button) {
                    Icon(painterResource(R.drawable.skip_next), stringResource(R.string.next), icon, Color.White)
                }
            }
        }
    }
}
