package com.example.unifix.ui.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unifix.R
import com.example.unifix.data.auth.AuthApiClient
import com.example.unifix.data.auth.AuthSession
import com.example.unifix.data.auth.HttpAuthApiClient
import com.example.unifix.data.auth.LoginRequest
import com.example.unifix.data.request.HttpMaintenanceRequestApiClient
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.ui.theme.UnifixTheme
import kotlinx.coroutines.launch

@Composable
fun BpsuMaintenanceApp(
    modifier: Modifier = Modifier,
    authApiClient: AuthApiClient = HttpAuthApiClient(),
    maintenanceRequestApiClient: MaintenanceRequestApiClient = HttpMaintenanceRequestApiClient(),
) {
    val coroutineScope = rememberCoroutineScope()
    var session by remember { mutableStateOf<AuthSession?>(null) }
    var isSigningIn by rememberSaveable { mutableStateOf(false) }
    var signInError by rememberSaveable { mutableStateOf<String?>(null) }

    val dashboardRole = session?.user?.role

    if (dashboardRole == null) {
        LoginScreen(
            isSigningIn = isSigningIn,
            signInError = signInError,
            onLogin = { login, password ->
                isSigningIn = true
                signInError = null
                coroutineScope.launch {
                    authApiClient.login(LoginRequest(login = login, password = password))
                        .onSuccess {
                            session = it
                        }
                        .onFailure {
                            signInError = it.message ?: "Unable to sign in."
                        }
                    isSigningIn = false
                }
            },
            modifier = modifier,
        )
    } else {
        DashboardScreen(
            role = dashboardRole,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onSignOut = {
                session = null
                signInError = null
            },
            modifier = modifier,
        )
    }
}

// ─── Login Screen ────────────────────────────────────────────────────────────

@Composable
private fun LoginScreen(
    isSigningIn: Boolean,
    signInError: String?,
    onLogin: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Spacer(Modifier.height(48.dp))
                LoginHeader()
                Spacer(Modifier.height(32.dp))
                LoginForm(
                    isSigningIn = isSigningIn,
                    signInError = signInError,
                    onLogin = onLogin,
                )
                Spacer(Modifier.height(32.dp))
                LoginFooter()
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

@Composable
private fun LoginHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Logo with subtle container
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.size(100.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.bpsu_logo),
                    contentDescription = "Bataan Peninsula State University seal",
                    modifier = Modifier.size(72.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "BPSU Main Campus",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Text(
            text = "Maintenance\nReporting System",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp,
        )
    }
}

@Composable
private fun LoginForm(
    isSigningIn: Boolean,
    signInError: String?,
    onLogin: (String, String) -> Unit,
) {
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val canSignIn = login.isNotBlank() && password.isNotBlank() && !isSigningIn

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Sign in to your account",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = login,
                onValueChange = { login = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Username, Employee ID, or Email") },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = MaterialTheme.shapes.medium,
            )
            AnimatedVisibility(visible = signInError != null) {
                if (signInError != null) {
                    InfoBanner(message = signInError, type = BannerType.Error)
                }
            }
            Button(
                onClick = { onLogin(login.trim(), password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = canSignIn,
                shape = MaterialTheme.shapes.medium,
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (isSigningIn) "Signing in…" else "Sign in",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun LoginFooter() {
    Text(
        text = "General Services Unit • BPSU Main Campus",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

// ─── Dashboard Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(
    role: UserRole,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentScreen by rememberSaveable(role) { mutableStateOf(roleHomeScreen(role)) }
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }
    val navItems = bottomNavItems(role)
    val showBottomNav = navItems.size > 1

    // Sign-out confirmation dialog
    if (showSignOutDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                ) {
                    Text("Sign out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = screenTitle(currentScreen),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (parentScreen(currentScreen) != null) {
                        IconButton(onClick = { parentScreen(currentScreen)?.let { currentScreen = it } }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.bpsu_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(32.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            if (showBottomNav) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    navItems.forEach { item ->
                        val isSelected = currentScreen == item.screen ||
                            (parentScreen(currentScreen) == item.screen && item.isHome)
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = item.screen },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (role == UserRole.PIC && currentScreen == AppScreen.RequesterHome) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = { currentScreen = AppScreen.RequesterNewRequest },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New Request")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Welcome card on home screens
            if (isHomeScreen(currentScreen)) {
                WelcomeCard(
                    role = role,
                    session = session,
                    onSignOutClick = { showSignOutDialog = true },
                )
            }

            RoleScreenContent(
                role = role,
                screen = currentScreen,
                session = session,
                maintenanceRequestApiClient = maintenanceRequestApiClient,
                onNavigate = { currentScreen = it },
                onSignOutClick = { showSignOutDialog = true },
            )
        }
    }
}

@Composable
private fun WelcomeCard(role: UserRole, session: AuthSession?, onSignOutClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = session?.user?.name ?: "Preview Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = roleDashboardTitle(role),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onSignOutClick) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("Sign out", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun RoleScreenContent(
    role: UserRole,
    screen: AppScreen,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onNavigate: (AppScreen) -> Unit,
    onSignOutClick: () -> Unit = {},
) {
    when (screen) {
        AppScreen.RequesterHome,
        AppScreen.RequesterNewRequest,
        AppScreen.RequesterRequestDetail -> RequesterRequestPanel(
            screen = screen,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onNavigate = { currentScreen -> onNavigate(currentScreen) },
        )
        AppScreen.RequesterAccount -> RequesterAccountScreen(
            session = session,
            onSignOutClick = onSignOutClick,
        )
        AppScreen.CoordinatorHome -> CoordinatorHomeContent(onNavigate = onNavigate)
        AppScreen.CoordinatorQueue,
        AppScreen.CoordinatorRequestDetail,
        AppScreen.CoordinatorSchedule -> CoordinatorQueueFlow(
            screen = screen,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onNavigate = onNavigate,
        )
        AppScreen.CoordinatorReports,
        AppScreen.AdminReports -> ReportsPanel(
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
        )
        AppScreen.TechnicianHome -> TechnicianHomeContent(onNavigate = onNavigate)
        AppScreen.TechnicianTasks,
        AppScreen.TechnicianTaskDetail -> TechnicianTaskFlow(
            screen = screen,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onNavigate = onNavigate,
        )
        AppScreen.AdminHome -> AdminHomeContent(onNavigate = onNavigate)
    }
}

// ─── Role Home Content ───────────────────────────────────────────────────────

@Composable
private fun CoordinatorHomeContent(onNavigate: (AppScreen) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeActionCard(
            icon = Icons.AutoMirrored.Filled.Assignment,
            title = "Request Queue",
            subtitle = "Review, assess, and schedule maintenance requests",
            onClick = { onNavigate(AppScreen.CoordinatorQueue) },
        )
        HomeActionCard(
            icon = Icons.Filled.Assessment,
            title = "Reports",
            subtitle = "Filter and review maintenance request history",
            onClick = { onNavigate(AppScreen.CoordinatorReports) },
        )
    }
}

@Composable
private fun TechnicianHomeContent(onNavigate: (AppScreen) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeActionCard(
            icon = Icons.Filled.Build,
            title = "Assigned Tasks",
            subtitle = "View tasks assigned to you and record work updates",
            onClick = { onNavigate(AppScreen.TechnicianTasks) },
        )
    }
}

@Composable
private fun AdminHomeContent(onNavigate: (AppScreen) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeActionCard(
            icon = Icons.Filled.Assessment,
            title = "Reports",
            subtitle = "Review system-wide maintenance reports and analytics",
            onClick = { onNavigate(AppScreen.AdminReports) },
        )
    }
}

@Composable
internal fun HomeActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ─── Bottom Navigation ───────────────────────────────────────────────────────

private data class BottomNavItem(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val isHome: Boolean = false,
)

private fun bottomNavItems(role: UserRole): List<BottomNavItem> {
    return when (role) {
        UserRole.PIC -> listOf(
            BottomNavItem(AppScreen.RequesterHome, "Requests", Icons.Outlined.Home, Icons.Filled.Home, isHome = true),
            BottomNavItem(AppScreen.RequesterAccount, "Account", Icons.Outlined.Person, Icons.Filled.Person),
        )
        UserRole.GESU -> listOf(
            BottomNavItem(AppScreen.CoordinatorHome, "Home", Icons.Outlined.Home, Icons.Filled.Home, isHome = true),
            BottomNavItem(AppScreen.CoordinatorQueue, "Queue", Icons.AutoMirrored.Outlined.Assignment, Icons.AutoMirrored.Filled.Assignment),
            BottomNavItem(AppScreen.CoordinatorReports, "Reports", Icons.Outlined.Assessment, Icons.Filled.Assessment),
        )
        UserRole.PERSONNEL -> listOf(
            BottomNavItem(AppScreen.TechnicianHome, "Home", Icons.Outlined.Home, Icons.Filled.Home, isHome = true),
            BottomNavItem(AppScreen.TechnicianTasks, "Tasks", Icons.Outlined.Build, Icons.Filled.Build),
        )
        UserRole.ADMIN -> listOf(
            BottomNavItem(AppScreen.AdminHome, "Home", Icons.Outlined.Home, Icons.Filled.Home, isHome = true),
            BottomNavItem(AppScreen.AdminReports, "Reports", Icons.Outlined.Assessment, Icons.Filled.Assessment),
        )
    }
}

private fun isHomeScreen(screen: AppScreen): Boolean {
    return screen in listOf(
        AppScreen.RequesterHome,
        AppScreen.CoordinatorHome,
        AppScreen.TechnicianHome,
        AppScreen.AdminHome,
    )
}

private fun screenTitle(screen: AppScreen): String {
    return when (screen) {
        AppScreen.RequesterHome -> "My Requests"
        AppScreen.RequesterNewRequest -> "New Request"
        AppScreen.RequesterRequestDetail -> "Request Detail"
        AppScreen.RequesterAccount -> "Account"
        AppScreen.CoordinatorHome -> "Home"
        AppScreen.CoordinatorQueue -> "Request Queue"
        AppScreen.CoordinatorRequestDetail -> "Request Detail"
        AppScreen.CoordinatorSchedule -> "Schedule & Assign"
        AppScreen.CoordinatorReports -> "Reports"
        AppScreen.TechnicianHome -> "Home"
        AppScreen.TechnicianTasks -> "My Tasks"
        AppScreen.TechnicianTaskDetail -> "Task Detail"
        AppScreen.AdminHome -> "Home"
        AppScreen.AdminReports -> "Reports"
    }
}

@Composable
private fun RequesterAccountScreen(
    session: AuthSession?,
    onSignOutClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Profile card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = session?.user?.name ?: "Preview User",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Requester",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (session?.user != null) {
                    DetailField(label = "Employee ID", value = session.user.employeeId.orEmpty())
                    DetailField(label = "Email", value = session.user.email)
                    DetailField(label = "Office", value = session.user.office.orEmpty())
                }
            }
        }

        // Sign out button
        Button(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Sign out", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BpsuMaintenanceAppPreview() {
    UnifixTheme {
        BpsuMaintenanceApp()
    }
}
