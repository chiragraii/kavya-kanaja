package com.kavyakanaja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kavyakanaja.R
import com.kavyakanaja.ui.screens.HomeScreen
import com.kavyakanaja.ui.screens.LibraryScreen
import com.kavyakanaja.ui.screens.PoemDetailScreen
import com.kavyakanaja.ui.screens.PoetDetailScreen
import com.kavyakanaja.ui.screens.PoetsScreen
import com.kavyakanaja.viewmodel.AudioViewModel
import com.kavyakanaja.viewmodel.PoemViewModel
import com.kavyakanaja.viewmodel.VoiceViewModel
import kotlinx.coroutines.launch

private object Routes {
    const val Home = "home"
    const val Library = "library"
    const val Poets = "poets"
    const val PoemDetail = "poem/{id}"
    const val PoetDetail = "poet/{id}"

    fun poem(id: String) = "poem/$id"
    fun poet(id: String) = "poet/$id"
}

private data class TopLevelRoute(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KavyaKanajaApp(
    poemViewModel: PoemViewModel,
    audioViewModel: AudioViewModel,
    voiceViewModel: VoiceViewModel
) {
    val navController = rememberNavController()
    val uiState by poemViewModel.uiState.collectAsStateWithLifecycle()
    val isPlaying by audioViewModel.isPlaying.collectAsStateWithLifecycle()
    val isSpeaking by voiceViewModel.isSpeaking.collectAsStateWithLifecycle()
    val isListening by voiceViewModel.isListening.collectAsStateWithLifecycle()
    val speechResult by voiceViewModel.speechResult.collectAsStateWithLifecycle()
    val partialResult by voiceViewModel.partialResult.collectAsStateWithLifecycle()
    val voiceStatus by voiceViewModel.status.collectAsStateWithLifecycle()
    val voiceError by voiceViewModel.error.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Home
    val canNavigateBack = currentRoute !in listOf(Routes.Home, Routes.Library, Routes.Poets)
    val items = listOf(
        TopLevelRoute(Routes.Home, stringResource(R.string.nav_today), Icons.Filled.Home),
        TopLevelRoute(Routes.Library, stringResource(R.string.nav_library), Icons.Filled.Search),
        TopLevelRoute(Routes.Poets, stringResource(R.string.nav_poets), Icons.Filled.Person)
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Handle voice errors
    LaunchedEffect(voiceError) {
        voiceError?.let {
            scope.launch {
                snackbarHostState.showSnackbar(it)
            }
            voiceViewModel.clearError()
        }
    }

    // Handle voice commands
    LaunchedEffect(speechResult) {
        if (speechResult.isNotBlank()) {
            val command = speechResult.lowercase()
            when {
                command.contains("home") || command.contains("ಮನೆ") -> {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                command.contains("library") || command.contains("ಗ್ರಂಥಾಲಯ") -> {
                    navController.navigate(Routes.Library) {
                        popUpTo(Routes.Home)
                        launchSingleTop = true
                    }
                }
                command.contains("poets") || command.contains("ಕವಿಗಳು") -> {
                    navController.navigate(Routes.Poets) {
                        popUpTo(Routes.Home)
                        launchSingleTop = true
                    }
                }
                command.contains("search") || command.contains("ಹುಡುಕು") -> {
                    val query = command.replace("search", "").replace("ಹುಡುಕು", "").trim()
                    if (query.isNotEmpty()) {
                        poemViewModel.updateQuery(query)
                        navController.navigate(Routes.Library) {
                            popUpTo(Routes.Home)
                            launchSingleTop = true
                        }
                    }
                }
            }
            voiceViewModel.clearResult()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(topBarTitle(currentRoute)) },
                    navigationIcon = {
                        if (canNavigateBack) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cancel)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (isListening) {
                            voiceViewModel.stopListening()
                        } else {
                            audioViewModel.stop()
                            voiceViewModel.startListening()
                        }
                    },
                    containerColor = if (isListening) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = stringResource(R.string.voice_assistant),
                        tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.Home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.Home,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Routes.Home) {
                    HomeScreen(
                        state = uiState,
                        onOpenPoem = { navController.navigate(Routes.poem(it)) },
                        onOpenLibrary = { navController.navigate(Routes.Library) },
                        onOpenPoet = { navController.navigate(Routes.poet(it)) }
                    )
                }
                composable(Routes.Library) {
                    LibraryScreen(
                        state = uiState,
                        onQueryChange = poemViewModel::updateQuery,
                        onEraChange = poemViewModel::updateEra,
                        onGenreChange = poemViewModel::updateGenre,
                        onOpenPoem = { navController.navigate(Routes.poem(it)) }
                    )
                }
                composable(Routes.Poets) {
                    PoetsScreen(
                        poets = uiState.poets,
                        onOpenPoet = { navController.navigate(Routes.poet(it)) }
                    )
                }
                composable(
                    route = Routes.PoemDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    LaunchedEffect(id) { poemViewModel.selectPoem(id) }
                    val selectedPoem = uiState.selectedPoem?.takeIf { it.id == id }
                        ?: uiState.allPoems.firstOrNull { it.id == id }
                    PoemDetailScreen(
                        poem = selectedPoem,
                        poet = uiState.poets.firstOrNull { it.id == (selectedPoem?.poetId.orEmpty()) },
                        isPlaying = isPlaying,
                        isSpeaking = isSpeaking,
                        onToggleAudio = { asset ->
                            voiceViewModel.stopSpeaking()
                            audioViewModel.toggle(asset)
                        },
                        onSpeak = { text ->
                            audioViewModel.stop()
                            voiceViewModel.speak(text)
                        },
                        onStopSpeaking = {
                            voiceViewModel.stopSpeaking()
                        },
                        onOpenPoet = { navController.navigate(Routes.poet(it)) }
                    )
                }
                composable(
                    route = Routes.PoetDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    LaunchedEffect(id) { poemViewModel.selectPoet(id) }
                    val selectedPoet = uiState.selectedPoet?.takeIf { it.id == id }
                        ?: uiState.poets.firstOrNull { it.id == id }
                    PoetDetailScreen(
                        poet = selectedPoet,
                        poems = uiState.allPoems.filter { it.poetId == id },
                        onOpenPoem = { navController.navigate(Routes.poem(it)) }
                    )
                }
            }
        }

        // Voice Overlay
        if (isListening) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = voiceStatus,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (partialResult.isNotBlank()) partialResult else "...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = { voiceViewModel.stopListening() }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }
        }
    }
}

@Composable
private fun topBarTitle(route: String): String {
    return when {
        route == Routes.Home -> stringResource(R.string.title_home)
        route == Routes.Library -> stringResource(R.string.title_library)
        route == Routes.Poets -> stringResource(R.string.title_poets)
        route.startsWith("poem/") -> stringResource(R.string.title_read_poem)
        route.startsWith("poet/") -> stringResource(R.string.title_poet_profile)
        else -> stringResource(R.string.app_name_english)
    }
}
