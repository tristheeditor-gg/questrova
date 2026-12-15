package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.curriculum.CurriculumData
import com.example.curriculum.CourseData
import com.example.curriculum.PythonTopic
import com.example.data.PyQuestRepository
import com.example.data.LearningProgressStore
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.ChallengeWorkspaceScreen
import com.example.ui.screens.ChallengesListScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.BeginnerProjectsScreen
import com.example.ui.screens.BeginnerAssessmentScreen
import com.example.ui.screens.PythonReferenceScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.QuizSessionScreen
import com.example.ui.screens.QuizzesHubScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object Routes {
    const val HOME = "home"
    const val COURSE = "course"
    const val PROJECTS = "beginner_projects"
    const val ASSESSMENT = "beginner_assessment"
    const val INTERMEDIATE_ASSESSMENT = "intermediate_assessment"
    const val REFERENCE = "python_reference"
    const val LESSON = "lesson/{lessonId}"
    const val CHALLENGES = "challenges"
    const val QUIZZES = "quizzes"
    const val PLAYGROUND = "playground"
    const val CHALLENGE_DETAIL = "challenge/{challengeId}"
    const val QUIZ_SESSION = "quiz/{topicId}"

    fun challengeDetail(id: String) = "challenge/$id"
    fun lesson(id: String) = "lesson/$id"
    fun quizSession(topicId: String) = "quiz/$topicId"
}

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
)

private val topLevelTabs = listOf(
    TopLevelTab(Routes.HOME, R.string.nav_home, Icons.Rounded.Home, "tab_home"),
    TopLevelTab(Routes.COURSE, R.string.nav_course, Icons.Rounded.MenuBook, "tab_course"),
    TopLevelTab(Routes.CHALLENGES, R.string.nav_challenges, Icons.Rounded.Code, "tab_challenges"),
    TopLevelTab(Routes.QUIZZES, R.string.nav_quizzes, Icons.Rounded.Quiz, "tab_quizzes"),
    TopLevelTab(Routes.PLAYGROUND, R.string.nav_playground, Icons.Rounded.Terminal, "tab_playground"),
)

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Python Learner"
        val email = user.email.orEmpty()
        key(uid) {
            PyQuestMainShell(
                currentUserId = uid,
                displayName = displayName,
                email = email,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PyQuestMainShell(
    currentUserId: String,
    displayName: String,
    email: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val learningProgress = remember(context, currentUserId) { LearningProgressStore(context, currentUserId) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PyQuestViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                PyQuestViewModel(
                    repository = PyQuestRepository(db),
                    currentUserId = currentUserId,
                    displayName = displayName,
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val playgroundState by viewModel.playgroundState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var selectedTopicFilter by remember { mutableStateOf<PythonTopic?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val isTopLevel = currentRoute in topLevelTabs.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && isTopLevel) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    topLevelTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            colors = NavigationRailItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primary, selectedIconColor = MaterialTheme.colorScheme.onPrimary, selectedTextColor = MaterialTheme.colorScheme.primary),
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (isTopLevel) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = when (currentRoute) {
                                        Routes.COURSE -> stringResource(R.string.nav_course)
                                        Routes.CHALLENGES -> stringResource(R.string.nav_challenges)
                                        Routes.QUIZZES -> stringResource(R.string.nav_quizzes)
                                        Routes.PLAYGROUND -> stringResource(R.string.nav_playground)
                                        else -> stringResource(R.string.app_name)
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { showAccountDialog = true },
                                    modifier = Modifier.testTag("account_menu_button"),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountCircle,
                                                contentDescription = "Account",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && isTopLevel) {
                        NavigationBar {
                            topLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primary, selectedIconColor = MaterialTheme.colorScheme.onPrimary, selectedTextColor = MaterialTheme.colorScheme.primary),
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    val data = when (val st = dashboardState) {
                        is UiState.Success -> st.data
                        is UiState.Error -> DashboardData(null, emptyMap(), emptyMap(), emptyList())
                        is UiState.Loading -> null
                    }

                    // Keep navigation and local lessons available while cloud data loads.
                    run {
                        val safeData = data ?: DashboardData(null, emptyMap(), emptyMap(), emptyList())
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(Routes.COURSE) {
                                CourseScreen(onOpenLesson = { navController.navigate(Routes.lesson(it)) }, progressStore = learningProgress, onOpenProjects = { navController.navigate(Routes.PROJECTS) }, onOpenAssessment = { navController.navigate(Routes.ASSESSMENT) }, onOpenIntermediateAssessment = { navController.navigate(Routes.INTERMEDIATE_ASSESSMENT) }, onOpenReference = { navController.navigate(Routes.REFERENCE) })
                            }
                            composable(
                                route = Routes.LESSON,
                                arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                            ) { entry ->
                                val id = entry.arguments?.getString("lessonId").orEmpty()
                                LessonScreen(
                                    lesson = CourseData.lessonById(id),
                                    progressStore = learningProgress,
                                    onNavigateLesson = { targetId ->
                                        navController.navigate(Routes.lesson(targetId)) {
                                            popUpTo(Routes.LESSON) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    onOpenPlayground = { code, title ->
                                        viewModel.openInPlayground(code, title)
                                        navigateToTab(Routes.PLAYGROUND)
                                    },
                                )
                            }
                            composable(Routes.PROJECTS) {
                                BeginnerProjectsScreen(store = learningProgress, onBack = { navController.popBackStack() })
                            }
                            composable(Routes.ASSESSMENT) {
                                BeginnerAssessmentScreen(store = learningProgress, onBack = { navController.popBackStack() }, onReview = { navController.navigate(Routes.lesson(it)) })
                            }
                            composable(Routes.INTERMEDIATE_ASSESSMENT) {
                                BeginnerAssessmentScreen(store = learningProgress, onBack = { navController.popBackStack() }, onReview = { navController.navigate(Routes.lesson(it)) }, intermediate = true)
                            }
                            composable(Routes.REFERENCE) {
                                PythonReferenceScreen(onBack = { navController.popBackStack() }, onReview = { navController.navigate(Routes.lesson(it)) })
                            }
                            composable(Routes.HOME) {
                                if (data == null) {
                                    DashboardLoading()
                                } else HomeScreen(
                                    dashboard = safeData,
                                    displayName = displayName,
                                    onOpenChallenge = { ch ->
                                        navController.navigate(Routes.challengeDetail(ch.id))
                                    },
                                    onOpenTopicChallenges = { topic ->
                                        selectedTopicFilter = topic
                                        navigateToTab(Routes.CHALLENGES)
                                    },
                                    onStartQuiz = { topic ->
                                        navController.navigate(Routes.quizSession(topic.id))
                                    },
                                    onOpenPlayground = {
                                        navigateToTab(Routes.PLAYGROUND)
                                    },
                                )
                            }

                            composable(Routes.CHALLENGES) {
                                if (data == null) {
                                    DashboardLoading()
                                } else {
                                ChallengesListScreen(
                                    selectedTopicFilter = selectedTopicFilter,
                                    onSelectTopicFilter = { selectedTopicFilter = it },
                                    progressMap = safeData.challengeProgress,
                                    onSelectChallenge = { ch ->
                                        navController.navigate(Routes.challengeDetail(ch.id))
                                    },
                                )
                                }
                            }

                            composable(Routes.QUIZZES) {
                                if (data == null) {
                                    DashboardLoading()
                                } else {
                                QuizzesHubScreen(
                                    quizResults = safeData.quizResults,
                                    onStartQuiz = { topic ->
                                        navController.navigate(Routes.quizSession(topic.id))
                                    },
                                )
                                }
                            }

                            composable(Routes.PLAYGROUND) {
                                PlaygroundScreen(
                                    state = playgroundState,
                                    savedSnippets = safeData.snippets,
                                    onCodeChange = viewModel::updatePlaygroundCode,
                                    onStdinChange = viewModel::updatePlaygroundStdin,
                                    onToggleLiveRun = viewModel::toggleLiveRun,
                                    onRunNow = viewModel::runPlaygroundNow,
                                    onClearOutput = viewModel::clearPlaygroundOutput,
                                    onLoadTemplate = viewModel::loadTemplate,
                                    onLoadSnippet = viewModel::loadSavedSnippet,
                                    onNewSnippet = viewModel::newBlankSnippet,
                                    onSaveSnippet = viewModel::saveCurrentSnippet,
                                    onDeleteSnippet = viewModel::deleteSnippet,
                                )
                            }

                            composable(
                                route = Routes.CHALLENGE_DETAIL,
                                arguments = listOf(navArgument("challengeId") { type = NavType.StringType }),
                            ) { entry ->
                                if (data == null) {
                                    DashboardLoading()
                                } else {
                                val id = entry.arguments?.getString("challengeId").orEmpty()
                                val challenge = CurriculumData.challengeById(id) ?: CurriculumData.challenges.first()
                                ChallengeWorkspaceScreen(
                                    challenge = challenge,
                                    savedProgress = safeData.challengeProgress[challenge.id],
                                    onBack = { navController.popBackStack() },
                                    onRunPreview = viewModel::runChallengePreview,
                                    onVerifyAndSave = viewModel::verifyAndSaveChallenge,
                                    onOpenInPlayground = { code, title ->
                                        viewModel.openInPlayground(code, title)
                                        navController.popBackStack()
                                        navigateToTab(Routes.PLAYGROUND)
                                    },
                                )
                                }
                            }

                            composable(
                                route = Routes.QUIZ_SESSION,
                                arguments = listOf(navArgument("topicId") { type = NavType.StringType }),
                            ) { entry ->
                                if (data == null) {
                                    DashboardLoading()
                                } else {
                                val topicId = entry.arguments?.getString("topicId").orEmpty()
                                val topic = CurriculumData.topics.firstOrNull { it.id == topicId }
                                    ?: CurriculumData.topics.first()
                                QuizSessionScreen(
                                    topic = topic,
                                    onBack = { navController.popBackStack() },
                                    onSaveQuizResult = viewModel::saveQuizScore,
                                )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccountDialog) {
        val xp = (dashboardState as? UiState.Success)?.data?.profile?.xp ?: 0L
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text(displayName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (email.isNotBlank()) {
                        Text(email, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Total XP: $xp", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccountDialog = false
                        signOutUser(credentialManager, scope)
                    },
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Text(stringResource(R.string.sign_out), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun DashboardLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
