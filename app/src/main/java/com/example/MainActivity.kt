package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.PlayfulScreenBackground
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SambutanScreen
import com.example.ui.screens.SpeechDetailScreen
import com.example.ui.theme.PidatoAnakTheme
import com.example.viewmodel.SpeechViewModel

object Routes {
  const val ROUTE_HOME = "home"
  const val ROUTE_SAMBUTAN = "sambutan"
  const val ROUTE_FAVORITES = "favorites"
  const val ROUTE_SPEECH_DETAIL = "speech/{speechId}"

  fun speechDetail(speechId: Int) = "speech/$speechId"
}

private data class TopLevelDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topLevelDestinations = listOf(
  TopLevelDestination(
    route = Routes.ROUTE_HOME,
    labelRes = R.string.nav_beranda,
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_home",
  ),
  TopLevelDestination(
    route = Routes.ROUTE_SAMBUTAN,
    labelRes = R.string.nav_sambutan,
    selectedIcon = Icons.Filled.RecordVoiceOver,
    unselectedIcon = Icons.Outlined.RecordVoiceOver,
    testTag = "nav_sambutan",
  ),
  TopLevelDestination(
    route = Routes.ROUTE_FAVORITES,
    labelRes = R.string.nav_favorit,
    selectedIcon = Icons.Filled.Bookmarks,
    unselectedIcon = Icons.Outlined.Bookmarks,
    testTag = "nav_favorites",
  ),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PidatoAnakTheme {
        PidatoAnakApp()
      }
    }
  }
}

@Composable
fun PidatoAnakApp(viewModel: SpeechViewModel = viewModel()) {
  val navController = rememberNavController()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val isTopLevel = topLevelDestinations.any { dest ->
    currentDestination?.hierarchy?.any { it.route == dest.route } == true
  }

  var selectedSpeechIdForSplit by rememberSaveable { mutableIntStateOf(1) }
  var hasUserPickedInSplit by rememberSaveable { mutableStateOf(false) }
  val effectiveSplitSpeechId = if (hasUserPickedInSplit) {
    selectedSpeechIdForSplit
  } else {
    uiState.userPreferences.lastReadId ?: 1
  }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  PlayfulScreenBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp
      val useSplitDetailPane = maxWidth >= 840.dp

      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = if (isTopLevel) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (isTopLevel && !useNavRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
            ) {
              topLevelDestinations.forEach { dest ->
                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (isTopLevel && useNavRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
              modifier = Modifier.fillMaxHeight(),
            ) {
              topLevelDestinations.forEach { dest ->
                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = Routes.ROUTE_HOME,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          ) {
            composable(Routes.ROUTE_HOME) {
              if (useSplitDetailPane) {
                Row(modifier = Modifier.fillMaxSize()) {
                  HomeScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onCategorySelected = viewModel::onCategorySelected,
                    onLevelSelected = viewModel::onLevelSelected,
                    onSpeechClick = { speechId ->
                      selectedSpeechIdForSplit = speechId
                      hasUserPickedInSplit = true
                    },
                    onToggleFavorite = viewModel::toggleFavorite,
                    selectedSpeechId = effectiveSplitSpeechId,
                    isSplitPane = true,
                    modifier = Modifier
                      .fillMaxWidth(0.40f)
                      .widthIn(min = 340.dp, max = 460.dp)
                      .fillMaxHeight(),
                  )
                  VerticalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                  )
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight(),
                  ) {
                    val activeSpeech = viewModel.findSpeechById(effectiveSplitSpeechId)
                      ?: uiState.allSpeeches.firstOrNull()
                    SpeechDetailScreen(
                      speech = activeSpeech,
                      preferences = uiState.userPreferences,
                      onBack = {},
                      onToggleFavorite = viewModel::toggleFavorite,
                      onTogglePracticed = viewModel::togglePracticed,
                      onUpdateFontSize = viewModel::updateFontSize,
                      onSetShowArabic = viewModel::setShowArabic,
                      onSetShowStageCues = viewModel::setShowStageCues,
                      onUpdateSambutan = viewModel::updateSambutanConfig,
                      onMarkLastRead = viewModel::markAsLastRead,
                      showBackButton = false,
                    )
                  }
                }
              } else {
                HomeScreen(
                  uiState = uiState,
                  onSearchQueryChange = viewModel::onSearchQueryChange,
                  onCategorySelected = viewModel::onCategorySelected,
                  onLevelSelected = viewModel::onLevelSelected,
                  onSpeechClick = { speechId ->
                    selectedSpeechIdForSplit = speechId
                    hasUserPickedInSplit = true
                    navController.navigate(Routes.speechDetail(speechId))
                  },
                  onToggleFavorite = viewModel::toggleFavorite,
                )
              }
            }

            composable(Routes.ROUTE_SAMBUTAN) {
              SambutanScreen(
                config = uiState.userPreferences.sambutanConfig,
                onSaveConfig = viewModel::updateSambutanConfig,
              )
            }

            composable(Routes.ROUTE_FAVORITES) {
              if (useSplitDetailPane) {
                Row(modifier = Modifier.fillMaxSize()) {
                  FavoritesScreen(
                    uiState = uiState,
                    onSpeechClick = { speechId ->
                      selectedSpeechIdForSplit = speechId
                      hasUserPickedInSplit = true
                    },
                    onToggleFavorite = viewModel::toggleFavorite,
                    selectedSpeechId = effectiveSplitSpeechId,
                    isSplitPane = true,
                    modifier = Modifier
                      .fillMaxWidth(0.40f)
                      .widthIn(min = 340.dp, max = 460.dp)
                      .fillMaxHeight(),
                  )
                  VerticalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                  )
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight(),
                  ) {
                    val activeSpeech = viewModel.findSpeechById(effectiveSplitSpeechId)
                      ?: uiState.allSpeeches.firstOrNull()
                    SpeechDetailScreen(
                      speech = activeSpeech,
                      preferences = uiState.userPreferences,
                      onBack = {},
                      onToggleFavorite = viewModel::toggleFavorite,
                      onTogglePracticed = viewModel::togglePracticed,
                      onUpdateFontSize = viewModel::updateFontSize,
                      onSetShowArabic = viewModel::setShowArabic,
                      onSetShowStageCues = viewModel::setShowStageCues,
                      onUpdateSambutan = viewModel::updateSambutanConfig,
                      onMarkLastRead = viewModel::markAsLastRead,
                      showBackButton = false,
                    )
                  }
                }
              } else {
                FavoritesScreen(
                  uiState = uiState,
                  onSpeechClick = { speechId ->
                    selectedSpeechIdForSplit = speechId
                    hasUserPickedInSplit = true
                    navController.navigate(Routes.speechDetail(speechId))
                  },
                  onToggleFavorite = viewModel::toggleFavorite,
                )
              }
            }

            composable(
              route = Routes.ROUTE_SPEECH_DETAIL,
              arguments = listOf(navArgument("speechId") { type = NavType.IntType }),
            ) { backStackEntry ->
              val speechId = backStackEntry.arguments?.getInt("speechId") ?: 1
              val speech = viewModel.findSpeechById(speechId)
              SpeechDetailScreen(
                speech = speech,
                preferences = uiState.userPreferences,
                onBack = { navController.popBackStack() },
                onToggleFavorite = viewModel::toggleFavorite,
                onTogglePracticed = viewModel::togglePracticed,
                onUpdateFontSize = viewModel::updateFontSize,
                onSetShowArabic = viewModel::setShowArabic,
                onSetShowStageCues = viewModel::setShowStageCues,
                onUpdateSambutan = viewModel::updateSambutanConfig,
                onMarkLastRead = viewModel::markAsLastRead,
                showBackButton = true,
              )
            }
          }
        }
      }
    }
  }
}
