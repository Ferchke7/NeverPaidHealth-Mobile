package dev.neverpaid.health.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.neverpaid.health.core.designsystem.DudaRoyalTheme
import dev.neverpaid.health.core.designsystem.FloatingActiveWorkoutPill
import dev.neverpaid.health.core.designsystem.FloatingFocusTimerOverlay
import dev.neverpaid.health.core.designsystem.GymBottomNavBar
import dev.neverpaid.health.core.designsystem.GymHeaderBar
import dev.neverpaid.health.core.designsystem.GymNavDestination
import dev.neverpaid.health.core.designsystem.GymSectionMenuSheet
import dev.neverpaid.health.core.designsystem.RoyalCanvas
import dev.neverpaid.health.core.designsystem.WorkoutSummaryBottomSheet
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.i18n.getDudaStrings
import dev.neverpaid.health.core.platform.PlatformBackHandler
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.FocusTimerState
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import dev.neverpaid.health.domain.repository.UserPreferencesData
import dev.neverpaid.health.features.auth.AuthRoute
import dev.neverpaid.health.features.auth.AuthViewModel
import dev.neverpaid.health.features.body.BodyRoute
import dev.neverpaid.health.features.body.BodyViewModel
import dev.neverpaid.health.features.coach.CoachRoute
import dev.neverpaid.health.features.coach.CoachViewModel
import dev.neverpaid.health.features.dashboard.DashboardRoute
import dev.neverpaid.health.features.dashboard.DashboardViewModel
import dev.neverpaid.health.features.exercises.ExercisesRoute
import dev.neverpaid.health.features.exercises.ExercisesViewModel
import dev.neverpaid.health.features.history.HistoryRoute
import dev.neverpaid.health.features.history.HistoryViewModel
import dev.neverpaid.health.features.nutrition.NutritionRoute
import dev.neverpaid.health.features.nutrition.NutritionViewModel
import dev.neverpaid.health.features.profile.ProfileRoute
import dev.neverpaid.health.features.profile.ProfileViewModel
import dev.neverpaid.health.features.programs.ProgramsRoute
import dev.neverpaid.health.features.programs.ProgramsViewModel
import dev.neverpaid.health.features.progress.ProgressRoute
import dev.neverpaid.health.features.progress.ProgressViewModel
import dev.neverpaid.health.features.todo.TodoRoute
import dev.neverpaid.health.features.todo.TodoViewModel
import dev.neverpaid.health.features.workout.WorkoutRoute
import dev.neverpaid.health.features.workout.WorkoutViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

sealed class Screen(val route: String, val icon: ImageVector) {
    data object Workouts : Screen("workouts", Icons.Default.FitnessCenter)
    data object Todo : Screen("todo", Icons.Default.Checklist)
    data object Nutrition : Screen("nutrition", Icons.Default.Restaurant)
    data object Coach : Screen("coach", Icons.Default.AutoAwesome)
    data object Progress : Screen("progress", Icons.AutoMirrored.Filled.ShowChart)

    // Menu sub-destinations (all reachable via menuButton -> "Все разделы")
    data object Programs : Screen("programs", Icons.Default.ViewAgenda)
    data object Exercises : Screen("exercises", Icons.Default.Layers)
    data object History : Screen("history", Icons.Default.History)
    data object Body : Screen("body", Icons.Default.MonitorWeight)
    data object Profile : Screen("profile", Icons.Default.Person)
    data object ActiveWorkout : Screen("active_workout", Icons.Default.FitnessCenter)
    data object Auth : Screen("auth", Icons.Default.Lock)
}

val mobileBottomNavItems = listOf(
    Screen.Workouts,
    Screen.Todo,
    Screen.Nutrition,
    Screen.Coach,
    Screen.Progress
)

val quickTopNavPills = listOf(
    Screen.Programs,
    Screen.Exercises,
    Screen.History,
    Screen.Body
)

val allMenuDestinations = listOf(
    Screen.Workouts,
    Screen.Programs,
    Screen.Exercises,
    Screen.History,
    Screen.Progress,
    Screen.Body,
    Screen.Nutrition,
    Screen.Todo,
    Screen.Coach,
    Screen.Profile
)

private val secondarySubScreens = setOf(
    Screen.Programs,
    Screen.Exercises,
    Screen.History,
    Screen.Body,
    Screen.Profile
)

@Composable
fun NeverPaidHealthApp() {
    DudaMobileApp()
}

@Composable
fun DudaMobileApp() {
    val repository: NeverPaidRepository = koinInject()
    val scope = rememberCoroutineScope()
    val isAuthenticated by repository.isUserAuthenticated().collectAsState(initial = false)
    val preferences by repository.getUserPreferences().collectAsState(initial = UserPreferencesData())
    val activeWorkout by repository.getActiveWorkout().collectAsState(initial = null)
    val lastFinishedWorkout by repository.getLastFinishedWorkoutSummary().collectAsState(initial = null)
    val focusTimerState by repository.getFocusTimerState().collectAsState(initial = FocusTimerState())
    val isFocusAlarmRinging by repository.observeFocusAlarmRinging().collectAsState(initial = false)
    val strings = remember(preferences.languageCode) { getDudaStrings(preferences.languageCode) }

    LaunchedEffect(focusTimerState.isActive, focusTimerState.isRunning) {
        if (focusTimerState.isActive && focusTimerState.isRunning) {
            while (true) {
                repository.tickFocusTimer()
                delay(1000L)
            }
        }
    }

    var resumeEventCount by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, repository) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                repository.syncFocusTimerFromClock()
                resumeEventCount += 1
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val onToggleThemeAction: () -> Unit = {
        scope.launch {
            repository.updateProfilePreferences(
                preferences.copy(darkTheme = !preferences.darkTheme)
            )
        }
    }

    DudaRoyalTheme(darkTheme = preferences.darkTheme) {
        CompositionLocalProvider(LocalDudaStrings provides strings) {
            if (!isAuthenticated) {
                val authViewModel: AuthViewModel = koinViewModel()
                AuthRoute(
                    viewModel = authViewModel,
                    isDarkTheme = preferences.darkTheme,
                    onToggleTheme = onToggleThemeAction,
                    onNavigateToHome = {}
                )
                return@CompositionLocalProvider
            }

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Workouts) }
            val backStack = remember { mutableStateListOf<Screen>() }
            var isMenuSheetOpen by remember { mutableStateOf(false) }

            val isWorkoutActiveScreen = currentScreen == Screen.ActiveWorkout
            val isAuthScreen = currentScreen == Screen.Auth

            fun navigateTo(target: Screen) {
                if (currentScreen != target) {
                    if (backStack.lastOrNull() != currentScreen) {
                        backStack.add(currentScreen)
                        if (backStack.size > 20) {
                            backStack.removeAt(0)
                        }
                    }
                    currentScreen = target
                }
            }

            fun navigateBack() {
                if (isMenuSheetOpen) {
                    isMenuSheetOpen = false
                    return
                }
                if (backStack.isNotEmpty()) {
                    currentScreen = backStack.removeAt(backStack.lastIndex)
                } else if (currentScreen != Screen.Workouts) {
                    currentScreen = Screen.Workouts
                }
            }

            PlatformBackHandler(
                enabled = isMenuSheetOpen || backStack.isNotEmpty() || currentScreen != Screen.Workouts
            ) {
                navigateBack()
            }

            LaunchedEffect(isAuthenticated, activeWorkout?.id, resumeEventCount) {
                if (activeWorkout != null && PlatformBridge.consumeOpenActiveWorkoutPending()) {
                    navigateTo(Screen.ActiveWorkout)
                }
            }

            fun navigateByRoute(route: String) {
                val target = allMenuDestinations.find { it.route == route } ?: when (route) {
                    "active_workout" -> Screen.ActiveWorkout
                    "auth" -> Screen.Auth
                    else -> Screen.Workouts
                }
                navigateTo(target)
            }

            fun getNavLabel(screen: Screen): String = when (screen) {
                Screen.Workouts -> strings.navWorkouts
                Screen.Todo -> strings.navTodo
                Screen.Nutrition -> strings.navNutrition
                Screen.Coach -> strings.navCoach
                Screen.Progress -> strings.navProgress
                Screen.Programs -> strings.navPrograms
                Screen.Exercises -> strings.navExercises
                Screen.History -> strings.navHistory
                Screen.Body -> strings.navBody
                Screen.Profile -> strings.navProfile
                Screen.ActiveWorkout -> strings.dashboardActiveBanner
                Screen.Auth -> strings.authTitle
            }

            // Distinct page header titles so bottom nav text queries (`onFirst()`) never collide with top headers
            fun getTopBarTitle(screen: Screen): String = when (screen) {
                Screen.Workouts -> strings.pageTitleGym
                Screen.Todo -> strings.pageTitlePlan
                Screen.Nutrition -> strings.pageTitleNutrition
                Screen.Coach -> strings.pageTitleCoach
                Screen.Progress -> strings.progressTitle
                Screen.Programs -> strings.programsTitle
                Screen.Exercises -> strings.navExercises
                Screen.History -> strings.historyTitle
                Screen.Body -> strings.bodyTitle
                Screen.Profile -> strings.profileTitle
                Screen.ActiveWorkout -> strings.dashboardActiveBanner
                Screen.Auth -> strings.authTitle
            }

            if (isAuthScreen) {
                val viewModel: AuthViewModel = koinViewModel()
                AuthRoute(
                    viewModel = viewModel,
                    isDarkTheme = preferences.darkTheme,
                    onToggleTheme = onToggleThemeAction,
                    onNavigateBack = { navigateBack() },
                    onNavigateToHome = {
                        backStack.clear()
                        currentScreen = Screen.Workouts
                    }
                )
                return@CompositionLocalProvider
            }

            if (lastFinishedWorkout != null) {
                WorkoutSummaryBottomSheet(
                    workout = lastFinishedWorkout!!,
                    onDismiss = {
                        repository.dismissWorkoutSummary()
                    }
                )
            }

            if (isMenuSheetOpen) {
                val highlightedRoute = if (isWorkoutActiveScreen) Screen.Workouts.route else currentScreen.route
                GymSectionMenuSheet(
                    title = strings.menuAllSections,
                    subtitle = strings.menuAllSectionsSubtitle,
                    destinations = allMenuDestinations.map { screen ->
                        GymNavDestination(
                            route = screen.route,
                            label = getNavLabel(screen),
                            icon = screen.icon
                        )
                    },
                    currentRoute = highlightedRoute,
                    onSelectRoute = { route -> navigateByRoute(route) },
                    onDismiss = { isMenuSheetOpen = false }
                )
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = RoyalCanvas,
                topBar = {
                    if (!isWorkoutActiveScreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalCanvas)
                                .statusBarsPadding()
                        ) {
                            GymHeaderBar(
                                menuLabel = strings.menuButton,
                                title = getTopBarTitle(currentScreen),
                                showBack = currentScreen in secondarySubScreens,
                                isDarkTheme = preferences.darkTheme,
                                hasActiveWorkout = activeWorkout != null,
                                isWorkoutScreen = isWorkoutActiveScreen,
                                hasFocusOpen = focusTimerState.isOpen,
                                onBackClick = { navigateBack() },
                                onLogoClick = { navigateTo(Screen.Workouts) },
                                onHistoryClick = if (currentScreen == Screen.Workouts) {
                                    { navigateTo(Screen.History) }
                                } else null,
                                onToggleTheme = onToggleThemeAction,
                                onLiveClick = { navigateTo(Screen.ActiveWorkout) },
                                onFocusClick = { repository.setFocusModalOpen(!focusTimerState.isModalOpen) },
                                onMenuClick = { isMenuSheetOpen = true }
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!isWorkoutActiveScreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalCanvas)
                        ) {
                            if (focusTimerState.isOpen && focusTimerState.isMinimized) {
                                FloatingFocusTimerOverlay(
                                    state = focusTimerState,
                                    isAlarmRinging = isFocusAlarmRinging,
                                    onToggleRunning = {
                                        if (focusTimerState.isRunning) repository.pauseFocusTimer()
                                        else repository.resumeFocusTimer()
                                    },
                                    onReset = { repository.resetFocusPhase() },
                                    onMinimize = { min -> repository.setFocusModalOpen(!min) },
                                    onClose = { repository.discardFocusTimer() },
                                    onSetMode = { mode, phase, mins ->
                                        repository.setFocusMode(mode)
                                        when (mode) {
                                            "target_timer", "timer" -> repository.setFocusTargetMinutes(mins)
                                            "pomodoro" -> repository.setFocusPhase(phase, mins)
                                        }
                                    },
                                    onSelectAlarmPreset = { preset -> repository.previewFocusAlarm(preset) },
                                    onStopAlarm = { repository.stopFocusAlarm() },
                                    onCompleteSession = {
                                        scope.launch { repository.finishAndLogFocusSession(markCompleted = true) }
                                    }
                                )
                            }

                            if (activeWorkout != null) {
                                FloatingActiveWorkoutPill(
                                    workout = activeWorkout!!,
                                    onExpand = { navigateTo(Screen.ActiveWorkout) }
                                )
                            }

                            GymBottomNavBar(
                                items = mobileBottomNavItems.map { screen ->
                                    GymNavDestination(
                                        route = screen.route,
                                        label = getNavLabel(screen),
                                        icon = screen.icon
                                    )
                                },
                                selectedRoute = when (currentScreen) {
                                    Screen.Workouts, Screen.Programs, Screen.Exercises, Screen.ActiveWorkout -> Screen.Workouts.route
                                    Screen.Todo -> Screen.Todo.route
                                    Screen.Nutrition -> Screen.Nutrition.route
                                    Screen.Coach -> Screen.Coach.route
                                    Screen.Progress, Screen.History, Screen.Body -> Screen.Progress.route
                                    else -> ""
                                },
                                onSelectRoute = { route -> navigateByRoute(route) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                if (focusTimerState.isOpen && !focusTimerState.isMinimized) {
                    FloatingFocusTimerOverlay(
                        state = focusTimerState,
                        isAlarmRinging = isFocusAlarmRinging,
                        onToggleRunning = {
                            if (focusTimerState.isRunning) repository.pauseFocusTimer()
                            else repository.resumeFocusTimer()
                        },
                        onReset = { repository.resetFocusPhase() },
                        onMinimize = { min -> repository.setFocusModalOpen(!min) },
                        onClose = { repository.discardFocusTimer() },
                        onSetMode = { mode, phase, mins ->
                            repository.setFocusMode(mode)
                            when (mode) {
                                "target_timer", "timer" -> repository.setFocusTargetMinutes(mins)
                                "pomodoro" -> repository.setFocusPhase(phase, mins)
                            }
                        },
                        onSelectAlarmPreset = { preset -> repository.previewFocusAlarm(preset) },
                        onStopAlarm = { repository.stopFocusAlarm() },
                        onCompleteSession = {
                            scope.launch { repository.finishAndLogFocusSession(markCompleted = true) }
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        Screen.Workouts -> {
                            val viewModel: DashboardViewModel = koinViewModel()
                            DashboardRoute(
                                viewModel = viewModel,
                                onNavigateToActiveWorkout = { navigateTo(Screen.ActiveWorkout) },
                                onNavigateToScreen = { routeName -> navigateByRoute(routeName) }
                            )
                        }
                        Screen.Todo -> {
                            val viewModel: TodoViewModel = koinViewModel()
                            TodoRoute(
                                viewModel = viewModel,
                                onStartWorkout = { _ -> navigateTo(Screen.ActiveWorkout) },
                                onNavigateToProfile = { navigateTo(Screen.Profile) }
                            )
                        }
                        Screen.Nutrition -> {
                            val viewModel: NutritionViewModel = koinViewModel()
                            NutritionRoute(
                                viewModel = viewModel,
                                onNavigateToProfile = { navigateTo(Screen.Profile) }
                            )
                        }
                        Screen.Coach -> {
                            val viewModel: CoachViewModel = koinViewModel()
                            CoachRoute(
                                viewModel = viewModel,
                                onNavigateToActiveWorkout = { navigateTo(Screen.ActiveWorkout) }
                            )
                        }
                        Screen.Progress -> {
                            val viewModel: ProgressViewModel = koinViewModel()
                            ProgressRoute(
                                viewModel = viewModel,
                                onNavigateToHistory = { navigateTo(Screen.History) },
                                onNavigateToBody = { navigateTo(Screen.Body) }
                            )
                        }
                        Screen.Programs -> {
                            val viewModel: ProgramsViewModel = koinViewModel()
                            ProgramsRoute(
                                viewModel = viewModel,
                                onNavigateToActiveWorkout = { navigateTo(Screen.ActiveWorkout) }
                            )
                        }
                        Screen.Exercises -> {
                            val viewModel: ExercisesViewModel = koinViewModel()
                            ExercisesRoute(
                                viewModel = viewModel,
                                onNavigateToActiveWorkout = { navigateTo(Screen.ActiveWorkout) }
                            )
                        }
                        Screen.History -> {
                            val viewModel: HistoryViewModel = koinViewModel()
                            HistoryRoute(
                                viewModel = viewModel,
                                onNavigateToActiveWorkout = { navigateTo(Screen.ActiveWorkout) }
                            )
                        }
                        Screen.Body -> {
                            val viewModel: BodyViewModel = koinViewModel()
                            BodyRoute(viewModel = viewModel)
                        }
                        Screen.Profile -> {
                            val viewModel: ProfileViewModel = koinViewModel()
                            ProfileRoute(
                                viewModel = viewModel,
                                onNavigateToAuth = { navigateTo(Screen.Auth) }
                            )
                        }
                        Screen.ActiveWorkout -> {
                            val viewModel: WorkoutViewModel = koinViewModel()
                            WorkoutRoute(
                                viewModel = viewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }
                        Screen.Auth -> {
                            val viewModel: AuthViewModel = koinViewModel()
                            AuthRoute(
                                viewModel = viewModel,
                                isDarkTheme = preferences.darkTheme,
                                onToggleTheme = onToggleThemeAction,
                                onNavigateBack = { navigateBack() },
                                onNavigateToHome = { navigateTo(Screen.Workouts) }
                            )
                        }
                    }
                }
            }
        }
    }
}
