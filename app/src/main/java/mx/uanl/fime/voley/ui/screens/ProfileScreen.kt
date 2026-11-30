package mx.uanl.fime.voley.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.uanl.fime.voley.data.local.PlayerEntity
import mx.uanl.fime.voley.data.local.UserProfileEntity
import mx.uanl.fime.voley.ui.theme.CasinoColors
import mx.uanl.fime.voley.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val profile by viewModel.profile.collectAsState()
    val players by viewModel.players.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val totalTrainedMinutes = remember(sessions) {
        (sessions.sumOf { it.completedDurationSeconds } / 60).coerceAtLeast(0)
    }
    val wins = remember(matches) { matches.count { it.isWin } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CasinoColors.BgObsidian),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Feedback banner
        item {
            AnimatedVisibility(visible = statusMsg != null) {
                statusMsg?.let { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CasinoColors.FimeForest.copy(alpha = 0.25f))
                            .border(1.dp, CasinoColors.FimeNeon, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CasinoColors.FimeNeon, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(msg, color = CasinoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Hero Profile Card
        item {
            val p = profile
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF102820), CasinoColors.SurfaceCard)
                        )
                    )
                    .border(1.dp, CasinoColors.FimeNeon.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Jersey Avatar Crest
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(CasinoColors.FimeForest.copy(alpha = 0.35f))
                            .border(2.dp, CasinoColors.FimeNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "#${p?.jerseyNumber ?: 7}",
                                color = CasinoColors.FimeNeon,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "FIME",
                                color = CasinoColors.UanlGold,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = p?.fullName ?: "Cargando perfil...",
                            color = CasinoColors.TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = p?.role ?: "Capitán / Analista",
                            color = CasinoColors.UanlGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Matrícula: ${p?.matricula ?: "---"} · ${p?.career ?: "FIME UANL"}",
                            color = CasinoColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar perfil", tint = CasinoColors.FimeNeon)
                    }
                }

                // Physical & Position Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileSpecChip(Modifier.weight(1f), "Posición", p?.position ?: "Colocador", CasinoColors.FimeNeon)
                    ProfileSpecChip(Modifier.weight(1f), "Estatura", "${p?.heightCm ?: 183} cm", CasinoColors.CyanElectric)
                    ProfileSpecChip(Modifier.weight(1f), "Alcance", "${p?.verticalReachCm ?: 318} cm", CasinoColors.UanlGold)
                }

                if (!p?.bio.isNullOrBlank()) {
                    Text(
                        text = p.bio,
                        color = CasinoColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Activity Metrics Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard(Modifier.weight(1f), "${matches.size}", "Partidos BD", CasinoColors.FimeNeon)
                MetricMiniCard(Modifier.weight(1f), "$wins", "Victorias", CasinoColors.UanlGold)
                MetricMiniCard(Modifier.weight(1f), "${sessions.size}", "Rutinas", CasinoColors.CyanElectric)
                MetricMiniCard(Modifier.weight(1f), "${totalTrainedMinutes}m", "Entrenado", Color(0xFFB388FF))
            }
        }

        // Roster Header + Add Player Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PLANTILLA OSOS FIME (${players.size})",
                        color = CasinoColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Gestión CRUD de jugadores almacenada en SQLite",
                        color = CasinoColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
                Button(
                    onClick = { showAddPlayerDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CasinoColors.FimeNeon,
                        contentColor = CasinoColors.BgObsidian
                    )
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Agregar", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        }

        // Player Roster List
        items(players, key = { it.id }) { player ->
            PlayerRosterCard(
                player = player,
                onDelete = { viewModel.deletePlayer(player) }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showEditProfileDialog && profile != null) {
        EditProfileDialog(
            current = profile!!,
            onDismiss = { showEditProfileDialog = false },
            onSave = {
                viewModel.updateProfile(it)
                showEditProfileDialog = false
            }
        )
    }

    if (showAddPlayerDialog) {
        AddPlayerDialog(
            onDismiss = { showAddPlayerDialog = false },
            onAdd = { name, num, pos, career, mat, height, jump, starter ->
                viewModel.addPlayer(name, num, pos, career, mat, height, jump, starter)
                showAddPlayerDialog = false
            }
        )
    }
}

@Composable
private fun ProfileSpecChip(modifier: Modifier, label: String, value: String, color: Color) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CasinoColors.BgObsidian)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = CasinoColors.TextMuted, fontSize = 9.sp)
        Text(value, color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun MetricMiniCard(modifier: Modifier, value: String, label: String, color: Color) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontFamily = FontFamily.Monospace, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Text(label, color = CasinoColors.TextSecondary, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun PlayerRosterCard(player: PlayerEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CasinoColors.SurfaceCard)
            .border(1.dp, CasinoColors.BorderSubtle, RoundedCornerShape(14.dp))
            .padding(11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (player.isStarter) CasinoColors.FimeForest.copy(alpha = 0.3f) else CasinoColors.BgObsidian)
                .border(1.5.dp, if (player.isStarter) CasinoColors.FimeNeon else CasinoColors.BorderSubtle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#${player.jerseyNumber}",
                color = if (player.isStarter) CasinoColors.FimeNeon else CasinoColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = player.fullName,
                    color = CasinoColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                if (player.isStarter) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CasinoColors.UanlGold.copy(alpha = 0.2f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("TITULAR", color = CasinoColors.UanlGold, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Text(
                text = "${player.position} · ${player.career} (${player.matricula})",
                color = CasinoColors.TextSecondary,
                fontSize = 10.sp
            )
            Text(
                text = "${player.heightCm} cm · Salto ${player.verticalJumpCm} cm · ${player.pointsTotal} pts · ${player.blocksTotal} bloq",
                color = CasinoColors.TextMuted,
                fontSize = 10.sp
            )
        }

        IconButton(onClick = onDelete) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar jugador", tint = CasinoColors.LiveCrimson.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun EditProfileDialog(
    current: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(current.fullName) }
    var matricula by remember { mutableStateOf(current.matricula) }
    var career by remember { mutableStateOf(current.career) }
    var role by remember { mutableStateOf(current.role) }
    var position by remember { mutableStateOf(current.position) }
    var jersey by remember { mutableStateOf(current.jerseyNumber.toString()) }
    var height by remember { mutableStateOf(current.heightCm.toString()) }
    var reach by remember { mutableStateOf(current.verticalReachCm.toString()) }
    var bio by remember { mutableStateOf(current.bio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CasinoColors.SurfaceCard,
        title = {
            Text("Editar Perfil FIME UANL", color = CasinoColors.TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { DarkField("Nombre completo", fullName) { fullName = it } }
                item { DarkField("Matrícula UANL", matricula) { matricula = it } }
                item { DarkField("Carrera FIME", career) { career = it } }
                item { DarkField("Rol en equipo", role) { role = it } }
                item { DarkField("Posición en cancha", position) { position = it } }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkField("Dorsal", jersey, Modifier.weight(1f), KeyboardType.Number) { jersey = it }
                        DarkField("Altura cm", height, Modifier.weight(1f), KeyboardType.Number) { height = it }
                        DarkField("Alcance cm", reach, Modifier.weight(1f), KeyboardType.Number) { reach = it }
                    }
                }
                item { DarkField("Bio / Objetivo", bio) { bio = it } }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        current.copy(
                            fullName = fullName.ifBlank { current.fullName },
                            matricula = matricula.ifBlank { current.matricula },
                            career = career.ifBlank { current.career },
                            role = role.ifBlank { current.role },
                            position = position.ifBlank { current.position },
                            jerseyNumber = jersey.toIntOrNull() ?: current.jerseyNumber,
                            heightCm = height.toIntOrNull() ?: current.heightCm,
                            verticalReachCm = reach.toIntOrNull() ?: current.verticalReachCm,
                            bio = bio
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CasinoColors.FimeNeon, contentColor = CasinoColors.BgObsidian)
            ) {
                Text("Guardar", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = CasinoColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun AddPlayerDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, String, String, String, Int, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var jersey by remember { mutableStateOf("23") }
    var position by remember { mutableStateOf("Rematador Exterior") }
    var career by remember { mutableStateOf("IAS") }
    var matricula by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("185") }
    var jump by remember { mutableStateOf("78") }
    var isStarter by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CasinoColors.SurfaceCard,
        title = {
            Text("Nuevo Jugador — Osos FIME", color = CasinoColors.TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { DarkField("Nombre completo", name) { name = it } }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkField("Dorsal", jersey, Modifier.weight(1f), KeyboardType.Number) { jersey = it }
                        DarkField("Carrera", career, Modifier.weight(1f)) { career = it }
                    }
                }
                item { DarkField("Posición (Colocador, Central, Líbero...)", position) { position = it } }
                item { DarkField("Matrícula UANL", matricula) { matricula = it } }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkField("Altura cm", height, Modifier.weight(1f), KeyboardType.Number) { height = it }
                        DarkField("Salto cm", jump, Modifier.weight(1f), KeyboardType.Number) { jump = it }
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { isStarter = !isStarter }
                    ) {
                        Checkbox(checked = isStarter, onCheckedChange = { isStarter = it })
                        Text("Jugador titular en cancha", color = CasinoColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            name,
                            jersey.toIntOrNull() ?: 99,
                            position.ifBlank { "Opuesto" },
                            career,
                            matricula,
                            height.toIntOrNull() ?: 180,
                            jump.toIntOrNull() ?: 72,
                            isStarter
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CasinoColors.FimeNeon, contentColor = CasinoColors.BgObsidian)
            ) {
                Text("Agregar", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = CasinoColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun DarkField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CasinoColors.FimeNeon,
            unfocusedBorderColor = CasinoColors.BorderSubtle,
            focusedTextColor = CasinoColors.TextPrimary,
            unfocusedTextColor = CasinoColors.TextPrimary,
            focusedLabelColor = CasinoColors.FimeNeon,
            unfocusedLabelColor = CasinoColors.TextSecondary
        )
    )
}
