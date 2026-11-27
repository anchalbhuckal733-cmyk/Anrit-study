package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.AppLanguage
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CosmosBlack
import com.example.ui.theme.CosmosNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VividViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle3D(
    val xNorm: Float,   // -1f..1f in 3D space
    val yNorm: Float,   // -1f..1f in 3D space
    val zOffset: Float, // 0f..1f depth seed
    val speed: Float,
    val baseRadius: Float,
    val phase: Float,
    val paletteIndex: Int // 0=NeonCyan, 1=ElectricBlue, 2=ElectricPurple, 3=VividViolet
)

private data class OrbitRing3D(
    val radiusFrac: Float,
    val tiltXDeg: Float,
    val tiltZDeg: Float,
    val speedFactor: Float,
    val ringColor: Color,
    val nodeColor: Color,
    val strokeWidth: Float
)

@Composable
fun WelcomeScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    onToggleLanguage: () -> Unit,
    onEnterApp: () -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var signInBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Staggered cinematic entrance
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    // Interactive 3D perspective tilt via touch drag (springs back smoothly)
    var userTiltX by remember { mutableFloatStateOf(0f) }
    var userTiltY by remember { mutableFloatStateOf(0f) }
    val smoothUserTiltX by animateFloatAsState(
        targetValue = userTiltX,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "user_tilt_x"
    )
    val smoothUserTiltY by animateFloatAsState(
        targetValue = userTiltY,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "user_tilt_y"
    )

    val particles3D = remember {
        val rng = Random(2026)
        List(96) { idx ->
            StarParticle3D(
                xNorm = (rng.nextFloat() * 2f - 1f) * 1.15f,
                yNorm = (rng.nextFloat() * 2f - 1f) * 1.15f,
                zOffset = rng.nextFloat(),
                speed = rng.nextFloat() * 0.45f + 0.25f,
                baseRadius = rng.nextFloat() * 3.8f + 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                paletteIndex = idx % 4
            )
        }
    }

    val orbitRings = remember {
        listOf(
            OrbitRing3D(0.31f, 68f, -18f, 1.0f, NeonCyan, StarlightWhite, 2.4f),
            OrbitRing3D(0.39f, 64f, 28f, -1.35f, ElectricPurple, VividViolet, 2.0f),
            OrbitRing3D(0.47f, 74f, -4f, 0.72f, ElectricBlue, AuroraTeal, 1.6f)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "welcome_cinematic_3d")

    val depthStream by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "depth_stream"
    )
    val orbitClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
        label = "orbit_clock"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            tween(2900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "float_logo"
    )
    val autoTilt3D by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            tween(4200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "auto_tilt_3d"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            tween(2400, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val sheenProgress by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(3400, delayMillis = 1200, easing = FastOutSlowInEasing)),
        label = "specular_sheen"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CosmosBlack, CosmosNavy, Color(0xFF150C38), CosmosBlack)
                )
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        userTiltX = 0f
                        userTiltY = 0f
                    },
                    onDragCancel = {
                        userTiltX = 0f
                        userTiltY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    userTiltY = (userTiltY + dragAmount.x * 0.08f).coerceIn(-18f, 18f)
                    userTiltX = (userTiltX - dragAmount.y * 0.08f).coerceIn(-14f, 14f)
                }
            }
    ) {
        // Full-Screen Cinematic 3D Canvas Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val focalCenter = Offset(w * 0.5f + smoothUserTiltY * 2.2f, h * 0.31f + smoothUserTiltX * 1.8f)

            // 1. Volumetric Blue & Purple Cosmic Nebulas
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.34f * glowPulse),
                        ElectricPurple.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = focalCenter,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = focalCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VividViolet.copy(alpha = 0.28f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f - smoothUserTiltY * 2f, h * 0.44f),
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = Offset(w * 0.5f - smoothUserTiltY * 2f, h * 0.44f)
            )

            // 2. 3D Perspective Holographic Horizon Grid (Lower Floor)
            drawPerspectiveFloorGrid(
                w = w,
                h = h,
                scrollPhase = (depthStream * 4f) % 1f,
                tiltOffsetX = smoothUserTiltY * 3f
            )

            // 3. 3D Warping Starfield & Blue/Purple Motion-Trail Particles
            val palette = listOf(NeonCyan, ElectricBlue, ElectricPurple, VividViolet)
            particles3D.forEach { p ->
                // z moves from 1.0 (far) toward 0.12 (near) smoothly
                val rawZ = (p.zOffset - depthStream * p.speed + 1f) % 1f
                val z = 0.12f + rawZ * 0.88f
                val prevZ = (z + 0.045f).coerceAtMost(1.0f)

                val swayX = sin(depthStream * 2f * PI.toFloat() + p.phase) * 0.04f
                val swayY = cos(depthStream * 2f * PI.toFloat() + p.phase) * 0.03f

                val projScale = 0.45f / z
                val prevScale = 0.45f / prevZ

                val px = focalCenter.x + (p.xNorm + swayX) * w * 0.46f * projScale
                val py = focalCenter.y + (p.yNorm + swayY) * h * 0.42f * projScale
                val prevPx = focalCenter.x + (p.xNorm + swayX) * w * 0.46f * prevScale
                val prevPy = focalCenter.y + (p.yNorm + swayY) * h * 0.42f * prevScale

                if (px in -40f..(w + 40f) && py in -40f..(h + 40f)) {
                    val depthAlpha = ((1f - rawZ) * 0.9f).coerceIn(0.08f, 0.92f)
                    val radius = (p.baseRadius * (1.25f - rawZ * 0.8f)).coerceAtLeast(1.1f)
                    val color = palette[p.paletteIndex]

                    // Subtle 3D warp trail for fast near particles
                    if (rawZ < 0.55f) {
                        drawLine(
                            color = color.copy(alpha = depthAlpha * 0.42f),
                            start = Offset(prevPx, prevPy),
                            end = Offset(px, py),
                            strokeWidth = radius * 0.85f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Outer neon halo
                    drawCircle(
                        color = color.copy(alpha = depthAlpha * 0.22f),
                        radius = radius * 3.1f,
                        center = Offset(px, py)
                    )
                    // Bright core
                    drawCircle(
                        color = color.copy(alpha = depthAlpha),
                        radius = radius,
                        center = Offset(px, py)
                    )
                }
            }

            // 4. Concentric 3D Tilted Gyroscope Orbital Rings around Logo
            orbitRings.forEach { ring ->
                draw3DOrbitRing(
                    center = focalCenter,
                    radiusPx = w * ring.radiusFrac,
                    tiltXDeg = ring.tiltXDeg + smoothUserTiltX * 0.6f,
                    tiltZDeg = ring.tiltZDeg + smoothUserTiltY * 0.5f,
                    orbitDeg = orbitClock * ring.speedFactor,
                    ringColor = ring.ringColor,
                    nodeColor = ring.nodeColor,
                    strokeWidth = ring.strokeWidth
                )
            }

            // 5. Rotating Volumetric Halo Ring right behind the Emblem
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.55f * glowPulse),
                        ElectricPurple.copy(alpha = 0.25f),
                        VividViolet.copy(alpha = 0.65f * glowPulse),
                        ElectricBlue.copy(alpha = 0.2f),
                        NeonCyan.copy(alpha = 0.55f * glowPulse)
                    ),
                    center = focalCenter
                ),
                radius = w * 0.235f,
                center = focalCenter,
                style = Stroke(width = 4.5f)
            )
        }

        // Foreground Content Layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonBadge(text = if (isHi) "100% निःशुल्क शिक्षा" else "100% FREE EDUCATION")
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Glowing 3D Perspective Logo Emblem with Specular Light Sweep
            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(550)) + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { -40 }
                )
            ) {
                Box(
                    modifier = Modifier.size(182.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer Canvas Glow Aura
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    NeonCyan.copy(alpha = 0.42f * glowPulse),
                                    ElectricPurple.copy(alpha = 0.24f * glowPulse),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.52f
                        )
                    }

                    // 3D Floating & Tilting Logo Disc
                    Box(
                        modifier = Modifier
                            .size(156.dp)
                            .graphicsLayer {
                                translationY = floatY
                                rotationY = autoTilt3D + smoothUserTiltY
                                rotationX = (-autoTilt3D * 0.45f) + smoothUserTiltX
                                cameraDistance = 14f * density
                            }
                            .clip(CircleShape)
                            .border(
                                width = 2.8.dp,
                                brush = Brush.linearGradient(
                                    listOf(NeonCyan, ElectricBlue, ElectricPurple, VividViolet)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_anrit_emblem_1795799121867),
                            contentDescription = "ANRIT STUDY Glowing 3D Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Specular holographic sheen sweep over logo
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sx = size.width * sheenProgress
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        StarlightWhite.copy(alpha = 0.26f),
                                        NeonCyan.copy(alpha = 0.18f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sx - 50f, 0f),
                                    end = Offset(sx + 50f, size.height)
                                ),
                                start = Offset(sx - 30f, -20f),
                                end = Offset(sx + 30f, size.height + 20f),
                                strokeWidth = 42f
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Luminous Gradient ANRIT STUDY Title + Creator Signature
            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(650, delayMillis = 120)) + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { 28 }
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ANRIT STUDY",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            letterSpacing = 3.2.sp,
                            brush = Brush.linearGradient(
                                colors = listOf(StarlightWhite, NeonCyan, ElectricPurple, StarlightWhite)
                            ),
                            shadow = Shadow(
                                color = ElectricBlue.copy(alpha = 0.72f * glowPulse),
                                offset = Offset(0f, 0f),
                                blurRadius = 26f
                            )
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CosmosNavy.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.2.dp,
                            Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue, VividViolet))
                        ),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isHi) "निर्माता: आंचल दातोली • Created by Anchal Datoli" else "Created by Anchal Datoli",
                                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.6.sp),
                                color = StarlightWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isHi) {
                    "कक्षा 1 से ग्रेजुएशन, SSC, HSSC CET, हरियाणा पुलिस, रेलवे, बैंकिंग और UPSC की निःशुल्क तैयारी — AI ट्यूटर, लाइव न्यूज़, 3D मानचित्र व दैनिक अभ्यास के साथ।"
                } else {
                    "Education For Everyone. Free Class 1–Graduation AI Tutor, SSC, HSSC CET, Haryana Police, Railway, Banking & UPSC Prep, Live News, YouTube Finder & 3D Maps."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MistSlate,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 520.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(700, delayMillis = 240)) + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { 36 }
                )
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlowingActionButton(
                        text = if (isHi) "निःशुल्क अध्ययन शुरू करें (लॉगिन आवश्यक नहीं)" else "Enter Free Study Hub (No Login Required)",
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = onEnterApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enter_guest_button")
                    )

                    if (!isSignedIn) {
                        OutlinedButton(
                            onClick = {
                                signInBusy = true
                                authError = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        signInBusy = false
                                        onEnterApp()
                                    },
                                    onAuthError = { msg ->
                                        signInBusy = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        signInBusy = false
                                    }
                                )
                            },
                            enabled = !signInBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("welcome_google_signin_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (signInBusy) {
                                    if (isHi) "साइन इन हो रहा है..." else "Signing in..."
                                } else {
                                    if (isHi) "वैकल्पिक: Google से सिंक करें" else "Optional: Sign in with Google to Sync"
                                },
                                color = StarlightWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    authError?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isHi) "कोई पेड कोर्स नहीं • कोई सब्सक्रिप्शन नहीं • सबके लिए शिक्षा"
                else "No Paid Courses • No Subscriptions • Open For Every Student",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun DrawScope.drawPerspectiveFloorGrid(
    w: Float,
    h: Float,
    scrollPhase: Float,
    tiltOffsetX: Float
) {
    val horizonY = h * 0.64f
    val vanishX = w * 0.5f + tiltOffsetX

    // Subtle horizon glow line
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, ElectricBlue.copy(alpha = 0.25f), ElectricPurple.copy(alpha = 0.28f), Color.Transparent)
        ),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 1.5f
    )

    // Converging perspective rays
    val rayCount = 10
    for (i in -rayCount..rayCount) {
        val spreadX = vanishX + i * (w * 0.16f)
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, ElectricPurple.copy(alpha = 0.14f), NeonCyan.copy(alpha = 0.06f)),
                startY = horizonY,
                endY = h
            ),
            start = Offset(vanishX, horizonY),
            end = Offset(spreadX, h),
            strokeWidth = 1.1f
        )
    }

    // Horizontal depth lines accelerating toward viewer
    val rows = 7
    for (r in 0 until rows) {
        val t = ((r.toFloat() + scrollPhase) / rows.toFloat()).coerceIn(0f, 1f)
        val easedY = horizonY + (h - horizonY) * (t * t)
        val alpha = (t * 0.18f).coerceIn(0.02f, 0.18f)
        drawLine(
            color = ElectricBlue.copy(alpha = alpha),
            start = Offset(0f, easedY),
            end = Offset(w, easedY),
            strokeWidth = 1f + t * 0.8f
        )
    }
}

private fun DrawScope.draw3DOrbitRing(
    center: Offset,
    radiusPx: Float,
    tiltXDeg: Float,
    tiltZDeg: Float,
    orbitDeg: Float,
    ringColor: Color,
    nodeColor: Color,
    strokeWidth: Float
) {
    val tiltXRad = Math.toRadians(tiltXDeg.toDouble())
    val tiltZRad = Math.toRadians(tiltZDeg.toDouble())
    val cosTiltX = cos(tiltXRad).toFloat()
    val sinTiltX = sin(tiltXRad).toFloat()
    val cosTiltZ = cos(tiltZRad).toFloat()
    val sinTiltZ = sin(tiltZRad).toFloat()

    val steps = 64
    val backPath = Path()
    val frontPath = Path()
    var backStarted = false
    var frontStarted = false

    for (i in 0..steps) {
        val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
        val x0 = radiusPx * cos(theta)
        val y0 = radiusPx * sin(theta)

        // Tilt around X axis -> compresses y0 by cosTiltX, creates depth z0
        val y1 = y0 * cosTiltX
        val z1 = y0 * sinTiltX

        // Rotate in screen plane around Z axis
        val sx = center.x + (x0 * cosTiltZ - y1 * sinTiltZ)
        val sy = center.y + (x0 * sinTiltZ + y1 * cosTiltZ)

        if (z1 >= 0f) {
            if (!frontStarted) {
                frontPath.moveTo(sx, sy)
                frontStarted = true
            } else {
                frontPath.lineTo(sx, sy)
            }
            backStarted = false
        } else {
            if (!backStarted) {
                backPath.moveTo(sx, sy)
                backStarted = true
            } else {
                backPath.lineTo(sx, sy)
            }
            frontStarted = false
        }
    }

    drawPath(backPath, color = ringColor.copy(alpha = 0.16f), style = Stroke(width = strokeWidth * 0.8f))
    drawPath(frontPath, color = ringColor.copy(alpha = 0.42f), style = Stroke(width = strokeWidth))

    // Glowing orbiting energy node
    val orbitRad = Math.toRadians(orbitDeg.toDouble()).toFloat()
    val nx0 = radiusPx * cos(orbitRad)
    val ny0 = radiusPx * sin(orbitRad)
    val ny1 = ny0 * cosTiltX
    val nz1 = ny0 * sinTiltX
    val nx = center.x + (nx0 * cosTiltZ - ny1 * sinTiltZ)
    val ny = center.y + (nx0 * sinTiltZ + ny1 * cosTiltZ)
    val depthScale = if (nz1 >= 0f) 1.15f else 0.78f
    val nodeAlpha = if (nz1 >= 0f) 0.95f else 0.45f

    drawCircle(
        color = nodeColor.copy(alpha = 0.25f * nodeAlpha),
        radius = 16f * depthScale,
        center = Offset(nx, ny)
    )
    drawCircle(
        color = nodeColor.copy(alpha = nodeAlpha),
        radius = 5.8f * depthScale,
        center = Offset(nx, ny)
    )
}
