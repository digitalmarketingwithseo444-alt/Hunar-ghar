package com.example.ui.screens.seller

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AvailabilityStatus
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.HunarGharCategories
import com.example.data.model.ModerationStatus
import com.example.data.model.PakistanCities
import com.example.data.model.ProductListing
import com.example.data.model.SellerProfile
import com.example.data.model.UserAccount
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
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun SellerDashboardScreen(
  user: UserAccount?,
  sellerProfile: SellerProfile?,
  myProductsState: UiState<List<ProductListing>>,
  enquiriesState: UiState<List<Enquiry>>,
  unreadNotifications: Int,
  onAddProduct: () -> Unit,
  onOpenMyProducts: () -> Unit,
  onOpenEditSellerProfile: () -> Unit,
  onOpenEnquiries: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenBusinessTips: () -> Unit,
  onOpenPublicShop: () -> Unit,
) {
  val products = (myProductsState as? UiState.Success)?.data ?: emptyList()
  val enquiries = (enquiriesState as? UiState.Success)?.data ?: emptyList()

  val activeCount = products.count { it.moderation == ModerationStatus.APPROVED }
  val totalViews = products.sumOf { it.viewsCount }
  val totalFavs = products.sumOf { it.favoritesCount }
  val unreadEnquiries = enquiries.count { it.enquiryStatus == EnquiryStatus.UNREAD }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(SoftLimeBackground),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          HunarGharImage(
            imageData = sellerProfile?.photoUrl?.ifBlank { user?.photoUrl.orEmpty() }.orEmpty(),
            contentDescription = "Seller avatar",
            modifier = Modifier.size(62.dp).clip(CircleShape),
            fallbackRes = R.drawable.img_hunarg_logo,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Welcome, ${sellerProfile?.fullName?.ifBlank { user?.fullName } ?: user?.fullName ?: "Entrepreneur"}",
              style = MaterialTheme.typography.titleLarge,
              color = PureWhite,
            )
            Text(
              text = sellerProfile?.businessName?.ifBlank { "Set up your HunarGhar Shop" } ?: "Set up your HunarGhar Shop",
              style = MaterialTheme.typography.bodyMedium,
              color = WarmCreamCard.copy(alpha = 0.9f),
            )
            Spacer(Modifier.height(6.dp))
            TextButton(
              onClick = onOpenPublicShop,
              contentPadding = PaddingValues(0.dp),
            ) {
              Text("View Public Shopfront →", color = WarmCreamCard, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // 4 Metrics Grid
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardStatCard(
          label = "Active Listings",
          value = activeCount.toString(),
          icon = Icons.Filled.Inventory2,
          modifier = Modifier.weight(1f),
        )
        DashboardStatCard(
          label = "Product Views",
          value = totalViews.toString(),
          icon = Icons.Filled.Visibility,
          modifier = Modifier.weight(1f),
        )
      }
      Spacer(Modifier.height(12.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardStatCard(
          label = "Enquiries ($unreadEnquiries new)",
          value = enquiries.size.toString(),
          icon = Icons.Filled.MailOutline,
          modifier = Modifier.weight(1f),
        )
        DashboardStatCard(
          label = "Favorites",
          value = totalFavs.toString(),
          icon = Icons.Filled.Favorite,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Primary CTA
    item {
      Button(
        onClick = onAddProduct,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("seller_add_product_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Add New Product or Service", style = MaterialTheme.typography.titleMedium)
      }
    }

    // Quick Actions
    item {
      Text("Manage Your Business", style = MaterialTheme.typography.titleLarge, color = DarkGreenText)
      Spacer(Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DashboardActionTile("My Products", "${products.size} listings", Icons.Filled.Storefront, onOpenMyProducts, Modifier.weight(1f))
          DashboardActionTile("Edit Shop Profile", "Bio & contacts", Icons.Filled.Person, onOpenEditSellerProfile, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DashboardActionTile("Customer Enquiries", "$unreadEnquiries unread", Icons.Filled.MailOutline, onOpenEnquiries, Modifier.weight(1f))
          DashboardActionTile("Notifications", "$unreadNotifications unread", Icons.Filled.Notifications, onOpenNotifications, Modifier.weight(1f))
        }
        DashboardActionTile(
          title = "Business Tips & Learning",
          subtitle = "Pricing, photos, WhatsApp Business & marketing guides",
          icon = Icons.Filled.Lightbulb,
          onClick = onOpenBusinessTips,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun DashboardStatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    border = BorderStroke(1.dp, SubtleOutline),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Surface(shape = CircleShape, color = EmeraldTintContainer, modifier = Modifier.size(36.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
        }
      }
      Spacer(Modifier.height(10.dp))
      Text(value, style = MaterialTheme.typography.headlineSmall, color = DarkGreenText, fontWeight = FontWeight.Bold)
      Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun DashboardActionTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    border = BorderStroke(1.dp, SubtleOutline),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(shape = CircleShape, color = EmeraldTintContainer, modifier = Modifier.size(40.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
        }
      }
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
      }
    }
  }
}

@Composable
fun SellerProductsScreen(
  myProductsState: UiState<List<ProductListing>>,
  onAddProduct: () -> Unit,
  onEditProduct: (String) -> Unit,
  onOpenProduct: (String) -> Unit,
  onDeleteProduct: (String) -> Unit,
) {
  var filterStatus by remember { mutableStateOf<ModerationStatus?>(null) }
  var deleteTarget by remember { mutableStateOf<ProductListing?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = "My Products & Services",
      actions = {
        IconButton(onClick = onAddProduct) {
          Icon(Icons.Filled.Add, contentDescription = "Add product", tint = DarkGreenText)
        }
      },
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        FilterChip(
          selected = filterStatus == null,
          onClick = { filterStatus = null },
          label = { Text("All") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
      items(ModerationStatus.entries) { st ->
        FilterChip(
          selected = filterStatus == st,
          onClick = { filterStatus = st },
          label = { Text(st.labelEn) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
        )
      }
    }

    when (myProductsState) {
      is UiState.Loading -> LoadingStateView("Loading your listings...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Storefront, "Error", myProductsState.message)
      is UiState.Success -> {
        val list = remember(myProductsState.data, filterStatus) {
          val all = myProductsState.data
          if (filterStatus == null) all else all.filter { it.moderation == filterStatus }
        }
        if (list.isEmpty()) {
          EmptyStateView(
            icon = Icons.Filled.Storefront,
            title = "No listings here yet",
            message = "Create your first handmade product or home-based service listing to reach customers across Pakistan.",
            actionLabel = "Add New Listing",
            onAction = onAddProduct,
          )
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
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    HunarGharImage(
                      imageData = item.primaryImage,
                      contentDescription = item.title,
                      modifier = Modifier.size(76.dp).clip(MaterialTheme.shapes.small).clickable { onOpenProduct(item.id) },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = item.title,
                          style = MaterialTheme.typography.titleMedium,
                          color = DarkGreenText,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f),
                        )
                        StatusBadge(
                          text = item.moderation.labelEn,
                          containerColor = when (item.moderation) {
                            ModerationStatus.APPROVED -> EmeraldTintContainer
                            ModerationStatus.REJECTED -> SoftRoseContainer
                            else -> Color(0xFFFFF0C2)
                          },
                          textColor = if (item.moderation == ModerationStatus.REJECTED) SoftRoseError else DarkGreenText,
                        )
                      }
                      Text(FormatUtils.formatPkr(item.pricePkr), style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
                      Text("${item.viewsCount} views • ${item.favoritesCount} favorites", style = MaterialTheme.typography.bodySmall)
                      if (item.moderation == ModerationStatus.REJECTED && item.rejectionReason.isNotBlank()) {
                        Text("Reason: ${item.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = SoftRoseError)
                      }
                    }
                  }
                  Spacer(Modifier.height(10.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = { onEditProduct(item.id) },
                      modifier = Modifier.weight(1f),
                      border = BorderStroke(1.dp, EmeraldPrimary),
                    ) {
                      Icon(Icons.Filled.Edit, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Edit", color = EmeraldPrimary)
                    }
                    OutlinedButton(
                      onClick = { deleteTarget = item },
                      modifier = Modifier.weight(1f),
                      border = BorderStroke(1.dp, SoftRoseError),
                    ) {
                      Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = SoftRoseError, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Delete", color = SoftRoseError)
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

  if (deleteTarget != null) {
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text("Delete Listing?") },
      text = { Text("Are you sure you want to permanently delete \"${deleteTarget!!.title}\"?") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteProduct(deleteTarget!!.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = SoftRoseError),
        ) { Text("Delete") }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
fun AddEditProductScreen(
  existingProduct: ProductListing?,
  sellerProfile: SellerProfile?,
  user: UserAccount?,
  isBusy: Boolean,
  onSaveProduct: (existingId: String?, product: ProductListing, status: ModerationStatus) -> Unit,
  onDeleteProduct: (String) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEdit = existingProduct != null

  var title by remember(existingProduct?.id) { mutableStateOf(existingProduct?.title.orEmpty()) }
  var description by remember(existingProduct?.id) { mutableStateOf(existingProduct?.description.orEmpty()) }
  var selectedCategory by remember(existingProduct?.id) {
    mutableStateOf(
      HunarGharCategories.findById(existingProduct?.categoryId.orEmpty())
        ?: HunarGharCategories.all.first()
    )
  }
  var categoryDropdown by remember { mutableStateOf(false) }
  var priceText by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.pricePkr?.toLong()?.takeIf { it > 0 }?.toString().orEmpty())
  }
  var selectedCity by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.city ?: sellerProfile?.city ?: user?.city ?: "Lahore")
  }
  var cityDropdown by remember { mutableStateOf(false) }
  var deliveryAvailable by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.deliveryAvailable ?: true)
  }
  var deliveryInfo by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.deliveryInfo ?: "Cash on delivery / Courier available")
  }
  var availability by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.availability ?: AvailabilityStatus.AVAILABLE)
  }
  var publicPhone by remember(existingProduct?.id) {
    mutableStateOf(
      existingProduct?.publicPhone
        ?: if (sellerProfile?.showPhone == true) sellerProfile.publicPhone else user?.phone.orEmpty()
    )
  }
  var publicWhatsapp by remember(existingProduct?.id) {
    mutableStateOf(
      existingProduct?.publicWhatsapp
        ?: if (sellerProfile?.showWhatsapp == true) sellerProfile.publicWhatsapp else user?.phone.orEmpty()
    )
  }
  var images by remember(existingProduct?.id) {
    mutableStateOf(existingProduct?.images ?: emptyList())
  }
  var isCompressing by remember { mutableStateOf(false) }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var showPreviewDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
  ) { uris ->
    if (uris.isNotEmpty()) {
      scope.launch {
        isCompressing = true
        val converted = uris.mapNotNull { ImageUtils.uriToCompressedDataUri(context, it) }
        images = (images + converted).take(4)
        isCompressing = false
      }
    }
  }

  fun validateAndBuild(): ProductListing? {
    val cleanTitle = title.trim()
    val cleanDesc = description.trim()
    val price = priceText.toDoubleOrNull()
    when {
      cleanTitle.length < 2 -> {
        errorMsg = "Product or service name must be at least 2 characters."
        return null
      }
      cleanDesc.length < 5 -> {
        errorMsg = "Please provide a detailed description (at least 5 characters)."
        return null
      }
      price == null || price < 0 -> {
        errorMsg = "Please enter a valid price in PKR."
        return null
      }
      else -> {
        errorMsg = null
        return ProductListing(
          id = existingProduct?.id.orEmpty(),
          sellerId = user?.userId ?: sellerProfile?.sellerId.orEmpty(),
          sellerName = sellerProfile?.businessName?.ifBlank { sellerProfile.fullName }
            ?: user?.fullName ?: "HunarGhar Seller",
          sellerPhotoUrl = sellerProfile?.photoUrl?.ifBlank { user?.photoUrl.orEmpty() }.orEmpty(),
          title = cleanTitle,
          description = cleanDesc,
          categoryId = selectedCategory.id,
          categoryName = selectedCategory.nameEn,
          pricePkr = price,
          city = selectedCity,
          deliveryAvailable = deliveryAvailable,
          deliveryInfo = deliveryInfo.trim(),
          availabilityStatus = availability.wireValue,
          images = images,
          publicPhone = publicPhone.trim(),
          publicWhatsapp = publicWhatsapp.trim(),
          publicEmail = if (sellerProfile?.showEmail == true) sellerProfile.publicEmail else "",
        )
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = if (isEdit) "Edit Listing" else "Add New Product / Service",
      onBack = onBack,
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (errorMsg != null) {
        Surface(color = SoftRoseContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
          Text(errorMsg!!, color = SoftRoseError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
        }
      }

      // Image Upload Section (Zero-permission Photo Picker)
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Product Photos (${images.size}/4)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
            OutlinedButton(
              onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              enabled = !isCompressing && images.size < 4,
              border = BorderStroke(1.dp, EmeraldPrimary),
            ) {
              if (isCompressing) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = EmeraldPrimary)
              } else {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Photos", color = EmeraldPrimary)
              }
            }
          }
          if (images.isEmpty()) {
            Text(
              "Upload up to 4 clear photos from your gallery. Natural daylight photos get 3x more enquiries!",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(images.indices.toList()) { idx ->
                Box(modifier = Modifier.size(92.dp)) {
                  HunarGharImage(
                    imageData = images[idx],
                    contentDescription = "Selected photo ${idx + 1}",
                    modifier = Modifier.fillMaxSize().clip(MaterialTheme.shapes.small),
                  )
                  Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp).clickable {
                      images = images.toMutableList().also { it.removeAt(idx) }
                    },
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = PureWhite, modifier = Modifier.size(14.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Details Form
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Product or Service Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("product_title_input"),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description *") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth().testTag("product_desc_input"),
            colors = hunarGharTextFieldColors(),
          )

          // Category Picker
          Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = selectedCategory.nameEn,
              onValueChange = {},
              readOnly = true,
              enabled = false,
              label = { Text("Category *") },
              trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = SubtleOutline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = EmeraldPrimary,
              ),
            )
            Box(modifier = Modifier.matchParentSize().clickable { categoryDropdown = true })
            DropdownMenu(expanded = categoryDropdown, onDismissRequest = { categoryDropdown = false }) {
              HunarGharCategories.all.forEach { cat ->
                DropdownMenuItem(
                  text = { Text(cat.nameEn) },
                  onClick = {
                    selectedCategory = cat
                    categoryDropdown = false
                  },
                )
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = priceText,
              onValueChange = { priceText = it.filter { c -> c.isDigit() } },
              label = { Text("Price (PKR) *") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("product_price_input"),
              colors = hunarGharTextFieldColors(),
            )
            Box(modifier = Modifier.weight(1f)) {
              OutlinedTextField(
                value = selectedCity,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("City *") },
                trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                  disabledTextColor = MaterialTheme.colorScheme.onSurface,
                  disabledBorderColor = SubtleOutline,
                  disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  disabledTrailingIconColor = EmeraldPrimary,
                ),
              )
              Box(modifier = Modifier.matchParentSize().clickable { cityDropdown = true })
              DropdownMenu(expanded = cityDropdown, onDismissRequest = { cityDropdown = false }) {
                PakistanCities.list.forEach { city ->
                  DropdownMenuItem(
                    text = { Text(city) },
                    onClick = {
                      selectedCity = city
                      cityDropdown = false
                    },
                  )
                }
              }
            }
          }

          Text("Availability Status", style = MaterialTheme.typography.labelLarge, color = DarkGreenText)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AvailabilityStatus.entries) { status ->
              FilterChip(
                selected = availability == status,
                onClick = { availability = status },
                label = { Text(status.labelEn) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Delivery Available", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
            Switch(
              checked = deliveryAvailable,
              onCheckedChange = { deliveryAvailable = it },
              colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
            )
          }
          if (deliveryAvailable) {
            OutlinedTextField(
              value = deliveryInfo,
              onValueChange = { deliveryInfo = it },
              label = { Text("Delivery Details") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              colors = hunarGharTextFieldColors(),
            )
          }

          OutlinedTextField(
            value = publicPhone,
            onValueChange = { publicPhone = it },
            label = { Text("Public Contact Phone (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = publicWhatsapp,
            onValueChange = { publicWhatsapp = it },
            label = { Text("Public WhatsApp Number (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
        }
      }

      // Action Buttons: Preview, Save Draft, Publish / Update, Delete
      OutlinedButton(
        onClick = { if (validateAndBuild() != null) showPreviewDialog = true },
        modifier = Modifier.fillMaxWidth().height(48.dp),
        border = BorderStroke(1.dp, EmeraldPrimary),
      ) {
        Icon(Icons.Filled.Preview, contentDescription = null, tint = EmeraldPrimary)
        Spacer(Modifier.width(8.dp))
        Text("Preview Listing Before Publishing", color = EmeraldPrimary)
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = {
            validateAndBuild()?.let { built ->
              onSaveProduct(existingProduct?.id, built, ModerationStatus.DRAFT)
            }
          },
          enabled = !isBusy,
          modifier = Modifier.weight(1f).height(50.dp).testTag("save_draft_button"),
          border = BorderStroke(1.dp, DarkGreenText),
        ) {
          Text("Save Draft", color = DarkGreenText)
        }
        Button(
          onClick = {
            validateAndBuild()?.let { built ->
              onSaveProduct(existingProduct?.id, built, ModerationStatus.PENDING)
            }
          },
          enabled = !isBusy,
          modifier = Modifier.weight(1.4f).height(50.dp).testTag("publish_listing_button"),
          colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
        ) {
          Text(if (isEdit) "Update Listing" else "Publish Listing")
        }
      }

      if (isEdit && existingProduct != null) {
        OutlinedButton(
          onClick = { showDeleteDialog = true },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          border = BorderStroke(1.dp, SoftRoseError),
        ) {
          Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = SoftRoseError)
          Spacer(Modifier.width(6.dp))
          Text("Delete Listing", color = SoftRoseError)
        }
      }
    }
  }

  if (showPreviewDialog) {
    val preview = validateAndBuild()
    if (preview != null) {
      AlertDialog(
        onDismissRequest = { showPreviewDialog = false },
        title = { Text("Listing Preview") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (preview.primaryImage.isNotBlank()) {
              HunarGharImage(
                imageData = preview.primaryImage,
                contentDescription = preview.title,
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.small),
              )
            }
            Text(preview.title, style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
            Text(FormatUtils.formatPkr(preview.pricePkr), style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
            Text("${preview.categoryName} • ${preview.city}", style = MaterialTheme.typography.bodySmall)
            Text(preview.description, style = MaterialTheme.typography.bodySmall)
          }
        },
        confirmButton = {
          Button(
            onClick = {
              showPreviewDialog = false
              onSaveProduct(existingProduct?.id, preview, ModerationStatus.PENDING)
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
          ) { Text("Publish Now") }
        },
        dismissButton = {
          TextButton(onClick = { showPreviewDialog = false }) { Text("Back to Edit") }
        },
      )
    }
  }

  if (showDeleteDialog && existingProduct != null) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete Listing?") },
      text = { Text("Permanently remove \"${existingProduct.title}\"?") },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            onDeleteProduct(existingProduct.id)
          },
          colors = ButtonDefaults.buttonColors(containerColor = SoftRoseError),
        ) { Text("Delete") }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
fun SellerProfileEditScreen(
  user: UserAccount?,
  existingProfile: SellerProfile?,
  isBusy: Boolean,
  onSave: (SellerProfile) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var fullName by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.fullName ?: user?.fullName.orEmpty())
  }
  var businessName by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.businessName ?: "${user?.firstName ?: "My"} Crafts")
  }
  var city by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.city ?: user?.city ?: "Lahore")
  }
  var cityExpanded by remember { mutableStateOf(false) }
  var area by remember(existingProfile?.sellerId) { mutableStateOf(existingProfile?.area.orEmpty()) }
  var bio by remember(existingProfile?.sellerId) { mutableStateOf(existingProfile?.bio.orEmpty()) }
  var skillsText by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.skills?.joinToString(", ").orEmpty())
  }
  var businessDescription by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.businessDescription.orEmpty())
  }
  var availability by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.availability ?: "Mon - Sat, 10 AM - 6 PM")
  }
  var publicPhone by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.publicPhone ?: user?.phone.orEmpty())
  }
  var publicWhatsapp by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.publicWhatsapp ?: user?.phone.orEmpty())
  }
  var publicEmail by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.publicEmail ?: user?.email.orEmpty())
  }
  var showPhone by remember(existingProfile?.sellerId) { mutableStateOf(existingProfile?.showPhone ?: true) }
  var showWhatsapp by remember(existingProfile?.sellerId) { mutableStateOf(existingProfile?.showWhatsapp ?: true) }
  var showEmail by remember(existingProfile?.sellerId) { mutableStateOf(existingProfile?.showEmail ?: false) }
  var photoUrl by remember(existingProfile?.sellerId) {
    mutableStateOf(existingProfile?.photoUrl ?: user?.photoUrl.orEmpty())
  }
  var error by remember { mutableStateOf<String?>(null) }

  val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        ImageUtils.uriToCompressedDataUri(context, uri)?.let { photoUrl = it }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Seller Business Profile", onBack = onBack)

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
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HunarGharImage(
            imageData = photoUrl,
            contentDescription = "Business photo",
            modifier = Modifier.size(88.dp).clip(CircleShape),
            fallbackRes = R.drawable.img_hunarg_logo,
          )
          OutlinedButton(
            onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            border = BorderStroke(1.dp, EmeraldPrimary),
          ) {
            Text("Change Shop Photo", color = EmeraldPrimary)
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
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = businessName,
            onValueChange = { businessName = it },
            label = { Text("Business / Brand Name *") },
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
              trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = SubtleOutline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
          OutlinedTextField(
            value = area,
            onValueChange = { area = it },
            label = { Text("Neighbourhood / Area") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Short Biography") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = skillsText,
            onValueChange = { skillsText = it },
            label = { Text("Skills & Expertise (comma separated)") },
            placeholder = { Text("Hand Embroidery, Bridal Stitching, Phulkari") },
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = businessDescription,
            onValueChange = { businessDescription = it },
            label = { Text("Business Description") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          OutlinedTextField(
            value = availability,
            onValueChange = { availability = it },
            label = { Text("Working Availability") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
        }
      }

      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Contact Visibility Settings", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          Text(
            "Only contact details with visibility turned ON will appear to customers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = publicPhone,
            onValueChange = { publicPhone = it },
            label = { Text("Phone Number (+92)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Phone publicly", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showPhone, onCheckedChange = { showPhone = it }, colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary))
          }
          OutlinedTextField(
            value = publicWhatsapp,
            onValueChange = { publicWhatsapp = it },
            label = { Text("WhatsApp Number (+92)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show WhatsApp button publicly", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showWhatsapp, onCheckedChange = { showWhatsapp = it }, colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary))
          }
          OutlinedTextField(
            value = publicEmail,
            onValueChange = { publicEmail = it },
            label = { Text("Email Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = hunarGharTextFieldColors(),
          )
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Email publicly", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showEmail, onCheckedChange = { showEmail = it }, colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary))
          }
        }
      }

      Button(
        onClick = {
          if (fullName.isBlank() || businessName.isBlank()) {
            error = "Full name and business name are required."
          } else {
            error = null
            onSave(
              SellerProfile(
                sellerId = user?.userId.orEmpty(),
                fullName = fullName.trim(),
                businessName = businessName.trim(),
                city = city,
                area = area.trim(),
                bio = bio.trim(),
                skills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                businessDescription = businessDescription.trim(),
                availability = availability.trim(),
                photoUrl = photoUrl,
                publicPhone = if (showPhone) publicPhone.trim() else "",
                publicWhatsapp = if (showWhatsapp) publicWhatsapp.trim() else "",
                publicEmail = if (showEmail) publicEmail.trim() else "",
                showPhone = showPhone,
                showWhatsapp = showWhatsapp,
                showEmail = showEmail,
              )
            )
          }
        },
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_seller_profile_button"),
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Text("Save Business Profile")
      }
    }
  }
}
