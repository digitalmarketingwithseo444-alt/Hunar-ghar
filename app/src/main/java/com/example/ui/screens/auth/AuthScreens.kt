package com.example.ui.screens.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.PakistanCities
import com.example.data.model.UserRole
import com.example.ui.components.HunarGharLogoMark
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftRoseError
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.util.FormatUtils
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class PendingRegistrationDraft(
  val firstName: String,
  val lastName: String,
  val phone: String,
  val city: String,
  val role: UserRole,
)

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope,
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (_: Exception) {
    onUnauthenticated()
    return
  }
  val googleIdOption = GetGoogleIdOption.Builder()
    .setFilterByAuthorizedAccounts(true)
    .setServerClientId(clientId)
    .setAutoSelectEnabled(true)
    .build()
  val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
  scope.launch {
    try {
      val cred = credentialManager.getCredential(context, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (_: Exception) {
      onUnauthenticated()
    }
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit = {},
) {
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (_: Exception) {
    onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
    return
  }
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
  scope.launch {
    try {
      val activityContext = context as? Activity ?: context
      val cred = credentialManager.getCredential(activityContext, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type received.")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
    }
  }
}

fun signOutUser(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {},
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w("Auth", "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}

@Composable
fun AuthScreen(
  rememberMe: Boolean,
  onRememberMeChanged: (Boolean) -> Unit,
  onSaveDraft: (PendingRegistrationDraft) -> Unit,
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Sign Up
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showRecoveryDialog by remember { mutableStateOf(false) }
  var showTermsDialog by remember { mutableStateOf(false) }

  // Sign Up registration fields
  var firstName by remember { mutableStateOf("") }
  var lastName by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("+92") }
  var selectedCity by remember { mutableStateOf("Lahore") }
  var cityDropdownExpanded by remember { mutableStateOf(false) }
  var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }
  var acceptedTerms by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(SoftLimeBackground)
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Botanical Emerald Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(listOf(EmeraldPrimary, DeepGreenSecondary)),
          shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp),
        )
        .statusBarsPadding()
        .padding(horizontal = 24.dp, vertical = 28.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HunarGharLogoMark(size = 76.dp)
        Spacer(Modifier.height(12.dp))
        Text(
          text = "HunarGhar",
          style = MaterialTheme.typography.headlineLarge,
          color = WarmCreamCard,
        )
        Text(
          text = "Your Skills, Your Home, Your Earnings.",
          style = MaterialTheme.typography.bodyMedium,
          color = WarmCreamCard.copy(alpha = 0.9f),
          textAlign = TextAlign.Center,
        )
      }
    }

    Column(
      modifier = Modifier
        .widthIn(max = 540.dp)
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 20.dp)
        .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = WarmCreamCard,
            contentColor = EmeraldPrimary,
            indicator = { tabPositions ->
              SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                color = EmeraldPrimary,
              )
            },
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = {
                selectedTab = 0
                errorMessage = null
              },
              text = { Text("Sign In", fontWeight = FontWeight.SemiBold) },
              modifier = Modifier.testTag("auth_tab_signin"),
            )
            Tab(
              selected = selectedTab == 1,
              onClick = {
                selectedTab = 1
                errorMessage = null
              },
              text = { Text("Create Account", fontWeight = FontWeight.SemiBold) },
              modifier = Modifier.testTag("auth_tab_signup"),
            )
          }

          Spacer(Modifier.height(20.dp))

          if (errorMessage != null) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = SoftRoseContainer,
              modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            ) {
              Text(
                text = errorMessage!!,
                color = SoftRoseError,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          if (selectedTab == 0) {
            Text(
              text = "Welcome Back!",
              style = MaterialTheme.typography.headlineMedium,
              color = DarkGreenText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Sign in securely with your Google account to access HunarGhar.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onRememberMeChanged(!rememberMe) },
              ) {
                Checkbox(
                  checked = rememberMe,
                  onCheckedChange = onRememberMeChanged,
                  colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary),
                )
                Text("Remember me", style = MaterialTheme.typography.bodyMedium)
              }

              TextButton(onClick = { showRecoveryDialog = true }) {
                Text("Account help?", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
              }
            }

            Spacer(Modifier.height(16.dp))

            Button(
              onClick = {
                errorMessage = null
                isLoading = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                  scope = scope,
                  onAuthCancelled = { isLoading = false },
                )
              },
              enabled = !isLoading,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("google_signin_button"),
              shape = MaterialTheme.shapes.medium,
              colors = ButtonDefaults.buttonColors(
                containerColor = DarkBlackButton,
                contentColor = PureWhite,
              ),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = PureWhite,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(Icons.Filled.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Sign in with Google", style = MaterialTheme.typography.titleMedium)
              }
            }

            Spacer(Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("New to HunarGhar?", style = MaterialTheme.typography.bodySmall)
              TextButton(onClick = { selectedTab = 1 }) {
                Text("Sign Up", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
              }
            }
          } else {
            // Sign Up Form + Google Auth
            Text(
              text = "Join HunarGhar",
              style = MaterialTheme.typography.headlineMedium,
              color = DarkGreenText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Choose your role and connect your Google account in seconds.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            Text(
              text = "I want to join as:",
              style = MaterialTheme.typography.labelLarge,
              color = DarkGreenText,
            )
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              RoleSelectionCard(
                title = "Customer",
                subtitle = "Shop & Hire",
                icon = Icons.Filled.ShoppingBag,
                selected = selectedRole == UserRole.CUSTOMER,
                onClick = { selectedRole = UserRole.CUSTOMER },
                modifier = Modifier.weight(1f).testTag("role_customer_card"),
              )
              RoleSelectionCard(
                title = "Seller",
                subtitle = "Earn from Home",
                icon = Icons.Filled.Storefront,
                selected = selectedRole == UserRole.SELLER,
                onClick = { selectedRole = UserRole.SELLER },
                modifier = Modifier.weight(1f).testTag("role_seller_card"),
              )
            }

            Spacer(Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name *") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("signup_first_name"),
                colors = hunarGharTextFieldColors(),
              )
              OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name *") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("signup_last_name"),
                colors = hunarGharTextFieldColors(),
              )
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text("Mobile (+92...) *") },
              leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
              placeholder = { Text("+923001234567") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("signup_phone"),
              colors = hunarGharTextFieldColors(),
            )

            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
              OutlinedTextField(
                value = selectedCity,
                onValueChange = {},
                readOnly = true,
                label = { Text("City (Pakistan) *") },
                leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
                trailingIcon = {
                  Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Select city")
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { cityDropdownExpanded = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                  disabledTextColor = MaterialTheme.colorScheme.onSurface,
                  disabledBorderColor = SubtleOutline,
                  disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  disabledLeadingIconColor = EmeraldPrimary,
                  disabledTrailingIconColor = EmeraldPrimary,
                ),
              )
              Box(
                modifier = Modifier
                  .matchParentSize()
                  .clickable { cityDropdownExpanded = true }
              )
              DropdownMenu(
                expanded = cityDropdownExpanded,
                onDismissRequest = { cityDropdownExpanded = false },
              ) {
                PakistanCities.list.forEach { city ->
                  DropdownMenuItem(
                    text = { Text(city) },
                    onClick = {
                      selectedCity = city
                      cityDropdownExpanded = false
                    },
                  )
                }
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Checkbox(
                checked = acceptedTerms,
                onCheckedChange = { acceptedTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary),
                modifier = Modifier.testTag("signup_terms_checkbox"),
              )
              Text(
                text = "I accept the ",
                style = MaterialTheme.typography.bodySmall,
              )
              Text(
                text = "Terms & Conditions",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showTermsDialog = true },
              )
            }

            Spacer(Modifier.height(14.dp))
            Button(
              onClick = {
                val cleanFirst = firstName.trim()
                val cleanLast = lastName.trim()
                val cleanPhone = FormatUtils.normalizePakistaniPhone(phone)
                when {
                  cleanFirst.isBlank() || cleanLast.isBlank() ->
                    errorMessage = "Please enter your first and last name."
                  !FormatUtils.isValidPakistaniPhone(cleanPhone) ->
                    errorMessage = "Please enter a valid Pakistani mobile number (e.g. +923001234567)."
                  !acceptedTerms ->
                    errorMessage = "Please accept the Terms & Conditions to continue."
                  else -> {
                    errorMessage = null
                    onSaveDraft(
                      PendingRegistrationDraft(
                        firstName = cleanFirst,
                        lastName = cleanLast,
                        phone = cleanPhone,
                        city = selectedCity,
                        role = selectedRole,
                      )
                    )
                    isLoading = true
                    onGoogleSignInClicked(
                      context = context,
                      credentialManager = credentialManager,
                      onAuthSuccess = {
                        isLoading = false
                        onAuthSuccess()
                      },
                      onAuthError = { msg ->
                        isLoading = false
                        errorMessage = msg
                      },
                      scope = scope,
                      onAuthCancelled = { isLoading = false },
                    )
                  }
                }
              },
              enabled = !isLoading,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("signup_google_button"),
              shape = MaterialTheme.shapes.medium,
              colors = ButtonDefaults.buttonColors(
                containerColor = DarkBlackButton,
                contentColor = PureWhite,
              ),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = PureWhite,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(Icons.Filled.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Sign Up with Google", style = MaterialTheme.typography.titleMedium)
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Already have an account?", style = MaterialTheme.typography.bodySmall)
              TextButton(onClick = { selectedTab = 0 }) {
                Text("Sign In", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }

  if (showRecoveryDialog) {
    AlertDialog(
      onDismissRequest = { showRecoveryDialog = false },
      icon = { Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = EmeraldPrimary) },
      title = { Text("Account & Password Recovery") },
      text = {
        Text(
          "HunarGhar uses secure Google Sign-In so you never have to remember another password. If you cannot access your Google account, visit accounts.google.com/signin/recovery to recover it safely."
        )
      },
      confirmButton = {
        Button(
          onClick = { showRecoveryDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        ) {
          Text("Got it")
        }
      },
    )
  }

  if (showTermsDialog) {
    AlertDialog(
      onDismissRequest = { showTermsDialog = false },
      title = { Text("HunarGhar Terms & Privacy") },
      text = {
        Text(
          "1. Sellers must list authentic handmade products or genuine home-based services.\n" +
            "2. Enquiries connect customers and sellers directly; HunarGhar does not process payments.\n" +
            "3. Respectful communication and accurate pricing in PKR are required.\n" +
            "4. Only contact details you choose to publish are visible to buyers."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            acceptedTerms = true
            showTermsDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        ) {
          Text("Accept")
        }
      },
    )
  }
}

@Composable
fun CompleteProfileScreen(
  defaultEmail: String,
  defaultDisplayName: String,
  initialDraft: PendingRegistrationDraft?,
  currentLanguage: AppLanguage,
  isBusy: Boolean,
  onSubmit: (firstName: String, lastName: String, phone: String, city: String, role: UserRole) -> Unit,
  onSignOut: () -> Unit,
) {
  val nameParts = remember(defaultDisplayName) { defaultDisplayName.trim().split(" ") }
  var firstName by remember {
    mutableStateOf(initialDraft?.firstName ?: nameParts.firstOrNull().orEmpty())
  }
  var lastName by remember {
    mutableStateOf(
      initialDraft?.lastName ?: nameParts.drop(1).joinToString(" ").ifBlank { "Khan" }
    )
  }
  var phone by remember { mutableStateOf(initialDraft?.phone ?: "+92") }
  var selectedCity by remember { mutableStateOf(initialDraft?.city ?: "Lahore") }
  var cityExpanded by remember { mutableStateOf(false) }
  var selectedRole by remember { mutableStateOf(initialDraft?.role ?: UserRole.CUSTOMER) }
  var acceptedTerms by remember { mutableStateOf(true) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(SoftLimeBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HunarGharLogoMark(size = 64.dp)
    Spacer(Modifier.height(12.dp))
    Text("Complete Your Profile", style = MaterialTheme.typography.headlineMedium, color = DarkGreenText)
    Text(
      text = "Signed in as $defaultEmail",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(18.dp))

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
      modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        if (errorMsg != null) {
          Surface(color = SoftRoseContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
            Text(errorMsg!!, color = SoftRoseError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
          }
          Spacer(Modifier.height(12.dp))
        }

        Text("Select Account Role", style = MaterialTheme.typography.labelLarge, color = DarkGreenText)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RoleSelectionCard(
            title = "Customer",
            subtitle = "Discover & Buy",
            icon = Icons.Filled.ShoppingBag,
            selected = selectedRole == UserRole.CUSTOMER,
            onClick = { selectedRole = UserRole.CUSTOMER },
            modifier = Modifier.weight(1f),
          )
          RoleSelectionCard(
            title = "Seller",
            subtitle = "Sell Skills & Crafts",
            icon = Icons.Filled.Storefront,
            selected = selectedRole == UserRole.SELLER,
            onClick = { selectedRole = UserRole.SELLER },
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
          value = firstName,
          onValueChange = { firstName = it },
          label = { Text("First Name *") },
          leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = hunarGharTextFieldColors(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = lastName,
          onValueChange = { lastName = it },
          label = { Text("Last Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = hunarGharTextFieldColors(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Pakistani Mobile (+92...) *") },
          leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = hunarGharTextFieldColors(),
        )
        Spacer(Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = selectedCity,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text("City *") },
            leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
            trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
              disabledTextColor = MaterialTheme.colorScheme.onSurface,
              disabledBorderColor = SubtleOutline,
              disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
              disabledLeadingIconColor = EmeraldPrimary,
              disabledTrailingIconColor = EmeraldPrimary,
            ),
          )
          Box(modifier = Modifier.matchParentSize().clickable { cityExpanded = true })
          DropdownMenu(expanded = cityExpanded, onDismissRequest = { cityExpanded = false }) {
            PakistanCities.list.forEach { city ->
              DropdownMenuItem(
                text = { Text(city) },
                onClick = {
                  selectedCity = city
                  cityExpanded = false
                },
              )
            }
          }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = acceptedTerms,
            onCheckedChange = { acceptedTerms = it },
            colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary),
          )
          Text("I accept HunarGhar Terms & Conditions", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(16.dp))
        Button(
          onClick = {
            val cleanPhone = FormatUtils.normalizePakistaniPhone(phone)
            when {
              firstName.isBlank() || lastName.isBlank() ->
                errorMsg = "Please enter your first and last name."
              !FormatUtils.isValidPakistaniPhone(cleanPhone) ->
                errorMsg = "Please enter a valid +92 Pakistani phone number."
              !acceptedTerms ->
                errorMsg = "Please accept the Terms & Conditions."
              else -> {
                errorMsg = null
                onSubmit(firstName.trim(), lastName.trim(), cleanPhone, selectedCity, selectedRole)
              }
            }
          },
          enabled = !isBusy,
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("complete_profile_submit"),
          shape = MaterialTheme.shapes.medium,
          colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
        ) {
          if (isBusy) CircularProgressIndicator(Modifier.size(22.dp), color = PureWhite, strokeWidth = 2.dp)
          else Text("Continue to HunarGhar", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
          onClick = onSignOut,
          modifier = Modifier.fillMaxWidth(),
          border = BorderStroke(1.dp, SubtleOutline),
        ) {
          Text("Use Another Account", color = DarkGreenText)
        }
      }
    }
  }
}

@Composable
fun SuspendedAccountScreen(onSignOut: () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(SoftLimeBackground)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
      modifier = Modifier.widthIn(max = 460.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(Icons.Filled.Block, contentDescription = null, tint = SoftRoseError, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Text("Account Suspended", style = MaterialTheme.typography.headlineMedium, color = SoftRoseError)
        Spacer(Modifier.height(8.dp))
        Text(
          "Your HunarGhar account has been temporarily suspended by an administrator. Please contact support@hunarghar.pk for assistance.",
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
          onClick = onSignOut,
          colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Sign Out")
        }
      }
    }
  }
}

@Composable
fun RoleSelectionCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(
      containerColor = if (selected) EmeraldTintContainer else PureWhite
    ),
    border = BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) EmeraldPrimary else SubtleOutline,
    ),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
        if (selected) {
          Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
        }
      }
      Spacer(Modifier.height(6.dp))
      Text(title, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun hunarGharTextFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = EmeraldPrimary,
  unfocusedBorderColor = SubtleOutline,
  focusedLabelColor = EmeraldPrimary,
  cursorColor = EmeraldPrimary,
)
