package com.example.encuestaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.encuestaapp.ui.LoginScreen
import com.example.encuestaapp.ui.RegisterScreen
import com.example.encuestaapp.ui.StatisticsScreen
import com.example.encuestaapp.ui.SurveyListScreen
import com.example.encuestaapp.ui.SurveyScreen
import com.example.encuestaapp.ui.WelcomeScreen
import com.example.encuestaapp.ui.theme.EncuestaAPPTheme

enum class AppState {
    WELCOME, LOGIN, REGISTER, USER_SURVEY, ADMIN_DASHBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EncuestaAPPTheme {
                var appState by remember { mutableStateOf(AppState.WELCOME) }
                var currentAdminTab by remember { mutableIntStateOf(0) }

                when (appState) {
                    AppState.WELCOME -> {
                        WelcomeScreen(
                            onUserStart = { appState = AppState.USER_SURVEY },
                            onAdminStart = { appState = AppState.LOGIN }
                        )
                    }
                    AppState.LOGIN -> {
                        LoginScreen(
                            onLoginSuccess = { appState = AppState.ADMIN_DASHBOARD },
                            onRegisterNavigate = { appState = AppState.REGISTER },
                            onBack = { appState = AppState.WELCOME }
                        )
                    }
                    AppState.REGISTER -> {
                        RegisterScreen(
                            onRegisterSuccess = { appState = AppState.ADMIN_DASHBOARD },
                            onBack = { appState = AppState.LOGIN }
                        )
                    }
                    AppState.USER_SURVEY -> {
                        Scaffold { innerPadding ->
                            Surface(modifier = Modifier.padding(innerPadding)) {
                                SurveyScreen()
                            }
                        }
                    }
                    AppState.ADMIN_DASHBOARD -> {
                        Scaffold(
                            bottomBar = {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentAdminTab == 0,
                                        onClick = { currentAdminTab = 0 },
                                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                                        label = { Text("Resultados") }
                                    )
                                    NavigationBarItem(
                                        selected = currentAdminTab == 1,
                                        onClick = { currentAdminTab = 1 },
                                        icon = { Icon(Icons.Default.Star, contentDescription = null) },
                                        label = { Text("Métricas") }
                                    )
                                    NavigationBarItem(
                                        selected = currentAdminTab == 2,
                                        onClick = { currentAdminTab = 2 },
                                        icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                        label = { Text("Encuesta") }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Surface(modifier = Modifier.padding(innerPadding)) {
                                when (currentAdminTab) {
                                    0 -> SurveyListScreen()
                                    1 -> StatisticsScreen()
                                    2 -> SurveyScreen()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}