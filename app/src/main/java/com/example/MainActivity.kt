package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.i18n.copyFor
import com.example.model.AppLanguage
import com.example.model.DeviceFormFactor
import com.example.navigation.AppRouter
import com.example.navigation.navigateSingleTop
import com.example.system.resolveEffectiveFormFactor
import com.example.ui.components.BridgeBottomNavBar
import com.example.ui.components.BridgeTopBar
import com.example.ui.components.BridgeTvNavRail
import com.example.ui.theme.BoxControlTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.viewmodel.BridgeViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { BoxControlBridgeApp() }
  }
}

@Composable
fun BoxControlBridgeApp(viewModel: BridgeViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val copy = copyFor(state.language)
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  BoxControlTheme(useMalayalamFont = state.language == AppLanguage.MALAYALAM) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0xFF0E1525), ObsidianBg, ObsidianDeep)
            )
          )
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val effectiveFormFactor =
          resolveEffectiveFormFactor(
            detected = state.detectedFormFactor,
            preference = state.uiLayoutPreference,
            availableWidthDp = maxWidth.value,
          )
        val isTvUi = effectiveFormFactor == DeviceFormFactor.TV

        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            BridgeTopBar(
              copy = copy,
              effectiveFormFactor = effectiveFormFactor,
              connectedPeerName = state.connectedPeer?.name,
              language = state.language,
              onToggleLanguage = viewModel::toggleLanguage,
            )
          },
          bottomBar = {
            if (!isTvUi) {
              BridgeBottomNavBar(
                copy = copy,
                currentRoute = currentRoute,
                onNavigate = { route -> navController.navigateSingleTop(route) },
              )
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
          ) {
            if (isTvUi) {
              BridgeTvNavRail(
                copy = copy,
                currentRoute = currentRoute,
                onNavigate = { route -> navController.navigateSingleTop(route) },
                modifier = Modifier.fillMaxHeight(),
              )
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
              AnimatedVisibility(visible = state.statusMessage != null) {
                state.statusMessage?.let { msg ->
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier =
                      Modifier.fillMaxWidth()
                        .padding(horizontal = if (isTvUi) 24.dp else 16.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = msg,
                      style = MaterialTheme.typography.labelLarge,
                      color = ElectricCyan,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                  }
                }
              }

              AppRouter(
                navController = navController,
                state = state,
                copy = copy,
                isTvUi = isTvUi,
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    }
  }
}
