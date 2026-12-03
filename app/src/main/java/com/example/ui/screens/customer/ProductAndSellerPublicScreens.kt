package com.example.ui.screens.customer

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Enquiry
import com.example.data.model.ModerationStatus
import com.example.data.model.ProductListing
import com.example.data.model.Review
import com.example.data.model.SellerProfile
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HunarGharImage
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.LoadingStateView
import com.example.ui.components.ProductMarketplaceCard
import com.example.ui.components.RatingStarsRow
import com.example.ui.components.StatusBadge
import com.example.ui.screens.auth.hunarGharTextFieldColors
import com.example.ui.theme.AmberStar
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SoftRoseError
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.ui.viewmodel.HunarGharViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils

@Composable
fun ProductDetailsScreen(
  productId: String,
  viewModel: HunarGharViewModel,
  currentUser: UserAccount?,
  favoriteIds: Set<String>,
  customerEnquiries: List<Enquiry>,
  onBack: () -> Unit,
  onOpenSellerProfile: (String) -> Unit,
  onOpenReviews: (String) -> Unit,
  onOpenReport: (targetType: String, targetId: String, targetTitle: String) -> Unit,
) {
  val context = LocalContext.current
  val productState by remember(productId) { viewModel.observeProduct(productId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)
  val reviewsState by remember(productId) { viewModel.observeProductReviews(productId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)

  var showEnquiryDialog by remember { mutableStateOf(false) }

  val product = (productState as? UiState.Success)?.data
  LaunchedEffect(product?.id, product?.moderationStatus) {
    if (product != null && product.moderation == ModerationStatus.APPROVED && product.sellerId != viewModel.currentUserId) {
      viewModel.recordProductView(product.id)
    }
  }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = "Listing Details",
      onBack = onBack,
      actions = {
        if (product != null) {
          IconButton(
            onClick = {
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                  Intent.EXTRA_TEXT,
                  "Check out \"${product.title}\" on HunarGhar for ${FormatUtils.formatPkr(product.pricePkr)} by ${product.sellerName} (${product.city})!"
                )
              }
              context.startActivity(Intent.createChooser(shareIntent, "Share via"))
            }
          ) {
            Icon(Icons.Filled.Share, contentDescription = "Share product", tint = DarkGreenText)
          }
          IconButton(onClick = { onOpenReport("product", product.id, product.title) }) {
            Icon(Icons.Filled.Flag, contentDescription = "Report listing", tint = SoftRoseError)
          }
        }
      },
    )

    when (productState) {
      is UiState.Loading -> LoadingStateView("Loading listing...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Storefront, "Unavailable", (productState as UiState.Error).message)
      is UiState.Success -> {
        if (product == null) {
          EmptyStateView(Icons.Filled.Storefront, "Listing Not Found", "This listing may have been removed.")
        } else {
          val reviews = (reviewsState as? UiState.Success)?.data ?: emptyList()
          val avgRating = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
          val isFav = product.id in favoriteIds

          LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            // Image Gallery
            item {
              val gallery = if (product.images.isNotEmpty()) product.images else listOf("")
              val pagerState = rememberPagerState(pageCount = { gallery.size })
              Box(modifier = Modifier.fillMaxWidth().height(270.dp).background(WarmCreamCard)) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { idx ->
                  HunarGharImage(
                    imageData = gallery[idx],
                    contentDescription = "${product.title} photo ${idx + 1}",
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                if (gallery.size > 1) {
                  Row(
                    modifier = Modifier
                      .align(Alignment.BottomCenter)
                      .padding(10.dp)
                      .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50))
                      .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    repeat(gallery.size) { i ->
                      Box(
                        modifier = Modifier
                          .size(if (pagerState.currentPage == i) 8.dp else 6.dp)
                          .clip(CircleShape)
                          .background(if (pagerState.currentPage == i) PureWhite else PureWhite.copy(alpha = 0.5f))
                      )
                    }
                  }
                }
              }
            }

            // Title, Price & Badges
            item {
              Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    StatusBadge(text = product.categoryName)
                    StatusBadge(
                      text = product.availability.labelEn,
                      containerColor = if (product.availabilityStatus == "out_of_stock") Color(0xFFFFDAD6) else EmeraldTintContainer,
                      textColor = if (product.availabilityStatus == "out_of_stock") SoftRoseError else DarkGreenText,
                    )
                  }
                  Text(product.title, style = MaterialTheme.typography.headlineMedium, color = DarkGreenText)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = FormatUtils.formatPkr(product.pricePkr),
                      style = MaterialTheme.typography.headlineSmall,
                      color = EmeraldPrimary,
                      fontWeight = FontWeight.Bold,
                    )
                    RatingStarsRow(rating = avgRating, count = reviews.size)
                  }
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text("${product.city}, Pakistan", style = MaterialTheme.typography.bodyMedium)
                  }
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text(
                      text = if (product.deliveryAvailable) {
                        product.deliveryInfo.ifBlank { "Delivery available" }
                      } else {
                        "Local pickup / direct arrangement"
                      },
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                  HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                  Text("Description", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                  Text(product.description, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }

            // Seller Card
            item {
              Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .clickable { onOpenSellerProfile(product.sellerId) },
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  HunarGharImage(
                    imageData = product.sellerPhotoUrl,
                    contentDescription = product.sellerName,
                    modifier = Modifier.size(54.dp).clip(CircleShape),
                    fallbackRes = R.drawable.img_hunarg_logo,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Offered by", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(product.sellerName, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                    Text(product.city, style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                  }
                  TextButton(onClick = { onOpenSellerProfile(product.sellerId) }) {
                    Text("View Shop", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }

            // Direct Contact Options (Only public ones)
            if (product.publicWhatsapp.isNotBlank() || product.publicPhone.isNotBlank()) {
              item {
                Card(
                  shape = MaterialTheme.shapes.large,
                  colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick Contact (Public Info)", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      if (product.publicWhatsapp.isNotBlank()) {
                        OutlinedButton(
                          onClick = {
                            val url = FormatUtils.whatsAppUrl(
                              product.publicWhatsapp,
                              "Assalam-o-Alaikum, I saw your listing \"${product.title}\" on HunarGhar and would like to enquire."
                            )
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                          },
                          modifier = Modifier.weight(1f),
                          border = BorderStroke(1.dp, EmeraldPrimary),
                        ) {
                          Icon(Icons.Filled.Chat, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                          Spacer(Modifier.width(6.dp))
                          Text("WhatsApp", color = EmeraldPrimary)
                        }
                      }
                      if (product.publicPhone.isNotBlank()) {
                        OutlinedButton(
                          onClick = {
                            val dialUri = Uri.parse("tel:${FormatUtils.normalizePakistaniPhone(product.publicPhone)}")
                            context.startActivity(Intent(Intent.ACTION_DIAL, dialUri))
                          },
                          modifier = Modifier.weight(1f),
                          border = BorderStroke(1.dp, DarkGreenText),
                        ) {
                          Icon(Icons.Filled.Call, contentDescription = null, tint = DarkGreenText, modifier = Modifier.size(18.dp))
                          Spacer(Modifier.width(6.dp))
                          Text("Call Seller", color = DarkGreenText)
                        }
                      }
                    }
                  }
                }
              }
            }

            // Reviews Preview
            item {
              Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Customer Reviews (${reviews.size})", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                    TextButton(onClick = { onOpenReviews(product.id) }) {
                      Text("See / Add Review", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                  }
                  if (reviews.isEmpty()) {
                    Text(
                      "No reviews yet. Send an enquiry to the seller to become eligible to review.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  } else {
                    reviews.take(2).forEach { rev ->
                      ReviewCard(review = rev)
                    }
                  }
                }
              }
            }
          }

          // Bottom Action Bar
          Surface(color = WarmCreamCard, shadowElevation = 8.dp) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = { viewModel.toggleFavorite(product, isFav) },
                modifier = Modifier.height(50.dp).testTag("detail_favorite_button"),
                border = BorderStroke(1.dp, SubtleOutline),
              ) {
                Icon(
                  imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                  contentDescription = "Favorite",
                  tint = if (isFav) Color(0xFFD32F2F) else DarkGreenText,
                )
              }
              Button(
                onClick = { showEnquiryDialog = true },
                modifier = Modifier.weight(1f).height(50.dp).testTag("contact_seller_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
              ) {
                Icon(Icons.Filled.MailOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Contact Seller (Enquiry)", style = MaterialTheme.typography.titleSmall)
              }
            }
          }

          if (showEnquiryDialog) {
            SendEnquiryDialog(
              product = product,
              defaultName = currentUser?.fullName.orEmpty(),
              defaultPhone = currentUser?.phone.orEmpty(),
              onDismiss = { showEnquiryDialog = false },
              onSubmit = { name, phone, msg ->
                viewModel.sendEnquiry(product, name, phone, msg) {
                  showEnquiryDialog = false
                }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun SendEnquiryDialog(
  product: ProductListing,
  defaultName: String,
  defaultPhone: String,
  onDismiss: () -> Unit,
  onSubmit: (name: String, phone: String, message: String) -> Unit,
) {
  var name by remember { mutableStateOf(defaultName) }
  var phone by remember { mutableStateOf(defaultPhone.ifBlank { "+92" }) }
  var message by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Send Enquiry", color = DarkGreenText) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Product: ${product.title}",
          style = MaterialTheme.typography.labelLarge,
          color = EmeraldPrimary,
        )
        Text(
          text = "Sending an enquiry shares your message and contact number directly with the seller. No payment or purchase is made here.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (error != null) {
          Text(error!!, color = SoftRoseError, style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Your Name *") },
          singleLine = true,
          colors = hunarGharTextFieldColors(),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Contact Number (+92...) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          colors = hunarGharTextFieldColors(),
        )
        OutlinedTextField(
          value = message,
          onValueChange = { message = it },
          label = { Text("Your Message *") },
          placeholder = { Text("Ask about size, custom order, or delivery...") },
          minLines = 3,
          maxLines = 5,
          colors = hunarGharTextFieldColors(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val normalized = FormatUtils.normalizePakistaniPhone(phone)
          when {
            name.isBlank() -> error = "Please enter your name."
            !FormatUtils.isValidPakistaniPhone(normalized) -> error = "Enter a valid +92 phone number."
            message.trim().length < 2 -> error = "Please enter a message."
            else -> onSubmit(name.trim(), normalized, message.trim())
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
        modifier = Modifier.testTag("submit_enquiry_button"),
      ) {
        Text("Send Enquiry")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun ReviewCard(review: Review) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = PureWhite,
    border = BorderStroke(1.dp, SubtleOutline.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(review.customerName, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
          Icon(Icons.Filled.Verified, contentDescription = "Verified enquiry", tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
        }
        Row {
          repeat(5) { idx ->
            Icon(
              imageVector = if (idx < review.rating) Icons.Filled.Star else Icons.Filled.StarBorder,
              contentDescription = null,
              tint = AmberStar,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
      Text(review.comment, style = MaterialTheme.typography.bodySmall)
      Text(
        text = FormatUtils.formatTimestamp(review.createdAt),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun ProductReviewsScreen(
  productId: String,
  viewModel: HunarGharViewModel,
  currentUser: UserAccount?,
  customerEnquiries: List<Enquiry>,
  onBack: () -> Unit,
) {
  val productState by remember(productId) { viewModel.observeProduct(productId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)
  val reviewsState by remember(productId) { viewModel.observeProductReviews(productId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)

  val product = (productState as? UiState.Success)?.data
  val reviews = (reviewsState as? UiState.Success)?.data ?: emptyList()
  val eligibleEnquiry = remember(customerEnquiries, productId) {
    customerEnquiries.firstOrNull { it.productId == productId }
  }
  val alreadyReviewed = remember(reviews, viewModel.currentUserId) {
    reviews.any { it.customerId == viewModel.currentUserId }
  }

  var rating by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Reviews & Ratings", onBack = onBack)

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        val avg = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(product?.title ?: "Product Reviews", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
              Text("${reviews.size} verified reviews", style = MaterialTheme.typography.bodySmall)
            }
            RatingStarsRow(rating = avg, count = reviews.size)
          }
        }
      }

      if (product != null && !alreadyReviewed) {
        item {
          Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Leave a Review", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
              if (eligibleEnquiry == null) {
                Text(
                  "Only customers who have sent an enquiry for this listing can submit a verified review.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  (1..5).forEach { star ->
                    IconButton(onClick = { rating = star }) {
                      Icon(
                        imageVector = if (star <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = "$star stars",
                        tint = AmberStar,
                        modifier = Modifier.size(32.dp),
                      )
                    }
                  }
                }
                if (error != null) {
                  Text(error!!, color = SoftRoseError, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                  value = comment,
                  onValueChange = { comment = it },
                  label = { Text("Share your experience *") },
                  minLines = 3,
                  modifier = Modifier.fillMaxWidth(),
                  colors = hunarGharTextFieldColors(),
                )
                Button(
                  onClick = {
                    if (comment.trim().length < 2) {
                      error = "Please write at least 2 characters."
                    } else {
                      error = null
                      viewModel.submitReview(
                        product = product,
                        enquiryId = eligibleEnquiry.id,
                        customerName = currentUser?.fullName ?: "Customer",
                        rating = rating,
                        comment = comment.trim(),
                      ) {
                        comment = ""
                      }
                    }
                  },
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
                ) {
                  Text("Submit Verified Review")
                }
              }
            }
          }
        }
      }

      items(reviews, key = { it.id }) { rev ->
        ReviewCard(review = rev)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellerPublicProfileScreen(
  sellerId: String,
  viewModel: HunarGharViewModel,
  favoriteIds: Set<String>,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenReport: (targetType: String, targetId: String, targetTitle: String) -> Unit,
) {
  val context = LocalContext.current
  val profileState by remember(sellerId) { viewModel.observeSellerProfile(sellerId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)
  val listingsState by remember(sellerId) { viewModel.observeSellerListings(sellerId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)
  val reviewsState by remember(sellerId) { viewModel.observeSellerReviews(sellerId) }
    .collectAsStateWithLifecycle(initialValue = UiState.Loading)

  val profile = (profileState as? UiState.Success)?.data
  val listings = (listingsState as? UiState.Success)?.data ?: emptyList()
  val reviews = (reviewsState as? UiState.Success)?.data ?: emptyList()

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = profile?.businessName ?: "Seller Profile",
      onBack = onBack,
      actions = {
        if (profile != null) {
          IconButton(onClick = { onOpenReport("seller", profile.sellerId, profile.businessName) }) {
            Icon(Icons.Filled.Flag, contentDescription = "Report seller", tint = SoftRoseError)
          }
        }
      },
    )

    when (profileState) {
      is UiState.Loading -> LoadingStateView("Loading seller shop...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Storefront, "Error", (profileState as UiState.Error).message)
      is UiState.Success -> {
        if (profile == null) {
          EmptyStateView(Icons.Filled.Storefront, "Seller Not Found", "This seller profile is unavailable.")
        } else {
          val avg = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item {
              Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  HunarGharImage(
                    imageData = profile.photoUrl,
                    contentDescription = profile.businessName,
                    modifier = Modifier.size(88.dp).clip(CircleShape),
                    fallbackRes = R.drawable.img_hunarg_logo,
                  )
                  Text(profile.businessName, style = MaterialTheme.typography.headlineMedium, color = DarkGreenText)
                  Text("by ${profile.fullName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  RatingStarsRow(rating = avg, count = reviews.size)
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text(
                      text = listOf(profile.area, profile.city).filter { it.isNotBlank() }.joinToString(", "),
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                  if (profile.availability.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(Icons.Filled.Schedule, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                      Text(profile.availability, style = MaterialTheme.typography.bodySmall)
                    }
                  }
                  if (profile.bio.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(profile.bio, style = MaterialTheme.typography.bodyMedium)
                  }
                  if (profile.businessDescription.isNotBlank()) {
                    Text(profile.businessDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  if (profile.skills.isNotEmpty()) {
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                      modifier = Modifier.padding(top = 6.dp),
                    ) {
                      profile.skills.forEach { skill -> StatusBadge(text = skill) }
                    }
                  }

                  // Public contact buttons (only shown if seller opted in)
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (profile.showWhatsapp && profile.publicWhatsapp.isNotBlank()) {
                      Button(
                        onClick = {
                          val url = FormatUtils.whatsAppUrl(profile.publicWhatsapp, "Assalam-o-Alaikum, I found ${profile.businessName} on HunarGhar!")
                          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                      ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp")
                      }
                    }
                    if (profile.showPhone && profile.publicPhone.isNotBlank()) {
                      OutlinedButton(
                        onClick = {
                          context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${profile.publicPhone}")))
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, DarkGreenText),
                      ) {
                        Icon(Icons.Filled.Call, contentDescription = null, tint = DarkGreenText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call", color = DarkGreenText)
                      }
                    }
                    if (profile.showEmail && profile.publicEmail.isNotBlank()) {
                      OutlinedButton(
                        onClick = {
                          context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${profile.publicEmail}")))
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, SubtleOutline),
                      ) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = DarkGreenText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Email", color = DarkGreenText)
                      }
                    }
                  }
                }
              }
            }

            item {
              Text(
                text = "Active Listings (${listings.size})",
                style = MaterialTheme.typography.titleLarge,
                color = DarkGreenText,
              )
            }

            items(listings, key = { it.id }) { item ->
              ProductMarketplaceCard(
                product = item,
                isFavorited = item.id in favoriteIds,
                onToggleFavorite = { viewModel.toggleFavorite(item, item.id in favoriteIds) },
                onClick = { onOpenProduct(item.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ReportListingScreen(
  targetType: String,
  targetId: String,
  targetTitle: String,
  reporterName: String,
  isBusy: Boolean,
  onSubmit: (reason: String, details: String) -> Unit,
  onBack: () -> Unit,
) {
  val reasons = listOf(
    "Misleading description or photos",
    "Incorrect price or hidden charges",
    "Inappropriate or offensive content",
    "Suspected scam or fraud",
    "Counterfeit or prohibited item",
    "Other",
  )
  var selectedReason by remember { mutableStateOf(reasons.first()) }
  var details by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Report ${if (targetType == "seller") "Seller" else "Listing"}", onBack = onBack)

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Reporting: $targetTitle", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          Text(
            "Help keep HunarGhar safe and trustworthy for women entrepreneurs and buyers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(4.dp))
          reasons.forEach { reason ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth().clickable { selectedReason = reason }.padding(vertical = 4.dp),
            ) {
              RadioButton(
                selected = selectedReason == reason,
                onClick = { selectedReason = reason },
                colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary),
              )
              Text(reason, style = MaterialTheme.typography.bodyMedium)
            }
          }
          OutlinedTextField(
            value = details,
            onValueChange = { details = it },
            label = { Text("Additional details (optional)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
        }
      }

      Button(
        onClick = { onSubmit(selectedReason, details.trim()) },
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_report_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Text("Submit Report")
      }
    }
  }
}
