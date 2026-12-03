package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CategoryInfo
import com.example.data.model.HunarGharCategories
import com.example.data.model.ProductListing
import com.example.data.model.SellerProfile
import com.example.data.model.SortOption
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HunarGharImage
import com.example.ui.components.HunarGharLogoMark
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.LoadingStateView
import com.example.ui.components.ProductMarketplaceCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.ui.viewmodel.UiState
import com.example.util.LocalStrings

@Composable
fun CustomerHomeScreen(
  user: UserAccount?,
  productsState: UiState<List<ProductListing>>,
  sellersState: UiState<List<SellerProfile>>,
  favoriteIds: Set<String>,
  unreadNotifications: Int,
  onOpenSearch: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenCategories: () -> Unit,
  onOpenCategory: (String) -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenSeller: (String) -> Unit,
  onOpenBusinessTips: () -> Unit,
  onToggleFavorite: (ProductListing, Boolean) -> Unit,
) {
  val strings = LocalStrings.current
  val products = (productsState as? UiState.Success)?.data ?: emptyList()
  val sellers = (sellersState as? UiState.Success)?.data ?: emptyList()
  val serviceIds = remember { HunarGharCategories.all.filter { it.isService }.map { it.id }.toSet() }
  val featuredProducts = remember(products) { products.filter { it.categoryId !in serviceIds }.take(8) }
  val popularServices = remember(products) {
    products.filter { it.categoryId in serviceIds }.sortedByDescending { it.viewsCount }.take(8)
  }
  val recentListings = remember(products) { products.take(10) }
  val nearbySellers = remember(sellers, user?.city) {
    val city = user?.city.orEmpty()
    if (city.isBlank()) sellers else sellers.filter { it.city.equals(city, ignoreCase = true) }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(SoftLimeBackground),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // Top Header
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HunarGharLogoMark(size = 44.dp)
            Column {
              Text(
                text = strings.appName,
                style = MaterialTheme.typography.titleLarge,
                color = DarkGreenText,
              )
              Text(
                text = "Assalam-o-Alaikum, ${user?.firstName?.ifBlank { "Friend" } ?: "Friend"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onOpenNotifications,
              modifier = Modifier.testTag("home_notifications_button"),
            ) {
              BadgedBox(
                badge = {
                  if (unreadNotifications > 0) {
                    Badge { Text(unreadNotifications.toString()) }
                  }
                }
              ) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = DarkGreenText)
              }
            }
            IconButton(
              onClick = onOpenProfile,
              modifier = Modifier.testTag("home_profile_button"),
            ) {
              if (!user?.photoUrl.isNullOrBlank()) {
                HunarGharImage(
                  imageData = user!!.photoUrl,
                  contentDescription = "Profile",
                  modifier = Modifier.size(32.dp).clip(CircleShape),
                )
              } else {
                Icon(Icons.Filled.AccountCircle, contentDescription = "Profile", tint = DarkGreenText, modifier = Modifier.size(30.dp))
              }
            }
          }
        }

        Spacer(Modifier.height(12.dp))

        // Search Bar
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = WarmCreamCard,
          border = BorderStroke(1.dp, SubtleOutline),
          shadowElevation = 2.dp,
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenSearch)
            .testTag("home_search_bar"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.Search, contentDescription = "Search", tint = EmeraldPrimary)
            Text(
              text = strings.searchHint,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.Tune, contentDescription = "Filter", tint = DarkGreenText)
          }
        }
      }
    }

    // Promotional Banner
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = "Pakistani women artisans",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  listOf(DeepGreenSecondary.copy(alpha = 0.92f), EmeraldPrimary.copy(alpha = 0.35f))
                )
              )
              .padding(18.dp),
          ) {
            Column(
              modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.75f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                color = WarmCreamCard.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "Made With Skill in Pakistan",
                  style = MaterialTheme.typography.labelSmall,
                  color = DarkGreenText,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
              Text(
                text = strings.supportCta,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = onOpenCategories,
                  colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                  modifier = Modifier.height(36.dp),
                ) {
                  Text("Explore Now", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                  onClick = onOpenBusinessTips,
                  colors = ButtonDefaults.buttonColors(containerColor = WarmCreamCard, contentColor = DarkGreenText),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.height(36.dp),
                ) {
                  Text("Learn & Grow", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }

    // Browse Categories
    item {
      SectionHeaderRow(title = strings.browseCategories, actionText = "See All", onAction = onOpenCategories)
      Spacer(Modifier.height(8.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(HunarGharCategories.all, key = { it.id }) { cat ->
          CategoryPillCard(
            category = cat,
            isUrdu = strings.isUrdu,
            onClick = { onOpenCategory(cat.id) },
          )
        }
      }
    }

    // Loading / Error / Empty marketplace handling
    when (productsState) {
      is UiState.Loading -> {
        item {
          Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            LoadingStateView("Loading marketplace...")
          }
        }
      }
      is UiState.Error -> {
        item {
          EmptyStateView(
            icon = Icons.Filled.Storefront,
            title = "Could not load listings",
            message = productsState.message,
          )
        }
      }
      is UiState.Success -> {
        if (products.isEmpty()) {
          item {
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
              EmptyStateView(
                icon = Icons.Filled.AutoAwesome,
                title = "Marketplace Launching Soon!",
                message = "No approved listings yet. Switch to Seller mode from your Profile to publish your first handmade product or home-based service, or review pending listings in Admin.",
                actionLabel = "Browse Categories",
                onAction = onOpenCategories,
              )
            }
          }
        } else {
          if (featuredProducts.isNotEmpty()) {
            item {
              SectionHeaderRow(title = strings.featuredProducts, actionText = "View All", onAction = onOpenSearch)
              Spacer(Modifier.height(8.dp))
              LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(featuredProducts, key = { it.id }) { item ->
                  ProductMarketplaceCard(
                    product = item,
                    isFavorited = item.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(item, item.id in favoriteIds) },
                    onClick = { onOpenProduct(item.id) },
                    modifier = Modifier.width(210.dp),
                  )
                }
              }
            }
          }

          if (popularServices.isNotEmpty()) {
            item {
              SectionHeaderRow(title = strings.popularServices, actionText = "View All", onAction = onOpenSearch)
              Spacer(Modifier.height(8.dp))
              LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(popularServices, key = { it.id }) { item ->
                  ProductMarketplaceCard(
                    product = item,
                    isFavorited = item.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(item, item.id in favoriteIds) },
                    onClick = { onOpenProduct(item.id) },
                    modifier = Modifier.width(210.dp),
                  )
                }
              }
            }
          }

          item {
            SectionHeaderRow(title = strings.recentlyAdded, actionText = "Search", onAction = onOpenSearch)
            Spacer(Modifier.height(8.dp))
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              recentListings.chunked(2).forEach { pair ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  pair.forEach { product ->
                    ProductMarketplaceCard(
                      product = product,
                      isFavorited = product.id in favoriteIds,
                      onToggleFavorite = { onToggleFavorite(product, product.id in favoriteIds) },
                      onClick = { onOpenProduct(product.id) },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
              }
            }
          }
        }
      }
    }

    // Recommended & Nearby Sellers
    if (sellers.isNotEmpty()) {
      item {
        SectionHeaderRow(title = strings.recommendedSellers)
        Spacer(Modifier.height(8.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(sellers.take(10), key = { it.sellerId }) { seller ->
            SellerHighlightCard(seller = seller, onClick = { onOpenSeller(seller.sellerId) })
          }
        }
      }
    }

    if (nearbySellers.isNotEmpty() && !user?.city.isNullOrBlank()) {
      item {
        SectionHeaderRow(title = "${strings.nearbySellers} (${user?.city})")
        Spacer(Modifier.height(8.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(nearbySellers.take(10), key = { "near_${it.sellerId}" }) { seller ->
            SellerHighlightCard(seller = seller, onClick = { onOpenSeller(seller.sellerId) })
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeaderRow(title: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = title, style = MaterialTheme.typography.titleLarge, color = DarkGreenText)
    if (actionText != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(actionText, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(2.dp))
        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun CategoryPillCard(category: CategoryInfo, isUrdu: Boolean, onClick: () -> Unit) {
  Card(
    modifier = Modifier.width(124.dp).clickable(onClick = onClick).testTag("category_card_${category.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    border = BorderStroke(1.dp, SubtleOutline),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = EmeraldTintContainer,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(categoryIcon(category.id), contentDescription = category.nameEn, tint = EmeraldPrimary)
        }
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = if (isUrdu) category.nameUr else category.nameEn,
        style = MaterialTheme.typography.labelMedium,
        color = DarkGreenText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun SellerHighlightCard(seller: SellerProfile, onClick: () -> Unit) {
  Card(
    modifier = Modifier.width(190.dp).clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    border = BorderStroke(1.dp, SubtleOutline),
  ) {
    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      HunarGharImage(
        imageData = seller.photoUrl,
        contentDescription = seller.businessName,
        modifier = Modifier.size(56.dp).clip(CircleShape),
        fallbackRes = R.drawable.img_hunarg_logo,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        text = seller.businessName,
        style = MaterialTheme.typography.titleSmall,
        color = DarkGreenText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = seller.fullName,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
        Text(seller.city, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
      }
    }
  }
}

@Composable
fun CategoriesScreen(
  productsState: UiState<List<ProductListing>>,
  onOpenCategory: (String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  val strings = LocalStrings.current
  val products = (productsState as? UiState.Success)?.data ?: emptyList()

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = strings.categories, onBack = onBack)
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 160.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      items(HunarGharCategories.all, key = { it.id }) { cat ->
        val count = products.count { it.categoryId == cat.id }
        Card(
          modifier = Modifier.fillMaxWidth().clickable { onOpenCategory(cat.id) },
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
          border = BorderStroke(1.dp, SubtleOutline),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(shape = CircleShape, color = EmeraldTintContainer, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(categoryIcon(cat.id), contentDescription = cat.nameEn, tint = EmeraldPrimary)
                }
              }
              Surface(shape = RoundedCornerShape(50), color = SoftLimeBackground) {
                Text(
                  text = "$count",
                  style = MaterialTheme.typography.labelSmall,
                  color = DarkGreenText,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = if (strings.isUrdu) cat.nameUr else cat.nameEn,
              style = MaterialTheme.typography.titleSmall,
              color = DarkGreenText,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
              text = cat.subtitleEn,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun CategoryProductsScreen(
  categoryId: String,
  productsState: UiState<List<ProductListing>>,
  favoriteIds: Set<String>,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleFavorite: (ProductListing, Boolean) -> Unit,
) {
  val strings = LocalStrings.current
  val category = remember(categoryId) { HunarGharCategories.findById(categoryId) }
  var selectedSort by remember { mutableStateOf(SortOption.NEWEST) }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = if (strings.isUrdu) category?.nameUr ?: strings.categories else category?.nameEn ?: "Category",
      onBack = onBack,
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(SortOption.entries) { sort ->
        FilterChip(
          selected = selectedSort == sort,
          onClick = { selectedSort = sort },
          label = { Text(if (strings.isUrdu) sort.labelUr else sort.labelEn) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EmeraldPrimary,
            selectedLabelColor = PureWhite,
          ),
        )
      }
    }

    when (productsState) {
      is UiState.Loading -> LoadingStateView("Loading listings...")
      is UiState.Error -> EmptyStateView(Icons.Filled.Storefront, "Error", productsState.message)
      is UiState.Success -> {
        val filtered = remember(productsState.data, categoryId, selectedSort) {
          val base = productsState.data.filter { it.categoryId == categoryId }
          when (selectedSort) {
            SortOption.NEWEST -> base.sortedByDescending { it.createdAt?.seconds ?: 0L }
            SortOption.PRICE_LOW_HIGH -> base.sortedBy { it.pricePkr }
            SortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.pricePkr }
            SortOption.MOST_POPULAR -> base.sortedByDescending { it.viewsCount }
          }
        }
        if (filtered.isEmpty()) {
          EmptyStateView(
            icon = categoryIcon(categoryId),
            title = "No listings in this category yet",
            message = "Check back soon or browse other categories across Pakistan.",
            actionLabel = "Back to Categories",
            onAction = onBack,
          )
        } else {
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 168.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(filtered, key = { it.id }) { item ->
              ProductMarketplaceCard(
                product = item,
                isFavorited = item.id in favoriteIds,
                onToggleFavorite = { onToggleFavorite(item, item.id in favoriteIds) },
                onClick = { onOpenProduct(item.id) },
              )
            }
          }
        }
      }
    }
  }
}
