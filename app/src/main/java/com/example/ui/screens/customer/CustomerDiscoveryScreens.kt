package com.example.ui.screens.customer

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FavoriteItem
import com.example.data.model.HunarGharCategories
import com.example.data.model.PakistanCities
import com.example.data.model.ProductListing
import com.example.data.model.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HunarGharImage
import com.example.ui.components.HunarGharTopBar
import com.example.ui.components.LoadingStateView
import com.example.ui.components.ProductMarketplaceCard
import com.example.ui.screens.auth.hunarGharTextFieldColors
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.SoftRoseError
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.WarmCreamCard
import com.example.ui.viewmodel.SearchFilterState
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils
import com.example.util.LocalStrings

@Composable
fun SearchResultsScreen(
  filterState: SearchFilterState,
  results: List<ProductListing>,
  favoriteIds: Set<String>,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
  onClearFilters: () -> Unit,
  onOpenFilters: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleFavorite: (ProductListing, Boolean) -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalStrings.current

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(
      title = "Search Marketplace",
      onBack = onBack,
      actions = {
        IconButton(onClick = onOpenFilters, modifier = Modifier.testTag("open_filters_button")) {
          Icon(Icons.Filled.Tune, contentDescription = "Filters", tint = DarkGreenText)
        }
      },
    )

    OutlinedTextField(
      value = filterState.query,
      onValueChange = onQueryChange,
      placeholder = { Text("Product, service, seller, category, or city...") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
      trailingIcon = {
        if (filterState.query.isNotEmpty()) {
          IconButton(onClick = { onQueryChange("") }) {
            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
          }
        }
      },
      singleLine = true,
      shape = MaterialTheme.shapes.medium,
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = WarmCreamCard,
        unfocusedContainerColor = WarmCreamCard,
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = SubtleOutline,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .testTag("search_input_field"),
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(SortOption.entries) { sort ->
        FilterChip(
          selected = filterState.sortOption == sort,
          onClick = { onSortChange(sort) },
          label = { Text(if (strings.isUrdu) sort.labelUr else sort.labelEn) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EmeraldPrimary,
            selectedLabelColor = PureWhite,
          ),
        )
      }
    }

    val hasActiveFilter =
      filterState.categoryId != null ||
        filterState.city != null ||
        filterState.minPrice != null ||
        filterState.maxPrice != null ||
        filterState.onlyAvailable

    if (hasActiveFilter) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Filters active (${results.size} found)",
          style = MaterialTheme.typography.labelMedium,
          color = EmeraldPrimary,
        )
        OutlinedButton(onClick = onClearFilters, border = BorderStroke(1.dp, SubtleOutline)) {
          Text("Reset Filters", style = MaterialTheme.typography.labelSmall, color = DarkGreenText)
        }
      }
    }

    if (results.isEmpty()) {
      EmptyStateView(
        icon = Icons.Filled.SearchOff,
        title = "No matching listings found",
        message = "Try searching with a different keyword, city, or clearing active filters.",
        actionLabel = "Clear Filters",
        onAction = {
          onQueryChange("")
          onClearFilters()
        },
      )
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(results, key = { it.id }) { item ->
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterScreen(
  currentFilter: SearchFilterState,
  onApply: (categoryId: String?, city: String?, minPrice: Double?, maxPrice: Double?, onlyAvailable: Boolean, sortOption: SortOption) -> Unit,
  onReset: () -> Unit,
  onBack: () -> Unit,
) {
  var selectedCategoryId by remember { mutableStateOf(currentFilter.categoryId) }
  var selectedCity by remember { mutableStateOf(currentFilter.city) }
  var cityDropdown by remember { mutableStateOf(false) }
  var minPriceText by remember { mutableStateOf(currentFilter.minPrice?.toLong()?.toString().orEmpty()) }
  var maxPriceText by remember { mutableStateOf(currentFilter.maxPrice?.toLong()?.toString().orEmpty()) }
  var onlyAvailable by remember { mutableStateOf(currentFilter.onlyAvailable) }
  var sortOption by remember { mutableStateOf(currentFilter.sortOption) }

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = "Filter & Sort", onBack = onBack)

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Sort By", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SortOption.entries.forEach { option ->
              FilterChip(
                selected = sortOption == option,
                onClick = { sortOption = option },
                label = { Text(option.labelEn) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
              )
            }
          }
        }
      }

      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("City (Pakistan)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = selectedCity ?: "All Cities",
              onValueChange = {},
              readOnly = true,
              enabled = false,
              leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
              trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = SubtleOutline,
                disabledLeadingIconColor = EmeraldPrimary,
                disabledTrailingIconColor = EmeraldPrimary,
              ),
            )
            Box(modifier = Modifier.matchParentSize().clickable { cityDropdown = true })
            DropdownMenu(expanded = cityDropdown, onDismissRequest = { cityDropdown = false }) {
              DropdownMenuItem(
                text = { Text("All Cities") },
                onClick = {
                  selectedCity = null
                  cityDropdown = false
                },
              )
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

          Text("Price Range (PKR)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = minPriceText,
              onValueChange = { minPriceText = it.filter { ch -> ch.isDigit() } },
              label = { Text("Min PKR") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
              colors = hunarGharTextFieldColors(),
            )
            OutlinedTextField(
              value = maxPriceText,
              onValueChange = { maxPriceText = it.filter { ch -> ch.isDigit() } },
              label = { Text("Max PKR") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
              colors = hunarGharTextFieldColors(),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Available Listings Only", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
              Text("Hide out-of-stock products", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
              checked = onlyAvailable,
              onCheckedChange = { onlyAvailable = it },
              colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
            )
          }
        }
      }

      Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = WarmCreamCard)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Category", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = selectedCategoryId == null,
              onClick = { selectedCategoryId = null },
              label = { Text("All Categories") },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
            )
            HunarGharCategories.all.forEach { cat ->
              FilterChip(
                selected = selectedCategoryId == cat.id,
                onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                label = { Text(cat.nameEn) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldPrimary, selectedLabelColor = PureWhite),
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(WarmCreamCard)
        .padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedButton(
        onClick = {
          onReset()
          onBack()
        },
        modifier = Modifier.weight(1f).height(50.dp),
        border = BorderStroke(1.dp, SubtleOutline),
      ) {
        Text("Reset", color = DarkGreenText)
      }
      Button(
        onClick = {
          onApply(
            selectedCategoryId,
            selectedCity,
            minPriceText.toDoubleOrNull(),
            maxPriceText.toDoubleOrNull(),
            onlyAvailable,
            sortOption,
          )
          onBack()
        },
        modifier = Modifier.weight(1.5f).height(50.dp).testTag("apply_filters_button"),
        colors = ButtonDefaults.buttonColors(containerColor = DarkBlackButton, contentColor = PureWhite),
      ) {
        Text("Apply Filters")
      }
    }
  }
}

@Composable
fun FavoritesScreen(
  favoritesState: UiState<List<FavoriteItem>>,
  onOpenProduct: (String) -> Unit,
  onRemoveFavorite: (String) -> Unit,
  onBrowseMarketplace: () -> Unit,
) {
  val strings = LocalStrings.current

  Column(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    HunarGharTopBar(title = strings.favorites)
    when (favoritesState) {
      is UiState.Loading -> LoadingStateView("Loading favorites...")
      is UiState.Error -> EmptyStateView(Icons.Filled.FavoriteBorder, "Error", favoritesState.message)
      is UiState.Success -> {
        val list = favoritesState.data
        if (list.isEmpty()) {
          EmptyStateView(
            icon = Icons.Filled.FavoriteBorder,
            title = "No saved favorites yet",
            message = "Tap the heart icon on any product or service to save it here for quick access.",
            actionLabel = "Explore Marketplace",
            onAction = onBrowseMarketplace,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(list, key = { it.productId }) { fav ->
              Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenProduct(fav.productId) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
                border = BorderStroke(1.dp, SubtleOutline),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  HunarGharImage(
                    imageData = fav.thumbnailUrl,
                    contentDescription = fav.title,
                    modifier = Modifier.size(84.dp).clip(MaterialTheme.shapes.small),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = fav.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = DarkGreenText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = FormatUtils.formatPkr(fav.pricePkr),
                      style = MaterialTheme.typography.titleSmall,
                      color = EmeraldPrimary,
                      fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                      text = "${fav.sellerName} • ${fav.city}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = fav.categoryName,
                      style = MaterialTheme.typography.labelSmall,
                      color = EmeraldPrimary,
                    )
                  }
                  IconButton(onClick = { onRemoveFavorite(fav.productId) }) {
                    Icon(
                      imageVector = Icons.Filled.DeleteOutline,
                      contentDescription = "Remove favorite",
                      tint = SoftRoseError,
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
