package com.mochyy.mochymusic.ui.menu.songedit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.db.entities.LyricsEntity
import com.mochyy.mochymusic.lyrics.LyricsUtils
import com.mochyy.mochymusic.songedit.PickedLyrics
import com.mochyy.mochymusic.songedit.timeLyricLine
import com.mochyy.mochymusic.ui.component.TopToaster
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun LyricsDraftEditor(state: SongEditState) {
    val database = LocalDatabase.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val id = state.metadata.id
    var original by remember(id) { mutableStateOf<String?>(null) }
    TextButton(onClick = {
        scope.launch {
            original = state.pickedLyrics?.text ?: state.lyricsSource?.lyrics
                ?: database.lyrics(id).first()?.lyrics?.takeUnless { it == LyricsEntity.LYRICS_NOT_FOUND }.orEmpty()
        }
    }) { Text(stringResource(R.string.elite_edit_lyrics)) }
    val source = original ?: return
    var draft by remember(source) { mutableStateOf(TextFieldValue(source)) }
    val player = LocalPlayerConnection.current
    val current = player?.mediaMetadata?.collectAsState()?.value
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val text = draft.text
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).bufferedWriter().use { it.write(text) }
                    }.isSuccess
                }
                if (!saved) TopToaster.error(context.getString(R.string.elite_export_error))
            }
        }
    }
    AlertDialog(
        onDismissRequest = { original = null },
        title = { Text(stringResource(R.string.elite_edit_lyrics)) },
        text = {
            Column {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.text.length <= 1_000_000) draft = it },
                    minLines = 3, maxLines = 7,
                )
                Row {
                    TextButton(enabled = current?.id == id, onClick = {
                        if (player != null && player.mediaMetadata.value?.id == id) {
                            val (text, next) = timeLyricLine(draft.text, draft.selection.min, player.effectivePositionMs)
                            draft = TextFieldValue(text, TextRange(next))
                        }
                    }) { Text(stringResource(R.string.elite_stamp)) }
                    TextButton(onClick = { draft = TextFieldValue(source) }) { Text(stringResource(R.string.elite_reset)) }
                }
                TextButton(enabled = draft.text.isNotBlank(), onClick = { export.launch("${state.title}.lrc") }) {
                    Text(stringResource(R.string.elite_export))
                }
            }
        },
        confirmButton = {
            TextButton(enabled = draft.text.isNotBlank(), onClick = {
                val text = draft.text.trim()
                state.pickedLyrics = PickedLyrics("${state.title}.lrc", text, LyricsUtils.parseLyrics(text).size)
                original = null
            }) { Text(stringResource(R.string.elite_apply)) }
        },
        dismissButton = {
            TextButton(onClick = { original = null }) { Text(stringResource(R.string.elite_cancel)) }
        },
    )
}
