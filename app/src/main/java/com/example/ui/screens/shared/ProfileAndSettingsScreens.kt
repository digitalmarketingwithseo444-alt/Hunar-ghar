package com.example.ui.screens.shared

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.PakistanCities
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.HunarGharImage
import com.example.ui.components.HunarGharLogoMark
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.screens.auth.hunarGharTextFieldColors
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftRoseError
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.util.FormatUtils
import com.example.util.ImageUtils
import com.example.util.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
  user: UserAccount?,
  isAdmin: Boolean,
  isAdminMode: Boolean,
  onEditUserProfile: () -> Unit,
  onEditSellerProfile: () -> Unit,
  onSwitchRole: (UserRole) -> Unit,
  onToggleAdminMode: (Boolean) -> Unit,
  onOpenEnquiries: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenBusinessTips: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenLanguage: () -> Unit,
  onOpenHelp: () -> Unit,
  onOpenAbout: () -> Unit,
  onSignOut: () -> Unit,
) {
  val strings = LocalStrings.current

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(SoftLimeBackground),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          HunarGharImage(
            imageData = user?.photoUrl.orEmpty(),
            contentDescription = "User photo",
            modifier = Modifier.size(84.dp).clip(CircleShape),
            fallbackRes = R.drawable.img_hunarg_logo,
          )
          Text(user?.fullName ?: "HunarGhar Member", style = MaterialTheme.typography.headlineSmall, color = DarkGreenText)
          Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(text = (user?.role ?: "customer").uppercase())
            if (!user?.city.isNullOrBlank()) {
              StatusBadge(text = user!!.city)
            }
          }
          Spacer(Modifier.height(6.dp))
          OutlinedButton(
            onClick = onEditUserProfile,
            border = BorderStroke(1.dp, EmeraldPrimary),
          ) {
            Icon(Icons.Filled.Edit, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Edit Personal Profile", color = EmeraldPrimary)
          }
        }
      }
    }

    // Role & Admin Switcher
    item {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val currentRole = user?.userRole ?: UserRole.CUSTOMER
          ProfileMenuRow(
            icon = Icons.Filled.SwapHoriz,
            title = if (currentRole == UserRole.SELLER) "Switch to Customer Mode" else "Switch to Seller Mode",
            subtitle = if (currentRole == UserRole.SELLER) "Browse and buy from other women artisans" else "List your own products or home services",
            onClick = {
              onSwitchRole(if (currentRole == UserRole.SELLER) UserRole.CUSTOMER else UserRole.SELLER)
            },
          )
          if (currentRole == UserRole.SELLER) {
            HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
            ProfileMenuRow(
              icon = Icons.Filled.Storefront,
              title = "Business / Shop Profile",
              subtitle = "Manage brand name, bio, skills & public contacts",
              onClick = onEditSellerProfile,
            )
          }
          if (isAdmin) {
            HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
            ProfileMenuRow(
              icon = Icons.Filled.AdminPanelSettings,
              title = if (isAdminMode) "Exit Admin Dashboard" else "Open Admin Dashboard",
              subtitle = "Moderate users, listings, and reports",
              onClick = { onToggleAdminMode(!isAdminMode) },
            )
          }
        }
      }
    }

    // Features Menu
    item {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(14.dp)) {
          ProfileMenuRow(Icons.Filled.MailOutline, "Enquiries", "View messages & sent enquiries", onOpenEnquiries)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Notifications, strings.notifications, "Alerts & listing updates", onOpenNotifications)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Lightbulb, strings.businessTips, "Guides for growing your home business", onOpenBusinessTips)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Language, "Language (English / اردو)", "Switch app language & layout direction", onOpenLanguage)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Settings, strings.settings, "Account, privacy & preferences", onOpenSettings)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.HelpOutline, "Help & Support", "FAQs & contact team", onOpenHelp)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Info, "About HunarGhar", "Mission & platform story", onOpenAbout)
        }
      }
    }

    item {
      Button(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("profile_sign_out_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(strings.signOut, style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(shape = CircleShape, color = EmeraldTintContainer, modifier = Modifier.size(40.dp)) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
fun EditUserProfileScreen(
  user: UserAccount?,
  isBusy: Boolean,
  onSave: (firstName: String, lastName: String, phone: String, city: String, photoUrl: String) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var firstName by remember(user?.userId) { mutableStateOf(user?.firstName.orEmpty()) }
  var lastName by remember(user?.userId) { mutableStateOf(user?.lastName.orEmpty()) }
  var phone by remember(user?.userId) { mutableStateOf(user?.phone.orEmpty()) }
  var city by remember(user?.userId) { mutableStateOf(user?.city ?: "Lahore") }
  var cityExpanded by remember { mutableStateOf(false) }
  var photoUrl by remember(user?.userId) { mutableStateOf(user?.photoUrl.orEmpty()) }
  var error by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch { ImageUtils.uriToCompressedDataUri(context, uri)?.let { photoUrl = it } }
    }
  }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Edit Profile", onBack = onBack)

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HunarGharImage(
            imageData = photoUrl,
            contentDescription = "Profile avatar",
            modifier = Modifier.size(88.dp).clip(CircleShape),
            fallbackRes = R.drawable.img_hunarg_logo,
          )
          OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            border = BorderStroke(1.dp, EmeraldPrimary),
          ) {
            Text("Update Photo", color = EmeraldPrimary)
          }
        }
      }

      if (error != null) {
        Surface(color = SoftRoseContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
          Text(error!!, color = SoftRoseError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
        }
      }

      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Mobile Number (+92...)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = city,
              onValueChange = {},
              readOnly = true,
              enabled = false,
              label = { Text("City *") },
              leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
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
              PakistanCities.list.forEach { c ->
                DropdownMenuItem(text = { Text(c) }, onClick = { city = c; cityExpanded = false })
              }
            }
          }
        }
      }

      Button(
        onClick = {
          val normalizedPhone = if (phone.isBlank()) "" else FormatUtils.normalizePakistaniPhone(phone)
          when {
            firstName.isBlank() || lastName.isBlank() ->
              error = "First name and last name are required."
            normalizedPhone.isNotBlank() && !FormatUtils.isValidPakistaniPhone(normalizedPhone) ->
              error = "Enter a valid +92 Pakistani phone number."
            else -> {
              error = null
              onSave(firstName.trim(), lastName.trim(), normalizedPhone, city, photoUrl)
            }
          }
        },
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Text("Save Changes")
      }
    }
  }
}

@Composable
fun SettingsScreen(
  rememberMe: Boolean,
  onRememberMeChange: (Boolean) -> Unit,
  onOpenLanguage: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenTerms: () -> Unit,
  onOpenHelp: () -> Unit,
  onOpenAbout: () -> Unit,
  onBack: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Settings", onBack = onBack)
    Column(
      modifier = Modifier
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Auto Sign-In (Remember Me)", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
              Text("Keep me signed in on this device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
              checked = rememberMe,
              onCheckedChange = onRememberMeChange,
              colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
            )
          }
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
          ProfileMenuRow(Icons.Filled.Language, "Language", "English or اردو (Urdu)", onOpenLanguage)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.PrivacyTip, "Privacy Policy", "How we protect your contact details", onOpenPrivacy)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Description, "Terms & Conditions", "Marketplace rules & guidelines", onOpenTerms)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.HelpOutline, "Help & Support", "FAQs & assistance", onOpenHelp)
          HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))
          ProfileMenuRow(Icons.Filled.Info, "About HunarGhar", "Version 1.0 • Made for Pakistan", onOpenAbout)
        }
      }
    }
  }
}

@Composable
fun LanguageSelectionScreen(
  currentLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onBack: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Language / زبان", onBack = onBack)
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp)) {
          AppLanguage.entries.forEach { lang ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectLanguage(lang) }
                .padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = currentLanguage == lang,
                onClick = { onSelectLanguage(lang) },
                colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary),
              )
              Column {
                Text(lang.displayName, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                Text(
                  text = if (lang == AppLanguage.URDU) "دائیں سے بائیں لے آؤٹ (RTL)" else "Left-to-right layout (Default)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
  InfoDocumentScreen(
    title = "Help & Support",
    sections = listOf(
      "How does HunarGhar work?" to "Customers browse handmade products and home-based services across Pakistan and send direct enquiries or reach out via WhatsApp or phone if made public by the seller.",
      "How do I become a seller?" to "Open Profile → Switch to Seller Mode, then complete your Business Profile and add your first product or service listing.",
      "Why is my listing 'Pending Review'?" to "New or edited listings are checked by HunarGhar moderators to keep the marketplace authentic and safe for all users.",
      "How do reviews work?" to "To keep ratings trustworthy, customers who have sent an enquiry for a product can leave one verified 1–5 star review on that listing.",
      "Need Help?" to "Email support@hunarghar.pk or use the Report button on any listing or seller profile.",
    ),
    onBack = onBack,
  )
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "About HunarGhar", onBack = onBack)
    Column(
      modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      HunarGharLogoMark(size = 88.dp)
      Text("HunarGhar (ہنر گھر)", style = MaterialTheme.typography.headlineMedium, color = DarkGreenText)
      Text("Your Skills, Your Home, Your Earnings.", style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "Hunar means skill, and Ghar means home. HunarGhar empowers women entrepreneurs, artisans, home chefs, teachers, and freelancers across Pakistan by connecting them directly with local and nationwide customers.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            "Built with Kotlin, Jetpack Compose, Material 3, and Firebase.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
  InfoDocumentScreen(
    title = "Privacy Policy",
    sections = listOf(
      "Data We Collect" to "We store your name, city, email, optional Pakistani phone number, and any product or business profile details you choose to publish.",
      "Contact Privacy Controls" to "Sellers choose individually whether to show Phone, WhatsApp, or Email publicly on their shopfront and listings. Private account details are protected by Firebase security rules.",
      "Your Rights" to "You can edit your profile, hide contact channels, or delete your listings at any time.",
    ),
    onBack = onBack,
  )
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
  InfoDocumentScreen(
    title = "Terms & Conditions",
    sections = listOf(
      "Authentic Listings" to "All products and services listed on HunarGhar must represent genuine skills, handmade goods, or home-based services.",
      "Direct Enquiries" to "HunarGhar connects buyers and sellers directly. Sending an enquiry does not constitute an online payment or completed purchase.",
      "Community Safety" to "Respectful conduct is mandatory. Misleading pricing, spam, or prohibited goods may result in listing removal or account suspension.",
    ),
    onBack = onBack,
  )
}

@Composable
private fun InfoDocumentScreen(
  title: String,
  sections: List<Pair<String, String>>,
  onBack: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = title, onBack = onBack)
    Column(
      modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      sections.forEach { (heading, body) ->
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(heading, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
            Text(body, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }
  }
}
