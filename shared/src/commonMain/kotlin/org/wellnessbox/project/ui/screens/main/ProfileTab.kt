package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun ProfileTab(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = {}
) {
    val viewModel: ProfileViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = uiState.profile

    var avanceAutoEnabled by remember { mutableStateOf(true) }
    var dialogo by remember { mutableStateOf(AjusteDialogo.NONE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        AjustesTopBar()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Profile card
            AjustesSectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val initials = profile.fullName.trim().split(" ")
                        .filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercaseChar().toString() }
                        .ifEmpty { "A" }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ColorSurfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ColorPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifEmpty { "Usuario" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorOnSurface
                        )
                        Text(
                            text = profile.occupation.ifEmpty { "Postura Proactiva" },
                            fontSize = 14.sp,
                            color = ColorSecondary
                        )
                    }
                    Text("›", fontSize = 22.sp, color = ColorOutlineVariant)
                }
            }

            // Recordatorios
            AjustesSection(titulo = "RECORDATORIOS") {
                AjustesFila(label = "Horario laboral", onClick = { dialogo = AjusteDialogo.HORARIO }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AjustesPill(uiState.horaInicio)
                        Text("−", fontSize = 14.sp, color = ColorSecondary, fontWeight = FontWeight.Bold)
                        AjustesPill(uiState.horaFin)
                        Text("›", fontSize = 18.sp, color = ColorOutlineVariant)
                    }
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Días de trabajo", fontSize = 16.sp, color = ColorOnSurface)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        diasSemana.forEachIndexed { index, dia ->
                            val selected = index in uiState.diasTrabajo
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ColorMint else ColorSurfaceContainer)
                                    .clickable {
                                        val nuevos = if (selected)
                                            uiState.diasTrabajo - index
                                        else
                                            uiState.diasTrabajo + index
                                        viewModel.updateDiasTrabajo(nuevos)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dia,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else ColorSecondary
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                AjustesFila(label = "Frecuencia de pausas", onClick = { dialogo = AjusteDialogo.FRECUENCIA }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Cada ${uiState.frecuenciaMin} min", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ColorPrimary)
                        Text("›", fontSize = 18.sp, color = ColorOutlineVariant)
                    }
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                AjustesFila(label = "Horario de almuerzo") {
                    Switch(
                        checked = uiState.almuerzoHabilitado,
                        onCheckedChange = { viewModel.updateAlmuerzo(it) },
                        colors = ajustesSwitchColors()
                    )
                }
            }

            // Pausas
            AjustesSection(titulo = "PAUSAS") {
                AjustesFila(label = "Duración por defecto", onClick = { dialogo = AjusteDialogo.DURACION }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${uiState.duracionMin} min", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ColorPrimary)
                        Text("›", fontSize = 18.sp, color = ColorOutlineVariant)
                    }
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                AjustesFila(label = "Intensidad", onClick = { dialogo = AjusteDialogo.INTENSIDAD }) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ColorMint.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(uiState.intensidad, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ColorPrimary)
                    }
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                AjustesFila(label = "Avance automático") {
                    Switch(
                        checked = avanceAutoEnabled,
                        onCheckedChange = { avanceAutoEnabled = it },
                        colors = ajustesSwitchColors()
                    )
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Editar zonas de molestia", fontSize = 16.sp, color = ColorOnSurface)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(uiState.zonas.ifEmpty { "No configuradas" }, fontSize = 14.sp, color = ColorSecondary)
                        Text("›", fontSize = 18.sp, color = ColorOutlineVariant)
                    }
                }
            }

            // Notificaciones
            AjustesSection(titulo = "NOTIFICACIONES") {
                AjustesFila(label = "Sonidos", leadingIcon = "🔊") {
                    Switch(checked = uiState.sonidos, onCheckedChange = { viewModel.updateSonidos(it) }, colors = ajustesSwitchColors())
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                AjustesFila(label = "Vibración", leadingIcon = "📳") {
                    Switch(checked = uiState.vibracion, onCheckedChange = { viewModel.updateVibracion(it) }, colors = ajustesSwitchColors())
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🚫", fontSize = 18.sp)
                        Text("Modo no molestar", fontSize = 16.sp, color = ColorOnSurface)
                    }
                    Text("›", fontSize = 18.sp, color = ColorOutlineVariant)
                }
            }

            // Datos y Cuenta
            AjustesSection(titulo = "DATOS Y CUENTA") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("📥", fontSize = 18.sp)
                    Text("Exportar estadísticas", fontSize = 16.sp, color = ColorOnSurface)
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.signOut(onLogoutClick) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("↪", fontSize = 18.sp)
                    Text("Cerrar sesión", fontSize = 16.sp, color = ColorOnSurface)
                }
                HorizontalDivider(color = ColorSurfaceContainer, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🗑", fontSize = 18.sp, color = Color(0xFFBA1A1A))
                    Text(
                        text = "Eliminar cuenta",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFBA1A1A)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Versión 1.0.0 (Build 1)", fontSize = 12.sp, color = ColorOutlineVariant)
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // ── Diálogos de edición ───────────────────────────────────────────────────
    when (dialogo) {
        AjusteDialogo.FRECUENCIA -> SeleccionDialog(
            titulo = "Frecuencia de pausas",
            opciones = listOf("Cada 30 min", "Cada 45 min", "Cada 60 min", "Cada 90 min"),
            seleccionIndex = listOf(30, 45, 60, 90).indexOf(uiState.frecuenciaMin),
            onElegir = { idx ->
                viewModel.updateFrecuencia(listOf(30, 45, 60, 90)[idx])
                dialogo = AjusteDialogo.NONE
            },
            onCerrar = { dialogo = AjusteDialogo.NONE }
        )
        AjusteDialogo.DURACION -> SeleccionDialog(
            titulo = "Duración por defecto",
            opciones = listOf("1 min", "3 min", "5 min"),
            seleccionIndex = listOf(1, 3, 5).indexOf(uiState.duracionMin),
            onElegir = { idx ->
                viewModel.updateDuracion(listOf(1, 3, 5)[idx])
                dialogo = AjusteDialogo.NONE
            },
            onCerrar = { dialogo = AjusteDialogo.NONE }
        )
        AjusteDialogo.INTENSIDAD -> {
            val opciones = listOf("Suave", "Moderada", "Completa")
            SeleccionDialog(
                titulo = "Intensidad",
                opciones = opciones,
                seleccionIndex = opciones.indexOf(uiState.intensidad).coerceAtLeast(0),
                onElegir = { idx ->
                    viewModel.updateIntensidad(opciones[idx])
                    dialogo = AjusteDialogo.NONE
                },
                onCerrar = { dialogo = AjusteDialogo.NONE }
            )
        }
        AjusteDialogo.HORARIO -> HorarioDialog(
            inicioInicial = uiState.horaInicio,
            finInicial = uiState.horaFin,
            onGuardar = { ini, fin ->
                viewModel.updateHorario(ini, fin)
                dialogo = AjusteDialogo.NONE
            },
            onCerrar = { dialogo = AjusteDialogo.NONE }
        )
        AjusteDialogo.NONE -> Unit
    }
}

private enum class AjusteDialogo { NONE, HORARIO, FRECUENCIA, DURACION, INTENSIDAD }

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun AjustesTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCanvas)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Ajustes", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = ColorPrimary)
        Text("❓", fontSize = 20.sp, color = ColorSecondary)
    }
}

@Composable
private fun AjustesSection(titulo: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ColorSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        AjustesSectionCard { content() }
    }
}

@Composable
private fun AjustesSectionCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorSurface)
    ) {
        Column { content() }
    }
}

@Composable
private fun AjustesFila(
    label: String,
    leadingIcon: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingIcon != null) Text(leadingIcon, fontSize = 18.sp)
            Text(label, fontSize = 16.sp, color = ColorOnSurface)
        }
        trailing()
    }
}

@Composable
private fun AjustesPill(texto: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ColorSurfaceContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ColorSecondary)
    }
}

// ── Diálogos ──────────────────────────────────────────────────────────────────

@Composable
private fun SeleccionDialog(
    titulo: String,
    opciones: List<String>,
    seleccionIndex: Int,
    onElegir: (Int) -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar", color = ColorSecondary) }
        },
        title = { Text(titulo, fontWeight = FontWeight.Bold, color = ColorOnSurface) },
        text = {
            Column {
                opciones.forEachIndexed { index, opcion ->
                    val selected = index == seleccionIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onElegir(index) }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            opcion,
                            fontSize = 16.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) ColorPrimary else ColorOnSurface
                        )
                        if (selected) Text("✓", color = ColorPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        containerColor = ColorSurface
    )
}

@Composable
private fun HorarioDialog(
    inicioInicial: String,
    finInicial: String,
    onGuardar: (String, String) -> Unit,
    onCerrar: () -> Unit
) {
    var inicio by remember { mutableStateOf(inicioInicial) }
    var fin by remember { mutableStateOf(finInicial) }

    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(onClick = { onGuardar(inicio, fin) }) {
                Text("Guardar", color = ColorPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar", color = ColorSecondary) }
        },
        title = { Text("Horario laboral", fontWeight = FontWeight.Bold, color = ColorOnSurface) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("INICIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorSecondary)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = inicio,
                        onValueChange = { inicio = sanitizeHora(it) },
                        singleLine = true,
                        placeholder = { Text("09:00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("FIN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorSecondary)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = fin,
                        onValueChange = { fin = sanitizeHora(it) },
                        singleLine = true,
                        placeholder = { Text("18:00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        containerColor = ColorSurface
    )
}

/** Mantiene solo dígitos y formatea como HH:MM mientras se escribe (rangos válidos). */
private fun sanitizeHora(input: String): String {
    val digits = input.filter { it.isDigit() }.take(4)
    if (digits.isEmpty()) return ""
    if (digits.length <= 2) {
        return if (digits.toInt() > 23) "23" else digits
    }
    val h = digits.substring(0, 2).toInt().coerceAtMost(23)
    val minsRaw = digits.substring(2)
    val mins = if (minsRaw.length == 2 && minsRaw.toInt() > 59) "59" else minsRaw
    return "${h.toString().padStart(2, '0')}:$mins"
}

@Composable
private fun ajustesSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = ColorMint,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = ColorOutlineVariant
)
