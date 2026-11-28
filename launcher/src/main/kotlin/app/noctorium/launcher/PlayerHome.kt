package app.noctorium.launcher

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** The song playing, as Player mode shows it. */
data class PlayerHomeNow(
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val playing: Boolean,
    val positionMs: Long,
    val durationMs: Long,
)

/** What Player mode needs of Noctorium: the song playing, and the three buttons. The phone app's player is the answer. */
interface PlayerHomeMusic {
    /** Null with nothing in the queue. */
    val now: StateFlow<PlayerHomeNow?>
    fun playPause()
    fun next()
    fun previous()
}

/** The places of Noctorium Player mode's big buttons open. */
enum class PlayerSection { NOW_PLAYING, SEARCH, LIBRARY, QUEUE, HOME }

/** What turning Player mode on is told, and what leaving it says again. */
const val PLAYER_MODE_WARNING =
    "Player mode makes Noctorium this phone's home screen: the phone becomes a music player, and your other apps are " +
        "no longer on its home screen. Use it on a phone you keep for music, not on the phone you use every day. " +
        "You can leave Player mode at any time by holding the clock, or from Android's Settings, under Default apps."

/** The clock as Player mode shows it: hours and minutes, on the phone's own 12- or 24-hour clock. */
internal fun clockText(at: LocalDateTime, twentyFourHour: Boolean): String =
    at.format(DateTimeFormatter.ofPattern(if (twentyFourHour) "HH:mm" else "h:mm"))

/** The battery as a percentage, from the level and scale Android reports; null when it reports none. */
internal fun batteryPercent(level: Int, scale: Int): Int? = if (level < 0 || scale <= 0) null else (level * 100 / scale).coerceIn(0, 100)

/** How far through the song, from 0 to 1. */
internal fun progressOf(now: PlayerHomeNow): Float =
    if (now.durationMs <= 0) 0f else (now.positionMs.toFloat() / now.durationMs).coerceIn(0f, 1f)

private fun Context.battery(): Int? {
    val status = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
    return batteryPercent(status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), status.getIntExtra(BatteryManager.EXTRA_SCALE, -1))
}

private fun Context.open(action: String) {
    runCatching { startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/**
 * The phone as a music player: the clock and the battery, the song playing large with its three buttons, and big
 * buttons into Noctorium and to the few settings a player needs -- Wi-Fi, Bluetooth for headphones, and the rest.
 *
 * Back does nothing here, as on any home screen. Holding the clock offers to leave Player mode, through [leave].
 *
 * @param artwork draws a cover, through the phone app's own image loader.
 * @param open opens Noctorium at one of its places.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerHome(
    music: PlayerHomeMusic,
    artwork: @Composable (url: String?, modifier: Modifier) -> Unit,
    open: (PlayerSection) -> Unit,
    leave: () -> Unit,
) {
    BackHandler {}
    val context = LocalContext.current
    val now by music.now.collectAsState()
    var clock by remember { mutableStateOf(LocalDateTime.now()) }
    var battery by remember { mutableStateOf<Int?>(null) }
    var leaving by remember { mutableStateOf(false) }
    val twentyFourHour = android.text.format.DateFormat.is24HourFormat(context)
    LaunchedEffect(Unit) {
        while (true) {
            clock = LocalDateTime.now()
            battery = context.battery()
            delay(5_000)
        }
    }

    if (leaving) {
        AlertDialog(
            onDismissRequest = { leaving = false },
            title = { Text("Leave Player mode?") },
            text = { Text("The phone's own home screen comes back, with all its apps. Noctorium stays installed, and Player mode can be turned on again in its Settings.") },
            confirmButton = { TextButton({ leaving = false; leave() }) { Text("Leave") } },
            dismissButton = { TextButton({ leaving = false }) { Text("Stay") } },
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The clock, which held offers the way out: a player has no other menu to hide it in.
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .combinedClickable(onLongClickLabel = "Leave Player mode", onLongClick = { leaving = true }, onClick = {})
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(clockText(clock, twentyFourHour), fontSize = 56.sp, fontWeight = FontWeight.Light)
                Text(
                    listOfNotNull(clock.format(DateTimeFormatter.ofPattern("EEEE d MMMM")), battery?.let { "$it%" }).joinToString("  ·  "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                )
            }

            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.weight(1f).fillMaxWidth().widthIn(max = 420.dp),
                contentAlignment = Alignment.Center,
            ) {
                val song = now
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .weight(1f, fill = false)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable(onClickLabel = "Now playing") { open(PlayerSection.NOW_PLAYING) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (song != null) artwork(song.artworkUrl, Modifier.fillMaxSize())
                        else Icon(Icons.Default.MusicNote, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        song?.title ?: "Nothing playing",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        song?.artist ?: "Search or open your library to start",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { song?.let(::progressOf) ?: 0f }, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(music::previous, Modifier.size(64.dp)) { Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(40.dp)) }
                        IconButton(
                            music::playPause,
                            Modifier.size(84.dp).clip(RoundedCornerShape(42.dp)).background(MaterialTheme.colorScheme.primary),
                        ) {
                            Icon(
                                if (song?.playing == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                                if (song?.playing == true) "Pause" else "Play",
                                Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        IconButton(music::next, Modifier.size(64.dp)) { Icon(Icons.Default.SkipNext, "Next", Modifier.size(40.dp)) }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton(Icons.Default.Search, "Search", Modifier.weight(1f)) { open(PlayerSection.SEARCH) }
                BigButton(Icons.Default.LibraryMusic, "Library", Modifier.weight(1f)) { open(PlayerSection.LIBRARY) }
                BigButton(Icons.AutoMirrored.Filled.QueueMusic, "Queue", Modifier.weight(1f)) { open(PlayerSection.QUEUE) }
                BigButton(Icons.Default.Home, "Noctorium", Modifier.weight(1f)) { open(PlayerSection.HOME) }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SmallButton(Icons.Default.Wifi, "Wi-Fi") { context.open(Settings.ACTION_WIFI_SETTINGS) }
                SmallButton(Icons.Default.Bluetooth, "Bluetooth") { context.open(Settings.ACTION_BLUETOOTH_SETTINGS) }
                SmallButton(Icons.Default.Settings, "Phone settings") { context.open(Settings.ACTION_SETTINGS) }
            }
        }
    }
}

@Composable
private fun BigButton(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .height(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null)
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun SmallButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick) { Icon(icon, label, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
}
