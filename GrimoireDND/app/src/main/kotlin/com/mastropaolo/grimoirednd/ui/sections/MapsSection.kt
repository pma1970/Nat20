package com.mastropaolo.grimoirednd.ui.sections

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mastropaolo.grimoirednd.data.BuiltInMapSpec
import com.mastropaolo.grimoirednd.data.LandmarkKind
import com.mastropaolo.grimoirednd.data.MapLandmark
import com.mastropaolo.grimoirednd.data.SeedMaps
import com.mastropaolo.grimoirednd.model.MapPin
import com.mastropaolo.grimoirednd.model.WorldMapEntry
import com.mastropaolo.grimoirednd.ui.theme.GoldHighlight
import com.mastropaolo.grimoirednd.ui.theme.HpRedDark
import com.mastropaolo.grimoirednd.ui.theme.TempHpCyan
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt

private sealed class MapSelection {
    data class Landmark(val landmark: MapLandmark) : MapSelection()
    data class Pin(val pin: MapPin) : MapSelection()
}

@Composable
fun MapsSectionContent(
    maps: List<WorldMapEntry>,
    activeMap: WorldMapEntry?,
    darkTheme: Boolean,
    onSelectMap: (String) -> Unit,
    onSetPartyLocation: (mapId: String, normX: Float, normY: Float, label: String) -> Unit,
    onAddPin: (mapId: String, title: String, note: String, normX: Float, normY: Float, isParty: Boolean) -> Unit,
    onDeletePin: (mapId: String, pinId: String) -> Unit,
    onTriggerImportMap: () -> Unit,
    onRenameMap: (mapId: String, newName: String, newSubtitle: String) -> Unit,
    onDeleteCustomMap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMap = activeMap ?: maps.firstOrNull()
    var scale by remember(currentMap?.id) { mutableFloatStateOf(1f) }
    var offset by remember(currentMap?.id) { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var selection by remember(currentMap?.id) { mutableStateOf<MapSelection?>(null) }
    var pendingPinCoords by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var showDeleteMapConfirm by remember { mutableStateOf(false) }
    var showRenameMapDialog by remember { mutableStateOf(false) }
    var showLocationsDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val builtInSpec = remember(currentMap?.builtInKey) { SeedMaps.specFor(currentMap?.builtInKey) }
    val assetPath = remember(currentMap?.builtInKey) { SeedMaps.assetPathFor(currentMap?.builtInKey) }
    val localPath = currentMap?.localImagePath
    val mapBitmap: ImageBitmap? = remember(assetPath, localPath) {
        when {
            assetPath != null -> loadAssetBitmap(context, assetPath)
            !localPath.isNullOrBlank() -> loadScaledBitmap(localPath)
            else -> null
        }
    }

    val contentAspect = when {
        builtInSpec != null -> builtInSpec.aspectRatio
        mapBitmap != null && mapBitmap.height > 0 -> mapBitmap.width.toFloat() / mapBitmap.height.toFloat()
        else -> 1.33f
    }

    // Compute fitted base rect (centered inside viewport at scale=1, offset=0)
    val baseRect = remember(viewportSize, contentAspect) {
        computeBaseRect(viewportSize, contentAspect)
    }

    val latestBaseRect by rememberUpdatedState(baseRect)
    val latestViewportSize by rememberUpdatedState(viewportSize)

    fun clampOffset(raw: Offset, targetScale: Float): Offset {
        val vp = latestViewportSize
        val rect = latestBaseRect
        if (vp.width == 0 || vp.height == 0) return Offset.Zero
        val scaledW = rect.width * targetScale
        val scaledH = rect.height * targetScale
        val maxX = ((scaledW - vp.width) / 2f).coerceAtLeast(0f) + vp.width * 0.25f
        val maxY = ((scaledH - vp.height) / 2f).coerceAtLeast(0f) + vp.height * 0.25f
        return if (targetScale <= 1.01f) {
            Offset.Zero
        } else {
            Offset(raw.x.coerceIn(-maxX, maxX), raw.y.coerceIn(-maxY, maxY))
        }
    }

    fun normToScreen(nx: Float, ny: Float): Offset {
        val vp = latestViewportSize
        val rect = latestBaseRect
        val baseX = rect.left + nx * rect.width
        val baseY = rect.top + ny * rect.height
        val cx = vp.width / 2f
        val cy = vp.height / 2f
        return Offset(
            x = cx + (baseX - cx) * scale + offset.x,
            y = cy + (baseY - cy) * scale + offset.y
        )
    }

    fun screenToNorm(screenPos: Offset): Pair<Float, Float>? {
        val vp = latestViewportSize
        val rect = latestBaseRect
        if (rect.width <= 1f || rect.height <= 1f) return null
        val cx = vp.width / 2f
        val cy = vp.height / 2f
        val baseX = cx + (screenPos.x - cx - offset.x) / scale
        val baseY = cy + (screenPos.y - cy - offset.y) / scale
        val nx = (baseX - rect.left) / rect.width
        val ny = (baseY - rect.top) / rect.height
        if (nx !in 0f..1f || ny !in 0f..1f) return null
        return nx to ny
    }

    fun focusOn(nx: Float, ny: Float, targetScale: Float = 3.2f) {
        val vp = latestViewportSize
        val rect = latestBaseRect
        val clampedScale = targetScale.coerceIn(1f, 12f)
        val cx = vp.width / 2f
        val cy = vp.height / 2f
        val baseX = rect.left + nx * rect.width
        val baseY = rect.top + ny * rect.height
        val targetOffset = Offset(
            x = -(baseX - cx) * clampedScale,
            y = -(baseY - cy) * clampedScale
        )
        scale = clampedScale
        offset = clampOffset(targetOffset, clampedScale)
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Map Selector Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            maps.forEach { map ->
                val isSelected = map.id == currentMap?.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectMap(map.id) },
                    label = { Text(map.name, maxLines = 1) },
                    leadingIcon = {
                        Icon(
                            if (map.builtInKey != null) Icons.Outlined.Public else Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
            FilledTonalButton(
                onClick = { showLocationsDialog = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Outlined.Search, null, Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Luoghi & Pin", style = MaterialTheme.typography.labelLarge)
            }
            FilledTonalButton(
                onClick = onTriggerImportMap,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, null, Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Importa Mappa", style = MaterialTheme.typography.labelLarge)
            }
            if (currentMap != null) {
                IconButton(onClick = { showRenameMapDialog = true }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Rinomina mappa")
                }
            }
            if (currentMap != null && currentMap.builtInKey == null) {
                IconButton(onClick = { showDeleteMapConfirm = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Elimina mappa", tint = HpRedDark)
                }
            }
        }

        if (currentMap == null) {
            EmptySectionCard("Nessuna mappa disponibile. Usa \"Importa Mappa\" per caricare un'immagine dal dispositivo.")
            return
        }

        // Subtitle + Usage Hint + Zoom %
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    currentMap.regionSubtitle.ifBlank { currentMap.name },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Pizzica per ingrandire • Trascina per muoverti • Tieni premuto per segnare \"Siamo qui\" o un Pin",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "${(scale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Interactive Zoomable Map Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = if (darkTheme) Color(0xFF0E1724) else Color(0xFFD6E4EC)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .onSizeChanged { viewportSize = it }
                    .pointerInput(currentMap.id) {
                        detectTransformGestures { centroid, pan, zoom, _ ->
                            val vp = latestViewportSize
                            val newScale = (scale * zoom).coerceIn(1f, 12f)
                            val cx = vp.width / 2f
                            val cy = vp.height / 2f
                            val scaleRatio = if (scale > 0f) newScale / scale else 1f
                            val focalAdjusted = Offset(
                                x = offset.x * scaleRatio + (centroid.x - cx) * (1f - scaleRatio) + pan.x,
                                y = offset.y * scaleRatio + (centroid.y - cy) * (1f - scaleRatio) + pan.y
                            )
                            scale = newScale
                            offset = clampOffset(focalAdjusted, newScale)
                        }
                    }
                    .pointerInput(currentMap.id) {
                        detectTapGestures(
                            onDoubleTap = { tapPos ->
                                if (scale > 1.4f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    screenToNorm(tapPos)?.let { (nx, ny) -> focusOn(nx, ny, 3.2f) }
                                }
                            },
                            onLongPress = { tapPos ->
                                screenToNorm(tapPos)?.let { coords ->
                                    pendingPinCoords = coords
                                }
                            },
                            onTap = { selection = null }
                        )
                    }
            ) {
                // 1. Base Map Layer (Vector Forgotten Realms OR High-Res Bitmap drawn via Canvas without parent-size clamping!)
                if (builtInSpec != null) {
                    BuiltInAtlasCanvas(
                        spec = builtInSpec,
                        darkTheme = darkTheme,
                        baseRect = baseRect,
                        viewportSize = viewportSize,
                        scale = scale,
                        offset = offset,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (mapBitmap != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (baseRect.width > 1f && baseRect.height > 1f) {
                            val topLeft = normToScreen(0f, 0f)
                            val scaledW = (baseRect.width * scale).roundToInt().coerceAtLeast(1)
                            val scaledH = (baseRect.height * scale).roundToInt().coerceAtLeast(1)
                            drawImage(
                                image = mapBitmap,
                                dstOffset = IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()),
                                dstSize = IntSize(scaledW, scaledH),
                                filterQuality = FilterQuality.High
                            )
                        }
                    }
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Immagine mappa non trovata sul dispositivo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 2. Built-in Landmarks Overlay (razor-sharp screen-space labels!)
                if (builtInSpec != null && viewportSize.width > 0) {
                    builtInSpec.landmarks.forEach { lm ->
                        val pos = normToScreen(lm.normX, lm.normY)
                        val visible = pos.x in -120f..(viewportSize.width + 120f) &&
                            pos.y in -60f..(viewportSize.height + 60f)
                        val isSelectedLm = (selection as? MapSelection.Landmark)?.landmark?.id == lm.id
                        val showAtCurrentZoom = isSelectedLm || when (lm.kind) {
                            LandmarkKind.METROPOLIS, LandmarkKind.SEA, LandmarkKind.REGION -> true
                            LandmarkKind.CITY, LandmarkKind.LANDMARK -> scale >= 1.35f
                            LandmarkKind.TOWN -> scale >= 1.9f
                        }
                        if (visible && showAtCurrentZoom) {
                            val isSelected = (selection as? MapSelection.Landmark)?.landmark?.id == lm.id
                            LandmarkMarker(
                                landmark = lm,
                                screenPos = pos,
                                darkTheme = darkTheme,
                                selected = isSelected,
                                onClick = { selection = MapSelection.Landmark(lm) }
                            )
                        }
                    }
                }

                // 3. Party Marker & Custom Pins Overlay
                if (viewportSize.width > 0) {
                    currentMap.pins.forEach { pin ->
                        val pos = normToScreen(pin.normX, pin.normY)
                        if (pos.x in -80f..(viewportSize.width + 80f) &&
                            pos.y in -80f..(viewportSize.height + 80f)
                        ) {
                            val isSelected = (selection as? MapSelection.Pin)?.pin?.id == pin.id
                            CustomPinMarker(
                                pin = pin,
                                screenPos = pos,
                                selected = isSelected,
                                onClick = { selection = MapSelection.Pin(pin) }
                            )
                        }
                    }
                }

                // 4. Floating Zoom & Party Locator Controls (Bottom-Right)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    val partyPin = currentMap.pins.find { it.isPartyLocation }
                    if (partyPin != null) {
                        SmallFloatingActionButton(
                            onClick = {
                                focusOn(partyPin.normX, partyPin.normY, maxOf(scale, 2.5f))
                                selection = MapSelection.Pin(partyPin)
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = "Centra sul gruppo")
                        }
                    }
                    SmallFloatingActionButton(
                        onClick = {
                            val next = (scale * 1.5f).coerceAtMost(12f)
                            val ratio = next / scale
                            scale = next
                            offset = clampOffset(offset * ratio, next)
                        },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Zoom avanti")
                    }
                    SmallFloatingActionButton(
                        onClick = {
                            val next = (scale / 1.5f).coerceAtLeast(1f)
                            val ratio = next / scale
                            scale = next
                            offset = clampOffset(offset * ratio, next)
                        },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Zoom indietro")
                    }
                    if (scale > 1.05f) {
                        SmallFloatingActionButton(
                            onClick = {
                                scale = 1f
                                offset = Offset.Zero
                            },
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Icon(Icons.Outlined.CenterFocusWeak, contentDescription = "Ripristina vista")
                        }
                    }
                }
            }
        }

        // Bottom Selected Landmark / Pin Detail Card
        AnimatedVisibility(visible = selection != null) {
            when (val sel = selection) {
                is MapSelection.Landmark -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sel.landmark.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(sel.landmark.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(sel.landmark.description, style = MaterialTheme.typography.bodySmall)
                            }
                            FilledTonalButton(
                                onClick = {
                                    onSetPartyLocation(currentMap.id, sel.landmark.normX, sel.landmark.normY, sel.landmark.name)
                                    selection = null
                                }
                            ) {
                                Icon(Icons.Outlined.Place, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Siamo qui")
                            }
                            IconButton(onClick = { selection = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Outlined.Close, "Chiudi", Modifier.size(18.dp))
                            }
                        }
                    }
                }
                is MapSelection.Pin -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (sel.pin.isPartyLocation) MaterialTheme.colorScheme.primary else GoldHighlight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                if (sel.pin.isPartyLocation) Icons.Outlined.MyLocation else Icons.Outlined.PushPin,
                                contentDescription = null,
                                tint = if (sel.pin.isPartyLocation) MaterialTheme.colorScheme.primary else GoldHighlight
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sel.pin.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (sel.pin.note.isNotBlank()) {
                                    Text(sel.pin.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (!sel.pin.isPartyLocation) {
                                IconButton(
                                    onClick = {
                                        onDeletePin(currentMap.id, sel.pin.id)
                                        selection = null
                                    }
                                ) {
                                    Icon(Icons.Outlined.Delete, "Elimina segnaposto", tint = HpRedDark)
                                }
                            }
                            IconButton(onClick = { selection = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Outlined.Close, "Chiudi", Modifier.size(18.dp))
                            }
                        }
                    }
                }
                null -> Unit
            }
        }
    }

    // Long-Press Dialog: Add Pin or Move Party Here
    val nonNullMap = currentMap
    if (nonNullMap != null) {
        pendingPinCoords?.let { (nx, ny) ->
            AddMapPinDialog(
                onConfirm = { title, note, isParty ->
                    onAddPin(nonNullMap.id, title, note, nx, ny, isParty)
                    pendingPinCoords = null
                },
                onDismiss = { pendingPinCoords = null }
            )
        }

        if (showDeleteMapConfirm && nonNullMap.builtInKey == null) {
            AlertDialog(
                onDismissRequest = { showDeleteMapConfirm = false },
                title = { Text("Eliminare la mappa?") },
                text = { Text("Rimuovere \"${nonNullMap.name}\" e i suoi segnaposto dall'archivio locale?") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteCustomMap(nonNullMap.id)
                            showDeleteMapConfirm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HpRedDark)
                    ) { Text("Elimina") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteMapConfirm = false }) { Text("Annulla") }
                }
            )
        }

        if (showRenameMapDialog) {
            RenameMapDialog(
                initialName = nonNullMap.name,
                initialSubtitle = nonNullMap.regionSubtitle,
                onConfirm = { newName, newSub ->
                    onRenameMap(nonNullMap.id, newName, newSub)
                    showRenameMapDialog = false
                },
                onDismiss = { showRenameMapDialog = false }
            )
        }

        if (showLocationsDialog) {
            MapLocationsSearchDialog(
                mapName = nonNullMap.name,
                pins = nonNullMap.pins,
                landmarks = SeedMaps.searchableLandmarksFor(nonNullMap.builtInKey),
                onJumpToPin = { pin ->
                    focusOn(pin.normX, pin.normY, maxOf(scale, 3.5f))
                    selection = MapSelection.Pin(pin)
                    showLocationsDialog = false
                },
                onJumpToLandmark = { lm ->
                    focusOn(lm.normX, lm.normY, maxOf(scale, 2.8f))
                    selection = MapSelection.Landmark(lm)
                    showLocationsDialog = false
                },
                onDismiss = { showLocationsDialog = false }
            )
        }
    }
}

@Composable
private fun RenameMapDialog(
    initialName: String,
    initialSubtitle: String,
    onConfirm: (name: String, subtitle: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var subtitle by remember { mutableStateOf(initialSubtitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rinomina Mappa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome della Mappa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Sottotitolo / Regione (opzionale)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim(), subtitle.trim()) },
                enabled = name.isNotBlank()
            ) { Text("Salva") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Composable
private fun MapLocationsSearchDialog(
    mapName: String,
    pins: List<MapPin>,
    landmarks: List<MapLandmark>,
    onJumpToPin: (MapPin) -> Unit,
    onJumpToLandmark: (MapLandmark) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredPins = pins.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.note.contains(query, ignoreCase = true)
    }
    val filteredLandmarks = landmarks.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
    }.sortedBy { it.name }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Luoghi & Segnaposto — $mapName") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cerca città, regione o segnaposto...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filteredPins.isNotEmpty()) {
                        item {
                            Text("Gruppo & Segnaposto (${filteredPins.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        items(filteredPins, key = { "pin-${it.id}" }) { pin ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToPin(pin) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        if (pin.isPartyLocation) Icons.Outlined.MyLocation else Icons.Outlined.PushPin,
                                        null,
                                        tint = if (pin.isPartyLocation) MaterialTheme.colorScheme.primary else GoldHighlight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pin.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (pin.note.isNotBlank()) {
                                            Text(pin.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Icon(Icons.Outlined.NearMe, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    if (filteredLandmarks.isNotEmpty()) {
                        item {
                            Text(
                                "Città & Regioni (${filteredLandmarks.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(filteredLandmarks, key = { "lm-${it.id}" }) { lm ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToLandmark(lm) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Place, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lm.name, style = MaterialTheme.typography.titleSmall)
                                        Text(lm.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Outlined.NearMe, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    if (filteredPins.isEmpty() && filteredLandmarks.isEmpty()) {
                        item {
                            Text("Nessun luogo trovato.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}

private data class MapRect(val left: Float, val top: Float, val width: Float, val height: Float)

private fun computeBaseRect(viewport: IntSize, aspectRatio: Float): MapRect {
    if (viewport.width <= 0 || viewport.height <= 0) return MapRect(0f, 0f, 0f, 0f)
    val vw = viewport.width.toFloat()
    val vh = viewport.height.toFloat()
    val vpAspect = vw / vh
    val w: Float
    val h: Float
    if (vpAspect > aspectRatio) {
        h = vh
        w = h * aspectRatio
    } else {
        w = vw
        h = w / aspectRatio
    }
    return MapRect(
        left = (vw - w) / 2f,
        top = (vh - h) / 2f,
        width = w,
        height = h
    )
}

@Composable
private fun BuiltInAtlasCanvas(
    spec: BuiltInMapSpec,
    darkTheme: Boolean,
    baseRect: MapRect,
    viewportSize: IntSize,
    scale: Float,
    offset: Offset,
    modifier: Modifier = Modifier
) {
    val seaColor = if (darkTheme) Color(0xFF0E1A2B) else Color(0xFFC5DCE6)
    val gridColor = if (darkTheme) Color(0xFF1A2D44) else Color(0xFFAECBD8)
    val landColor = if (darkTheme) Color(0xFF22252D) else Color(0xFFEBE0C8)
    val coastStroke = if (darkTheme) Color(0xFF5D7694) else Color(0xFF8C7B60)
    val forestColor = if (darkTheme) Color(0xFF1C3028) else Color(0xFFC8D6B4)
    val desertColor = if (darkTheme) Color(0xFF332B20) else Color(0xFFE3D0A8)
    val riverColor = if (darkTheme) Color(0xFF28537A) else Color(0xFF77ACC4)
    val roadColor = if (darkTheme) Color(0xFFB5925B) else Color(0xFF8C6239)
    val mountainColor = if (darkTheme) Color(0xFF565E70) else Color(0xFF9E8D76)

    Canvas(modifier = modifier) {
        val cx = viewportSize.width / 2f
        val cy = viewportSize.height / 2f

        fun toCanvas(nx: Float, ny: Float): Offset {
            val bx = baseRect.left + nx * baseRect.width
            val by = baseRect.top + ny * baseRect.height
            return Offset(
                x = cx + (bx - cx) * scale + offset.x,
                y = cy + (by - cy) * scale + offset.y
            )
        }

        // Sea background
        drawRect(color = seaColor)

        // Subtle cartographic latitude/longitude grid
        for (i in 1..9) {
            val f = i / 10f
            drawLine(gridColor, toCanvas(f, 0f), toCanvas(f, 1f), strokeWidth = 1f)
            drawLine(gridColor, toCanvas(0f, f), toCanvas(1f, f), strokeWidth = 1f)
        }

        // Landmasses with soft coastal shallow-water halo
        val shallowWater = if (darkTheme) Color(0x442A4C72) else Color(0x558BC0D4)
        spec.landMasses.forEach { poly ->
            val path = Path().apply {
                poly.points.forEachIndexed { idx, (px, py) ->
                    val pt = toCanvas(px, py)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(path, color = shallowWater, style = Stroke(width = (10f * min(scale, 2.2f))))
            drawPath(path, color = landColor)
            drawPath(path, color = coastStroke, style = Stroke(width = (2.2f * min(scale, 2.5f))))
        }

        // Deserts / Moorlands
        spec.deserts.forEach { poly ->
            val path = Path().apply {
                poly.points.forEachIndexed { idx, (px, py) ->
                    val pt = toCanvas(px, py)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(path, color = desertColor)
        }

        // Forests
        spec.forests.forEach { poly ->
            val path = Path().apply {
                poly.points.forEachIndexed { idx, (px, py) ->
                    val pt = toCanvas(px, py)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(path, color = forestColor)
        }

        // Rivers & Inland Seas
        spec.rivers.forEach { poly ->
            val path = Path().apply {
                poly.points.forEachIndexed { idx, (px, py) ->
                    val pt = toCanvas(px, py)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                if (poly.closed) close()
            }
            if (poly.closed) {
                drawPath(path, color = seaColor)
                drawPath(path, color = coastStroke, style = Stroke(width = 1.8f))
            } else {
                drawPath(path, color = riverColor, style = Stroke(width = (2.5f * min(scale, 2.5f))))
            }
        }

        // Trade Roads (dashed)
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        spec.roads.forEach { poly ->
            val path = Path().apply {
                poly.points.forEachIndexed { idx, (px, py) ->
                    val pt = toCanvas(px, py)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(path, color = roadColor, style = Stroke(width = 2.2f, pathEffect = dash))
        }

        // Mountain peaks (two-tone shaded peaks for crisp atlas readability)
        val peakSize = 10f * min(scale, 2.2f)
        val mountainShade = if (darkTheme) Color(0xFF394050) else Color(0xFF776854)
        spec.mountains.forEach { (mx, my) ->
            val c = toCanvas(mx, my)
            val mPath = Path().apply {
                moveTo(c.x, c.y - peakSize)
                lineTo(c.x + peakSize * 0.9f, c.y + peakSize * 0.65f)
                lineTo(c.x - peakSize * 0.9f, c.y + peakSize * 0.65f)
                close()
            }
            val rightSlope = Path().apply {
                moveTo(c.x, c.y - peakSize)
                lineTo(c.x + peakSize * 0.9f, c.y + peakSize * 0.65f)
                lineTo(c.x + peakSize * 0.05f, c.y + peakSize * 0.65f)
                close()
            }
            drawPath(mPath, color = mountainColor.copy(alpha = 0.72f))
            drawPath(rightSlope, color = mountainShade.copy(alpha = 0.65f))
            drawPath(mPath, color = mountainColor, style = Stroke(width = 1.3f))
        }

        // Map Border Frame & Subtle Compass Rose (top-left of map)
        val tl = toCanvas(0f, 0f)
        val br = toCanvas(1f, 1f)
        drawRect(
            color = coastStroke.copy(alpha = 0.6f),
            topLeft = tl,
            size = Size(br.x - tl.x, br.y - tl.y),
            style = Stroke(width = 2.5f)
        )
        val compassCenter = toCanvas(0.09f, 0.11f)
        val r = 16f * min(scale, 1.8f)
        drawCircle(color = coastStroke.copy(alpha = 0.5f), radius = r, center = compassCenter, style = Stroke(width = 1.5f))
        drawLine(roadColor, Offset(compassCenter.x, compassCenter.y - r * 1.25f), Offset(compassCenter.x, compassCenter.y + r * 1.25f), strokeWidth = 2f)
        drawLine(coastStroke, Offset(compassCenter.x - r, compassCenter.y), Offset(compassCenter.x + r, compassCenter.y), strokeWidth = 1.4f)
    }
}

@Composable
private fun LandmarkMarker(
    landmark: MapLandmark,
    screenPos: Offset,
    darkTheme: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val xOff = (screenPos.x - with(density) { 48.dp.toPx() }).roundToInt()
    val yOff = (screenPos.y - with(density) { 10.dp.toPx() }).roundToInt()

    Column(
        modifier = Modifier
            .offset { IntOffset(xOff, yOff) }
            .widthIn(min = 96.dp, max = 148.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (landmark.kind != LandmarkKind.SEA && landmark.kind != LandmarkKind.REGION) {
            val dotSize = when (landmark.kind) {
                LandmarkKind.METROPOLIS -> 11.dp
                LandmarkKind.CITY, LandmarkKind.LANDMARK -> 8.dp
                else -> 6.dp
            }
            val dotColor = when {
                selected -> GoldHighlight
                landmark.kind == LandmarkKind.METROPOLIS -> MaterialTheme.colorScheme.primary
                landmark.kind == LandmarkKind.LANDMARK -> TempHpCyan
                else -> if (darkTheme) Color(0xFFE6DEC8) else Color(0xFF3E3426)
            }
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Surface(
            color = when {
                selected -> MaterialTheme.colorScheme.primaryContainer
                landmark.kind == LandmarkKind.SEA || landmark.kind == LandmarkKind.REGION -> Color.Transparent
                darkTheme -> Color(0xBF121620)
                else -> Color(0xCCFFFBF4)
            },
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = landmark.name,
                fontSize = when (landmark.kind) {
                    LandmarkKind.METROPOLIS -> 11.sp
                    LandmarkKind.SEA, LandmarkKind.REGION -> 10.sp
                    else -> 10.sp
                },
                fontWeight = if (landmark.kind == LandmarkKind.METROPOLIS || selected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    landmark.kind == LandmarkKind.SEA -> if (darkTheme) Color(0xFF7AA7D1) else Color(0xFF36627A)
                    landmark.kind == LandmarkKind.REGION -> if (darkTheme) Color(0xFFB5A98F) else Color(0xFF6B5B44)
                    darkTheme -> Color(0xFFF3EDE0)
                    else -> Color(0xFF1F1B14)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun CustomPinMarker(
    pin: MapPin,
    screenPos: Offset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val xOff = (screenPos.x - with(density) { 18.dp.toPx() }).roundToInt()
    val yOff = (screenPos.y - with(density) { 32.dp.toPx() }).roundToInt()
    val bg = if (pin.isPartyLocation) MaterialTheme.colorScheme.primary else GoldHighlight
    val fg = if (pin.isPartyLocation) MaterialTheme.colorScheme.onPrimary else Color(0xFF1F1600)

    Column(
        modifier = Modifier
            .offset { IntOffset(xOff, yOff) }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = bg,
            shape = CircleShape,
            shadowElevation = if (selected) 8.dp else 4.dp,
            border = BorderStroke(2.dp, Color.White),
            modifier = Modifier.size(if (pin.isPartyLocation) 34.dp else 28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (pin.isPartyLocation) Icons.Outlined.MyLocation else Icons.Outlined.PushPin,
                    contentDescription = pin.title,
                    tint = fg,
                    modifier = Modifier.size(if (pin.isPartyLocation) 19.dp else 16.dp)
                )
            }
        }
        Surface(
            color = Color(0xDE101218),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = pin.title,
                color = if (pin.isPartyLocation) GoldHighlight else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun AddMapPinDialog(
    onConfirm: (title: String, note: String, isPartyLocation: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isParty by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Segna Posizione sulla Mappa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isParty,
                        onClick = { isParty = true },
                        label = { Text("Siamo qui (Gruppo)") },
                        leadingIcon = { Icon(Icons.Outlined.MyLocation, null, Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = !isParty,
                        onClick = { isParty = false },
                        label = { Text("Segnaposto") },
                        leadingIcon = { Icon(Icons.Outlined.PushPin, null, Modifier.size(16.dp)) }
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isParty) "Nome luogo (es. Waterdeep, Bosco...)" else "Titolo segnaposto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isParty) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (missione, PNG, tesoro...)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title.trim(), note.trim(), isParty) }) {
                Text(if (isParty) "Sposta Gruppo" else "Aggiungi Pin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

private fun loadAssetBitmap(context: Context, assetPath: String): ImageBitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }
        val maxDim = 4096
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap() }
    }.getOrNull()
}

private fun loadScaledBitmap(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    val file = File(path)
    if (!file.exists()) return null
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val maxDim = 4096
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
    }.getOrNull()
}
