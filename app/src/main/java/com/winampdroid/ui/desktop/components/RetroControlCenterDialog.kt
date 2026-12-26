package com.winampdroid.ui.desktop.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.winampdroid.core.storage.DownloadedSkin

/**
 * Categorías de gestión retro: Playlist y Skins (que incluye museo online y skins descargadas).
 */
enum class RetroMenuTab(val title: String, val icon: String) {
    PLAYLIST("PLAYLIST", "📋"),
    SKINS("SKINS", "🎨");

    companion object {
        val LOCAL_SKINS = SKINS
        val SKIN_MUSEUM = SKINS
    }
}

/**
 * Diálogo de Administración Retro para WinAmpDroid.
 * Diseño fiel a la interfaz clásica de Winamp 2.91 con paleta metálica oscura,
 * tipografía monospace y pestañas dedicadas: Administrador de Playlist y Skins (con Museo Online y Descargas).
 */
@Composable
fun RetroControlCenterDialog(
    isOpen: Boolean,
    initialTab: RetroMenuTab = RetroMenuTab.PLAYLIST,
    onDismissRequest: () -> Unit,
    // Acciones de Playlist
    isSearchActive: Boolean = false,
    onToggleSearch: () -> Unit = {},
    onSortTracks: (mode: String) -> Unit = {},
    onScanDeviceAudio: () -> Unit = {},
    onAddAudioFiles: () -> Unit = {},
    onClearTracks: () -> Unit = {},
    onResetDefaultPlaylist: () -> Unit = {},
    // Acciones de Skins
    builtInSkins: List<Pair<String, String>> = emptyList(),
    downloadedSkins: List<DownloadedSkin> = emptyList(),
    activeSkinPath: String? = null,
    onSelectBuiltInSkin: (name: String, path: String) -> Unit = { _, _ -> },
    onSelectDownloadedSkin: (DownloadedSkin) -> Unit = {},
    onDeleteDownloadedSkin: (DownloadedSkin) -> Unit = {},
    onImportLocalSkin: () -> Unit = {},
    // Winamp Skin Museum
    onOpenSkinMuseum: () -> Unit = {}
) {
    if (!isOpen) return

    var currentTab by remember(initialTab, isOpen) { mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable(onClick = onDismissRequest),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.93f)
                    .fillMaxHeight(0.84f)
                    .clickable(enabled = false) {}, // Evita cerrar al hacer click dentro
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF1B1E2E),
                border = BorderStroke(2.dp, Color(0xFF565C82))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 1. Barra de Título Retro con Branding Winamp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF282C46))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡ ", color = Color(0xFF00FF66), fontSize = 14.sp)
                            Text(
                                text = "WINAMP DROID - CONTROL",
                                color = Color(0xFF00FF66),
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            onClick = onDismissRequest,
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF3A2430),
                            border = BorderStroke(1.dp, Color(0xFFFF6B6B))
                        ) {
                            Text(
                                text = " ✕ ",
                                color = Color(0xFFFF6B6B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // 2. Selector de Pestañas Retro (Estilo Tabs Clásicas)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2235))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RetroTabButton(
                            label = "📋 PLAYLIST",
                            isSelected = currentTab == RetroMenuTab.PLAYLIST,
                            modifier = Modifier.weight(1f)
                        ) {
                            currentTab = RetroMenuTab.PLAYLIST
                        }
                        RetroTabButton(
                            label = "🎨 SKINS",
                            isSelected = currentTab == RetroMenuTab.SKINS,
                            modifier = Modifier.weight(1f)
                        ) {
                            currentTab = RetroMenuTab.SKINS
                        }
                    }

                    // Divisor Retro
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF565C82))
                    )

                    // 3. Contenido de la Pestaña Activa
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        when (currentTab) {
                            RetroMenuTab.PLAYLIST -> {
                                PlaylistTabContent(
                                    onSortTracks = onSortTracks,
                                    onAddAudioFiles = onAddAudioFiles,
                                    onResetDefaultPlaylist = onResetDefaultPlaylist,
                                    onClearTracks = onClearTracks,
                                    onDismiss = onDismissRequest
                                )
                            }
                            RetroMenuTab.SKINS -> {
                                SkinsTabContent(
                                    builtInSkins = builtInSkins,
                                    downloadedSkins = downloadedSkins,
                                    activeSkinPath = activeSkinPath,
                                    onSelectBuiltInSkin = onSelectBuiltInSkin,
                                    onSelectDownloadedSkin = onSelectDownloadedSkin,
                                    onDeleteDownloadedSkin = onDeleteDownloadedSkin,
                                    onImportLocalSkin = onImportLocalSkin,
                                    onOpenMuseum = onOpenSkinMuseum,
                                    onDismiss = onDismissRequest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RetroTabButton(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                if (isSelected) Color(0xFF263850) else Color(0xFF212438),
                RoundedCornerShape(5.dp)
            )
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) Color(0xFF00E5FF) else Color(0xFF454A6B),
                RoundedCornerShape(5.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color(0xFF00E5FF) else Color(0xFFCBD0EC),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun PlaylistTabContent(
    onSortTracks: (mode: String) -> Unit,
    onAddAudioFiles: () -> Unit,
    onResetDefaultPlaylist: () -> Unit,
    onClearTracks: () -> Unit,
    onDismiss: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            RetroSectionHeader("─── 🔤 ORDENAR LISTA ───", topPadding = 2.dp)
        }
        item {
            RetroMenuItem(
                icon = "🔤",
                title = "Ordenar por Título (A-Z)",
                color = Color(0xFFF0F4FF)
            ) {
                onSortTracks("title")
                onDismiss()
            }
        }
        item {
            RetroMenuItem(
                icon = "🎤",
                title = "Ordenar por Artista (A-Z)",
                color = Color(0xFFF0F4FF)
            ) {
                onSortTracks("artist")
                onDismiss()
            }
        }
        item {
            RetroMenuItem(
                icon = "🔄",
                title = "Invertir Orden Actual de la Lista",
                color = Color(0xFFF0F4FF)
            ) {
                onSortTracks("reverse")
                onDismiss()
            }
        }

        item {
            RetroSectionHeader("─── 📁 ALMACENAMIENTO DE AUDIO ───")
        }
        item {
            RetroMenuItem(
                icon = "🎵",
                title = "Añadir Canciones desde Almacenamiento",
                color = Color(0xFF00E5FF),
                borderColor = Color(0xFF2B6F82)
            ) {
                onAddAudioFiles()
                onDismiss()
            }
        }

        item {
            RetroSectionHeader("─── ⚠️ GESTIÓN DE LISTA ───")
        }
        item {
            RetroMenuItem(
                icon = "↺",
                title = "Restablecer Lista por Defecto (Intro + Radios)",
                color = Color(0xFF00FF66),
                borderColor = Color(0xFF246B43)
            ) {
                onResetDefaultPlaylist()
                onDismiss()
            }
        }
        item {
            RetroMenuItem(
                icon = "🧹",
                title = "Vaciar / Limpiar Toda la Lista",
                color = Color(0xFFFF6B6B),
                borderColor = Color(0xFF7D3438)
            ) {
                onClearTracks()
                onDismiss()
            }
        }
    }
}

@Composable
private fun SkinsTabContent(
    builtInSkins: List<Pair<String, String>>,
    downloadedSkins: List<DownloadedSkin>,
    activeSkinPath: String?,
    onSelectBuiltInSkin: (name: String, path: String) -> Unit,
    onSelectDownloadedSkin: (DownloadedSkin) -> Unit,
    onDeleteDownloadedSkin: (DownloadedSkin) -> Unit,
    onImportLocalSkin: () -> Unit,
    onOpenMuseum: () -> Unit,
    onDismiss: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Skin Base Preinstalada (Winamp 2.91 Clásico)
        item {
            RetroSectionHeader("─── ⭐ SKIN BASE CLÁSICA ───", topPadding = 2.dp)
        }

        items(builtInSkins) { (skinName, assetPath) ->
            val isActive = assetPath == activeSkinPath
            Surface(
                onClick = {
                    onSelectBuiltInSkin(skinName, assetPath)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                color = if (isActive) Color(0xFF1F382B) else Color(0xFF262A42),
                border = BorderStroke(
                    if (isActive) 1.5.dp else 1.dp,
                    if (isActive) Color(0xFF00FF66) else Color(0xFF484E72)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⭐ $skinName",
                        color = if (isActive) Color(0xFF00FF66) else Color(0xFFF0F4FF),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    if (isActive) {
                        Text(
                            text = "[ ACTIVA ✔ ]",
                            color = Color(0xFF00FF66),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Skins Guardadas (Locales .wsz y Descargadas desde Winamp Skin Museum)
        item {
            RetroSectionHeader("─── 💾 SKINS GUARDADAS (LOCALES / MUSEUM) ───")
        }
        if (downloadedSkins.isEmpty()) {
            item {
                Text(
                    text = "Aún no tienes skins guardadas. Carga un archivo .wsz local o abre Skin Museum abajo para descargar e intercambiar skins con 1 toque.",
                    color = Color(0xFFBCC2DE),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        } else {
            items(downloadedSkins) { dlSkin ->
                val isActive = dlSkin.filePath == activeSkinPath
                Surface(
                    onClick = {
                        onSelectDownloadedSkin(dlSkin)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(5.dp),
                    color = if (isActive) Color(0xFF1F382B) else Color(0xFF262A42),
                    border = BorderStroke(
                        if (isActive) 1.5.dp else 1.dp,
                        if (isActive) Color(0xFF00FF66) else Color(0xFF484E72)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "🎨 ${dlSkin.title}",
                                color = if (isActive) Color(0xFF00FF66) else Color(0xFFF0F4FF),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            if (isActive) {
                                Text(
                                    text = "[ ACTIVA ✔ ]",
                                    color = Color(0xFF00FF66),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        // Botón de eliminar skin descargada
                        Surface(
                            onClick = { onDeleteDownloadedSkin(dlSkin) },
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF4A2024),
                            border = BorderStroke(1.dp, Color(0xFFFF6B6B))
                        ) {
                            Text(
                                text = " ✕ ",
                                color = Color(0xFFFF6B6B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Skins Externas (.wsz / .zip)
        item {
            RetroSectionHeader("─── 📁 SKINS EXTERNAS ───")
        }
        item {
            RetroMenuItem(
                icon = "📁",
                title = "Cargar Archivo .wsz Local desde el Teléfono",
                color = Color(0xFFFFD54F),
                borderColor = Color(0xFF7D6A2E)
            ) {
                onImportLocalSkin()
                onDismiss()
            }
        }

        // 4. Winamp Skin Museum (+65,000 Skins Online)
        item {
            RetroSectionHeader("─── 🌐 ARCHIVO ONLINE (+65,000 SKINS) ───")
        }
        item {
            Surface(
                onClick = {
                    onDismiss()
                    onOpenMuseum()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                shape = RoundedCornerShape(5.dp),
                color = Color(0xFF004863),
                border = BorderStroke(1.5.dp, Color(0xFF00E5FF))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🚀 ABRIR WINAMP SKIN MUSEUM",
                        color = Color(0xFF00E5FF),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Text(
                text = "Explora y aplica más de 65,000 skins clásicas (1997-2005) alojadas en skins.webamp.org",
                color = Color(0xFFBCC2DE),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun RetroMenuItem(
    icon: String,
    title: String,
    color: Color = Color(0xFFF0F4FF),
    borderColor: Color = Color(0xFF484E72),
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(5.dp),
        color = Color(0xFF262A42),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                color = color,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = color,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RetroSectionHeader(
    title: String,
    topPadding: androidx.compose.ui.unit.Dp = 10.dp
) {
    Text(
        text = title,
        color = Color(0xFFB8C0E0),
        fontSize = 11.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = topPadding, bottom = 2.dp)
    )
}
