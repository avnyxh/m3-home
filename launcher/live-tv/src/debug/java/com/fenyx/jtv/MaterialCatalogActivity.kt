package com.fenyx.jtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.fenyx.jtv.data.Channel
import com.fenyx.jtv.theme.*
import com.fenyx.jtv.ui.components.*
import com.fenyx.jtv.ui.main.*
import com.fenyx.jtv.ui.settings.SettingsRow

/** Uses the actual app components with offline fixtures. No sign-in, network or playback. */
class MaterialCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894
        setContent { JioTVGoTVTheme(form = FormFactor.Tv) { MaterialCatalog() } }
    }
}

@Composable
private fun MaterialCatalog() {
    val c = Jtv.colors
    var tab by remember { mutableStateOf(PhoneTab.Live) }
    var category by remember { mutableStateOf("All channels") }
    var grid by remember { mutableStateOf(true) }
    var guide by remember { mutableStateOf(true) }
    val channels = remember {
        listOf("News 24", "World Cinema", "Sports Arena", "Discovery", "Music Studio", "Family TV", "Travel HD", "Culture")
            .mapIndexed { i, name -> Channel("preview-$i", name, "", "Entertainment", "", channelNumber = 101 + i) }
    }
    Column(Modifier.fillMaxSize().background(c.bg).padding(horizontal = 40.dp, vertical = 24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Live TV", style = textStyle(28.sp, FontWeight.SemiBold), color = c.tx)
                Text("Material 3 · Offline preview", style = textStyle(12.sp), color = c.t2)
            }
            Spacer(Modifier.weight(1f))
            TvTabs(tab, { tab = it })
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.width(156.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionLabel("YOUR CHANNELS", Modifier.padding(start = 12.dp, bottom = 6.dp))
                listOf("All channels", "Favourites", "Recently watched", "Entertainment", "News", "Sports", "Movies").forEachIndexed { i, label ->
                    CategoryRow(label, if (i == 0) 128 else 8 + i * 3, category == label, { category = label }, height = 40.dp, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                JtvButton("Add playlist", {}, Modifier.fillMaxWidth())
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(if (tab == PhoneTab.Settings) "Playback & appearance" else category,
                            style = textStyle(22.sp, FontWeight.SemiBold), color = c.tx)
                        Text("128 channels · Hindi & English", style = textStyle(13.sp), color = c.t2)
                    }
                    Spacer(Modifier.weight(1f))
                    ViewToggle(grid, { grid = it })
                }
                if (tab == PhoneTab.Settings) {
                    SettingsRow("Programme guide", if (guide) "On" else "Off", "Show what's on now and next", false, Modifier) { guide = !guide }
                    SettingsRow("Theme", "Dark", "Material 3 tonal surfaces", false, Modifier) {}
                    SettingsRow("Picture quality", "Automatic", "Choose the best available quality", false, Modifier) {}
                    SettingsRow("Channel languages", "Hindi, English", null, false, Modifier) {}
                } else if (grid) {
                    channels.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { ch ->
                                ChannelCard(ch, null, 0, TvCard, ch.channelNumber == 102, false, {}, {}, Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    channels.take(5).forEach { ch ->
                        ChannelRow(ch, null, 0, TvRow, false, false, {}, {}, Modifier)
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth().background(c.s1, JtvShapes.Large).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumberBlock(101, Modifier.size(52.dp), 20.sp)
                    Column(Modifier.weight(1f)) {
                        Text("News 24", style = textStyle(16.sp, FontWeight.SemiBold), color = c.tx)
                        Text("Programme details · Channel controls", style = textStyle(13.sp), color = c.t2)
                        JtvProgress(0.42f, Modifier.padding(top = 6.dp))
                    }
                    JtvButton("Watch live", {}, primary = true)
                }
            }
        }
    }
}
