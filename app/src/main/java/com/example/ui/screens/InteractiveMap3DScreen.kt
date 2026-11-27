package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.content.IndiaHaryanaMapData
import com.example.data.content.MapPoint
import com.example.data.content.MapRegion
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CosmosBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import kotlin.math.cos
import kotlin.math.sin

private enum class MapMode { INDIA, HARYANA }

@Composable
fun InteractiveMap3DScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onRecordQuizAttempt: (Boolean) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var mapMode by remember { mutableStateOf(MapMode.INDIA) }
    val regions = remember(mapMode) {
        if (mapMode == MapMode.INDIA) IndiaHaryanaMapData.indiaRegions else IndiaHaryanaMapData.haryanaDistricts
    }
    var selectedRegion by remember(mapMode) { mutableStateOf(regions.first()) }
    var quizActive by remember { mutableStateOf(false) }
    var quizIndex by remember(mapMode) { mutableIntStateOf(0) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }

    val activeQuizzes = remember(mapMode) {
        if (mapMode == MapMode.INDIA) {
            IndiaHaryanaMapData.mapQuizzes.filter { it.id.startsWith("mq_i") }
        } else {
            IndiaHaryanaMapData.mapQuizzes.filter { it.id.startsWith("mq_h") }
        }
    }

    // 3D Camera parameters
    var tiltAngleDeg by remember { mutableFloatStateOf(26f) }
    var yawAngleDeg by remember { mutableFloatStateOf(-8f) }
    var zoomScale by remember { mutableFloatStateOf(1f) }

    val animatedLift by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 350f),
        label = "region_lift"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "इंटरैक्टिव 3D मानचित्र" else "Interactive 3D Maps",
            subtitle = if (isHi) "भारत के राज्य व हरियाणा के 22 जिले" else "3D India & All 22 Haryana Districts",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = mapMode == MapMode.INDIA,
                onClick = {
                    mapMode = MapMode.INDIA
                    quizFeedback = null
                },
                label = { Text(if (isHi) "3D भारत मानचित्र" else "3D India Map") },
                modifier = Modifier.testTag("map_mode_india")
            )
            FilterChip(
                selected = mapMode == MapMode.HARYANA,
                onClick = {
                    mapMode = MapMode.HARYANA
                    quizFeedback = null
                },
                label = { Text(if (isHi) "3D हरियाणा (22 जिले)" else "3D Haryana (22)") },
                modifier = Modifier.testTag("map_mode_haryana")
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.8f) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.ZoomIn, "Zoom in", tint = NeonCyan)
            }
            IconButton(
                onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.75f) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.ZoomOut, "Zoom out", tint = NeonCyan)
            }
            IconButton(
                onClick = {
                    tiltAngleDeg = 26f
                    yawAngleDeg = -8f
                    zoomScale = 1f
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.RestartAlt, "Reset 3D view", tint = ElectricPurple)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3D Map Canvas Card
            item {
                GlassCard3D(accentColor = NeonCyan, contentPadding = PaddingValues(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonBadge(
                            text = if (isHi) "घुमाने के लिए खींचें • चुनने के लिए टैप करें" else "DRAG TO TILT 3D • TAP REGION",
                            color = NeonCyan
                        )
                        FilterChip(
                            selected = quizActive,
                            onClick = {
                                quizActive = !quizActive
                                quizFeedback = null
                            },
                            leadingIcon = { Icon(Icons.Default.Quiz, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (isHi) "मैप क्विज़" else "Map Quiz") },
                            modifier = Modifier.testTag("toggle_map_quiz_btn")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                    ) {
                        var projectedCache by remember { mutableStateOf<List<Pair<MapRegion, List<Offset>>>>(emptyList()) }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(regions, tiltAngleDeg, yawAngleDeg, zoomScale) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        yawAngleDeg = (yawAngleDeg + dragAmount.x * 0.14f).coerceIn(-35f, 35f)
                                        tiltAngleDeg = (tiltAngleDeg - dragAmount.y * 0.14f).coerceIn(8f, 52f)
                                    }
                                }
                                .pointerInput(regions, tiltAngleDeg, yawAngleDeg, zoomScale, quizActive, quizIndex) {
                                    detectTapGestures { tapOffset ->
                                        val hit = projectedCache.reversed().firstOrNull { (_, poly) ->
                                            pointInPolygon(tapOffset, poly)
                                        }?.first
                                        if (hit != null) {
                                            selectedRegion = hit
                                            if (quizActive && activeQuizzes.isNotEmpty()) {
                                                val currentQuiz = activeQuizzes[quizIndex % activeQuizzes.size]
                                                val correct = hit.id == currentQuiz.targetRegionId
                                                onRecordQuizAttempt(correct)
                                                quizFeedback = if (correct) {
                                                    if (isHi) "सही उत्तर! (${hit.nameHi})" else "Correct! You tapped ${hit.nameEn} (+15 XP)"
                                                } else {
                                                    if (isHi) "आपने ${hit.nameHi} चुना। संकेत: ${currentQuiz.hintHi}" else "You tapped ${hit.nameEn}. Hint: ${currentQuiz.hintEn}"
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val radTilt = Math.toRadians(tiltAngleDeg.toDouble())
                            val radYaw = Math.toRadians(yawAngleDeg.toDouble())
                            val cosT = cos(radTilt).toFloat()
                            val sinT = sin(radTilt).toFloat()
                            val cosY = cos(radYaw).toFloat()
                            val sinY = sin(radYaw).toFloat()

                            fun project(p: MapPoint, elevationPx: Float): Offset {
                                val nx = (p.x - 0.5f) * w * 0.88f * zoomScale
                                val ny = (p.y - 0.5f) * h * 0.88f * zoomScale
                                val rx = nx * cosY - ny * sinY * 0.35f
                                val ry = (nx * sinY * 0.35f + ny * cosY) * cosT
                                val depthY = -elevationPx * sinT
                                return Offset(w * 0.5f + rx, h * 0.52f + ry + depthY)
                            }

                            // Draw subtle 3D holographic grid floor
                            val gridStep = 0.1f
                            for (i in 0..10) {
                                val t = i * gridStep
                                drawLine(
                                    color = NeonCyan.copy(alpha = 0.08f),
                                    start = project(MapPoint(0f, t), -14f),
                                    end = project(MapPoint(1f, t), -14f),
                                    strokeWidth = 1f
                                )
                                drawLine(
                                    color = ElectricPurple.copy(alpha = 0.08f),
                                    start = project(MapPoint(t, 0f), -14f),
                                    end = project(MapPoint(t, 1f), -14f),
                                    strokeWidth = 1f
                                )
                            }

                            val newProjected = mutableListOf<Pair<MapRegion, List<Offset>>>()

                            // Sort back-to-front by average y for clean 3D painter's order
                            val ordered = regions.sortedBy { r -> r.polygon.map { it.y }.average() }

                            ordered.forEach { region ->
                                val isSel = region.id == selectedRegion.id
                                val lift = if (isSel) 26f * animatedLift else 10f * region.elevationWeight
                                val topPts = region.polygon.map { project(it, lift) }
                                val basePts = region.polygon.map { project(it, 0f) }
                                newProjected += region to topPts

                                // Extruded 3D side walls
                                for (i in topPts.indices) {
                                    val next = (i + 1) % topPts.size
                                    val wallPath = Path().apply {
                                        moveTo(topPts[i].x, topPts[i].y)
                                        lineTo(topPts[next].x, topPts[next].y)
                                        lineTo(basePts[next].x, basePts[next].y)
                                        lineTo(basePts[i].x, basePts[i].y)
                                        close()
                                    }
                                    drawPath(
                                        path = wallPath,
                                        color = region.baseColor.copy(alpha = if (isSel) 0.58f else 0.30f)
                                    )
                                }

                                // Top face
                                val topPath = Path().apply {
                                    topPts.forEachIndexed { idx, pt ->
                                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                    }
                                    close()
                                }
                                drawPath(
                                    path = topPath,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            region.baseColor.copy(alpha = if (isSel) 0.95f else 0.65f),
                                            if (isSel) ElectricPurple.copy(alpha = 0.90f) else CosmosBlack.copy(alpha = 0.35f)
                                        )
                                    )
                                )
                                drawPath(
                                    path = topPath,
                                    color = if (isSel) StarlightWhite else region.baseColor.copy(alpha = 0.9f),
                                    style = Stroke(width = if (isSel) 4f else 1.8f)
                                )
                            }
                            projectedCache = newProjected
                        }
                    }
                }
            }

            // Map Quiz Challenge Card
            if (quizActive && activeQuizzes.isNotEmpty()) {
                val q = activeQuizzes[quizIndex % activeQuizzes.size]
                item {
                    GlassCard3D(accentColor = AmberGold) {
                        NeonBadge(text = if (isHi) "3D मानचित्र क्विज़ #${quizIndex % activeQuizzes.size + 1}" else "3D MAP QUIZ", color = AmberGold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isHi) q.promptHi else q.promptEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite
                        )
                        quizFeedback?.let { fb ->
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = fb,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (fb.startsWith("Correct") || fb.startsWith("सही")) EmeraldSuccess else CoralError
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        GlowingActionButton(
                            text = if (isHi) "अगला मानचित्र प्रश्न" else "Next Map Challenge",
                            onClick = {
                                quizIndex++
                                quizFeedback = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Selected Region Info Panel (History, Geography, Culture, Administration)
            item {
                GlassCard3D(accentColor = selectedRegion.baseColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) selectedRegion.nameHi else selectedRegion.nameEn,
                                style = MaterialTheme.typography.headlineMedium,
                                color = StarlightWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHi) "राजधानी / मुख्यालय: ${selectedRegion.capitalOrHqHi}"
                                else "Capital / HQ: ${selectedRegion.capitalOrHqEn}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan
                            )
                        }
                        NeonBadge(
                            text = if (mapMode == MapMode.INDIA) "INDIA" else "HARYANA",
                            color = selectedRegion.baseColor
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    InfoBlock(
                        label = if (isHi) "इतिहास (History)" else "History",
                        body = if (isHi) selectedRegion.historyHi else selectedRegion.historyEn,
                        accent = NeonCyan
                    )
                    InfoBlock(
                        label = if (isHi) "भूगोल (Geography)" else "Geography",
                        body = if (isHi) selectedRegion.geographyHi else selectedRegion.geographyEn,
                        accent = EmeraldSuccess
                    )
                    InfoBlock(
                        label = if (isHi) "संस्कृति (Culture)" else "Culture",
                        body = if (isHi) selectedRegion.cultureHi else selectedRegion.cultureEn,
                        accent = ElectricPurple
                    )
                    InfoBlock(
                        label = if (isHi) "प्रशासन (Administration)" else "Administration",
                        body = if (isHi) selectedRegion.administrationHi else selectedRegion.administrationEn,
                        accent = AmberGold
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(label: String, body: String, accent: Color) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite.copy(alpha = 0.92f))
    }
}

private fun pointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
    if (polygon.size < 3) return false
    var inside = false
    var j = polygon.size - 1
    for (i in polygon.indices) {
        val pi = polygon[i]
        val pj = polygon[j]
        if ((pi.y > point.y) != (pj.y > point.y) &&
            point.x < (pj.x - pi.x) * (point.y - pi.y) / ((pj.y - pi.y).takeIf { it != 0f } ?: 0.0001f) + pi.x
        ) {
            inside = !inside
        }
        j = i
    }
    return inside
}
