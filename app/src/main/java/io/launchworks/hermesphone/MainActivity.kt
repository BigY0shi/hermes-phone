package io.launchworks.hermesphone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.launchworks.hermesphone.ui.components.BrutalButton
import io.launchworks.hermesphone.ui.components.BrutalPanel
import io.launchworks.hermesphone.ui.components.LedMode
import io.launchworks.hermesphone.ui.components.LedState
import io.launchworks.hermesphone.ui.components.StatusLed
import io.launchworks.hermesphone.ui.theme.CassetteColors
import io.launchworks.hermesphone.ui.theme.HermesTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HermesTheme {
                HermesAppShell()
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════════════
 *  H E R M E S   A P P   S H E L L
 * ═══════════════════════════════════════════════════════════════════
 */

@Composable
fun HermesAppShell() {
    var selectedPane by remember { mutableIntStateOf(0) }
    var bridgeConnected by remember { mutableStateOf(false) }
    val timeString by remember { mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CassetteColors.Bone)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── TOP STATUS BAR ────────────────────────────────────
            TopStatusBar(
                modelName = "hermes-k2.6",
                time = timeString,
                bridgeConnected = bridgeConnected,
                modifier = Modifier.fillMaxWidth()
            )

            // ── AMBIENT / BRIDGE STATUS BAR ──────────────────────
            AmbientStatusBar(
                bridgeConnected = bridgeConnected,
                onToggleBridge = { bridgeConnected = !bridgeConnected },
                modifier = Modifier.fillMaxWidth()
            )

            // ── MAIN CONTENT AREA ────────────────────────────────
            MainContentArea(
                selectedPane = selectedPane,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(8.dp)
            )

            // ── 12-BUTTON TE-STYLE DOCK ─────────────────────────
            DockBar(
                selectedIndex = selectedPane,
                onSelect = { selectedPane = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  TOP STATUS BAR  —  HERMES brand + LED, bridge, model, clock
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ */

@Composable
fun TopStatusBar(
    modelName: String,
    time: String,
    bridgeConnected: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(CassetteColors.Paper)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand mark + signal LED
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusLed(
                state = if (bridgeConnected) LedState.Online else LedState.Active,
                mode = LedMode.PULSING,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "HERMES",
                style = MaterialTheme.typography.titleMedium,
                color = CassetteColors.Graphite,
                fontWeight = FontWeight.Bold
            )
        }

        // Model name
        Text(
            text = modelName,
            style = MaterialTheme.typography.bodySmall,
            color = CassetteColors.Slate
        )

        // Clock
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            color = CassetteColors.Graphite,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  AMBIENT STATUS BAR  —  connection LED, BRIDGE label, status
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ */

@Composable
fun AmbientStatusBar(
    bridgeConnected: Boolean,
    onToggleBridge: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(CassetteColors.PaperDim)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusLed(
                state = if (bridgeConnected) LedState.Online else LedState.Off,
                mode = if (bridgeConnected) LedMode.SOLID else LedMode.SOLID,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "BRIDGE",
                style = MaterialTheme.typography.labelSmall,
                color = CassetteColors.Graphite
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (bridgeConnected) "ONLINE" else "OFFLINE",
                style = MaterialTheme.typography.bodySmall,
                color = if (bridgeConnected) CassetteColors.Teal else CassetteColors.Slate
            )
        }

        BrutalButton(
            onClick = onToggleBridge,
            baseColor = CassetteColors.Paper,
            shadowSize = 2.dp
        ) {
            Text(
                text = if (bridgeConnected) "DISCONNECT" else "CONNECT",
                style = MaterialTheme.typography.labelSmall,
                color = CassetteColors.Graphite
            )
        }
    }
}

/* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  MAIN CONTENT AREA  —  placeholder panes
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ */

@Composable
fun MainContentArea(
    selectedPane: Int,
    modifier: Modifier = Modifier
) {
    val paneTitles = listOf(
        "TERM", "LOGS", "FILES", "MEDIA",
        "CHAT", "TOOLS", "NET", "SYS",
        "DECK", "MORE", "SET", "HELP"
    )

    BrutalPanel(
        modifier = modifier,
        shadowSize = 4.dp,
        borderWidth = 2.dp,
        borderColor = CassetteColors.Graphite,
        backgroundColor = CassetteColors.Paper,
        contentPadding = 16.dp
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = paneTitles.getOrElse(selectedPane) { "UNKNOWN" },
                    style = MaterialTheme.typography.displayMedium,
                    color = CassetteColors.Graphite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "PANE ${selectedPane + 1} / ${paneTitles.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CassetteColors.Slate,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  12-BUTTON TE-STYLE DOCK
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ */

private val dockIcons = listOf(
    "\u039E", "\u2318", "\u2325", "\u29C9",
    "\u2303", "\u2630", "\u26A1", "\u25C8",
    "\u260D", "\u0024", "\u25D0", "\u25D0"
)

@Composable
fun DockBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(CassetteColors.PaperDim)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        // Top hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(CassetteColors.Graphite)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockIcons.forEachIndexed { index, icon ->
                DockButton(
                    icon = icon,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) }
                )
            }
        }
    }
}

@Composable
fun DockButton(
    icon: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BrutalButton(
            onClick = onClick,
            pressedIn = selected,
            baseColor = if (selected) CassetteColors.PaperDim else CassetteColors.Paper,
            shadowSize = if (selected) 0.dp else 3.dp,
            borderWidth = 2.dp,
            borderColor = CassetteColors.Graphite,
            modifier = Modifier.size(48.dp)
        ) {
            Text(
                text = icon,
                fontSize = 20.sp,
                color = CassetteColors.Graphite,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        StatusLed(
            state = if (selected) LedState.Error else LedState.Off,
            mode = LedMode.SOLID,
            modifier = Modifier.size(6.dp)
        )
    }
}
