package com.example.ui.screens.shared

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessTipInfo
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.HunarGharBusinessTips
import com.example.data.model.NotificationItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SoftRoseError
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils
import com.example.util.LocalStrings

@Composable
fun EnquiriesScreen(
  isSellerView: Boolean,
  enquiriesState: UiState<List<Enquiry>>,
  onOpenEnquiry: (String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = if (isSellerView) strings.enquiries else "My Sent Enquiries",
      onBack = onBack,
    )

    when (enquiriesState) {
      is UiState.Loading -> LoadingStateView("Loading enquiries...")
      is UiState.Error -> EmptyStateView(Icons.Filled.MailOutline, "Error", enquiriesState.message)
      is UiState.Success -> {
        val list = enquiriesState.data
        if (list.isEmpty()) {
          EmptyStateView(
            icon = Icons.Filled.MailOutline,
            title = if (isSellerView) "No customer enquiries yet" else "No enquiries sent yet",
            message = if (isSellerView) {
              "When customers enquire about your products or services, their messages will appear here."
            } else {
              "Tap 'Contact Seller' on any product to send a direct enquiry."
            },
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(list, key = { it.id }) { enq ->
              Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenEnquiry(enq.id) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                border = BorderStroke(
                  width = if (enq.enquiryStatus == EnquiryStatus.UNREAD) 1.5.dp else 1.dp,
                  color = if (enq.enquiryStatus == EnquiryStatus.UNREAD) EmeraldPrimary else SubtleOutline,
                ),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = if (isSellerView) enq.customerName else enq.productTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = DarkGreenText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    StatusBadge(
                      text = enq.enquiryStatus.labelEn,
                      containerColor = when (enq.enquiryStatus) {
                        EnquiryStatus.UNREAD -> EmeraldTintContainer
                        EnquiryStatus.REPLIED -> Color(0xFFD6E9FF)
                        EnquiryStatus.READ -> SoftLimeBackground
                      },
                    )
                  }
                  Text(
                    text = "Listing: ${enq.productTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary,
                  )
                  Text(
                    text = enq.message,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = FormatUtils.formatTimestamp(enq.createdAt),
                    style = MaterialTheme.typography.labelSmall,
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
}

@Composable
fun EnquiryDetailsScreen(
  enquiry: Enquiry?,
  isSellerView: Boolean,
  onMarkStatus: (String, EnquiryStatus) -> Unit,
  onOpenProduct: (String) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Enquiry Details", onBack = onBack)

    if (enquiry == null) {
      EmptyStateView(Icons.Filled.MailOutline, "Enquiry Not Found", "This enquiry could not be loaded.")
      return
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StatusBadge(text = enquiry.enquiryStatus.labelEn)
            Text(
              text = FormatUtils.formatTimestamp(enquiry.createdAt),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Text("Product / Service", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            text = enquiry.productTitle,
            style = MaterialTheme.typography.titleLarge,
            color = EmeraldPrimary,
            modifier = Modifier.clickable { onOpenProduct(enquiry.productId) },
          )

          Text("Customer Name", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(enquiry.customerName, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)

          Text("Contact Number", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(enquiry.customerPhone, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)

          Text("Message", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Surface(shape = MaterialTheme.shapes.small, color = PureWhite, border = BorderStroke(1.dp, SubtleOutline)) {
            Text(enquiry.message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
          }
        }
      }

      if (isSellerView) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = {
              val url = FormatUtils.whatsAppUrl(
                enquiry.customerPhone,
                "Assalam-o-Alaikum ${enquiry.customerName}, thank you for your enquiry about \"${enquiry.productTitle}\" on HunarGhar!"
              )
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
              onMarkStatus(enquiry.id, EnquiryStatus.REPLIED)
            },
            modifier = Modifier.weight(1f).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
          ) {
            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("WhatsApp")
          }
          OutlinedButton(
            onClick = {
              context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${enquiry.customerPhone}")))
            },
            modifier = Modifier.weight(1f).height(48.dp),
            border = BorderStroke(1.dp, DarkGreenText),
          ) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = DarkGreenText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Call", color = DarkGreenText)
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { onMarkStatus(enquiry.id, EnquiryStatus.READ) },
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, SubtleOutline),
          ) {
            Icon(Icons.Filled.MarkEmailRead, contentDescription = null, tint = DarkGreenText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Mark Read", color = DarkGreenText)
          }
          Button(
            onClick = { onMarkStatus(enquiry.id, EnquiryStatus.REPLIED) },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
          ) {
            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Mark Replied")
          }
        }
      } else {
        Text(
          text = "Note: Submitting an enquiry connects you directly with the seller. Order terms and delivery are confirmed directly between you and the seller.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
          onClick = { onOpenProduct(enquiry.productId) },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
        ) {
          Text("View Listing")
        }
      }
    }
  }
}

@Composable
fun NotificationsScreen(
  notificationsState: UiState<List<NotificationItem>>,
  onMarkRead: (String) -> Unit,
  onDelete: (String) -> Unit,
  onClearAll: (List<String>) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  val strings = LocalStrings.current
  val itemsList = (notificationsState as? UiState.Success)?.data ?: emptyList()

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = strings.notifications,
      onBack = onBack,
      actions = {
        if (itemsList.isNotEmpty()) {
          TextButton(onClick = { onClearAll(itemsList.map { it.id }) }) {
            Text("Clear All", color = SoftRoseError, fontWeight = FontWeight.SemiBold)
          }
        }
      },
    )

    when (notificationsState) {
      is UiState.Loading -> LoadingStateView("Loading notifications...")
      is UiState.Error -> EmptyStateView(Icons.Filled.NotificationsNone, "Error", notificationsState.message)
      is UiState.Success -> {
        if (itemsList.isEmpty()) {
          EmptyStateView(
            icon = Icons.Filled.NotificationsNone,
            title = "You're all caught up!",
            message = "Updates about enquiries, listing approvals, and HunarGhar announcements will appear here.",
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(itemsList, key = { it.id }) { notif ->
              Card(
                modifier = Modifier.fillMaxWidth().clickable {
                  if (!notif.read) onMarkRead(notif.id)
                },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                  containerColor = if (notif.read) WarmCreamCard else EmeraldTintContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, if (notif.read) SubtleOutline else EmeraldPrimary),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      if (!notif.read) {
                        Box(modifier = Modifier.size(8.dp).background(EmeraldPrimary, CircleShape))
                      }
                      Text(notif.title, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                    }
                    Text(notif.body, style = MaterialTheme.typography.bodySmall)
                    Text(
                      text = FormatUtils.formatTimestamp(notif.createdAt),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!notif.read) {
                      TextButton(
                        onClick = { onMarkRead(notif.id) },
                        contentPadding = PaddingValues(0.dp),
                      ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mark as Read", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                      }
                    }
                  }
                  IconButton(onClick = { onDelete(notif.id) }) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete notification", tint = SoftRoseError)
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
fun BusinessTipsScreen(onBack: () -> Unit) {
  val strings = LocalStrings.current
  var selectedCategory by remember { mutableStateOf("All") }
  var selectedTip by remember { mutableStateOf<BusinessTipInfo?>(null) }

  val tips = remember(selectedCategory) {
    if (selectedCategory == "All") HunarGharBusinessTips.all
    else HunarGharBusinessTips.all.filter { it.category == selectedCategory }
  }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = strings.businessTips, onBack = onBack)

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(HunarGharBusinessTips.categories) { cat ->
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { selectedCategory = cat },
          label = { Text(cat) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(tips, key = { it.id }) { tip ->
        Card(
          modifier = Modifier.fillMaxWidth().clickable { selectedTip = tip },
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
          border = BorderStroke(1.dp, SubtleOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              StatusBadge(text = if (strings.isUrdu) tip.categoryUr else tip.category)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                Text("${tip.readMinutes} min read", style = MaterialTheme.typography.labelSmall)
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(shape = CircleShape, color = EmeraldTintContainer, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (strings.isUrdu) tip.titleUr else tip.titleEn,
                  style = MaterialTheme.typography.titleMedium,
                  color = DarkGreenText,
                )
                Text(
                  text = if (strings.isUrdu) tip.summaryUr else tip.summaryEn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Text("Tap to read full guide →", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }

  if (selectedTip != null) {
    val tip = selectedTip!!
    AlertDialog(
      onDismissRequest = { selectedTip = null },
      title = { Text(if (strings.isUrdu) tip.titleUr else tip.titleEn, color = DarkGreenText) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          StatusBadge(text = if (strings.isUrdu) tip.categoryUr else tip.category)
          Spacer(Modifier.height(10.dp))
          Text(
            text = if (strings.isUrdu) tip.contentUr else tip.contentEn,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { selectedTip = null },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        ) { Text("Close") }
      },
    )
  }
}
