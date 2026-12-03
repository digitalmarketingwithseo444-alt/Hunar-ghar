package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ProductListing
import com.example.ui.theme.AmberStar
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.util.FormatUtils
import com.example.util.ImageUtils

@Composable
fun HunarGharLogoMark(size: Dp = 56.dp, modifier: Modifier = Modifier) {
  Image(
    painter = painterResource(id = R.drawable.img_hunarg_logo),
    contentDescription = "HunarGhar Logo",
    modifier = modifier.size(size).clip(CircleShape),
    contentScale = ContentScale.Crop,
  )
}

@Composable
fun HunarGharImage(
  imageData: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  fallbackRes: Int = R.drawable.img_onboarding_craft,
) {
  if (imageData.startsWith("data:image/")) {
    val bmp = remember(imageData) { ImageUtils.decodeDataUriToBitmap(imageData) }
    if (bmp != null) {
      Image(
        bitmap = bmp,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
      )
      return
    }
  } else if (imageData.startsWith("http://") || imageData.startsWith("https://")) {
    AsyncImage(
      model = imageData,
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale,
      placeholder = painterResource(fallbackRes),
      error = painterResource(fallbackRes),
    )
    return
  }

  Image(
    painter = painterResource(id = fallbackRes),
    contentDescription = contentDescription,
    modifier = modifier,
    contentScale = contentScale,
  )
}

fun categoryIcon(categoryId: String): ImageVector = when (categoryId) {
  "clothing_stitching" -> Icons.Filled.Checkroom
  "handmade_crafts" -> Icons.Filled.Handyman
  "embroidery_crochet" -> Icons.Filled.Brush
  "homemade_food" -> Icons.Filled.Restaurant
  "baking_cakes" -> Icons.Filled.Cake
  "jewellery_making" -> Icons.Filled.Diamond
  "beauty_makeup" -> Icons.Filled.FaceRetouchingNatural
  "mehndi_services" -> Icons.Filled.Spa
  "home_decoration" -> Icons.Filled.Weekend
  "art_painting" -> Icons.Filled.Palette
  "tutoring_education" -> Icons.Filled.School
  "graphic_designing" -> Icons.Filled.DesignServices
  "digital_marketing" -> Icons.Filled.Campaign
  "freelancing_services" -> Icons.Filled.Code
  else -> Icons.Filled.HomeRepairService
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunarGharTopBar(
  title: String,
  onBack: (() -> Unit)? = null,
  actions: @Composable () -> Unit = {},
) {
  CenterAlignedTopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = DarkGreenText,
      )
    },
    navigationIcon = {
      if (onBack != null) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Navigate back",
            tint = DarkGreenText,
          )
        }
      }
    },
    actions = { actions() },
    windowInsets = WindowInsets(0),
    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
      containerColor = MaterialTheme.colorScheme.background,
    ),
  )
}

@Composable
fun ProductMarketplaceCard(
  product: ProductListing,
  isFavorited: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("product_card_${product.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, SubtleOutline.copy(alpha = 0.6f)),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
        HunarGharImage(
          imageData = product.primaryImage,
          contentDescription = product.title,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          shape = CircleShape,
          color = PureWhite.copy(alpha = 0.92f),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp),
        ) {
          IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.size(40.dp).testTag("favorite_toggle_${product.id}"),
          ) {
            Icon(
              imageVector = if (isFavorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
              contentDescription = if (isFavorited) "Remove from favorites" else "Add to favorites",
              tint = if (isFavorited) Color(0xFFD32F2F) else DarkGreenText,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldPrimary.copy(alpha = 0.92f),
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp),
        ) {
          Text(
            text = product.categoryName,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = product.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = FormatUtils.formatPkr(product.pricePkr),
          style = MaterialTheme.typography.titleSmall,
          color = EmeraldPrimary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = product.sellerName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(Modifier.height(2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = product.city,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.height(10.dp))
        Button(
          onClick = onClick,
          modifier = Modifier.fillMaxWidth().height(40.dp),
          shape = MaterialTheme.shapes.small,
          colors = ButtonDefaults.buttonColors(
            containerColor = DarkBlackButton,
            contentColor = PureWhite,
          ),
        ) {
          Text("View Details", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

@Composable
fun RatingStarsRow(rating: Double, count: Int, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Star,
      contentDescription = "Rating",
      tint = AmberStar,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = if (count > 0) String.format("%.1f (%d)", rating, count) else "New",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = DarkGreenText,
    )
  }
}

@Composable
fun StatusBadge(text: String, containerColor: Color = EmeraldTintContainer, textColor: Color = DarkGreenText) {
  Surface(
    shape = RoundedCornerShape(50),
    color = containerColor,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  message: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = EmeraldTintContainer,
      modifier = Modifier.size(72.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = EmeraldPrimary,
          modifier = Modifier.size(36.dp),
        )
      }
    }
    Spacer(Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = DarkGreenText,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(16.dp))
      Button(
        onClick = onAction,
        colors = ButtonDefaults.buttonColors(
          containerColor = DarkBlackButton,
          contentColor = PureWhite,
        ),
        shape = MaterialTheme.shapes.small,
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun LoadingStateView(message: String = "Loading...", modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      CircularProgressIndicator(color = EmeraldPrimary)
      Spacer(Modifier.height(12.dp))
      Text(message, style = MaterialTheme.typography.bodyMedium, color = DarkGreenText)
    }
  }
}
