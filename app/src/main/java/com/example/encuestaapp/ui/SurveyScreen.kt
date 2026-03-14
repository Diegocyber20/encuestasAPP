package com.example.encuestaapp.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.encuestaapp.model.SurveyResponse
import com.example.encuestaapp.repository.SurveyRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyScreen() {
    val repository = remember { SurveyRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var usageHours by remember { mutableStateOf("") }
    var favoriteSocialMedia by remember { mutableStateOf(setOf<String>()) }
    var shoppingFrequency by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    var isSending by remember { mutableStateOf(false) }

    // Cálculo de progreso (simple)
    val completedSteps = listOf(
        usageHours.isNotEmpty(),
        favoriteSocialMedia.isNotEmpty(),
        shoppingFrequency.isNotEmpty()
    ).count { it }
    val progress = if (completedSteps == 0) 0f else completedSteps / 3f

    Scaffold(
        topBar = {
            Surface(shadowElevation = 4.dp) {
                Column {
                    CenterAlignedTopAppBar(
                        title = { 
                            Text(
                                "CONSULTORÍA DIGITAL", 
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp
                                )
                            ) 
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.White
                        )
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)) 
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            HeaderSection()

            // 1. Horas de uso
            ProfessionalQuestionCard(
                icon = Icons.Default.Info,
                question = "¿Tiempo promedio de uso diario?"
            ) {
                val hoursOptions = listOf("0-2 horas", "2-5 horas", "5-8 horas", "Más de 8 horas")
                hoursOptions.forEach { option ->
                    SelectableRow(
                        text = option,
                        selected = usageHours == option,
                        onSelect = { usageHours = option }
                    )
                }
            }

            // 2. Redes Sociales
            ProfessionalQuestionCard(
                icon = Icons.Default.Share,
                question = "¿Plataformas de mayor impacto?"
            ) {
                val socialOptions = listOf("Instagram", "TikTok", "YouTube", "Twitter/X", "Facebook")
                socialOptions.forEach { option ->
                    MultiSelectRow(
                        text = option,
                        selected = favoriteSocialMedia.contains(option),
                        onToggle = { 
                            favoriteSocialMedia = if (favoriteSocialMedia.contains(option)) {
                                favoriteSocialMedia - option
                            } else {
                                favoriteSocialMedia + option
                            }
                        }
                    )
                }
            }

            // 3. Compras Online
            ProfessionalQuestionCard(
                icon = Icons.Default.ShoppingCart,
                question = "¿Frecuencia de compra online?"
            ) {
                val options = listOf("Frecuente", "Ocasional", "Nunca")
                options.forEach { option ->
                    SelectableRow(
                        text = option,
                        selected = shoppingFrequency == option,
                        onSelect = { shoppingFrequency = option }
                    )
                }
            }

            // 5. Comentarios
            Text(
                "Observaciones adicionales",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = comments,
                onValueChange = { comments = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Escriba su feedback técnico...") },
                shape = RoundedCornerShape(12.dp)
            )

            // Botón de acción principal con lógica de Firebase
            Button(
                onClick = { 
                    if (usageHours.isEmpty() || favoriteSocialMedia.isEmpty() || shoppingFrequency.isEmpty()) {
                        Toast.makeText(context, "Por favor complete los campos obligatorios", Toast.LENGTH_SHORT).show()
                    } else {
                        isSending = true
                        val survey = SurveyResponse(
                            usageHours = usageHours,
                            favoriteSocialMedia = favoriteSocialMedia.toList(),
                            shoppingFrequency = shoppingFrequency,
                            comments = comments
                        )
                        scope.launch {
                            val success = repository.saveSurvey(survey)
                            isSending = false
                            if (success) {
                                Toast.makeText(context, "Encuesta enviada con éxito", Toast.LENGTH_LONG).show()
                                // Limpiar campos
                                usageHours = ""; favoriteSocialMedia = setOf(); shoppingFrequency = ""; comments = ""
                            } else {
                                Toast.makeText(context, "Error al enviar la encuesta", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("FINALIZAR REPORTE", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Send, contentDescription = null)
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun HeaderSection() {
    Column {
        Text(
            "Análisis de Consumo",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                color = Color(0xFF1A1C1E)
            )
        )
        Text(
            "Complete los campos para generar el informe estadístico.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun ProfessionalQuestionCard(
    icon: ImageVector,
    question: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun SelectableRow(text: String, selected: Boolean, onSelect: () -> Unit) {
    val backgroundColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFE0E0E0)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onSelect() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun MultiSelectRow(text: String, selected: Boolean, onToggle: () -> Unit) {
    val backgroundColor = if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) else Color.Transparent
    val borderColor = if (selected) MaterialTheme.colorScheme.secondary else Color(0xFFE0E0E0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onToggle() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = selected, onCheckedChange = { onToggle() })
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}