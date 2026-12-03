package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.ModerationStatus
import com.example.data.model.ProductListing
import com.example.data.model.ReportItem
import com.example.data.model.ReportStatus
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HunarGharImage
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.LoadingStateView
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
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils

@Composable
fun AdminDashboardScreen(
  usersState: UiState<List<UserAccount>>,
  productsState: UiState<List<ProductListing>>,
  reportsState: UiState<List<ReportItem>>,
  onOpenUsers: () -> Unit,
  onOpenListings: () -> Unit,
  onOpenReports: () -> Unit,
  onExitAdminMode: () -> Unit,
) {
  val users = (usersState as? UiState.Success)?.data ?: emptyList()
  val products = (productsState as? UiState.Success)?.data ?: emptyList()
  val reports = (reportsState as? UiState.Success)?.data ?: emptyList()

  val totalSellers = users.count { it.userRole == UserRole.SELLER }
  val totalCustomers = users.count { it.userRole == UserRole.CUSTOMER }
  val activeListings = products.count { it.moderation == ModerationStatus.APPROVED }
  val pendingListings = products.count { it.moderation == ModerationStatus.PENDING }
  val openReports = reports.count { it.reportStatus == ReportStatus.OPEN }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(SoftLimeBackground),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = DarkGreenText)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = WarmCreamCard, modifier = Modifier.size(38.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("HunarGhar Admin Panel", style = MaterialTheme.typography.titleLarge, color = PureWhite)
            Text("Platform moderation & safety controls", style = MaterialTheme.typography.bodySmall, color = WarmCreamCard.copy(alpha = 0.85f))
          }
          TextButton(onClick = onExitAdminMode) {
            Text("Marketplace", color = WarmCreamCard, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AdminStatCard("Total Users", users.size.toString(), Icons.Filled.Group, Modifier.weight(1f))
        AdminStatCard("Sellers", totalSellers.toString(), Icons.Filled.Storefront, Modifier.weight(1f))
        AdminStatCard("Customers", totalCustomers.toString(), Icons.Filled.ShoppingBag, Modifier.weight(1f))
      }
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AdminStatCard("Active Listings", activeListings.toString(), Icons.Filled.Inventory2, Modifier.weight(1f))
        AdminStatCard("Pending Review", pendingListings.toString(), Icons.Filled.PendingActions, Modifier.weight(1f))
        AdminStatCard("Open Reports", openReports.toString(), Icons.Filled.Flag, Modifier.weight(1f))
      }
    }

    item {
      Text("Moderation Queues", style = MaterialTheme.typography.titleLarge, color = DarkGreenText)
      Spacer(Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = onOpenListings,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_review_listings_btn"),
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        ) {
          Text("Review Listings ($pendingListings pending)")
        }
        Button(
          onClick = onOpenUsers,
          modifier = Modifier.fillMaxWidth().height(50.dp),
          colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
        ) {
          Text("Manage Users (${users.size})")
        }
        OutlinedButton(
          onClick = onOpenReports,
          modifier = Modifier.fillMaxWidth().height(50.dp),
          border = BorderStroke(1.dp, SoftRoseError),
        ) {
          Text("Review Reports ($openReports open)", color = SoftRoseError)
        }
      }
    }
  }
}

@Composable
private fun AdminStatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    border = BorderStroke(1.dp, SubtleOutline),
  ) {
    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
      Spacer(Modifier.height(6.dp))
      Text(value, style = MaterialTheme.typography.titleLarge, color = DarkGreenText, fontWeight = FontWeight.Bold)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun AdminUsersScreen(
  usersState: UiState<List<UserAccount>>,
  currentAdminUid: String,
  onToggleUserStatus: (UserAccount) -> Unit,
) {
  var roleFilter by remember { mutableStateOf<UserRole?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "User Management")
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        FilterChip(
          selected = roleFilter == null,
          onClick = { roleFilter = null },
          label = { Text("All") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
      items(UserRole.entries) { role ->
        FilterChip(
          selected = roleFilter == role,
          onClick = { roleFilter = role },
          label = { Text(role.wireValue.replaceFirstChar { it.uppercase() }) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
    }

    when (usersState) {
      is UiState.Loading -> LoadingStateView("Loading users...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Group, "Access Error", usersState.message)
      is UiState.Success -> {
        val list = remember(usersState.data, roleFilter) {
          if (roleFilter == null) usersState.data else usersState.data.filter { it.userRole == roleFilter }
        }
        if (list.isEmpty()) {
          EmptyStateView(Icons.Filled.Group, "No users found", "Registered accounts will appear here.")
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(list, key = { it.userId }) { user ->
              val isSelf = user.userId == currentAdminUid
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                border = BorderStroke(1.dp, SubtleOutline),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                      StatusBadge(text = user.role.uppercase())
                    }
                    Text(user.email, style = MaterialTheme.typography.bodySmall)
                    Text("${user.city} • ${user.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    StatusBadge(
                      text = user.status.uppercase(),
                      containerColor = if (user.accountStatus == AccountStatus.ACTIVE) EmeraldTintContainer else SoftRoseContainer,
                      textColor = if (user.accountStatus == AccountStatus.ACTIVE) DarkGreenText else SoftRoseError,
                    )
                  }
                  if (!isSelf) {
                    OutlinedButton(
                      onClick = { onToggleUserStatus(user) },
                      border = BorderStroke(
                        1.dp,
                        if (user.accountStatus == AccountStatus.ACTIVE) SoftRoseError else EmeraldPrimary
                      ),
                    ) {
                      Icon(
                        imageVector = if (user.accountStatus == AccountStatus.ACTIVE) Icons.Filled.Block else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (user.accountStatus == AccountStatus.ACTIVE) SoftRoseError else EmeraldPrimary,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(4.dp))
                      Text(
                        text = if (user.accountStatus == AccountStatus.ACTIVE) "Suspend" else "Activate",
                        color = if (user.accountStatus == AccountStatus.ACTIVE) SoftRoseError else EmeraldPrimary,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminListingsScreen(
  productsState: UiState<List<ProductListing>>,
  onApprove: (ProductListing) -> Unit,
  onReject: (ProductListing, String) -> Unit,
  onDelete: (String) -> Unit,
) {
  var statusFilter by remember { mutableStateOf<ModerationStatus?>(ModerationStatus.PENDING) }
  var rejectTarget by remember { mutableStateOf<ProductListing?>(null) }
  var rejectReason by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Listing Moderation")
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        FilterChip(
          selected = statusFilter == null,
          onClick = { statusFilter = null },
          label = { Text("All") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
      items(ModerationStatus.entries) { st ->
        FilterChip(
          selected = statusFilter == st,
          onClick = { statusFilter = st },
          label = { Text(st.labelEn) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
    }

    when (productsState) {
      is UiState.Loading -> LoadingStateView("Loading listings...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Inventory2, "Access Error", productsState.message)
      is UiState.Success -> {
        val list = remember(productsState.data, statusFilter) {
          if (statusFilter == null) productsState.data else productsState.data.filter { it.moderation == statusFilter }
        }
        if (list.isEmpty()) {
          EmptyStateView(Icons.Filled.Inventory2, "No listings in this queue", "All caught up!")
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(list, key = { it.id }) { item ->
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                border = BorderStroke(1.dp, SubtleOutline),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    HunarGharImage(
                      imageData = item.primaryImage,
                      contentDescription = item.title,
                      modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.small),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = DarkGreenText, modifier = Modifier.weight(1f))
                        StatusBadge(text = item.moderation.labelEn)
                      }
                      Text("${FormatUtils.formatPkr(item.pricePkr)} • ${item.categoryName}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                      Text("By ${item.sellerName} (${item.city})", style = MaterialTheme.typography.bodySmall)
                    }
                  }
                  Text(item.description, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (item.moderation != ModerationStatus.APPROVED) {
                      Button(
                        onClick = { onApprove(item) },
                        modifier = Modifier.weight(1f).testTag("approve_listing_${item.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                      ) { Text("Approve") }
                    }
                    if (item.moderation != ModerationStatus.REJECTED) {
                      OutlinedButton(
                        onClick = { rejectTarget = item; rejectReason = "" },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color(0xFFB26A00)),
                      ) { Text("Reject", color = Color(0xFFB26A00)) }
                    }
                    OutlinedButton(
                      onClick = { onDelete(item.id) },
                      border = BorderStroke(1.dp, SoftRoseError),
                    ) {
                      Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove listing", tint = SoftRoseError, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (rejectTarget != null) {
    AlertDialog(
      onDismissRequest = { rejectTarget = null },
      title = { Text("Reject Listing") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Provide a helpful reason for \"${rejectTarget!!.title}\":")
          OutlinedTextField(
            value = rejectReason,
            onValueChange = { rejectReason = it },
            label = { Text("Reason") },
            colors = hunarGharTextFieldColors(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onReject(rejectTarget!!, rejectReason.ifBlank { "Does not meet marketplace guidelines." })
            rejectTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = SoftRoseError),
        ) { Text("Confirm Reject") }
      },
      dismissButton = {
        TextButton(onClick = { rejectTarget = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
fun AdminReportsScreen(
  reportsState: UiState<List<ReportItem>>,
  onResolveReport: (reportId: String, status: ReportStatus, notes: String) -> Unit,
) {
  var activeReport by remember { mutableStateOf<ReportItem?>(null) }
  var notes by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Reports Management")

    when (reportsState) {
      is UiState.Loading -> LoadingStateView("Loading reports...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Flag, "Access Error", reportsState.message)
      is UiState.Success -> {
        val reports = reportsState.data
        if (reports.isEmpty()) {
          EmptyStateView(Icons.Filled.Flag, "No reports submitted", "All marketplace listings look great!")
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(reports, key = { it.id }) { rep ->
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                border = BorderStroke(1.dp, SubtleOutline),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${rep.targetType.uppercase()}: ${rep.targetTitle}", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                    StatusBadge(text = rep.reportStatus.labelEn)
                  }
                  Text("Reason: ${rep.reason}", style = MaterialTheme.typography.bodyMedium, color = SoftRoseError)
                  if (rep.details.isNotBlank()) Text(rep.details, style = MaterialTheme.typography.bodySmall)
                  Text("Reported by ${rep.reporterName} • ${FormatUtils.formatTimestamp(rep.createdAt)}", style = MaterialTheme.typography.labelSmall)
                  if (rep.adminNotes.isNotBlank()) {
                    Surface(color = EmeraldTintContainer, shape = MaterialTheme.shapes.small) {
                      Text("Admin Note: ${rep.adminNotes}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
                    }
                  }
                  Button(
                    onClick = { activeReport = rep; notes = rep.adminNotes },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Take Moderation Action")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (activeReport != null) {
    AlertDialog(
      onDismissRequest = { activeReport = null },
      title = { Text("Update Report Status") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(activeReport!!.targetTitle, style = MaterialTheme.typography.titleSmall)
          OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Admin Notes") },
            colors = hunarGharTextFieldColors(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onResolveReport(activeReport!!.id, ReportStatus.ACTION_TAKEN, notes)
            activeReport = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        ) { Text("Action Taken") }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = {
              onResolveReport(activeReport!!.id, ReportStatus.DISMISSED, notes)
              activeReport = null
            }
          ) { Text("Dismiss") }
          TextButton(onClick = { activeReport = null }) { Text("Cancel") }
        }
      },
    )
  }
}
