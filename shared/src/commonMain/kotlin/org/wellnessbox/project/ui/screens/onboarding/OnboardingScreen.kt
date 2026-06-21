package org.wellnessbox.project.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Local color tokens (Stitch design system)
private val OBg          = Color(0xFFF7F9FB)
private val OPrimary     = Color(0xFF006A62)
private val OMint        = Color(0xFF2EC4B6)
private val OSecondary   = Color(0xFF436086)
private val OSurface     = Color(0xFFFFFFFF)
private val OContainer   = Color(0xFFE0F0FF)
private val OContainerLow = Color(0xFFEBF5FF)
private val OOnSurface   = Color(0xFF0E1D28)
private val OTextMuted   = Color(0xFF5C6B73)
private val OOutlineVar  = Color(0xFFBBCAC6)

private val diasLabels = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val viewModel: OnboardingViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OBg)
    ) {
        // Top bar
        OnboardingTopBar(
            step = state.currentStep,
            onBack = {
                if (state.currentStep > 1) viewModel.prevStep() else onBack()
            }
        )
        // Progress bar
        LinearProgressIndicator(
            progress = { state.currentStep / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = OMint,
            trackColor = OContainer
        )
        Spacer(Modifier.height(8.dp))
        // Step content
        when (state.currentStep) {
            1 -> StepPerfil(state = state, vm = viewModel)
            2 -> StepHorario(state = state, vm = viewModel)
            3 -> StepPreferencias(state = state, vm = viewModel)
            4 -> StepZonas(state = state, vm = viewModel)
            5 -> StepPermisos(
                isLoading = state.isLoading,
                onPermitir = { viewModel.saveAndFinish(true, onFinish) },
                onAhoraNO = { viewModel.saveAndFinish(false, onFinish) }
            )
        }
    }
}

// ── Top bar ───────────────────────────────────────────────────────────────────

@Composable
private fun OnboardingTopBar(step: Int, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(OContainer)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text("←", fontSize = 20.sp, color = OPrimary, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Paso $step de 5",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = OPrimary
        )
        Spacer(Modifier.size(40.dp))
    }
}

// ── Shared helpers ────────────────────────────────────────────────────────────

@Composable
private fun StepTitle(text: String) {
    Text(
        text = text,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = OOnSurface
    )
}

@Composable
private fun StepSubtitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        color = OTextMuted,
        lineHeight = 22.sp
    )
}

@Composable
private fun SiguienteButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    label: String = "Siguiente"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = OMint,
            contentColor = Color.White,
            disabledContainerColor = OMint.copy(alpha = 0.4f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SegmentedPicker(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OContainerLow)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) OMint else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else OTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ── Step 1: Perfil ────────────────────────────────────────────────────────────

@Composable
private fun StepPerfil(state: OnboardingUiState, vm: OnboardingViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        StepTitle("Cuéntanos sobre ti")
        Spacer(Modifier.height(4.dp))
        StepSubtitle("Personaliza tu experiencia de bienestar laboral para obtener mejores resultados.")
        Spacer(Modifier.height(28.dp))

        // Name field
        Text("Nombre", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OSecondary)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = state.nombre,
            onValueChange = vm::onNombreChange,
            placeholder = { Text("¿Cómo te llamas?", color = OOutlineVar) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = onboardingFieldColors()
        )

        Spacer(Modifier.height(20.dp))

        // Age range
        Text("¿Cuál es tu rango de edad?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OSecondary)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("18-25", "26-35", "36-45", "46+").forEach { rango ->
                val selected = state.rangoEdad == rango
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (selected) OMint else OSurface)
                        .border(
                            width = if (selected) 0.dp else 1.dp,
                            color = OOutlineVar,
                            shape = CircleShape
                        )
                        .clickable { vm.onRangoEdadSelect(rango) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rango,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else OSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Goal selection
        Text("¿Cuál es tu objetivo principal?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OSecondary)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple("♿", "Reducir molestias físicas", "Reducir molestias físicas"),
                Triple("⚡", "Mejorar productividad", "Mejorar productividad"),
                Triple("∞", "Ambos", "Ambos")
            ).forEach { (icon, label, value) ->
                val selected = state.objetivo == value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) OMint.copy(alpha = 0.05f) else OSurface)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) OMint else OOutlineVar,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .shadow(if (selected) 0.dp else 2.dp, RoundedCornerShape(16.dp))
                        .clickable { vm.onObjetivoSelect(value) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) OMint else OContainerLow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icon, fontSize = 20.sp)
                    }
                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OOnSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Text("✓", fontSize = 18.sp, color = OMint, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Inspirational quote
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OSurface)
                .padding(16.dp)
        ) {
            Text(
                text = "\"Moverse un poco cambia todo mucho.\"",
                fontSize = 14.sp,
                color = OPrimary,
                fontWeight = FontWeight.SemiBold,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))
        SiguienteButton(
            onClick = vm::nextStep,
            enabled = state.nombre.isNotBlank()
        )
        Spacer(Modifier.height(20.dp))
    }
}

// ── Step 2: Horario ───────────────────────────────────────────────────────────

@Composable
private fun StepHorario(state: OnboardingUiState, vm: OnboardingViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        StepTitle("Tu horario de trabajo")
        Spacer(Modifier.height(4.dp))
        StepSubtitle("Configura tu jornada para que podamos sugerirte pausas en los momentos adecuados.")
        Spacer(Modifier.height(24.dp))

        // Time pickers
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OSurface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("HORA INICIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OSecondary, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = state.horaInicio,
                        onValueChange = vm::onHoraInicioChange,
                        singleLine = true,
                        placeholder = { Text("09:00", color = OOutlineVar) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = onboardingFieldColors(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface
                        )
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("HORA FIN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OSecondary, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = state.horaFin,
                        onValueChange = vm::onHoraFinChange,
                        singleLine = true,
                        placeholder = { Text("18:00", color = OOutlineVar) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = onboardingFieldColors(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Days selector
        Text("Días de actividad", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OSecondary)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            diasLabels.forEachIndexed { index, dia ->
                val selected = index in state.diasTrabajo
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (selected) OMint else OContainer)
                        .clickable { vm.toggleDia(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dia,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else OSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Lunch toggle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OSurface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF3E0)),
                        contentAlignment = Alignment.Center
                    ) { Text("🍽", fontSize = 18.sp) }
                    Column {
                        Text("Horario de almuerzo", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface)
                        Text("Pausar recordatorios durante la comida", fontSize = 12.sp, color = OTextMuted)
                    }
                }
                Switch(
                    checked = state.almuerzoHabilitado,
                    onCheckedChange = vm::onAlmuerzoChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = OMint,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = OOutlineVar
                    )
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SiguienteButton(onClick = vm::nextStep)
        Spacer(Modifier.height(20.dp))
    }
}

// ── Step 3: Preferencias ──────────────────────────────────────────────────────

@Composable
private fun StepPreferencias(state: OnboardingUiState, vm: OnboardingViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        StepTitle("¿Cómo quieres tus pausas?")
        Spacer(Modifier.height(4.dp))
        StepSubtitle("Personaliza la frecuencia y la intensidad para que se ajusten a tu ritmo de trabajo.")
        Spacer(Modifier.height(24.dp))

        // Frecuencia
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⏱", fontSize = 18.sp)
            Text("Frecuencia", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface)
        }
        Spacer(Modifier.height(8.dp))
        SegmentedPicker(
            options = listOf("30 min", "45 min", "60 min", "90 min"),
            selected = "${state.frecuenciaMin} min",
            onSelect = { vm.onFrecuenciaSelect(it.replace(" min", "").toInt()) }
        )

        Spacer(Modifier.height(20.dp))

        // Duración
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⏲", fontSize = 18.sp)
            Text("Duración", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface)
        }
        Spacer(Modifier.height(8.dp))
        SegmentedPicker(
            options = listOf("1 min", "3 min", "5 min"),
            selected = "${state.duracionMin} min",
            onSelect = { vm.onDuracionSelect(it.replace(" min", "").toInt()) }
        )

        Spacer(Modifier.height(20.dp))

        // Intensidad
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("💪", fontSize = 18.sp)
            Text("Intensidad", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface)
        }
        Spacer(Modifier.height(8.dp))
        SegmentedPicker(
            options = listOf("Suave", "Moderada", "Completa"),
            selected = state.intensidad,
            onSelect = vm::onIntensidadSelect
        )

        Spacer(Modifier.height(20.dp))

        // Tip card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OSurface)
                .border(1.dp, OContainer, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(OContainerLow),
                contentAlignment = Alignment.Center
            ) { Text("💡", fontSize = 20.sp) }
            Column {
                Text("Consejo Vital", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OOnSurface)
                Text(
                    "Las pausas de 3 min cada 45 min mejoran un 20% la concentración.",
                    fontSize = 12.sp, color = OTextMuted, lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SiguienteButton(onClick = vm::nextStep)
        Spacer(Modifier.height(20.dp))
    }
}

// ── Step 4: Zonas de cuidado ──────────────────────────────────────────────────

@Composable
private fun StepZonas(state: OnboardingUiState, vm: OnboardingViewModel) {
    val zonaItems = listOf(
        Pair("👁", "Ojos"),
        Pair("🦒", "Cuello"),
        Pair("🤷", "Hombros"),
        Pair("🧘", "Espalda baja"),
        Pair("🤚", "Muñecas"),
        Pair("🦵", "Piernas")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        StepTitle("¿Qué zonas quieres cuidar?")
        Spacer(Modifier.height(4.dp))
        StepSubtitle("Selecciona las partes del cuerpo donde sientes mayor tensión durante tu jornada laboral.")
        Spacer(Modifier.height(24.dp))

        // 2-column grid
        val rows = zonaItems.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { (icon, zona) ->
                        val selected = zona in state.zonas
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) OMint.copy(alpha = 0.05f) else OSurface)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) OMint else OOutlineVar,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { vm.toggleZona(zona) }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(OMint),
                                            contentAlignment = Alignment.Center
                                        ) { Text("✓", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                                    }
                                }
                                Text(icon, fontSize = 36.sp)
                                Text(
                                    text = zona,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) OPrimary else OSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SiguienteButton(
            onClick = vm::nextStep,
            enabled = state.zonas.isNotEmpty()
        )
        Spacer(Modifier.height(20.dp))
    }
}

// ── Step 5: Permisos ──────────────────────────────────────────────────────────

@Composable
private fun StepPermisos(
    isLoading: Boolean,
    onPermitir: () -> Unit,
    onAhoraNO: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))

        // Illustration
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(OContainerLow),
            contentAlignment = Alignment.Center
        ) {
            Text("🔔", fontSize = 52.sp)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Activa los recordatorios",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = OOnSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "No permitas que el trabajo sedentario afecte tu salud. Te enviaremos un aviso sutil cuando sea momento de estirar y recargar energías.",
            fontSize = 16.sp,
            color = OTextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(24.dp))

        // Feature cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PermisoFeatureCard(icon = "⏱", title = "Pausas programadas", subtitle = "Avisos cada ${45} minutos de trabajo.")
            PermisoFeatureCard(icon = "⚡", title = "Mantén tu racha", subtitle = "Consejos rápidos para no perder el hábito.")
        }

        Spacer(Modifier.height(32.dp))

        if (isLoading) {
            CircularProgressIndicator(color = OMint)
        } else {
            SiguienteButton(onClick = onPermitir, label = "Permitir notificaciones")
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Ahora no",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = OTextMuted,
                modifier = Modifier
                    .clickable(onClick = onAhoraNO)
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PermisoFeatureCard(icon: String, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OSurface.copy(alpha = 0.7f))
            .border(1.dp, OOutlineVar.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OContainerLow),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 18.sp) }
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OOnSurface)
            Text(subtitle, fontSize = 12.sp, color = OTextMuted)
        }
    }
}

// ── Field colors ──────────────────────────────────────────────────────────────

@Composable
private fun onboardingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OMint,
    unfocusedBorderColor = OOutlineVar,
    focusedContainerColor = Color(0xFFF6FAFF),
    unfocusedContainerColor = Color(0xFFF6FAFF),
    focusedTextColor = OOnSurface,
    unfocusedTextColor = OOnSurface,
    cursorColor = OMint
)
