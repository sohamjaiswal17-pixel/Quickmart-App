package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Google
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.QuickMartViewModel
import com.example.ui.components.ThemeSwitch
import com.example.ui.theme.PureWhite
import com.example.data.repository.GoogleAuthManager
import kotlinx.coroutines.launch

/**
 * Full‑screen login UI.
 *
 * * Scrollable – works on phones, tablets and landscape.
 * * Uses Jetpack Credential Manager via `GoogleAuthManager`.
 * * Shows a loading spinner while authenticating.
 * * Displays error messages in a simple `Text` view.
 */
@Composable
fun LoginScreen(
    viewModel: QuickMartViewModel,
    onProceedToCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    // System UI adjustments
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // UI state
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Theme switch
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    // -------------------------------------------------------------------------
    // Layout
    // -------------------------------------------------------------------------
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color.Black else Color.White)
            .imePadding()               // move content above the keyboard
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)     // <-- scrollable
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // -----------------------------------------------------------------
            // Header – app logo & theme switch
            // -----------------------------------------------------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // QuickMart logo (replace with your own asset)
                Icon(
                    painter = painterResource(id = R.drawable.ic_drone),
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(48.dp)
                )
                ThemeSwitch(
                    isDarkMode = isDarkMode,
                    onToggle = { viewModel.toggleDarkMode() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // -----------------------------------------------------------------
            // Title & subtitle
            // -----------------------------------------------------------------
            Text(
                text = "Welcome to QuickMart",
                style = MaterialTheme.typography.headlineMedium,
                color = if (isDarkMode) Color.White else Color.Black
            )
            Text(
                text = "Sign in to place orders and track deliveries",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkMode) Color.Gray else Color.DarkGray,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // -----------------------------------------------------------------
            // Google Sign‑In button (primary action)
            // -----------------------------------------------------------------
            Button(
                onClick = {
                    isGoogleSigningIn = true
                    errorMessage = null
                    scope.launch {
                        GoogleAuthManager.signInWithCredentialManager(
                            context = context,
                            onSuccess = { email, name, photoUrl ->
                                // You can forward these details to your ViewModel if needed
                                viewModel.updateUser(email, name, photoUrl)
                                isGoogleSigningIn = false
                                onProceedToCatalog()
                            },
                            onError = { err ->
                                isGoogleSigningIn = false
                                errorMessage = err
                            }
                        )
                    }
                },
                enabled = !isGoogleSigningIn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4285F4), // Google blue
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Google,
                    contentDescription = "Google",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(text = "Sign in with Google")
            }

            // -----------------------------------------------------------------
            // Loading indicator
            // -----------------------------------------------------------------
            AnimatedVisibility(
                visible = isGoogleSigningIn,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // -----------------------------------------------------------------
            // Error message (if any)
            // -----------------------------------------------------------------
            errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = msg,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // -----------------------------------------------------------------
            // Optional manual sign‑in fields (email / phone) – kept from original UI
            // -----------------------------------------------------------------
            Spacer(modifier = Modifier.height(32.dp))

            var emailInput by remember { mutableStateOf("") }
            var phoneInput by remember { mutableStateOf("") }

            OutlinedTextField(
                value = emailInput,
                onValueChange = { emailInput = it },
                label = { Text("Email") },
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("Phone") },
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Phone
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    // You could add a fallback email/phone login flow here.
                },
                enabled = !isGoogleSigningIn,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue with Email / Phone")
            }
        }
    }
}
