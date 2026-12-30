package com.mochyy.mochymusic.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mochyy.mochymusic.BuildConfig
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalPlayerAwareWindowInsets
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.ForceMonthlyRecapKey
import com.mochyy.mochymusic.constants.ProfileCardNumberKey
import com.mochyy.mochymusic.constants.ProfileJoinedEpochDayKey
import com.mochyy.mochymusic.constants.ProfilePicUriKey
import com.mochyy.mochymusic.constants.UsernameKey
import com.mochyy.mochymusic.profiles.Profiles
import com.mochyy.mochymusic.ui.component.LocalMenuState
import com.mochyy.mochymusic.ui.component.LocalZoomOutOverlayState
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.RewrapPillBanner
import com.mochyy.mochymusic.ui.component.rememberRewrapHero
import com.mochyy.mochymusic.ui.screens.profile.showEditProfileSheet
import com.mochyy.mochymusic.ui.screens.profiles.ProfileCircle
import com.mochyy.mochymusic.ui.screens.profiles.showProfileManager
import com.mochyy.mochymusic.ui.screens.recap.DateLong
import com.mochyy.mochymusic.ui.screens.recap.RecapAnchors
import com.mochyy.mochymusic.ui.screens.recap.RecapAvailability
import com.mochyy.mochymusic.ui.screens.recap.RecapRepository
import com.mochyy.mochymusic.ui.screens.recap.RecapStoryData
import com.mochyy.mochymusic.ui.screens.recap.RecapStoryHost
import com.mochyy.mochymusic.ui.screens.recap.recapBarcodeCaption
import com.mochyy.mochymusic.ui.screens.recap.recapBarcodePayload
import com.mochyy.mochymusic.ui.screens.recap.showRewarpStory
import com.mochyy.mochymusic.ui.screens.update.showAboutSheet
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.utils.stableSystemBars
import com.mochyy.mochymusic.utils.rememberPreference
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

private val PageCard = Color(0xFF131313)
private val ProfileCardShape = RoundedCornerShape(22.dp)

@Composable
fun ProfileScreen(navController: NavController) {
    val popup = LocalZoomOutOverlayState.current
    val menuState = LocalMenuState.current
    val profiles by Profiles.profiles.collectAsState()
    val activeId by Profiles.activeId.collectAsState()
    val active = profiles.firstOrNull { it.id == activeId }
    val username by rememberPreference(UsernameKey, "")
    val profilePicUri by rememberPreference(ProfilePicUriKey, "")
    val name = username.ifBlank { active?.name.orEmpty() }
    val photo = profilePicUri.ifBlank { active?.avatarPath.orEmpty() }.takeIf { it.isNotBlank() }
        ?.let { if (it.contains("://")) it else "file://$it" }
    val top = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding()
    val bottom = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
    val rewrap = rememberRewrapHero()

    Column(
        Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())
            .padding(top = top + 20.dp, bottom = bottom + 28.dp, start = 20.dp, end = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(ProfileCardShape)
                .clickable { popup.showEditProfileSheet(currentName = name, currentPhoto = photo) }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileCircle(profile = active, size = 56.dp, photo = photo, showAddHint = true)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    text = name.ifBlank { stringResource(R.string.profiles_unnamed) },
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(stringResource(R.string.profile_edit_button), color = Color(0xFFC4B5FD), fontSize = 14.sp)
            }
            Icon(painterResource(R.drawable.edit), contentDescription = null, tint = Color.White)
        }
        Spacer(Modifier.height(20.dp))
        SectionHeading(stringResource(R.string.profile_section_what_to_do))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile(R.drawable.settings, stringResource(R.string.profile_open_settings),
                onClick = { navController.navigate(SettingsListRoute) }, modifier = Modifier.weight(1f))
            ActionTile(R.drawable.stats, stringResource(R.string.profile_listening_stats),
                onClick = { navController.navigate("stats") }, modifier = Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { popup.showProfileManager() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.elite_manage_profiles))
            }
            MonthlyRecapButton(name, photo, active?.cardNumber.orEmpty(), top, Modifier.weight(1f))
        }
        if (rewrap != null) {
            RewrapPillBanner(card = rewrap, onClick = { menuState.showRewarpStory() })
        }
        Spacer(Modifier.height(22.dp))
        SectionHeading(stringResource(R.string.elite_about_section))
        VersionCard(onCardClick = { popup.showAboutSheet() })
    }
}

// The monthly story still has its own transition, but only loads when requested.
@Composable
private fun MonthlyRecapButton(name: String, photo: Any?, number: String, top: Dp, modifier: Modifier) {
    val database = LocalDatabase.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val force by rememberPreference(ForceMonthlyRecapKey, false)
    val joined by rememberPreference(ProfileJoinedEpochDayKey, -1L)
    val cardNumber by rememberPreference(ProfileCardNumberKey, "")
    val topPx = with(LocalDensity.current) { top.toPx() }
    var bounds by remember { mutableStateOf(Rect.Zero) }
    var loading by remember { mutableStateOf(false) }
    var story by remember { mutableStateOf<Pair<RecapStoryData, RecapAnchors>?>(null) }
    TextButton(
        modifier = modifier.onGloballyPositioned { bounds = it.boundsInWindow() },
        enabled = !loading,
        onClick = {
            loading = true
            scope.launch {
                try {
                    when (val result = RecapRepository.recapFor(database, LocalDate.now(), force = force)) {
                        is RecapAvailability.NotYet -> Toast.makeText(
                            context, "${context.getString(R.string.profile_come_back_later)}: ${result.comeBackText(context)}",
                            Toast.LENGTH_LONG,
                        ).show()
                        is RecapAvailability.Ready -> {
                            val date = if (joined >= 0L) LocalDate.ofEpochDay(joined)
                                else RecapRepository.firstPlayDate(database) ?: LocalDate.now()
                            val data = RecapStoryData(
                                stats = result.stats, monthProgress = result.monthProgressPercent,
                                username = name, photo = photo, cardNumber = cardNumber.ifBlank { number },
                                joinedText = context.getString(R.string.profile_joined_at, date.format(DateLong)),
                                joinedDate = date, allTimeMs = database.totalListeningTimeMs().first(),
                            )
                            story = data to RecapAnchors(bounds, bounds, bounds.bottom, topPx)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.w(e, "Could not open monthly recap")
                    Toast.makeText(context, R.string.error_unknown, Toast.LENGTH_SHORT).show()
                } finally {
                    loading = false
                }
            }
        },
    ) { Text(stringResource(R.string.elite_monthly_recap)) }
    story?.let { (data, anchors) ->
        val payload = recapBarcodePayload(data.stats.range)
        RecapStoryHost(
            data = data, anchors = anchors, payload = payload, caption = recapBarcodeCaption(payload, data.cardNumber),
            onCovered = {}, onReturned = {}, onClosed = { story = null },
        )
    }
}

/** A big figure's size in dp: it follows the card's width, not the font-size setting, so it never overflows. */
@Composable
internal fun figureSp(dp: Float): TextUnit = with(LocalDensity.current) { dp.dp.toSp() }

/** How much the cards' figures grow or shrink from the design's 360dp-wide phone, by the width they actually get. */
private fun widthScale(cardWidthDp: Float): Float = (cardWidthDp / 320f).coerceIn(0.72f, 1.2f)

/** Lightweight draw-phase tactile press scale so every card responds crisply without relayout or recomposition churn. */
@Composable
private fun Modifier.tactilePressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 620f),
        label = "cardPressScale",
    )
    return graphicsLayer {
        val s = scaleState.value
        scaleX = s
        scaleY = s
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = (-0.5).sp,
            color = Color(0xFFD6D6D6),
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 2.dp, bottom = 14.dp),
    )
}

@Composable
private fun ActionTile(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .heightIn(min = 114.dp)
            .tactilePressScale(interaction)
            .clip(ProfileCardShape)
            .background(PageCard)
            .clickable(interactionSource = interaction, indication = RemoteFocus, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color(0xFFD8D8D8),
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                letterSpacing = (-0.3).sp,
                color = Color(0xFFEAEAEA),
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VersionCard(onCardClick: () -> Unit) {
    val version = BuildConfig.VERSION_NAME
    val interaction = remember { MutableInteractionSource() }
    val watermarkMeasurer = rememberTextMeasurer()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .tactilePressScale(interaction)
            .clip(ProfileCardShape)
            .background(PageCard)
            .clickable(interactionSource = interaction, indication = RemoteFocus, onClick = onCardClick)
            .clipToBounds(),
    ) {
        val k = widthScale(maxWidth.value)
        val watermarkSizeSp = figureSp(186f * k)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    // Unbounded giant major-version watermark sliced cleanly by the right & bottom card edges
                    val layout = watermarkMeasurer.measure(
                        text = version.substringBefore('.'),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = watermarkSizeSp,
                            letterSpacing = (-10f * k).sp,
                            color = Color.White.copy(alpha = 0.055f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        softWrap = false,
                        maxLines = 1,
                    )
                    // Start the first digit just past "/x.y.z" so the trailing digit is cut off cleanly on the right
                    val x = size.width * 0.56f
                    // Place cap top just beneath the "version" row so the bottom clips cleanly past the card floor
                    val y = size.height * 0.22f - layout.size.height * 0.15f
                    onDrawBehind {
                        drawText(layout, topLeft = Offset(x, y))
                    }
                }
                .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.elite_mono),
                        contentDescription = null,
                        tint = Color(0xFFA0A0A0),
                        modifier = Modifier.size(width = 16.dp, height = 17.5.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.profile_version_label),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            letterSpacing = (-0.2).sp,
                            color = Color(0xFFA0A0A0),
                        ),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = version,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = figureSp(44f * k),
                    letterSpacing = (-1.9).sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
