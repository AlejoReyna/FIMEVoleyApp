package mx.uanl.fime.voley.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.uanl.fime.voley.data.local.MatchEntity
import mx.uanl.fime.voley.data.local.MatchEventEntity
import mx.uanl.fime.voley.domain.SeasonSummaryStats
import mx.uanl.fime.voley.ui.theme.CasinoColors
import mx.uanl.fime.voley.viewmodel.HistoryViewModel
import mx.uanl.fime.voley.viewmodel.MatchFilter

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val matches by viewModel.filteredMatches.collectAsState()
    val allMatches by viewModel.allMatches.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val currentFilter by viewModel.filter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedMatch by viewModel.selectedMatch.collectAsState()
    val selectedEvents by viewModel.selectedMatchEvents.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CasinoColors.BgObsidian),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "HISTORIAL Y REPORTES UANL",
                    color = CasinoColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "Osos FIME vs Facultades UANL · ${summary.totalMatches} partidos en base de datos",
                    color = CasinoColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Global Season KPI Summary Card
        item {
            SeasonSummaryCard(summary = summary)
        }

        // Visual Performance Bar Chart across historical matches
        if (allMatches.isNotEmpty()) {
            item {
                PerformanceChartCard(matches = allMatches.take(10).reversed())
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Buscar facultad UANL (FACPYA, FOD, FIC, FCQ...)",
                        color = CasinoColors.TextMuted,
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CasinoColors.FimeNeon)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = CasinoColors.TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CasinoColors.FimeNeon,
                    unfocusedBorderColor = CasinoColors.BorderSubtle,
                    focusedContainerColor = CasinoColors.SurfaceCard,
                    unfocusedContainerColor = CasinoColors.SurfaceCard,
                    focusedTextColor = CasinoColors.TextPrimary,
                    unfocusedTextColor = CasinoColors.TextPrimary
                )
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MatchFilter.entries) { filter ->
                    val selected = filter == currentFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) CasinoColors.FimeNeon else CasinoColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (selected) CasinoColors.FimeNeon else CasinoColors.BorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.setFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) CasinoColors.BgObsidian else CasinoColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Match Cards List
        if (matches.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CasinoColors.SurfaceCard)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron partidos con ese filtro.",
                        color = CasinoColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(matches, key = { it.id }) { match ->
                HistoricalMatchCard(
                    match = match,
                    onClick = { viewModel.selectMatch(match) }
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    selectedMatch?.let { match ->
        MatchDetailDialog(
            match = match,
            events = selectedEvents,
            onDismiss = { viewModel.selectMatch(null) }
        )
    }
}

@Composable
private fun SeasonSummaryCard(summary: SeasonSummaryStats) {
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
            Text(
                text = "REPORTE GLOBAL TEMPORADA",
                color = CasinoColors.UanlGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp
            )
            Text(
                text = "EFECTIVIDAD ${summary.winRatePct}%",
                color = CasinoColors.FimeNeon,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiBox(Modifier.weight(1f), "Récord G-P", "${summary.wins}-${summary.losses}", CasinoColors.FimeNeon)
            KpiBox(Modifier.weight(1f), "Sets F/C", "${summary.setsWon}-${summary.setsLost}", CasinoColors.UanlGold)
            KpiBox(Modifier.weight(1f), "Posesión", "${summary.avgPossessionPct}%", CasinoColors.CyanElectric)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiBox(Modifier.weight(1f), "Remates", "${summary.totalKills}", CasinoColors.TextPrimary)
            KpiBox(Modifier.weight(1f), "Aces", "${summary.totalAces}", CasinoColors.UanlGold)
            KpiBox(Modifier.weight(1f), "Bloqueos", "${summary.totalBlocks}", CasinoColors.CyanElectric)
            KpiBox(Modifier.weight(1f), "Ataque %", "${summary.avgAttackEffPct}%", CasinoColors.FimeNeon)
        }
    }
}

@Composable
private fun KpiBox(modifier: Modifier, label: String, value: String, color: Color) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CasinoColors.BgObsidian)
            .border(1.dp, CasinoColors.BorderSubtle.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = color,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            color = CasinoColors.TextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun PerformanceChartCard(matches: List<MatchEntity>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EFECTIVIDAD OFENSIVA POR PARTIDO (%)",
                color = CasinoColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendDot("Victoria", CasinoColors.FimeNeon)
                LegendDot("Derrota", CasinoColors.LiveCrimson)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CasinoColors.BgObsidian)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            val count = matches.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.56f).coerceAtLeast(8f)

            // Reference 50% line
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 2f
            )

            matches.forEachIndexed { i, match ->
                val pct = (match.fimeAttackEffPct.coerceIn(10, 100) / 100f)
                val barH = size.height * pct
                val left = i * slotW + (slotW - barW) / 2f
                val top = size.height - barH
                drawRoundRect(
                    color = if (match.isWin) CasinoColors.FimeNeon else CasinoColors.LiveCrimson,
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }

        // Faculty codes beneath bars
        Row(modifier = Modifier.fillMaxWidth()) {
            matches.forEach { m ->
                Text(
                    text = m.opponentCode.take(4),
                    modifier = Modifier.weight(1f),
                    color = CasinoColors.TextMuted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(text = label, color = CasinoColors.TextSecondary, fontSize = 9.sp)
    }
}

@Composable
private fun HistoricalMatchCard(match: MatchEntity, onClick: () -> Unit) {
    val oppColor = Color(match.opponentColorHex)
    val resultColor = if (match.isWin) CasinoColors.FimeNeon else CasinoColors.LiveCrimson

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CasinoColors.SurfaceCard)
            .border(
                1.dp,
                if (match.isOfficialSchedule) CasinoColors.UanlGold.copy(alpha = 0.7f) else CasinoColors.BorderSubtle,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Date, time & official badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${match.matchDate} · ${match.matchTime}",
                color = CasinoColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (match.isOfficialSchedule) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CasinoColors.UanlGold.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "CITA OFICIAL",
                            color = CasinoColors.UanlGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(resultColor.copy(alpha = 0.18f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (match.isWin) "VICTORIA" else "DERROTA",
                        color = resultColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Main matchup row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "FIME",
                        color = CasinoColors.FimeNeon,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "  vs  ",
                        color = CasinoColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = match.opponentCode,
                        color = oppColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = "${match.opponentName} (${match.opponentMascot})",
                    color = CasinoColors.TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Parciales: ${match.setScores}",
                    color = CasinoColors.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }

            // Final Sets Box
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(CasinoColors.BgObsidian)
                    .border(1.dp, resultColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${match.fimeSets} - ${match.opponentSets}",
                    color = resultColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = match.formattedDuration,
                    color = CasinoColors.TextMuted,
                    fontSize = 9.sp
                )
            }
        }

        // Quick stats footer strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CasinoColors.BgObsidian.copy(alpha = 0.7f))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pos: ${match.fimePossessionPct}%", color = CasinoColors.FimeNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Rem: ${match.fimeKills}", color = CasinoColors.TextPrimary, fontSize = 10.sp)
            Text("Aces: ${match.fimeAces}", color = CasinoColors.UanlGold, fontSize = 10.sp)
            Text("Bloq: ${match.fimeBlocks}", color = CasinoColors.CyanElectric, fontSize = 10.sp)
            Text("Ver reporte ›", color = CasinoColors.UanlGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun MatchDetailDialog(
    match: MatchEntity,
    events: List<MatchEventEntity>,
    onDismiss: () -> Unit
) {
    val oppColor = Color(match.opponentColorHex)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(22.dp),
            color = CasinoColors.BgDeep
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Dialog Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoColors.SurfaceCard)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REPORTE ESTADÍSTICO DE PARTIDO",
                            color = CasinoColors.UanlGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "FIME ${match.fimeSets} - ${match.opponentSets} ${match.opponentCode}",
                            color = CasinoColors.TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = CasinoColors.TextPrimary)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Metadata card
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CasinoColors.SurfaceCard)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(match.tournamentPhase, color = CasinoColors.FimeNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Rival: ${match.opponentName} (${match.opponentMascot})", color = CasinoColors.TextPrimary, fontSize = 12.sp)
                            Text("Fecha y Hora: ${match.matchDate} · ${match.matchTime}", color = CasinoColors.TextSecondary, fontSize = 11.sp)
                            Text("Sede: ${match.venue} · Duración: ${match.formattedDuration}", color = CasinoColors.TextSecondary, fontSize = 11.sp)
                            Text("Parciales por Set: ${match.setScores}", color = CasinoColors.UanlGold, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("MVP: ${match.mvpName}", color = CasinoColors.CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (match.notes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(match.notes, color = CasinoColors.TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }

                    // Full Stats Comparison
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CasinoColors.SurfaceCard)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Text(
                                text = "COMPARATIVA ESTADÍSTICA (FIME vs ${match.opponentCode})",
                                color = CasinoColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                            DualStatBar("Posesión", match.fimePossessionPct, match.opponentPossessionPct, "%", oppColor)
                            DualStatBar("Remates (Kills)", match.fimeKills, match.opponentKills, "", oppColor)
                            DualStatBar("Aces", match.fimeAces, match.opponentAces, "", oppColor)
                            DualStatBar("Bloqueos", match.fimeBlocks, match.opponentBlocks, "", oppColor)
                            DualStatBar("Defensas", match.fimeDigs, match.opponentDigs, "", oppColor)
                            DualStatBar("Errores", match.fimeErrors, match.opponentErrors, "", oppColor)
                            DualStatBar("Efectividad Ataque", match.fimeAttackEffPct, match.opponentAttackEffPct, "%", oppColor)
                        }
                    }

                    // Key Events from SQLite match_events
                    if (events.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CasinoColors.SurfaceCard)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = "EVENTOS CLAVE REGISTRADOS EN BD (${events.size})",
                                    color = CasinoColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                events.forEach { ev ->
                                    val evColor = if (ev.teamSide == "FIME") CasinoColors.FimeNeon else oppColor
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CasinoColors.BgObsidian)
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(evColor)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Set ${ev.setNumber} · ${ev.eventType}",
                                                color = evColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = ev.description,
                                                color = CasinoColors.TextPrimary,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Text(
                                            text = ev.scoreSnapshot,
                                            color = CasinoColors.UanlGold,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
