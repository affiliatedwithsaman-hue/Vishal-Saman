package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.data.AdmissionApplication
import com.example.data.StudentPortalRepository
import com.example.data.UiState
import com.example.data.VerifiedInstituteInfo
import com.example.ui.screens.AdmissionFormScreen
import com.example.ui.screens.AuthenticatedStudentPortalScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CoursesAndFacultyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PortalSignInGateScreen
import com.example.ui.theme.BlissAcademyTheme
import com.example.viewmodel.AdmissionFormViewModel
import com.example.viewmodel.StudentPortalViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class BlissDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    COURSES("courses", "Courses", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    ADMISSION("admission", "Admission", Icons.Filled.HowToReg, Icons.Outlined.HowToReg),
    PORTAL("portal", "Portal", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    CONTACT("contact", "Contact", Icons.Filled.Call, Icons.Outlined.Call)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlissAcademyTheme {
                BlissAcademyApp()
            }
        }
    }
}

@Composable
fun BlissAcademyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    // Silent background auto sign-in for previously authorized accounts
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    var currentDestination by rememberSaveable { mutableStateOf(BlissDestination.HOME) }
    var openingHoursText by rememberSaveable {
        mutableStateOf(VerifiedInstituteInfo.DEFAULT_OPENING_HOURS_PLACEHOLDER)
    }
    var whatsAppDigits by rememberSaveable { mutableStateOf("") }

    val admissionViewModel: AdmissionFormViewModel = viewModel()

    // Support system back gesture returning to Home from secondary tabs
    BackHandler(enabled = currentDestination != BlissDestination.HOME) {
        currentDestination = BlissDestination.HOME
    }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Only instantiate UID-scoped Firestore ViewModel when authenticated with non-blank UID
    val authenticatedUid = currentUser?.uid?.takeIf { it.isNotBlank() }

    if (authenticatedUid != null && currentUser != null) {
        key(authenticatedUid) {
            val portalViewModel: StudentPortalViewModel = viewModel(
                key = authenticatedUid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        StudentPortalViewModel(StudentPortalRepository(db), authenticatedUid)
                    }
                }
            )
            val savedAppsState by portalViewModel.applicationsState.collectAsStateWithLifecycle()

            LaunchedEffect(portalViewModel) {
                portalViewModel.events.collect { eventMsg ->
                    snackbarHostState.showSnackbar(eventMsg)
                }
            }

            BlissAppScaffold(
                currentDestination = currentDestination,
                onSelectDestination = { currentDestination = it },
                snackbarHostState = snackbarHostState,
                currentUser = currentUser,
                portalViewModel = portalViewModel,
                savedApplicationsState = savedAppsState,
                admissionViewModel = admissionViewModel,
                openingHoursText = openingHoursText,
                whatsAppDigits = whatsAppDigits,
                onUpdateOpeningHours = { openingHoursText = it },
                onUpdateWhatsAppDigits = { whatsAppDigits = it },
                onShowMessage = showMessage
            )
        }
    } else {
        BlissAppScaffold(
            currentDestination = currentDestination,
            onSelectDestination = { currentDestination = it },
            snackbarHostState = snackbarHostState,
            currentUser = null,
            portalViewModel = null,
            savedApplicationsState = null,
            admissionViewModel = admissionViewModel,
            openingHoursText = openingHoursText,
            whatsAppDigits = whatsAppDigits,
            onUpdateOpeningHours = { openingHoursText = it },
            onUpdateWhatsAppDigits = { whatsAppDigits = it },
            onShowMessage = showMessage
        )
    }
}

@Composable
private fun BlissAppScaffold(
    currentDestination: BlissDestination,
    onSelectDestination: (BlissDestination) -> Unit,
    snackbarHostState: SnackbarHostState,
    currentUser: FirebaseUser?,
    portalViewModel: StudentPortalViewModel?,
    savedApplicationsState: UiState<List<AdmissionApplication>>?,
    admissionViewModel: AdmissionFormViewModel,
    openingHoursText: String,
    whatsAppDigits: String,
    onUpdateOpeningHours: (String) -> Unit,
    onUpdateWhatsAppDigits: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        BlissDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_bar_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        BlissDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentDestination) {
                        BlissDestination.HOME -> HomeScreen(
                            configuredWhatsAppDigits = whatsAppDigits,
                            onNavigateToAdmission = { onSelectDestination(BlissDestination.ADMISSION) },
                            onNavigateToCourses = { onSelectDestination(BlissDestination.COURSES) },
                            onNavigateToPortal = { onSelectDestination(BlissDestination.PORTAL) },
                            onShowMessage = onShowMessage
                        )
                        BlissDestination.COURSES -> CoursesAndFacultyScreen(
                            onApplyForCourse = { courseTitle ->
                                admissionViewModel.preselectCourse(courseTitle)
                                onSelectDestination(BlissDestination.ADMISSION)
                            }
                        )
                        BlissDestination.ADMISSION -> AdmissionFormScreen(
                            viewModel = admissionViewModel,
                            isSignedIn = currentUser != null && portalViewModel != null,
                            savedApplicationsState = savedApplicationsState,
                            configuredWhatsAppDigits = whatsAppDigits,
                            onSubmitToCloud = { app, callback ->
                                portalViewModel?.submitApplicationToCloud(app, callback)
                            },
                            onWithdrawApplication = { id ->
                                portalViewModel?.withdrawApplication(id)
                            },
                            onNavigateToPortalSignIn = { onSelectDestination(BlissDestination.PORTAL) },
                            onShowMessage = onShowMessage
                        )
                        BlissDestination.PORTAL -> {
                            if (currentUser == null || portalViewModel == null) {
                                PortalSignInGateScreen(
                                    onAuthSuccess = {
                                        onShowMessage("Signed in to Bliss Academy Student Portal.")
                                    }
                                )
                            } else {
                                AuthenticatedStudentPortalScreen(
                                    currentUser = currentUser,
                                    viewModel = portalViewModel,
                                    onShowMessage = onShowMessage
                                )
                            }
                        }
                        BlissDestination.CONTACT -> ContactScreen(
                            openingHoursText = openingHoursText,
                            whatsAppDigits = whatsAppDigits,
                            onUpdateOpeningHours = onUpdateOpeningHours,
                            onUpdateWhatsAppDigits = onUpdateWhatsAppDigits,
                            onShowMessage = onShowMessage
                        )
                    }
                }
            }
        }
    }
}
