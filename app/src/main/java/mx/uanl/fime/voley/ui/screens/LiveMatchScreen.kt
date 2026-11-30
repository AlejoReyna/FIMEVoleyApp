package mx.uanl.fime.voley.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.uanl.fime.voley.domain.*
import mx.uanl.fime.voley.ui.theme.CasinoColors
import mx.uanl.fime.voley.viewmodel.LiveMatchViewModel

@Composable
fun LiveMatchScreen(viewModel: LiveMatchViewModel) {
    val state by viewModel.state.collectAsState()
    var showOpponentPicker by remember { mutableStateOf(false) }

    val oppColor = Color(state.opponent.colorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CasinoColors.BgObsidian),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sportsbook Top Header + Live Pulse + Quick Actions
        item {
            SportsbookHeader(
                state = state,
                onSelectOpponent = { showOpponentPicker = true },
                onToggleSim = { viewModel.toggleAutoSimulation() },
                onSaveMatch = { viewModel.saveMatchToHistory() },
                onResetMatch = { viewModel.resetMatch() }
            )
        }

        // Saved feedback toast banner
        item {
            AnimatedVisibility(visible = state.savedFeedback != null) {
                state.savedFeedback?.let { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CasinoColors.FimeForest.copy(alpha = 0.25f))
                            .border(1.dp, CasinoColors.FimeNeon, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CasinoColors.FimeNeon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = msg,
                            color = CasinoColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 2. Casino-Style Scoreboard + Live Timer
        item {
            SportsbookScoreboardCard(
                state = state,
                oppColor = oppColor,
                onToggleTimer = { viewModel.toggleTimer() },
                onTogglePossession = { viewModel.togglePossession() }
            )
        }

        // 3. Interactive Live Court Visualizer (Possession Glow + Animated Ball + Rotations)
        item {
            LiveVolleyballCourtCard(
                state = state,
                oppColor = oppColor,
                onTogglePossession = { viewModel.togglePossession() }
            )
        }

        // 4. Rapid Live Console (Score & Action Controls)
        item {
            LiveActionConsoleCard(
                opponentCode = state.opponent.code,
                oppColor = oppColor,
                isMatchFinished = state.isMatchFinished,
                onFimeAction = { viewModel.recordAction(TeamSide.FIME, it) },
                onOppAction = { viewModel.recordAction(TeamSide.OPPONENT, it) }
            )
        }

        // 5. LIVE STATS PANEL (Directly Below the Court / Action Console)
        item {
            LiveStatsPanel(state = state, oppColor = oppColor)
        }

        // 6. Live Play-by-Play Ticker Feed
        item {
            PlayByPlayCard(state = state, oppColor = oppColor)
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showOpponentPicker) {
        OpponentPickerDialog(
            current = state.opponent,
            onDismiss = { showOpponentPicker = false },
            onSelected = {
                viewModel.selectOpponent(it)
                showOpponentPicker = false
            }
        )
    }
}

@Composable
private fun SportsbookHeader(
    state: LiveMatchState,
    onSelectOpponent: () -> Unit,
    onToggleSim: () -> Unit,
    onSaveMatch: () -> Unit,
    onResetMatch: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "livePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CasinoColors.LiveCrimson.copy(alpha = 0.2f))
                        .border(1.dp, CasinoColors.LiveCrimson, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CasinoColors.LiveCrimson.copy(alpha = pulseAlpha))
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (state.isMatchFinished) "FINAL" else "EN VIVO",
                            color = CasinoColors.LiveCrimson,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FIME VÓLEY LIVE",
                        color = CasinoColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "TORNEO UANL · ${state.venue}",
                        color = CasinoColors.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Rival switcher pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CasinoColors.SurfaceElevated)
                    .border(1.dp, CasinoColors.UanlGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .clickable { onSelectOpponent() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "vs ${state.opponent.code}",
                        color = CasinoColors.UanlGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = "Cambiar facultad rival",
                        tint = CasinoColors.UanlGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Utility ribbon (Auto-Sim, Save to DB, Reset 0-0)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeaderChipButton(
                modifier = Modifier.weight(1f),
                label = if (state.isAutoSimulating) "Detener Sim" else "Auto Simular",
                icon = if (state.isAutoSimulating) Icons.Default.Stop else Icons.Default.AutoAwesome,
                accent = if (state.isAutoSimulating) CasinoColors.LiveCrimson else CasinoColors.CyanElectric,
                onClick = onToggleSim
            )
            HeaderChipButton(
                modifier = Modifier.weight(1f),
                label = "Guardar BD",
                icon = Icons.Default.Save,
                accent = CasinoColors.FimeNeon,
                onClick = onSaveMatch
            )
            HeaderChipButton(
                modifier = Modifier.weight(0.85f),
                label = "Reiniciar",
                icon = Icons.Default.Refresh,
                accent = CasinoColors.UanlGold,
                onClick = onResetMatch
            )
        }
    }
}

@Composable
private fun HeaderChipButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 7.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun SportsbookScoreboardCard(
    state: LiveMatchState,
    oppColor: Color,
    onToggleTimer: () -> Unit,
    onTogglePossession: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF17233B), CasinoColors.SurfaceCard)
                )
            )
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top row: Set indicator + LIVE TIMER pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SET ${state.currentSet} · AL MEJOR DE 5",
                color = CasinoColors.UanlGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )

            // Interactive Timer Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CasinoColors.BgObsidian)
                    .border(
                        1.dp,
                        if (state.isTimerRunning) CasinoColors.FimeNeon else CasinoColors.UanlGold,
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onToggleTimer() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (state.isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Control de cronómetro",
                    tint = if (state.isTimerRunning) CasinoColors.FimeNeon else CasinoColors.UanlGold,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = state.formattedTimer,
                    color = CasinoColors.TextPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Main Score Row: FIME | SETS & CURRENT POINTS | RIVAL
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // FIME side
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.possession == TeamSide.FIME) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(CasinoColors.FimeNeon)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = "FIME",
                        color = CasinoColors.FimeNeon,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "Osos UANL",
                    color = CasinoColors.TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CasinoColors.FimeForest.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SETS: ${state.fimeSets}",
                        color = CasinoColors.FimeNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Center Points Display (Casino Digital Board)
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CasinoColors.BgObsidian)
                    .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "%02d".format(state.fimePoints),
                        color = if (state.possession == TeamSide.FIME) CasinoColors.FimeNeon else CasinoColors.TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = " : ",
                        color = CasinoColors.TextMuted,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "%02d".format(state.opponentPoints),
                        color = if (state.possession == TeamSide.OPPONENT) oppColor else CasinoColors.TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = if (state.possession == TeamSide.FIME) "◀ POSESIÓN FIME" else "POSESIÓN ${state.opponent.code} ▶",
                    color = if (state.possession == TeamSide.FIME) CasinoColors.FimeNeon else oppColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.clickable { onTogglePossession() }
                )
            }

            // Opponent side
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.opponent.code,
                        color = oppColor,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        maxLines = 1
                    )
                    if (state.possession == TeamSide.OPPONENT) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(oppColor)
                        )
                    }
                }
                Text(
                    text = state.opponent.mascot,
                    color = CasinoColors.TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(oppColor.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SETS: ${state.opponentSets}",
                        color = oppColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Partial Set Scores Strip (S1, S2, S3...)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CasinoColors.BgObsidian.copy(alpha = 0.7f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PARCIALES",
                color = CasinoColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.completedSets.forEach { set ->
                    Text(
                        text = "S${set.setNumber}: ${set.fimePoints}-${set.opponentPoints}",
                        color = CasinoColors.TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (!state.isMatchFinished) {
                    Text(
                        text = "S${state.currentSet}: ${state.fimePoints}-${state.opponentPoints}",
                        color = CasinoColors.UanlGold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveVolleyballCourtCard(
    state: LiveMatchState,
    oppColor: Color,
    onTogglePossession: () -> Unit
) {
    val animBallX by animateFloatAsState(
        targetValue = state.ballX,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "ballX"
    )
    val animBallY by animateFloatAsState(
        targetValue = state.ballY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "ballY"
    )
    val infinite = rememberInfiniteTransition(label = "glow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "glowPulse"
    )

    val fimeJerseys = listOf(7, 10, 4, 12, 15, 2)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Live Ticker Strip (like Bet365 / Caliente live pitch banner)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (state.tickerHighlightSide == TeamSide.FIME)
                        CasinoColors.FimeForest.copy(alpha = 0.30f)
                    else
                        oppColor.copy(alpha = 0.22f)
                )
                .border(
                    1.dp,
                    if (state.tickerHighlightSide == TeamSide.FIME) CasinoColors.FimeNeon.copy(alpha = 0.6f)
                    else oppColor.copy(alpha = 0.6f),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.SportsVolleyball,
                contentDescription = null,
                tint = if (state.tickerHighlightSide == TeamSide.FIME) CasinoColors.FimeNeon else oppColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = state.tickerMessage,
                color = CasinoColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Corner overlays row cleanly ABOVE the court canvas (no line overlap)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CourtCornerBadge(
                label = "FIME · ROT ${state.fimeRotationIndex + 1}",
                active = state.possession == TeamSide.FIME,
                color = CasinoColors.FimeNeon
            )
            CourtCornerBadge(
                label = "${state.opponent.code} · ROT ${state.opponentRotationIndex + 1}",
                active = state.possession == TeamSide.OPPONENT,
                color = oppColor
            )
        }

        // Interactive 2D Volleyball Court Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CasinoColors.CourtOuter)
                .clickable { onTogglePossession() }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padX = size.width * 0.055f
                val padY = size.height * 0.11f
                val courtW = size.width - padX * 2f
                val courtH = size.height - padY * 2f
                val midX = padX + courtW / 2f

                // Outer arena grid sheen
                drawRoundRect(
                    color = Color(0xFF0A1622),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(24f, 24f)
                )

                // Left half (FIME court)
                drawRect(
                    color = CasinoColors.CourtInnerFime,
                    topLeft = Offset(padX, padY),
                    size = Size(courtW / 2f, courtH)
                )
                // Right half (Opponent court)
                drawRect(
                    color = CasinoColors.CourtInnerOpp,
                    topLeft = Offset(midX, padY),
                    size = Size(courtW / 2f, courtH)
                )

                // Dynamic Casino Possession Glow Overlay on Active Side
                if (state.possession == TeamSide.FIME) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                CasinoColors.FimeNeon.copy(alpha = glowPulse),
                                CasinoColors.FimeNeon.copy(alpha = 0.05f)
                            ),
                            startX = padX,
                            endX = midX
                        ),
                        topLeft = Offset(padX, padY),
                        size = Size(courtW / 2f, courtH)
                    )
                } else {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                oppColor.copy(alpha = 0.05f),
                                oppColor.copy(alpha = glowPulse)
                            ),
                            startX = midX,
                            endX = padX + courtW
                        ),
                        topLeft = Offset(midX, padY),
                        size = Size(courtW / 2f, courtH)
                    )
                }

                // 3-meter attack zones shading
                val attackLineOffset = courtW * (3f / 18f)
                drawRect(
                    color = Color.White.copy(alpha = 0.05f),
                    topLeft = Offset(midX - attackLineOffset, padY),
                    size = Size(attackLineOffset * 2f, courtH)
                )

                // Outer court boundary lines
                drawRect(
                    color = CasinoColors.CourtLine,
                    topLeft = Offset(padX, padY),
                    size = Size(courtW, courtH),
                    style = Stroke(width = 4f)
                )

                // 3-meter attack lines (FIME & Opponent)
                drawLine(
                    color = CasinoColors.CourtLine.copy(alpha = 0.8f),
                    start = Offset(midX - attackLineOffset, padY),
                    end = Offset(midX - attackLineOffset, padY + courtH),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
                drawLine(
                    color = CasinoColors.CourtLine.copy(alpha = 0.8f),
                    start = Offset(midX + attackLineOffset, padY),
                    end = Offset(midX + attackLineOffset, padY + courtH),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )

                // Center Net with glowing gold posts
                drawLine(
                    color = CasinoColors.UanlGold,
                    start = Offset(midX, padY - 12f),
                    end = Offset(midX, padY + courtH + 12f),
                    strokeWidth = 6f
                )
                drawCircle(CasinoColors.UanlGold, radius = 8f, center = Offset(midX, padY - 12f))
                drawCircle(CasinoColors.UanlGold, radius = 8f, center = Offset(midX, padY + courtH + 12f))

                // 6 player rotation markers for FIME (left side)
                val fimeSlots = listOf(
                    Offset(padX + courtW * 0.14f, padY + courtH * 0.22f),
                    Offset(padX + courtW * 0.14f, padY + courtH * 0.50f),
                    Offset(padX + courtW * 0.14f, padY + courtH * 0.78f),
                    Offset(padX + courtW * 0.36f, padY + courtH * 0.22f),
                    Offset(padX + courtW * 0.36f, padY + courtH * 0.50f),
                    Offset(padX + courtW * 0.36f, padY + courtH * 0.78f)
                )
                fimeSlots.forEachIndexed { idx, pt ->
                    val isServer = idx == (state.fimeRotationIndex % 6) && state.possession == TeamSide.FIME
                    drawCircle(
                        color = if (isServer) CasinoColors.UanlGold else CasinoColors.FimeNeon,
                        radius = if (isServer) 15f else 11f,
                        center = pt
                    )
                    drawCircle(
                        color = CasinoColors.BgObsidian,
                        radius = if (isServer) 9f else 6f,
                        center = pt
                    )
                }

                // 6 player rotation markers for Opponent (right side)
                val oppSlots = listOf(
                    Offset(padX + courtW * 0.64f, padY + courtH * 0.22f),
                    Offset(padX + courtW * 0.64f, padY + courtH * 0.50f),
                    Offset(padX + courtW * 0.64f, padY + courtH * 0.78f),
                    Offset(padX + courtW * 0.86f, padY + courtH * 0.22f),
                    Offset(padX + courtW * 0.86f, padY + courtH * 0.50f),
                    Offset(padX + courtW * 0.86f, padY + courtH * 0.78f)
                )
                oppSlots.forEachIndexed { idx, pt ->
                    val isServer = idx == (state.opponentRotationIndex % 6) && state.possession == TeamSide.OPPONENT
                    drawCircle(
                        color = if (isServer) CasinoColors.UanlGold else oppColor,
                        radius = if (isServer) 15f else 11f,
                        center = pt
                    )
                    drawCircle(
                        color = CasinoColors.BgObsidian,
                        radius = if (isServer) 9f else 6f,
                        center = pt
                    )
                }

                // Ball trajectory dashed arc from last origin to current target
                val originPt = Offset(
                    padX + courtW * state.lastBallOriginX.coerceIn(0.04f, 0.96f),
                    padY + courtH * state.lastBallOriginY.coerceIn(0.08f, 0.92f)
                )
                val ballPt = Offset(
                    padX + courtW * animBallX.coerceIn(0.04f, 0.96f),
                    padY + courtH * animBallY.coerceIn(0.08f, 0.92f)
                )
                drawLine(
                    color = CasinoColors.UanlGold.copy(alpha = 0.75f),
                    start = originPt,
                    end = ballPt,
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                // Ball Halo + Volleyball sphere
                drawCircle(
                    color = CasinoColors.UanlGold.copy(alpha = 0.35f),
                    radius = 28f,
                    center = ballPt
                )
                drawCircle(
                    color = Color.White,
                    radius = 13f,
                    center = ballPt
                )
                drawCircle(
                    color = CasinoColors.UanlGold,
                    radius = 13f,
                    center = ballPt,
                    style = Stroke(width = 3.5f)
                )
            }
        }

        // Bottom caption cleanly BELOW the court canvas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Titulares: #${fimeJerseys.joinToString(" #")}",
                color = CasinoColors.TextSecondary,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Toca cancha = Cambiar posesión",
                color = CasinoColors.UanlGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CourtCornerBadge(label: String, active: Boolean, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) color.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.55f))
            .border(1.dp, if (active) color else Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = if (active) "$label · POSESIÓN" else label,
            color = if (active) color else CasinoColors.TextSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun LiveActionConsoleCard(
    opponentCode: String,
    oppColor: Color,
    isMatchFinished: Boolean,
    onFimeAction: (LiveActionType) -> Unit,
    onOppAction: (LiveActionType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CONSOLA DE REGISTRO EN VIVO",
                color = CasinoColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (isMatchFinished) "PARTIDO FINALIZADO" else "PULSA ACCIÓN",
                color = if (isMatchFinished) CasinoColors.UanlGold else CasinoColors.FimeNeon,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // FIME Action Row
        Text(
            text = "OSOS FIME (+1)",
            color = CasinoColors.FimeNeon,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ActionBetButton(Modifier.weight(1f), "Remate", CasinoColors.FimeNeon, !isMatchFinished) {
                onFimeAction(LiveActionType.KILL)
            }
            ActionBetButton(Modifier.weight(1f), "Ace", CasinoColors.UanlGold, !isMatchFinished) {
                onFimeAction(LiveActionType.ACE)
            }
            ActionBetButton(Modifier.weight(1f), "Bloqueo", CasinoColors.CyanElectric, !isMatchFinished) {
                onFimeAction(LiveActionType.BLOCK)
            }
            ActionBetButton(Modifier.weight(1f), "Defensa", Color(0xFF1DE9B6), !isMatchFinished) {
                onFimeAction(LiveActionType.DIG)
            }
            ActionBetButton(Modifier.weight(1f), "Err Riv", Color(0xFFB388FF), !isMatchFinished) {
                onFimeAction(LiveActionType.OPPONENT_ERROR)
            }
        }

        // Rival Action Row
        Text(
            text = "$opponentCode (+1)",
            color = oppColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ActionBetButton(Modifier.weight(1f), "Remate", oppColor, !isMatchFinished) {
                onOppAction(LiveActionType.KILL)
            }
            ActionBetButton(Modifier.weight(1f), "Ace", oppColor, !isMatchFinished) {
                onOppAction(LiveActionType.ACE)
            }
            ActionBetButton(Modifier.weight(1f), "Bloqueo", oppColor, !isMatchFinished) {
                onOppAction(LiveActionType.BLOCK)
            }
            ActionBetButton(Modifier.weight(1f), "Defensa", oppColor.copy(alpha = 0.85f), !isMatchFinished) {
                onOppAction(LiveActionType.DIG)
            }
            ActionBetButton(Modifier.weight(1f), "Err FIME", CasinoColors.LiveCrimson, !isMatchFinished) {
                onOppAction(LiveActionType.OPPONENT_ERROR)
            }
        }
    }
}

@Composable
private fun ActionBetButton(
    modifier: Modifier,
    label: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) accent.copy(alpha = 0.16f) else CasinoColors.BgObsidian)
            .border(1.dp, if (enabled) accent.copy(alpha = 0.65f) else CasinoColors.BorderSubtle, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 9.dp, horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) CasinoColors.TextPrimary else CasinoColors.TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun LiveStatsPanel(state: LiveMatchState, oppColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.QueryStats,
                    contentDescription = null,
                    tint = CasinoColors.UanlGold,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "ESTADÍSTICAS EN VIVO",
                    color = CasinoColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = "FIME vs ${state.opponent.code}",
                color = CasinoColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Streak pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniStatPill(
                modifier = Modifier.weight(1f),
                title = "Racha FIME",
                value = "${state.fimeStreak} pts",
                color = CasinoColors.FimeNeon
            )
            MiniStatPill(
                modifier = Modifier.weight(1f),
                title = "Efectividad",
                value = "${state.fimeAttackEffPct}%",
                color = CasinoColors.UanlGold
            )
            MiniStatPill(
                modifier = Modifier.weight(1f),
                title = "Racha ${state.opponent.code}",
                value = "${state.opponentStreak} pts",
                color = oppColor
            )
        }

        DualStatBar("Posesión %", state.fimePossessionPct, state.opponentPossessionPct, "%", oppColor)
        DualStatBar("Remates (Kills)", state.fimeKills, state.opponentKills, "", oppColor)
        DualStatBar("Aces (Saques)", state.fimeAces, state.opponentAces, "", oppColor)
        DualStatBar("Bloqueos", state.fimeBlocks, state.opponentBlocks, "", oppColor)
        DualStatBar("Defensas / Recepciones", state.fimeDigs, state.opponentDigs, "", oppColor)
        DualStatBar("Errores No Forzados", state.fimeErrors, state.opponentErrors, "", oppColor)
        DualStatBar("Efectividad Ofensiva", state.fimeAttackEffPct, state.opponentAttackEffPct, "%", oppColor)
    }
}

@Composable
private fun MiniStatPill(modifier: Modifier, title: String, value: String, color: Color) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CasinoColors.BgObsidian)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 7.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, color = CasinoColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun DualStatBar(
    label: String,
    fimeVal: Int,
    oppVal: Int,
    suffix: String,
    oppColor: Color
) {
    val total = (fimeVal + oppVal).coerceAtLeast(1)
    val fimeFraction = (fimeVal.toFloat() / total.toFloat()).coerceIn(0.05f, 0.95f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$fimeVal$suffix",
                color = CasinoColors.FimeNeon,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                color = CasinoColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$oppVal$suffix",
                color = oppColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(CasinoColors.BgObsidian)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(fimeFraction)
                    .background(CasinoColors.FimeNeon)
            )
            Spacer(Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f - fimeFraction)
                    .background(oppColor)
            )
        }
    }
}

@Composable
private fun PlayByPlayCard(state: LiveMatchState, oppColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "MINUTO A MINUTO (PLAY-BY-PLAY)",
            color = CasinoColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp
        )
        if (state.playByPlay.isEmpty()) {
            Text(
                text = "Registra la primera jugada en la consola superior o activa Auto Simular.",
                color = CasinoColors.TextSecondary,
                fontSize = 12.sp
            )
        } else {
            state.playByPlay.take(8).forEach { ev ->
                val accent = if (ev.teamSide == TeamSide.FIME) CasinoColors.FimeNeon else oppColor
                val mm = ev.elapsedSeconds / 60
                val ss = ev.elapsedSeconds % 60
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CasinoColors.BgObsidian)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent)
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "S${ev.setNumber} · %02d:%02d · ${ev.actionType.shortTag}".format(mm, ss),
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = ev.description,
                            color = CasinoColors.TextPrimary,
                            fontSize = 11.sp,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = ev.scoreSnapshot,
                        color = CasinoColors.UanlGold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun OpponentPickerDialog(
    current: UanlFaculty,
    onDismiss: () -> Unit,
    onSelected: (UanlFaculty) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CasinoColors.SurfaceCard,
        title = {
            Text(
                text = "Seleccionar Facultad Rival (UANL)",
                color = CasinoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UanlFaculties.RIVALS) { fac ->
                    val facColor = Color(fac.colorHex)
                    val selected = fac.code == current.code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) facColor.copy(alpha = 0.2f) else CasinoColors.BgObsidian)
                            .border(
                                1.dp,
                                if (selected) facColor else CasinoColors.BorderSubtle,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelected(fac) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(facColor.copy(alpha = 0.2f))
                                .border(1.dp, facColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = fac.code.take(3),
                                color = facColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${fac.code} · ${fac.mascot}",
                                color = CasinoColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = fac.fullName,
                                color = CasinoColors.TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CasinoColors.UanlGold)
            }
        }
    )
}
