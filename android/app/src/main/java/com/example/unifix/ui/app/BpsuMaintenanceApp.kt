package com.example.unifix.ui.app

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
    var previewRole by rememberSaveable { mutableStateOf<UserRole?>(null) }
    var isSigningIn by rememberSaveable { mutableStateOf(false) }
    var signInError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background,
        ) {
            val dashboardRole = session?.user?.role ?: previewRole

            if (dashboardRole == null) {
                LoginShell(
                    isSigningIn = isSigningIn,
                    signInError = signInError,
                    onLogin = { login, password ->
                        isSigningIn = true
                        signInError = null

                        coroutineScope.launch {
                            val result = authApiClient.login(LoginRequest(login = login, password = password))

                            result
                                .onSuccess {
                                    session = it
                                    previewRole = null
                                }
                                .onFailure {
                                    signInError = it.message ?: "Unable to sign in."
                                }

                            isSigningIn = false
                        }
                    },
                    onPreviewRole = { previewRole = it },
                )
            } else {
                var currentScreen by rememberSaveable(dashboardRole) { mutableStateOf(roleHomeScreen(dashboardRole)) }

                DashboardShell(
                    role = dashboardRole,
                    currentScreen = currentScreen,
                    session = session,
                    maintenanceRequestApiClient = maintenanceRequestApiClient,
                    onNavigate = { currentScreen = it },
                    onBack = { parentScreen(currentScreen)?.let { currentScreen = it } },
                    onSignOut = {
                        session = null
                        previewRole = null
                        signInError = null
                    },
                )
            }
        }
    }
}

@Composable
private fun LoginShell(
    isSigningIn: Boolean,
    signInError: String?,
    onLogin: (String, String) -> Unit,
    onPreviewRole: (UserRole) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        AppHeader()
        LoginCard(
            isSigningIn = isSigningIn,
            signInError = signInError,
            onLogin = onLogin,
            onPreviewRole = onPreviewRole,
        )
        ApiEndpointNote()
    }
}

@Composable
private fun AppHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.bpsu_logo),
            contentDescription = "Bataan Peninsula State University seal",
            modifier = Modifier.size(72.dp),
            contentScale = ContentScale.Fit,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "BPSU Main Campus",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Maintenance Reporting System",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Android MVP for authorized maintenance requests",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LoginCard(
    isSigningIn: Boolean,
    signInError: String?,
    onLogin: (String, String) -> Unit,
    onPreviewRole: (UserRole) -> Unit,
) {
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val canSignIn = login.isNotBlank() && password.isNotBlank() && !isSigningIn

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Sign in",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Use your registered username, employee ID, or BPSU email.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = login,
                onValueChange = { login = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Username / Employee ID / Email") },
                singleLine = true,
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
            if (signInError != null) {
                Text(
                    text = signInError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(
                onClick = { onLogin(login.trim(), password) },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSignIn,
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(if (isSigningIn) "Signing in..." else "Sign in")
            }
            RolePreviewActions(onPreviewRole = onPreviewRole)
        }
    }
}

@Composable
private fun RolePreviewActions(onPreviewRole: (UserRole) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Preview role dashboards",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RolePreviewButton(roleDashboardTitle(UserRole.PIC), UserRole.PIC, onPreviewRole, Modifier.fillMaxWidth())
        RolePreviewButton(roleDashboardTitle(UserRole.GESU), UserRole.GESU, onPreviewRole, Modifier.fillMaxWidth())
        RolePreviewButton(roleDashboardTitle(UserRole.PERSONNEL), UserRole.PERSONNEL, onPreviewRole, Modifier.fillMaxWidth())
        RolePreviewButton(roleDashboardTitle(UserRole.ADMIN), UserRole.ADMIN, onPreviewRole, Modifier.fillMaxWidth())
    }
}

@Composable
private fun RolePreviewButton(
    label: String,
    role: UserRole,
    onPreviewRole: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = { onPreviewRole(role) },
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ApiEndpointNote() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "API endpoint",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = DefaultApiBaseUrl,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DashboardShell(
    role: UserRole,
    currentScreen: AppScreen,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onNavigate: (AppScreen) -> Unit,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        AppHeader()
        RoleScreenHeader(
            role = role,
            screen = currentScreen,
            session = session,
            onBack = onBack,
            onSignOut = onSignOut,
        )
        RoleScreenContent(
            role = role,
            screen = currentScreen,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onNavigate = onNavigate,
        )
    }
}

@Composable
private fun RoleScreenHeader(
    role: UserRole,
    screen: AppScreen,
    session: AuthSession?,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = screenTitle(screen),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = roleDashboardTitle(role),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (parentScreen(screen) != null) {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            }
            Text(
                text = roleDashboardSubtitle(role),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (session != null) {
                Text(
                    text = "Signed in as ${session.user.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Sign out")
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
) {
    when (screen) {
        AppScreen.RequesterHome,
        AppScreen.CoordinatorHome,
        AppScreen.TechnicianHome,
        AppScreen.AdminHome -> RoleHomeActions(role = role, onNavigate = onNavigate)
        AppScreen.RequesterNewRequest,
        AppScreen.RequesterRequests,
        AppScreen.RequesterRequestDetail,
        AppScreen.RequesterFeedback -> PicRequestPanel(
            screen = screen,
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
            onNavigate = onNavigate,
        )
        AppScreen.CoordinatorQueue -> GesuQueuePanel(
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
        )
        AppScreen.CoordinatorReports,
        AppScreen.AdminReports -> ReportsPanel(
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
        )
        AppScreen.TechnicianTasks -> PersonnelTasksPanel(
            session = session,
            maintenanceRequestApiClient = maintenanceRequestApiClient,
        )
    }
}

@Composable
private fun RoleHomeActions(role: UserRole, onNavigate: (AppScreen) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            roleActions(role).forEach { action ->
                Button(
                    onClick = { onNavigate(action.screen) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(action.label)
                }
            }
        }
    }
}

private data class RoleAction(val label: String, val screen: AppScreen)

private fun roleActions(role: UserRole): List<RoleAction> {
    return when (role) {
        UserRole.PIC -> listOf(
            RoleAction("New Request", AppScreen.RequesterNewRequest),
            RoleAction("My Requests", AppScreen.RequesterRequests),
            RoleAction("Feedback / Confirm Completion", AppScreen.RequesterFeedback),
        )
        UserRole.GESU -> listOf(
            RoleAction("Request Queue", AppScreen.CoordinatorQueue),
            RoleAction("Reports", AppScreen.CoordinatorReports),
        )
        UserRole.PERSONNEL -> listOf(
            RoleAction("Assigned Tasks", AppScreen.TechnicianTasks),
        )
        UserRole.ADMIN -> listOf(
            RoleAction("Reports", AppScreen.AdminReports),
        )
    }
}

private fun screenTitle(screen: AppScreen): String {
    return when (screen) {
        AppScreen.RequesterHome -> "Requester Home"
        AppScreen.RequesterNewRequest -> "New Request"
        AppScreen.RequesterRequests -> "My Requests"
        AppScreen.RequesterRequestDetail -> "Request Detail"
        AppScreen.RequesterFeedback -> "Feedback"
        AppScreen.CoordinatorHome -> "Coordinator Home"
        AppScreen.CoordinatorQueue -> "Request Queue"
        AppScreen.CoordinatorReports -> "Reports"
        AppScreen.TechnicianHome -> "Technician Home"
        AppScreen.TechnicianTasks -> "Assigned Tasks"
        AppScreen.AdminHome -> "Admin Home"
        AppScreen.AdminReports -> "Reports"
    }
}

@Preview(showBackground = true)
@Composable
private fun BpsuMaintenanceAppPreview() {
    UnifixTheme {
        BpsuMaintenanceApp()
    }
}
