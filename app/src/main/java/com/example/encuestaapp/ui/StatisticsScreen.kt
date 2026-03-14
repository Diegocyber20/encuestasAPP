package com.example.encuestaapp.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.encuestaapp.model.SurveyResponse
import com.example.encuestaapp.repository.SurveyRepository
import kotlinx.coroutines.launch

import androidx.compose.ui.platform.LocalContext
import com.example.encuestaapp.utils.PdfGenerator
import androidx.compose.material.icons.filled.Share

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen() {
    val repository = remember { SurveyRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var surveyList by remember { mutableStateOf<List<SurveyResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadData() {
        isLoading = true
        scope.launch {
            surveyList = repository.getAllSurveys()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PANEL DE ESTADÍSTICAS", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { PdfGenerator.generatePdf(context, surveyList) }) {
                        Icon(Icons.Default.Share, contentDescription = "Exportar PDF")
                    }
                    IconButton(onClick = { loadData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (surveyList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay suficientes datos", color = Color.Gray)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8F9FA))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Tarjeta Total Encuestas
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Respuestas", color = Color.White, fontSize = 16.sp)
                        Text(
                            text = "${surveyList.size}",
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Gráfico: Uso de Redes Sociales
                StatCard(title = "Uso de Redes Sociales") {
                    val socialMediaCounts = mutableMapOf<String, Int>()
                    surveyList.forEach { survey ->
                        survey.favoriteSocialMedia.forEach { social ->
                            socialMediaCounts[social] = socialMediaCounts.getOrDefault(social, 0) + 1
                        }
                    }
                    val maxCount = socialMediaCounts.values.maxOrNull() ?: 1
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        socialMediaCounts.entries.sortedByDescending { it.value }.forEach { (social, count) ->
                            BarChartRow(label = social, value = count, max = maxCount)
                        }
                    }
                }

                // Gráfico: Horas de Uso
                StatCard(title = "Tiempo de Uso (Diario)") {
                    val hoursCounts = surveyList.groupingBy { it.usageHours }.eachCount()
                    val maxCount = hoursCounts.values.maxOrNull() ?: 1
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        hoursCounts.entries.sortedByDescending { it.value }.forEach { (hours, count) ->
                            BarChartRow(label = hours.ifEmpty { "No especificado" }, value = count, max = maxCount)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun BarChartRow(label: String, value: Int, max: Int) {
    var animationPlayed by remember { mutableStateOf(false) }
    val targetPercentage = if (max == 0) 0f else value.toFloat() / max.toFloat()
    
    val animatedPercentage by animateFloatAsState(
        targetValue = if (animationPlayed) targetPercentage else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "BarChartAnimation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("$value", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE0E0E0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedPercentage)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
    }
}