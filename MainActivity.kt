Kotlin

package com.orc23.iptv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

private val Navy = Color(0xFF080D18)
private val Panel = Color(0xFF111B2B)
private val ElectricBlue = Color(0xFF16A9FF)
private val White = Color(0xFFF4F7FB)

data class Channel(
    val name: String,
    val url: String,
    val group: String = "Canales"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Orc23App()
        }
    }
}

@Composable
fun Orc23App() {
    var playlistUrl by remember { mutableStateOf("") }
    var channels by remember { mutableStateOf(emptyList<Channel>()) }
    var selected by remember { mutableStateOf<Channel?>(null) }
    var query by remember { mutableStateOf("") }
    var message by remember {
        mutableStateOf("Añade tu lista M3U para comenzar")
    }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Navy,
            surface = Panel,
            primary = ElectricBlue,
            onBackground = White,
            onSurface = White
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "ORC",
                    color = White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "23",
                    color = ElectricBlue,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "IPTV",
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "TU TELEVISIÓN, A TU MANERA",
                color = ElectricBlue,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "Añadir lista M3U",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = playlistUrl,
                onValueChange = { playlistUrl = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("URL de tu lista M3U") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    focusedLabelColor = ElectricBlue,
                    cursorColor = ElectricBlue
                )
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (playlistUrl.isBlank()) {
                        message = "Escribe primero la dirección de tu lista."
                    } else {
                        loading = true
                        message = "Cargando lista…"

                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    M3uParser.load(playlistUrl.trim())
                                }
                            }

                            channels = result.getOrElse {
                                message = "No se pudo cargar. Comprueba la URL y la conexión."
                                emptyList()
                            }

                            if (channels.isNotEmpty()) {
                                message = "Lista cargada: ${channels.size} canales"
                            }

                            loading = false
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue
                )
            ) {
                Text(
                    if (loading) "CARGANDO…" else "CARGAR LISTA",
                    color = Navy,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                message,
                color = ElectricBlue,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(18.dp))

            if (channels.isNotEmpty()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Buscar canal") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    singleLine = true
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "CANALES (${channels.size})",
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(
                        channels.filter {
                            it.name.contains(query, true) ||
                            it.group.contains(query, true)
                        }
                    ) { channel ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    Panel,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selected = channel
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LiveTv,
                                null,
                                tint = ElectricBlue
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    channel.name,
                                    color = White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    channel.group,
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }

                            Icon(
                                Icons.Default.Favorite,
                                null,
                                tint = Color.Gray
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.weight(1f))

                Text(
                    "TV EN DIRECTO  ·  PELÍCULAS  ·  SERIES",
                    color = Color.Gray,
                    fontSize = 11.sp
                )

                Text(
                    "La reproducción y las funciones de cuenta se incorporarán en las siguientes fases.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        selected?.let { channel ->
            ChannelPlayer(
                channel = channel,
                onClose = { selected = null }
            )
        }
    }
}

@Composable
fun ChannelPlayer(
    channel: Channel,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    val player = remember(channel.url) {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(player) {
        player.setMediaItem(
            MediaItem.fromUri(channel.url)
        )
        player.prepare()
        player.playWhenReady = true

        onDispose {
            player.release()
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = Panel,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                Modifier.padding(12.dp)
            ) {
                Text(
                    channel.name,
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                AndroidView(
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            this.player = player
                            useController = true
                        }
                    },
                    update = { view ->
                        view.player = player
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue
                    )
                ) {
                    Text(
                        "CERRAR REPRODUCTOR",
                        color = Navy,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

object M3uParser {

    fun load(address: String): List<Channel> {
        require(
            address.startsWith("https://") ||
            address.startsWith("http://")
        ) {
            "La dirección debe comenzar por http:// o https://"
        }

        val content = URL(address).readText()
        return parse(content)
    }

    fun parse(content: String): List<Channel> {
        val lines = content
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        val result = mutableListOf<Channel>()

        var name = "Canal"
        var group = "Canales"

        for (line in lines) {
            if (line.startsWith("#EXTINF", true)) {
                name = line.substringAfterLast(",")
                    .trim()
                    .ifBlank { "Canal" }

                group = Regex("group-title=\"([^\"]*)\"")
                    .find(line)
                    ?.groupValues
                    ?.get(1)
                    ?: "Canales"

            } else if (
                !line.startsWith("#") &&
                (
                    line.startsWith("http://") ||
                    line.startsWith("https://")
                )
            ) {
                result += Channel(name, line, group)
                name = "Canal"
                group = "Canales"
            }
        }

        return result
    }
}
