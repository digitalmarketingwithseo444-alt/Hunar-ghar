package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.friendlyFirestoreMessage
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.FavoriteItem
import com.example.data.model.ModerationStatus
import com.example.data.model.NotificationItem
import com.example.data.model.ProductListing
import com.example.data.model.ReportItem
import com.example.data.model.ReportStatus
import com.example.data.model.Review
import com.example.data.model.SellerProfile
import com.example.data.model.SortOption
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.HunarGharRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class SearchFilterState(
  val query: String = "",
  val categoryId: String? = null,
  val city: String? = null,
  val minPrice: Double? = null,
  val maxPrice: Double? = null,
  val onlyAvailable: Boolean = false,
  val sortOption: SortOption = SortOption.NEWEST,
)

class HunarGharViewModel(
  private val repository: HunarGharRepository,
  val currentUserId: String,
  private val currentUserEmail: String?,
  private val isEmailVerified: Boolean,
) : ViewModel() {

  private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val fsError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        emit(UiState.Error(friendlyFirestoreMessage(root).ifBlank { errorFallback }))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading,
      )

  val userAccountState: StateFlow<UiState<UserAccount?>> =
    repository.observeUser(currentUserId).toUiState("Unable to load profile")

  val mySellerProfileState: StateFlow<UiState<SellerProfile?>> =
    repository.observeSellerProfile(currentUserId).toUiState("Unable to load seller profile")

  val approvedProductsState: StateFlow<UiState<List<ProductListing>>> =
    repository.observeApprovedProducts().toUiState("Unable to load marketplace listings")

  val myProductsState: StateFlow<UiState<List<ProductListing>>> =
    repository.observeSellerProducts(currentUserId).toUiState("Unable to load your listings")

  val activeSellersState: StateFlow<UiState<List<SellerProfile>>> =
    repository.observeActiveSellers().toUiState("Unable to load sellers")

  val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
    repository.observeFavorites(currentUserId).toUiState("Unable to load favorites")

  val sellerEnquiriesState: StateFlow<UiState<List<Enquiry>>> =
    repository.observeSellerEnquiries(currentUserId).toUiState("Unable to load enquiries")

  val customerEnquiriesState: StateFlow<UiState<List<Enquiry>>> =
    repository.observeCustomerEnquiries(currentUserId).toUiState("Unable to load sent enquiries")

  val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
    repository.observeNotifications(currentUserId).toUiState("Unable to load notifications")

  private val _isAdmin = MutableStateFlow(false)
  val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

  private val _isAdminMode = MutableStateFlow(false)
  val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

  init {
    viewModelScope.launch {
      val admin = repository.checkIsAdmin(currentUserId, currentUserEmail, isEmailVerified)
      _isAdmin.value = admin
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  val adminUsersState: StateFlow<UiState<List<UserAccount>>> =
    _isAdmin.flatMapLatest { admin ->
      if (!admin) flowOf(emptyList()) else repository.observeAllUsersAdmin()
    }.toUiState("Unable to load users")

  @OptIn(ExperimentalCoroutinesApi::class)
  val adminProductsState: StateFlow<UiState<List<ProductListing>>> =
    _isAdmin.flatMapLatest { admin ->
      if (!admin) flowOf(emptyList()) else repository.observeAllProductsAdmin()
    }.toUiState("Unable to load all listings")

  @OptIn(ExperimentalCoroutinesApi::class)
  val adminReportsState: StateFlow<UiState<List<ReportItem>>> =
    _isAdmin.flatMapLatest { admin ->
      if (!admin) flowOf(emptyList()) else repository.observeAllReportsAdmin()
    }.toUiState("Unable to load reports")

  private val _filterState = MutableStateFlow(SearchFilterState())
  val filterState: StateFlow<SearchFilterState> = _filterState.asStateFlow()

  val filteredProductsState: StateFlow<List<ProductListing>> =
    combine(approvedProductsState, _filterState) { prodState, filter ->
      val list = (prodState as? UiState.Success)?.data ?: emptyList()
      val q = filter.query.trim().lowercase()
      val filtered =
        list.filter { item ->
          val matchesQuery =
            q.isBlank() ||
              item.title.lowercase().contains(q) ||
              item.description.lowercase().contains(q) ||
              item.sellerName.lowercase().contains(q) ||
              item.categoryName.lowercase().contains(q) ||
              item.city.lowercase().contains(q)
          val matchesCat = filter.categoryId == null || item.categoryId == filter.categoryId
          val matchesCity = filter.city == null || item.city.equals(filter.city, ignoreCase = true)
          val matchesMin = filter.minPrice == null || item.pricePkr >= filter.minPrice
          val matchesMax = filter.maxPrice == null || item.pricePkr <= filter.maxPrice
          val matchesAvail = !filter.onlyAvailable || item.availabilityStatus != "out_of_stock"
          matchesQuery && matchesCat && matchesCity && matchesMin && matchesMax && matchesAvail
        }

      when (filter.sortOption) {
        SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt?.seconds ?: 0L }
        SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.pricePkr }
        SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.pricePkr }
        SortOption.MOST_POPULAR -> filtered.sortedByDescending { it.viewsCount }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages = _messages.asSharedFlow()

  fun setAdminMode(enabled: Boolean) {
    if (_isAdmin.value) {
      _isAdminMode.value = enabled
    }
  }

  fun updateSearchQuery(query: String) {
    _filterState.value = _filterState.value.copy(query = query)
  }

  fun updateFilters(
    categoryId: String? = _filterState.value.categoryId,
    city: String? = _filterState.value.city,
    minPrice: Double? = _filterState.value.minPrice,
    maxPrice: Double? = _filterState.value.maxPrice,
    onlyAvailable: Boolean = _filterState.value.onlyAvailable,
    sortOption: SortOption = _filterState.value.sortOption,
  ) {
    _filterState.value = _filterState.value.copy(
      categoryId = categoryId,
      city = city,
      minPrice = minPrice,
      maxPrice = maxPrice,
      onlyAvailable = onlyAvailable,
      sortOption = sortOption,
    )
  }

  fun clearFilters() {
    _filterState.value = SearchFilterState(query = _filterState.value.query)
  }

  fun observeProduct(productId: String): Flow<UiState<ProductListing?>> =
    repository.observeProduct(productId).toUiState("Unable to load product")

  fun observeProductReviews(productId: String): Flow<UiState<List<Review>>> =
    repository.observeProductReviews(productId).toUiState("Unable to load reviews")

  fun observeSellerProfile(sellerId: String): Flow<UiState<SellerProfile?>> =
    repository.observeSellerProfile(sellerId).toUiState("Unable to load seller profile")

  fun observeSellerReviews(sellerId: String): Flow<UiState<List<Review>>> =
    repository.observeSellerReviews(sellerId).toUiState("Unable to load seller reviews")

  fun observeSellerListings(sellerId: String): Flow<UiState<List<ProductListing>>> =
    repository.observeApprovedProducts().map { all -> all.filter { it.sellerId == sellerId } }
      .toUiState("Unable to load seller listings")

  private fun launchAction(
    successMsg: String? = null,
    onSuccess: (() -> Unit)? = null,
    block: suspend () -> Result<Any?>,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = block()
      _isBusy.value = false
      res.fold(
        onSuccess = {
          if (successMsg != null) _messages.tryEmit(successMsg)
          onSuccess?.invoke()
        },
        onFailure = { err ->
          _messages.tryEmit(friendlyFirestoreMessage(err))
        },
      )
    }
  }

  fun registerAccount(
    firstName: String,
    lastName: String,
    email: String,
    phone: String,
    city: String,
    role: UserRole,
    photoUrl: String,
    language: AppLanguage,
    onDone: () -> Unit = {},
  ) {
    launchAction("Welcome to HunarGhar!", onDone) {
      repository.registerUserAccount(firstName, lastName, email, phone, city, role, photoUrl, language)
    }
  }

  fun updateAccount(
    firstName: String,
    lastName: String,
    phone: String,
    city: String,
    photoUrl: String,
    onDone: () -> Unit = {},
  ) {
    launchAction("Profile updated.", onDone) {
      repository.updateUserProfile(firstName, lastName, phone, city, photoUrl)
    }
  }

  fun switchRole(role: UserRole) {
    _isAdminMode.value = false
    launchAction("Switched to ${if (role == UserRole.SELLER) "Seller" else "Customer"} mode.") {
      repository.updateUserRole(role)
    }
  }

  fun syncLanguage(language: AppLanguage) {
    viewModelScope.launch {
      repository.updateUserLanguage(language)
    }
  }

  fun saveSellerProfile(profile: SellerProfile, onDone: () -> Unit = {}) {
    launchAction("Seller storefront saved.", onDone) {
      repository.saveSellerProfile(profile)
    }
  }

  fun saveProduct(
    existingProductId: String?,
    product: ProductListing,
    targetStatus: ModerationStatus,
    onDone: () -> Unit = {},
  ) {
    val msg =
      when {
        targetStatus == ModerationStatus.DRAFT -> "Saved as draft."
        existingProductId != null -> "Listing updated and submitted for review."
        else -> "Listing published for review!"
      }
    launchAction(msg, onDone) {
      repository.createOrUpdateProduct(existingProductId, product, targetStatus)
    }
  }

  fun deleteProduct(productId: String, onDone: () -> Unit = {}) {
    launchAction("Listing deleted.", onDone) {
      repository.deleteProduct(productId)
    }
  }

  fun recordProductView(productId: String) {
    viewModelScope.launch {
      repository.incrementProductView(productId)
    }
  }

  fun toggleFavorite(product: ProductListing, isCurrentlyFav: Boolean) {
    launchAction(if (isCurrentlyFav) "Removed from favorites." else "Saved to favorites.") {
      repository.toggleFavorite(product, isCurrentlyFav)
    }
  }

  fun removeFavorite(productId: String) {
    launchAction("Removed from favorites.") {
      repository.removeFavoriteById(productId)
    }
  }

  fun sendEnquiry(
    product: ProductListing,
    customerName: String,
    customerPhone: String,
    message: String,
    onDone: () -> Unit = {},
  ) {
    launchAction("Enquiry sent to ${product.sellerName}!", onDone) {
      repository.sendEnquiry(product, customerName, customerPhone, message)
    }
  }

  fun markEnquiryStatus(enquiryId: String, status: EnquiryStatus) {
    launchAction("Enquiry marked as ${status.labelEn}.") {
      repository.updateEnquiryStatus(enquiryId, status)
    }
  }

  fun submitReview(
    product: ProductListing,
    enquiryId: String,
    customerName: String,
    rating: Int,
    comment: String,
    onDone: () -> Unit = {},
  ) {
    launchAction("Thank you for your review!", onDone) {
      repository.submitReview(product, enquiryId, customerName, rating, comment)
    }
  }

  fun markNotificationRead(id: String) {
    viewModelScope.launch { repository.markNotificationRead(id) }
  }

  fun deleteNotification(id: String) {
    launchAction("Notification deleted.") { repository.deleteNotification(id) }
  }

  fun clearAllNotifications(ids: List<String>) {
    launchAction("All notifications cleared.") { repository.clearAllNotifications(ids) }
  }

  fun submitReport(
    reporterName: String,
    targetType: String,
    targetId: String,
    targetTitle: String,
    reason: String,
    details: String,
    onDone: () -> Unit = {},
  ) {
    launchAction("Report submitted for moderation review.", onDone) {
      repository.submitReport(reporterName, targetType, targetId, targetTitle, reason, details)
    }
  }

  // Admin actions
  fun adminToggleUserStatus(user: UserAccount) {
    val next = if (user.accountStatus == AccountStatus.ACTIVE) AccountStatus.SUSPENDED else AccountStatus.ACTIVE
    launchAction("User ${if (next == AccountStatus.ACTIVE) "activated" else "suspended"}.") {
      repository.adminSetUserStatus(user.userId, next)
    }
  }

  fun adminApproveProduct(product: ProductListing) {
    launchAction("Listing approved and live.") {
      repository.adminModerateProduct(product, ModerationStatus.APPROVED)
    }
  }

  fun adminRejectProduct(product: ProductListing, reason: String) {
    launchAction("Listing rejected.") {
      repository.adminModerateProduct(product, ModerationStatus.REJECTED, reason)
    }
  }

  fun adminDeleteProduct(productId: String) {
    launchAction("Listing removed.") {
      repository.deleteProduct(productId)
    }
  }

  fun adminResolveReport(reportId: String, status: ReportStatus, notes: String) {
    launchAction("Report updated.") {
      repository.adminUpdateReport(reportId, status, notes)
    }
  }
}
