package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GoogleAccountInfo
import com.example.data.repository.GoogleAuthManager
import com.example.ui.QuickMartViewModel
import com.example.ui.components.GoogleLogoIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Google Official Dark Consent Screen Colors
private val GoogleDarkBg = Color(0xFF131314)
private val GoogleSurfaceDark = Color(0xFF1E1F20)
private val GooglePillDark = Color(0xFF282A2D)
private val GoogleBorderDark = Color(0xFF3C4043)
private val GoogleTextPrimary = Color(0xFFE8EAED)
private val GoogleTextSecondary = Color(0xFF9AA0A6)
private val GoogleBlueLink = Color(0xFF8AB4F8)
private val GooglePrimaryBlue = Color(0xFF1B6EF3)

/**
 * Google OAuth Consent Screen for QuickMart.
 */
@Composable
fun GoogleOAuthConsentScreen(
  viewModel: QuickMartViewModel,
  onConsentGranted: (email: String, name: String, avatarUrl: String) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  val availableAccounts = remember {
    mutableStateOf(emptyList<GoogleAccountInfo>())
  }

  var selectedAccount by remember { mutableStateOf<GoogleAccountInfo?>(null) }
  var isAccountDropdownOpen by remember { mutableStateOf(false) }
  var isAddingNewAccount by remember { mutableStateOf(false) }
  var newEmailInput by remember { mutableStateOf("") }
  var newNameInput by remember { mutableStateOf("") }

  var isAuthorizing by remember { mutableStateOf(false) }
  var authStatusMessage by remember { mutableStateOf<String?>(null) }
  var policyDialogText by remember { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(GoogleDarkBg)
      .statusBarsPadding()
      .navigationBarsPadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
    ) {
      // 1. Google Brand Header Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          GoogleLogoIcon(modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Sign in with Google",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = GoogleTextPrimary,
            fontSize = 15.sp
          )
        }

        IconButton(
          onClick = onCancel,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = GoogleTextSecondary
          )
        }
      }

      HorizontalDivider(color = GoogleBorderDark, thickness = 0.8.dp)

      // 2. Scrollable Content Body
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(scrollState)
          .padding(horizontal = 24.dp, vertical = 20.dp)
      ) {
        // App Destination Title
        Text(
          text = "Sign in to QuickMart",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Normal,
          color = GoogleTextPrimary,
          fontSize = 28.sp,
          lineHeight = 34.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Account Selector Pill
        val activeAccount = selectedAccount
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = GooglePillDark,
          border = androidx.compose.foundation.BorderStroke(1.dp, GoogleBorderDark),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { isAccountDropdownOpen = !isAccountDropdownOpen }
            .testTag("google_account_selector_pill")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              if (activeAccount != null && activeAccount.avatarUrl.isNotBlank()) {
                AsyncImage(
                  model = activeAccount.avatarUrl,
                  contentDescription = activeAccount.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.dp, GoogleBorderDark, CircleShape)
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(GoogleSurfaceDark)
                    .border(1.dp, GoogleBorderDark, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Google Account",
                    tint = GoogleTextSecondary,
                    modifier = Modifier.size(22.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = activeAccount?.displayName ?: "Choose a Google account",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = GoogleTextPrimary,
                  fontSize = 12.5.sp
                )
                Text(
                  text = activeAccount?.email ?: "Tap to sign in or add an account",
                  style = MaterialTheme.typography.bodySmall,
                  color = GoogleTextSecondary,
                  fontSize = 11.5.sp
                )
              }
            }

            Icon(
              imageVector = Icons.Default.ArrowDropDown,
              contentDescription = "Select Google Account",
              tint = GoogleTextSecondary,
              modifier = Modifier.size(24.dp)
            )
          }
        }

        // Expanded Account Dropdown List
        AnimatedVisibility(visible = isAccountDropdownOpen) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = GoogleSurfaceDark,
            border = androidx.compose.foundation.BorderStroke(1.dp, GoogleBorderDark),
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp, bottom = 12.dp)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "Choose an account",
                style = MaterialTheme.typography.labelSmall,
                color = GoogleTextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 8.dp)
              )

              availableAccounts.value.forEach { account ->
                val isCurrent = account.email == selectedAccount?.email
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isCurrent) GooglePillDark else Color.Transparent)
                    .clickable {
                      selectedAccount = account
                      isAccountDropdownOpen = false
                      authStatusMessage = null
                    }
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                      model = account.avatarUrl,
                      contentDescription = null,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = account.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = GoogleTextPrimary,
                        fontSize = 13.sp
                      )
                      Text(
                        text = account.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = GoogleTextSecondary,
                        fontSize = 11.sp
                      )
                    }
                  }
                  if (isCurrent) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = GoogleBlueLink,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }

              if (availableAccounts.value.isNotEmpty()) {
                HorizontalDivider(color = GoogleBorderDark, modifier = Modifier.padding(vertical = 8.dp))
              }

              // Sign in using device accounts or browser
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    isAuthorizing = true
                    authStatusMessage = null
                    scope.launch {
                      GoogleAuthManager.signInWithCredentialManager(
                        context = context,
                        onSuccess = { email, name, photoUrl ->
                          isAuthorizing = false
                          val verified = GoogleAccountInfo(
                            email = email,
                            displayName = name,
                            avatarUrl = photoUrl.orEmpty(),
                            isPrimary = true
                          )
                          if (availableAccounts.value.none { it.email.equals(email, ignoreCase = true) }) {
                            availableAccounts.value = availableAccounts.value + verified
                          }
                          selectedAccount = verified
                          isAccountDropdownOpen = false
                          onConsentGranted(email, name, verified.avatarUrl)
                        },
                        onError = { err ->
                          isAuthorizing = false
                          authStatusMessage = err
                          isAddingNewAccount = true
                        }
                      )
                    }
                  }
                  .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                GoogleLogoIcon(modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Choose from device Google accounts",
                  style = MaterialTheme.typography.bodyMedium,
                  color = GoogleTextPrimary,
                  fontWeight = FontWeight.Medium,
                  fontSize = 13.sp
                )
              }

              HorizontalDivider(color = GoogleBorderDark, modifier = Modifier.padding(vertical = 6.dp))

              // Add another account option
              if (!isAddingNewAccount) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isAddingNewAccount = true }
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add account",
                    tint = GoogleBlueLink,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Use another Google account",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoogleBlueLink,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                  )
                }
              } else {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                ) {
                  OutlinedTextField(
                    value = newNameInput,
                    onValueChange = { newNameInput = it },
                    label = { Text("Full Name", color = GoogleTextSecondary, fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = GoogleBlueLink,
                      unfocusedBorderColor = GoogleBorderDark,
                      focusedTextColor = GoogleTextPrimary,
                      unfocusedTextColor = GoogleTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  OutlinedTextField(
                    value = newEmailInput,
                    onValueChange = { newEmailInput = it },
                    label = { Text("Google Email", color = GoogleTextSecondary, fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = GoogleBlueLink,
                      unfocusedBorderColor = GoogleBorderDark,
                      focusedTextColor = GoogleTextPrimary,
                      unfocusedTextColor = GoogleTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Button(
                    onClick = {
                      val cleanedEmail = newEmailInput.trim()
                      if (cleanedEmail.contains("@")) {
                        val created = GoogleAccountInfo(
                          email = cleanedEmail,
                          displayName = if (newNameInput.isNotBlank()) newNameInput.trim() else cleanedEmail.substringBefore('@'),
                          avatarUrl = ""
                        )
                        availableAccounts.value = availableAccounts.value + created
                        selectedAccount = created
                        isAddingNewAccount = false
                        isAccountDropdownOpen = false
                        authStatusMessage = null
                      }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GooglePrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text("Select Account", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                  }
                }
              }
            }
          }
        }

        if (authStatusMessage != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = authStatusMessage.orEmpty(),
            style = MaterialTheme.typography.labelSmall,
            color = GoogleBlueLink,
            fontSize = 11.sp
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Permission statement header
        val permissionStatement = buildAnnotatedString {
          append("Google will allow ")
          withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = GoogleBlueLink)) {
            append("QuickMart")
          }
          append(" to access this info about you")
        }
        Text(
          text = permissionStatement,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Normal,
          color = GoogleTextPrimary,
          fontSize = 17.sp,
          lineHeight = 23.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Permission Item 1: Name and profile picture
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.Person,
              contentDescription = null,
              tint = GoogleTextSecondary,
              modifier = Modifier.size(22.dp)
            )
          }

          Spacer(modifier = Modifier.width(16.dp))

          Column {
            Text(
              text = activeAccount?.displayName ?: "Your Google profile",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = GoogleTextPrimary,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Name and profile picture",
              style = MaterialTheme.typography.bodySmall,
              color = GoogleTextSecondary,
              fontSize = 13.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Permission Item 2: Email address
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.Email,
              contentDescription = null,
              tint = GoogleTextSecondary,
              modifier = Modifier.size(22.dp)
            )
          }

          Spacer(modifier = Modifier.width(16.dp))

          Column {
            Text(
              text = activeAccount?.email ?: "Your Google email",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = GoogleTextPrimary,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Email address",
              style = MaterialTheme.typography.bodySmall,
              color = GoogleTextSecondary,
              fontSize = 13.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Legal & Privacy Policy Disclosures
        Column(
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          val privacyPolicyString = buildAnnotatedString {
            append("Review QuickMart's ")
            withStyle(SpanStyle(color = GoogleBlueLink, textDecoration = TextDecoration.Underline)) {
              append("privacy policy")
            }
            append(" and ")
            withStyle(SpanStyle(color = GoogleBlueLink, textDecoration = TextDecoration.Underline)) {
              append("Terms of Service")
            }
            append(" to understand how QuickMart will process and protect your data.")
          }
          Text(
            text = privacyPolicyString,
            style = MaterialTheme.typography.bodySmall,
            color = GoogleTextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.clickable {
              policyDialogText = "QuickMart Privacy Policy & Terms of Service:\nQuickMart uses your Google verified name and email strictly to authenticate deliveries, dispatch drones to your registered landing pad, and send automated receipt telemetry."
            }
          )

          val accountLinkString = buildAnnotatedString {
            append("To make changes at any time, go to your ")
            withStyle(SpanStyle(color = GoogleBlueLink, textDecoration = TextDecoration.Underline)) {
              append("Google Account")
            }
            append(".")
          }
          Text(
            text = accountLinkString,
            style = MaterialTheme.typography.bodySmall,
            color = GoogleTextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.clickable {
              policyDialogText = "Google Account Security:\nYou can revoke or manage QuickMart's app access at any time by visiting myaccount.google.com/permissions."
            }
          )

          val learnMoreString = buildAnnotatedString {
            append("Learn more about ")
            withStyle(SpanStyle(color = GoogleBlueLink, textDecoration = TextDecoration.Underline)) {
              append("Sign in with Google")
            }
            append(".")
          }
          Text(
            text = learnMoreString,
            style = MaterialTheme.typography.bodySmall,
            color = GoogleTextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.clickable {
              policyDialogText = "About Sign in with Google:\nSign in with Google is a fast, safe way to sign in without managing passwords, protected by Google 2-Step Verification."
            }
          )
        }

        Spacer(modifier = Modifier.height(30.dp))
      }

      HorizontalDivider(color = GoogleBorderDark, thickness = 0.8.dp)

      // 3. Bottom Action Bar with Cancel, Scroll Down Indicator, and Continue
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(GoogleDarkBg)
          .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Cancel Button
        TextButton(
          onClick = onCancel,
          modifier = Modifier.testTag("google_oauth_cancel_button")
        ) {
          Text(
            text = "Cancel",
            style = MaterialTheme.typography.labelLarge,
            color = GoogleBlueLink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
          )
        }

        // Center circular Down Arrow indicator (matching user screenshot)
        Surface(
          shape = CircleShape,
          color = GooglePrimaryBlue.copy(alpha = 0.85f),
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable {
              scope.launch {
                scrollState.animateScrollTo(scrollState.maxValue)
              }
            }
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.KeyboardArrowDown,
              contentDescription = "Scroll down",
              tint = Color.White,
              modifier = Modifier.size(24.dp)
            )
          }
        }

        // Continue Button
        Button(
          onClick = {
            val acc = selectedAccount
            if (acc != null) {
              isAuthorizing = true
              scope.launch {
                delay(350)
                isAuthorizing = false
                onConsentGranted(
                  acc.email,
                  acc.displayName,
                  acc.avatarUrl
                )
              }
            } else {
              isAuthorizing = true
              authStatusMessage = null
              scope.launch {
                GoogleAuthManager.signInWithCredentialManager(
                  context = context,
                  onSuccess = { email, name, photoUrl ->
                    isAuthorizing = false
                    onConsentGranted(email, name, photoUrl.orEmpty())
                  },
                  onError = { err ->
                    isAuthorizing = false
                    authStatusMessage = err
                    isAccountDropdownOpen = true
                    isAddingNewAccount = true
                  }
                )
              }
            }
          },
          enabled = !isAuthorizing,
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = GooglePrimaryBlue,
            disabledContainerColor = GooglePrimaryBlue.copy(alpha = 0.5f)
          ),
          modifier = Modifier
            .height(40.dp)
            .testTag("google_oauth_continue_button")
        ) {
          if (isAuthorizing) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Signing in...", color = Color.White, fontSize = 13.sp)
          } else {
            Text(
              text = "Continue",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              fontSize = 14.sp
            )
          }
        }
      }
    }

    // Policy info pop-up dialog
    if (policyDialogText != null) {
      androidx.compose.ui.window.Dialog(
        onDismissRequest = { policyDialogText = null }
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = GoogleSurfaceDark,
          border = androidx.compose.foundation.BorderStroke(1.dp, GoogleBorderDark),
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Google Identity Info",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = GoogleTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = policyDialogText.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = GoogleTextSecondary,
              lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = { policyDialogText = null },
              colors = ButtonDefaults.buttonColors(containerColor = GooglePrimaryBlue),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.align(Alignment.End)
            ) {
              Text("Got it", color = Color.White)
            }
          }
        }
      }
    }
  }
}
