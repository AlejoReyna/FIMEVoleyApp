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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.uanl.fime.voley.data.local.RoutineWithExercises
import mx.uanl.fime.voley.domain.ActiveWorkoutState
import mx.uanl.fime.voley.ui.theme.CasinoColors
import mx.uanl.fime.voley.viewmodel.RoutinesViewModel

@Composable
fun RoutinesScreen(viewModel: RoutinesViewModel) {
    val routines by viewModel.routines.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val activeWorkout by viewModel.activeWorkout.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val restSeconds by viewModel.restOverrideSeconds.collectAsState()
    val workDelta by viewModel.workDeltaSeconds.collectAsState()

    val categories = remember(routines) {
        listOf("Todas") + routines.map { it.routine.category }.distinct()
    }
    val filteredRoutines = remember(routines, selectedCategory) {
        if (selectedCategory == "Todas") routines
        else routines.filter { it.routine.category == selectedCategory }
    }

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
                    text = "RUTINAS Y TIMING DE ENTRENAMIENTO",
                    color = CasinoColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Acondicionamiento físico específico para voleibol · ${sessions.size} sesiones completadas",
                    color = CasinoColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Timing Configurator Card
        item {
            TimingControlCard(
                restSeconds = restSeconds,
                workDelta = workDelta,
                onAdjustRest = { viewModel.adjustDefaultRest(it) },
                onAdjustWork = { viewModel.adjustWorkDelta(it) }
            )
        }

        // Category Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) CasinoColors.UanlGold else CasinoColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (selected) CasinoColors.UanlGold else CasinoColors.BorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (selected) CasinoColors.BgObsidian else CasinoColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Routine Cards
        items(filteredRoutines, key = { it.routine.id }) { item ->
            RoutineCard(
                item = item,
                restSeconds = restSeconds,
                workDelta = workDelta,
                onActivate = { viewModel.startRoutine(item, autoStart = true) }
            )
        }

        // Recent Completed Sessions
        if (sessions.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CasinoColors.SurfaceCard)
                        .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SESIONES COMPLETADAS RECIENTES",
                        color = CasinoColors.FimeNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    sessions.take(4).forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CasinoColors.BgObsidian)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.routineTitle,
                                    color = CasinoColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${s.completedAtFormatted} · ${s.exercisesCompleted} ejercicios",
                                    color = CasinoColors.TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = "%02d:%02d".format(s.completedDurationSeconds / 60, s.completedDurationSeconds % 60),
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

        item { Spacer(Modifier.height(14.dp)) }
    }

    // Active Workout Timer Overlay
    activeWorkout?.let { workout ->
        ActiveWorkoutTimerDialog(
            workout = workout,
            onTogglePlay = { viewModel.togglePlayPause() },
            onSkip = { viewModel.skipPhase() },
            onPrevious = { viewModel.previousExercise() },
            onRestart = { viewModel.restartActiveRoutine() },
            onClose = { viewModel.closeActiveRoutine() }
        )
    }
}

@Composable
private fun TimingControlCard(
    restSeconds: Int,
    workDelta: Int,
    onAdjustRest: (Int) -> Unit,
    onAdjustWork: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.UanlGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Timer, contentDescription = null, tint = CasinoColors.UanlGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "CONFIGURADOR DE TIMING ACTIVO",
                color = CasinoColors.UanlGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StepperTile(
                modifier = Modifier.weight(1f),
                title = "Descanso",
                valueText = "${restSeconds}s",
                accent = CasinoColors.CyanElectric,
                onMinus = { onAdjustRest(-5) },
                onPlus = { onAdjustRest(5) }
            )
            StepperTile(
                modifier = Modifier.weight(1f),
                title = "Ajuste Trabajo",
                valueText = if (workDelta >= 0) "+${workDelta}s" else "${workDelta}s",
                accent = CasinoColors.FimeNeon,
                onMinus = { onAdjustWork(-5) },
                onPlus = { onAdjustWork(5) }
            )
        }
    }
}

@Composable
private fun StepperTile(
    modifier: Modifier,
    title: String,
    valueText: String,
    accent: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CasinoColors.BgObsidian)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SmallRoundButton("-", onClick = onMinus)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = CasinoColors.TextMuted, fontSize = 9.sp)
            Text(
                text = valueText,
                color = accent,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }
        SmallRoundButton("+", onClick = onPlus)
    }
}

@Composable
private fun SmallRoundButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(CasinoColors.SurfaceElevated)
            .border(1.dp, CasinoColors.BorderSubtle, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = CasinoColors.TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
    }
}

@Composable
private fun RoutineCard(
    item: RoutineWithExercises,
    restSeconds: Int,
    workDelta: Int,
    onActivate: () -> Unit
) {
    val accent = Color(item.routine.accentColorHex)
    val ordered = item.orderedExercises
    val adjustedWork = ordered.sumOf { (it.durationSeconds + workDelta).coerceAtLeast(10) }
    val totalSec = adjustedWork + (ordered.size - 1).coerceAtLeast(0) * restSeconds
    val formattedTotal = "%02d:%02d".format(totalSec / 60, totalSec % 60)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.routine.category.uppercase(),
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CasinoColors.BgObsidian)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.routine.difficulty,
                        color = CasinoColors.TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "⏱ $formattedTotal · ${item.routine.estimatedCalories} kcal",
                color = CasinoColors.UanlGold,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = item.routine.title,
            color = CasinoColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = item.routine.description,
            color = CasinoColors.TextSecondary,
            fontSize = 11.sp
        )

        // Compact exercise schedule preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CasinoColors.BgObsidian)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ordered.forEachIndexed { idx, ex ->
                val dur = (ex.durationSeconds + workDelta).coerceAtLeast(10)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${idx + 1}. ${ex.name}",
                        color = CasinoColors.TextPrimary,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${dur}s",
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Activate with Timer button
        Button(
            onClick = onActivate,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = CasinoColors.BgObsidian
            )
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "ACTIVAR RUTINA CON TIMER",
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ActiveWorkoutTimerDialog(
    workout: ActiveWorkoutState,
    onTogglePlay: () -> Unit,
    onSkip: () -> Unit,
    onPrevious: () -> Unit,
    onRestart: () -> Unit,
    onClose: () -> Unit
) {
    val phaseColor = when {
        workout.isCompleted -> CasinoColors.FimeNeon
        workout.isRestPhase -> CasinoColors.CyanElectric
        else -> Color(workout.routineWithExercises.routine.accentColorHex)
    }
    val exercises = workout.routineWithExercises.orderedExercises

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = CasinoColors.BgDeep
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, phaseColor.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = workout.routineWithExercises.routine.title.uppercase(),
                            color = CasinoColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (workout.isCompleted) {
                                "SESIÓN COMPLETADA"
                            } else {
                                "Ejercicio ${workout.currentIndex + 1} de ${exercises.size}"
                            },
                            color = phaseColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = CasinoColors.TextPrimary)
                    }
                }

                // Phase Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(phaseColor.copy(alpha = 0.18f))
                        .border(1.dp, phaseColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = when {
                            workout.isCompleted -> "ENTRENAMIENTO REGISTRADO EN BD"
                            workout.isRestPhase -> "FASE DE DESCANSO ACTIVO"
                            else -> "EN EJECUCIÓN · ${workout.currentExercise?.focusArea?.uppercase() ?: "TRABAJO"}"
                        },
                        color = phaseColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Circular Countdown Ring
                Box(
                    modifier = Modifier.size(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 14.dp.toPx()
                        drawArc(
                            color = CasinoColors.SurfaceElevated,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        val sweep = if (workout.isCompleted) 360f else (360f * (1f - workout.progressFraction))
                        drawArc(
                            color = phaseColor,
                            startAngle = -90f,
                            sweepAngle = sweep.coerceIn(0f, 360f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (workout.isCompleted) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = CasinoColors.UanlGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "¡LISTO!",
                                color = CasinoColors.FimeNeon,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Total: %02d:%02d".format(
                                    workout.totalElapsedSeconds / 60,
                                    workout.totalElapsedSeconds % 60
                                ),
                                color = CasinoColors.TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                text = workout.formattedRemaining,
                                color = CasinoColors.TextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (workout.isRunning) "CORRIENDO" else "EN PAUSA",
                                color = phaseColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                // Exercise Instructions
                if (!workout.isCompleted) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CasinoColors.SurfaceCard)
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (workout.isRestPhase) {
                                "Siguiente: ${workout.nextExercise?.name ?: "Cierre"}"
                            } else {
                                workout.currentExercise?.name ?: ""
                            },
                            color = CasinoColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (workout.isRestPhase) {
                                "Hidrátate, controla la respiración y prepárate para el siguiente bloque."
                            } else {
                                workout.currentExercise?.instruction ?: ""
                            },
                            color = CasinoColors.TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Transport Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = CasinoColors.TextPrimary)
                    }
                    IconButton(onClick = onRestart) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = CasinoColors.UanlGold)
                    }
                    FloatingActionButton(
                        onClick = if (workout.isCompleted) onRestart else onTogglePlay,
                        containerColor = phaseColor,
                        contentColor = CasinoColors.BgObsidian
                    ) {
                        Icon(
                            imageVector = when {
                                workout.isCompleted -> Icons.Default.Replay
                                workout.isRunning -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = "Play o Pausa"
                        )
                    }
                    IconButton(onClick = onSkip) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = CasinoColors.TextPrimary)
                    }
                }
            }
        }
    }
}
