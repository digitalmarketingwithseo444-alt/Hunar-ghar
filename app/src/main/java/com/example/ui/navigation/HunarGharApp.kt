package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.EnquiryStatus
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.HunarGharRepository
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminListingsScreen
import com.example.ui.screens.admin.AdminReportsScreen
import com.example.ui.screens.admin.AdminUsersScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.auth.CompleteProfileScreen
import com.example.ui.screens.auth.PendingRegistrationDraft
import com.example.ui.screens.auth.SplashScreen
import com.example.ui.screens.auth.SuspendedAccountScreen
import com.example.ui.screens.auth.attemptAutoSignIn
import com.example.ui.screens.auth.signOutUser
import com.example.ui.screens.customer.CategoriesScreen
import com.example.ui.screens.customer.CategoryProductsScreen
import com.example.ui.screens.customer.CustomerHomeScreen
import com.example.ui.screens.customer.FavoritesScreen
import com.example.ui.screens.customer.FilterScreen
import com.example.ui.screens.customer.ProductDetailsScreen
import com.example.ui.screens.customer.ProductReviewsScreen
import com.example.ui.screens.customer.ReportListingScreen
import com.example.ui.screens.customer.SearchResultsScreen
import com.example.ui.screens.customer.SellerPublicProfileScreen
import com.example.ui.screens.seller.AddEditProductScreen
import com.example.ui.screens.seller.SellerDashboardScreen
import com.example.ui.screens.seller.SellerProductsScreen
import com.example.ui.screens.seller.SellerProfileEditScreen
import com.example.ui.screens.shared.AboutScreen
import com.example.ui.screens.shared.BusinessTipsScreen
import com.example.ui.screens.shared.EnquiriesScreen
import com.example.ui.screens.shared.EnquiryDetailsScreen
import com.example.ui.screens.shared.HelpSupportScreen
import com.example.ui.screens.shared.LanguageSelectionScreen
import com.example.ui.screens.shared.NotificationsScreen
import com.example.ui.screens.shared.PrivacyPolicyScreen
import com.example.ui.screens.shared.SettingsScreen
import com.example.ui.screens.shared.TermsScreen
import com.example.ui.screens.shared.UserProfileScreen
import com.example.ui.screens.shared.EditUserProfileScreen
import com.example.ui.screens.auth.OnboardingScreen
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.WarmCreamCard
import com.example.ui.viewmodel.HunarGharViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.HunarGharStrings
import com.example.util.LocalAppLanguage
import com.example.util.LocalStrings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object Routes {
  const val HOME = "home"
  const val CATEGORIES = "categories"
  const val CATEGORY_PRODUCTS = "category_products/{categoryId}"
  const val SEARCH = "search"
  const val FILTER = "filter"
  const val FAVORITES = "favorites"
  const val NOTIFICATIONS = "notifications"
  const val PRODUCT_DETAILS = "product_details/{productId}"
  const val PRODUCT_REVIEWS = "product_reviews/{productId}"
  const val SELLER_PUBLIC = "seller_public/{sellerId}"
  const val REPORT = "report/{targetType}/{targetId}/{targetTitle}"

  const val SELLER_DASHBOARD = "seller_dashboard"
  const val SELLER_PRODUCTS = "seller_products"
  const val ADD_PRODUCT = "add_product"
  const val EDIT_PRODUCT = "edit_product/{productId}"
  const val SELLER_PROFILE_EDIT = "seller_profile_edit"
  const val BUSINESS_TIPS = "business_tips"

  const val ENQUIRIES = "enquiries"
  const val ENQUIRY_DETAILS = "enquiry_details/{enquiryId}"

  const val ADMIN_DASHBOARD = "admin_dashboard"
  const val ADMIN_USERS = "admin_users"
  const val ADMIN_LISTINGS = "admin_listings"
  const val ADMIN_REPORTS = "admin_reports"

  const val PROFILE = "profile"
  const val EDIT_USER_PROFILE = "edit_user_profile"
  const val SETTINGS = "settings"
  const val LANGUAGE = "language"
  const val HELP = "help"
  const val ABOUT = "about"
  const val PRIVACY = "privacy"
  const val TERMS = "terms"

  fun categoryProducts(categoryId: String) = "category_products/${Uri.encode(categoryId)}"
  fun productDetails(productId: String) = "product_details/${Uri.encode(productId)}"
  fun productReviews(productId: String) = "product_reviews/${Uri.encode(productId)}"
  fun sellerPublic(sellerId: String) = "seller_public/${Uri.encode(sellerId)}"
  fun editProduct(productId: String) = "edit_product/${Uri.encode(productId)}"
  fun enquiryDetails(enquiryId: String) = "enquiry_details/${Uri.encode(enquiryId)}"
  fun report(targetType: String, targetId: String, targetTitle: String) =
    "report/${Uri.encode(targetType)}/${Uri.encode(targetId)}/${Uri.encode(targetTitle.ifBlank { "Listing" })}"
}

private data class NavTabItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val badgeCount: Int = 0,
  val testTag: String,
)

@Composable
fun HunarGharRoot() {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val scope = rememberCoroutineScope()
  val prefsRepo = remember(appContext) { UserPreferencesRepository(appContext) }
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val onboardingCompleted by prefsRepo.onboardingCompleted.collectAsStateWithLifecycle(initialValue = null)
  val language by prefsRepo.language.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
  val rememberMePref by prefsRepo.rememberMe.collectAsStateWithLifecycle(initialValue = null)

  var showSplash by remember { mutableStateOf(true) }
  var pendingDraft by remember { mutableStateOf<PendingRegistrationDraft?>(null) }

  var authUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
  DisposableEffect(Unit) {
    val auth = Firebase.auth
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      authUser = firebaseAuth.currentUser
    }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  var autoSignInAttempted by remember { mutableStateOf(false) }
  LaunchedEffect(rememberMePref) {
    if (rememberMePref != null && !autoSignInAttempted) {
      autoSignInAttempted = true
      if (rememberMePref == true && Firebase.auth.currentUser == null) {
        attemptAutoSignIn(
          context = context,
          credentialManager = credentialManager,
          onAuthSuccess = { authUser = Firebase.auth.currentUser },
          onUnauthenticated = {},
          scope = scope,
        )
      }
    }
  }

  val layoutDir = if (language == AppLanguage.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr
  val strings = remember(language) { HunarGharStrings(isUrdu = language == AppLanguage.URDU) }

  CompositionLocalProvider(
    LocalAppLanguage provides language,
    LocalStrings provides strings,
    LocalLayoutDirection provides layoutDir,
  ) {
    when {
      showSplash -> {
        SplashScreen(onFinished = { showSplash = false })
      }
      onboardingCompleted == null -> {
        Box(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
          LoadingStateView("Starting HunarGhar...")
        }
      }
      onboardingCompleted == false -> {
        OnboardingScreen(
          onComplete = {
            scope.launch { prefsRepo.setOnboardingCompleted(true) }
          }
        )
      }
      authUser == null -> {
        AuthScreen(
          rememberMe = rememberMePref ?: true,
          onRememberMeChanged = { checked ->
            scope.launch { prefsRepo.setRememberMe(checked) }
          },
          onSaveDraft = { draft -> pendingDraft = draft },
          onAuthSuccess = { authUser = Firebase.auth.currentUser },
        )
      }
      else -> {
        val currentFirebaseUser = authUser!!
        key(currentFirebaseUser.uid) {
          val viewModel: HunarGharViewModel = viewModel(
            key = currentFirebaseUser.uid,
            factory = viewModelFactory {
              initializer {
                HunarGharViewModel(
                  repository = HunarGharRepository(appContext),
                  currentUserId = currentFirebaseUser.uid,
                  currentUserEmail = currentFirebaseUser.email,
                  isEmailVerified = currentFirebaseUser.isEmailVerified,
                )
              }
            },
          )

          HunarGharSignedInGate(
            firebaseUser = currentFirebaseUser,
            viewModel = viewModel,
            prefsRepo = prefsRepo,
            currentLanguage = language,
            rememberMe = rememberMePref ?: true,
            pendingDraft = pendingDraft,
            onClearDraft = { pendingDraft = null },
            onSignOut = {
              pendingDraft = null
              signOutUser(credentialManager, scope) {
                authUser = null
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun HunarGharSignedInGate(
  firebaseUser: FirebaseUser,
  viewModel: HunarGharViewModel,
  prefsRepo: UserPreferencesRepository,
  currentLanguage: AppLanguage,
  rememberMe: Boolean,
  pendingDraft: PendingRegistrationDraft?,
  onClearDraft: () -> Unit,
  onSignOut: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val userAccountState by viewModel.userAccountState.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

  // Auto-submit registration if the user filled the Sign-Up form right before Google Sign-In
  LaunchedEffect(userAccountState, pendingDraft) {
    val state = userAccountState
    if (state is UiState.Success && state.data == null && pendingDraft != null) {
      val draft = pendingDraft
      onClearDraft()
      viewModel.registerAccount(
        firstName = draft.firstName,
        lastName = draft.lastName,
        email = firebaseUser.email.orEmpty(),
        phone = draft.phone,
        city = draft.city,
        role = draft.role,
        photoUrl = firebaseUser.photoUrl?.toString().orEmpty(),
        language = currentLanguage,
      )
    }
  }

  when (val state = userAccountState) {
    is UiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
        LoadingStateView("Loading your HunarGhar account...")
      }
    }
    is UiState.Error -> {
      Box(
        modifier = Modifier.fillMaxSize().background(SoftLimeBackground).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
          EmptyStateView(
            icon = Icons.Filled.AdminPanelSettings,
            title = "Account Load Error",
            message = state.message,
          )
          OutlinedButton(onClick = onSignOut) {
            Text("Sign Out", color = DarkGreenText)
          }
        }
      }
    }
    is UiState.Success -> {
      val user = state.data
      if (user == null) {
        if (pendingDraft != null) {
          Box(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
            LoadingStateView("Creating your HunarGhar profile...")
          }
        } else {
          CompleteProfileScreen(
            defaultEmail = firebaseUser.email.orEmpty(),
            defaultDisplayName = firebaseUser.displayName.orEmpty(),
            initialDraft = null,
            currentLanguage = currentLanguage,
            isBusy = isBusy,
            onSubmit = { firstName, lastName, phone, city, role ->
              viewModel.registerAccount(
                firstName = firstName,
                lastName = lastName,
                email = firebaseUser.email.orEmpty(),
                phone = phone,
                city = city,
                role = role,
                photoUrl = firebaseUser.photoUrl?.toString().orEmpty(),
                language = currentLanguage,
              )
            },
            onSignOut = onSignOut,
          )
        }
      } else if (user.accountStatus == AccountStatus.SUSPENDED) {
        SuspendedAccountScreen(onSignOut = onSignOut)
      } else {
        HunarGharAuthenticatedShell(
          user = user,
          viewModel = viewModel,
          prefsRepo = prefsRepo,
          currentLanguage = currentLanguage,
          rememberMe = rememberMe,
          onSelectLanguage = { lang ->
            scope.launch { prefsRepo.setLanguage(lang) }
            viewModel.syncLanguage(lang)
          },
          onRememberMeChange = { checked ->
            scope.launch { prefsRepo.setRememberMe(checked) }
          },
          onSignOut = onSignOut,
        )
      }
    }
  }
}

@Composable
private fun HunarGharAuthenticatedShell(
  user: UserAccount,
  viewModel: HunarGharViewModel,
  prefsRepo: UserPreferencesRepository,
  currentLanguage: AppLanguage,
  rememberMe: Boolean,
  onSelectLanguage: (AppLanguage) -> Unit,
  onRememberMeChange: (Boolean) -> Unit,
  onSignOut: () -> Unit,
) {
  val strings = LocalStrings.current
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }

  val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
  val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

  val approvedProductsState by viewModel.approvedProductsState.collectAsStateWithLifecycle()
  val myProductsState by viewModel.myProductsState.collectAsStateWithLifecycle()
  val activeSellersState by viewModel.activeSellersState.collectAsStateWithLifecycle()
  val mySellerProfileState by viewModel.mySellerProfileState.collectAsStateWithLifecycle()
  val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
  val sellerEnquiriesState by viewModel.sellerEnquiriesState.collectAsStateWithLifecycle()
  val customerEnquiriesState by viewModel.customerEnquiriesState.collectAsStateWithLifecycle()
  val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val filteredProducts by viewModel.filteredProductsState.collectAsStateWithLifecycle()

  val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
  val adminProductsState by viewModel.adminProductsState.collectAsStateWithLifecycle()
  val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val favoritesList = (favoritesState as? UiState.Success)?.data ?: emptyList()
  val favoriteIds = remember(favoritesList) { favoritesList.map { it.productId }.toSet() }
  val notificationsList = (notificationsState as? UiState.Success)?.data ?: emptyList()
  val unreadNotifications = remember(notificationsList) { notificationsList.count { !it.read } }
  val sellerEnquiries = (sellerEnquiriesState as? UiState.Success)?.data ?: emptyList()
  val customerEnquiries = (customerEnquiriesState as? UiState.Success)?.data ?: emptyList()
  val unreadSellerEnquiries = remember(sellerEnquiries) {
    sellerEnquiries.count { it.enquiryStatus == EnquiryStatus.UNREAD }
  }
  val mySellerProfile = (mySellerProfileState as? UiState.Success)?.data
  val myProducts = (myProductsState as? UiState.Success)?.data ?: emptyList()

  val tabs: List<NavTabItem> = remember(user.userRole, isAdmin, isAdminMode, unreadNotifications, unreadSellerEnquiries, strings) {
    when {
      isAdmin && isAdminMode -> listOf(
        NavTabItem(Routes.ADMIN_DASHBOARD, strings.dashboard, Icons.Filled.AdminPanelSettings, 0, "nav_admin_dashboard"),
        NavTabItem(Routes.ADMIN_USERS, strings.users, Icons.Filled.Group, 0, "nav_admin_users"),
        NavTabItem(Routes.ADMIN_LISTINGS, strings.listings, Icons.Filled.Inventory2, 0, "nav_admin_listings"),
        NavTabItem(Routes.ADMIN_REPORTS, strings.reports, Icons.Filled.Flag, 0, "nav_admin_reports"),
        NavTabItem(Routes.PROFILE, strings.profile, Icons.Filled.Person, 0, "nav_profile"),
      )
      user.userRole == UserRole.SELLER -> listOf(
        NavTabItem(Routes.SELLER_DASHBOARD, strings.dashboard, Icons.Filled.Dashboard, 0, "nav_seller_dashboard"),
        NavTabItem(Routes.SELLER_PRODUCTS, strings.myProducts, Icons.Filled.Storefront, 0, "nav_seller_products"),
        NavTabItem(Routes.ADD_PRODUCT, strings.addProduct, Icons.Filled.AddCircleOutline, 0, "nav_add_product"),
        NavTabItem(Routes.ENQUIRIES, strings.enquiries, Icons.Filled.MailOutline, unreadSellerEnquiries, "nav_enquiries"),
        NavTabItem(Routes.PROFILE, strings.profile, Icons.Filled.Person, 0, "nav_profile"),
      )
      else -> listOf(
        NavTabItem(Routes.HOME, strings.home, Icons.Filled.Home, 0, "nav_home"),
        NavTabItem(Routes.CATEGORIES, strings.categories, Icons.Filled.Category, 0, "nav_categories"),
        NavTabItem(Routes.FAVORITES, strings.favorites, Icons.Filled.Favorite, 0, "nav_favorites"),
        NavTabItem(Routes.NOTIFICATIONS, strings.notifications, Icons.Filled.Notifications, unreadNotifications, "nav_notifications"),
        NavTabItem(Routes.PROFILE, strings.profile, Icons.Filled.Person, 0, "nav_profile"),
      )
    }
  }

  val startRoute = remember(user.userRole, isAdmin, isAdminMode) {
    when {
      isAdmin && isAdminMode -> Routes.ADMIN_DASHBOARD
      user.userRole == UserRole.SELLER -> Routes.SELLER_DASHBOARD
      else -> Routes.HOME
    }
  }

  // Keep user synced on start destination when switching roles or toggling admin mode
  var previousStartRoute by remember { mutableStateOf(startRoute) }
  LaunchedEffect(startRoute) {
    if (previousStartRoute != startRoute) {
      previousStartRoute = startRoute
      navController.navigate(startRoute) {
        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
        launchSingleTop = true
      }
    }
  }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val showBottomNavigation = currentRoute in tabs.map { it.route }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(SoftLimeBackground)) {
    val useNavRail = maxWidth >= 600.dp && showBottomNavigation

    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      containerColor = SoftLimeBackground,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (showBottomNavigation && !useNavRail) {
          NavigationBar(containerColor = WarmCreamCard) {
            tabs.forEach { tab ->
              val selected = currentRoute == tab.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                  BadgedBox(
                    badge = {
                      if (tab.badgeCount > 0) {
                        Badge { Text(tab.badgeCount.toString()) }
                      }
                    }
                  ) {
                    Icon(tab.icon, contentDescription = tab.label)
                  }
                },
                label = {
                  Text(
                    text = tab.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = EmeraldPrimary,
                  selectedTextColor = EmeraldPrimary,
                  indicatorColor = EmeraldTintContainer,
                  unselectedIconColor = DarkGreenText.copy(alpha = 0.7f),
                  unselectedTextColor = DarkGreenText.copy(alpha = 0.7f),
                ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = WarmCreamCard,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(Modifier.height(12.dp))
            tabs.forEach { tab ->
              val selected = currentRoute == tab.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                icon = {
                  BadgedBox(
                    badge = {
                      if (tab.badgeCount > 0) {
                        Badge { Text(tab.badgeCount.toString()) }
                      }
                    }
                  ) {
                    Icon(tab.icon, contentDescription = tab.label)
                  }
                },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = EmeraldPrimary,
                  selectedTextColor = EmeraldPrimary,
                  indicatorColor = EmeraldTintContainer,
                ),
              )
            }
          }
        }

        HunarGharNavHost(
          navController = navController,
          startDestination = startRoute,
          user = user,
          viewModel = viewModel,
          isAdmin = isAdmin,
          isAdminMode = isAdminMode,
          isBusy = isBusy,
          rememberMe = rememberMe,
          currentLanguage = currentLanguage,
          approvedProductsState = approvedProductsState,
          myProductsState = myProductsState,
          myProducts = myProducts,
          activeSellersState = activeSellersState,
          mySellerProfile = mySellerProfile,
          favoritesState = favoritesState,
          favoriteIds = favoriteIds,
          sellerEnquiriesState = sellerEnquiriesState,
          customerEnquiriesState = customerEnquiriesState,
          sellerEnquiries = sellerEnquiries,
          customerEnquiries = customerEnquiries,
          notificationsState = notificationsState,
          unreadNotifications = unreadNotifications,
          filterState = filterState,
          filteredProducts = filteredProducts,
          adminUsersState = adminUsersState,
          adminProductsState = adminProductsState,
          adminReportsState = adminReportsState,
          onSelectLanguage = onSelectLanguage,
          onRememberMeChange = onRememberMeChange,
          onSignOut = onSignOut,
          onNavigateTab = ::navigateTab,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun HunarGharNavHost(
  navController: NavHostController,
  startDestination: String,
  user: UserAccount,
  viewModel: HunarGharViewModel,
  isAdmin: Boolean,
  isAdminMode: Boolean,
  isBusy: Boolean,
  rememberMe: Boolean,
  currentLanguage: AppLanguage,
  approvedProductsState: UiState<List<com.example.data.model.ProductListing>>,
  myProductsState: UiState<List<com.example.data.model.ProductListing>>,
  myProducts: List<com.example.data.model.ProductListing>,
  activeSellersState: UiState<List<com.example.data.model.SellerProfile>>,
  mySellerProfile: com.example.data.model.SellerProfile?,
  favoritesState: UiState<List<com.example.data.model.FavoriteItem>>,
  favoriteIds: Set<String>,
  sellerEnquiriesState: UiState<List<com.example.data.model.Enquiry>>,
  customerEnquiriesState: UiState<List<com.example.data.model.Enquiry>>,
  sellerEnquiries: List<com.example.data.model.Enquiry>,
  customerEnquiries: List<com.example.data.model.Enquiry>,
  notificationsState: UiState<List<com.example.data.model.NotificationItem>>,
  unreadNotifications: Int,
  filterState: com.example.ui.viewmodel.SearchFilterState,
  filteredProducts: List<com.example.data.model.ProductListing>,
  adminUsersState: UiState<List<UserAccount>>,
  adminProductsState: UiState<List<com.example.data.model.ProductListing>>,
  adminReportsState: UiState<List<com.example.data.model.ReportItem>>,
  onSelectLanguage: (AppLanguage) -> Unit,
  onRememberMeChange: (Boolean) -> Unit,
  onSignOut: () -> Unit,
  onNavigateTab: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavHost(
    navController = navController,
    startDestination = startDestination,
    modifier = modifier,
  ) {
    composable(Routes.HOME) {
      CustomerHomeScreen(
        user = user,
        productsState = approvedProductsState,
        sellersState = activeSellersState,
        favoriteIds = favoriteIds,
        unreadNotifications = unreadNotifications,
        onOpenSearch = { navController.navigate(Routes.SEARCH) },
        onOpenNotifications = { onNavigateTab(Routes.NOTIFICATIONS) },
        onOpenProfile = { onNavigateTab(Routes.PROFILE) },
        onOpenCategories = { onNavigateTab(Routes.CATEGORIES) },
        onOpenCategory = { catId -> navController.navigate(Routes.categoryProducts(catId)) },
        onOpenProduct = { prodId -> navController.navigate(Routes.productDetails(prodId)) },
        onOpenSeller = { sellerId -> navController.navigate(Routes.sellerPublic(sellerId)) },
        onOpenBusinessTips = { navController.navigate(Routes.BUSINESS_TIPS) },
        onToggleFavorite = { prod, isFav -> viewModel.toggleFavorite(prod, isFav) },
      )
    }

    composable(Routes.CATEGORIES) {
      CategoriesScreen(
        productsState = approvedProductsState,
        onOpenCategory = { catId -> navController.navigate(Routes.categoryProducts(catId)) },
        onBack = null,
      )
    }

    composable(
      route = Routes.CATEGORY_PRODUCTS,
      arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
    ) { entry ->
      val catId = Uri.decode(entry.arguments?.getString("categoryId").orEmpty())
      CategoryProductsScreen(
        categoryId = catId,
        productsState = approvedProductsState,
        favoriteIds = favoriteIds,
        onBack = { navController.popBackStack() },
        onOpenProduct = { prodId -> navController.navigate(Routes.productDetails(prodId)) },
        onToggleFavorite = { prod, isFav -> viewModel.toggleFavorite(prod, isFav) },
      )
    }

    composable(Routes.SEARCH) {
      SearchResultsScreen(
        filterState = filterState,
        results = filteredProducts,
        favoriteIds = favoriteIds,
        onQueryChange = viewModel::updateSearchQuery,
        onSortChange = { sort -> viewModel.updateFilters(sortOption = sort) },
        onClearFilters = viewModel::clearFilters,
        onOpenFilters = { navController.navigate(Routes.FILTER) },
        onOpenProduct = { prodId -> navController.navigate(Routes.productDetails(prodId)) },
        onToggleFavorite = { prod, isFav -> viewModel.toggleFavorite(prod, isFav) },
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.FILTER) {
      FilterScreen(
        currentFilter = filterState,
        onApply = { cat, city, minP, maxP, onlyAvail, sort ->
          viewModel.updateFilters(
            categoryId = cat,
            city = city,
            minPrice = minP,
            maxPrice = maxP,
            onlyAvailable = onlyAvail,
            sortOption = sort,
          )
        },
        onReset = viewModel::clearFilters,
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.FAVORITES) {
      FavoritesScreen(
        favoritesState = favoritesState,
        onOpenProduct = { prodId -> navController.navigate(Routes.productDetails(prodId)) },
        onRemoveFavorite = viewModel::removeFavorite,
        onBrowseMarketplace = { onNavigateTab(Routes.HOME) },
      )
    }

    composable(Routes.NOTIFICATIONS) {
      NotificationsScreen(
        notificationsState = notificationsState,
        onMarkRead = viewModel::markNotificationRead,
        onDelete = viewModel::deleteNotification,
        onClearAll = viewModel::clearAllNotifications,
        onBack = if (user.userRole == UserRole.CUSTOMER && !isAdminMode) null else ({ navController.popBackStack() }),
      )
    }

    composable(
      route = Routes.PRODUCT_DETAILS,
      arguments = listOf(navArgument("productId") { type = NavType.StringType }),
    ) { entry ->
      val productId = Uri.decode(entry.arguments?.getString("productId").orEmpty())
      ProductDetailsScreen(
        productId = productId,
        viewModel = viewModel,
        currentUser = user,
        favoriteIds = favoriteIds,
        customerEnquiries = customerEnquiries,
        onBack = { navController.popBackStack() },
        onOpenSellerProfile = { sId -> navController.navigate(Routes.sellerPublic(sId)) },
        onOpenReviews = { pId -> navController.navigate(Routes.productReviews(pId)) },
        onOpenReport = { type, id, title -> navController.navigate(Routes.report(type, id, title)) },
      )
    }

    composable(
      route = Routes.PRODUCT_REVIEWS,
      arguments = listOf(navArgument("productId") { type = NavType.StringType }),
    ) { entry ->
      val productId = Uri.decode(entry.arguments?.getString("productId").orEmpty())
      ProductReviewsScreen(
        productId = productId,
        viewModel = viewModel,
        currentUser = user,
        customerEnquiries = customerEnquiries,
        onBack = { navController.popBackStack() },
      )
    }

    composable(
      route = Routes.SELLER_PUBLIC,
      arguments = listOf(navArgument("sellerId") { type = NavType.StringType }),
    ) { entry ->
      val sellerId = Uri.decode(entry.arguments?.getString("sellerId").orEmpty())
      SellerPublicProfileScreen(
        sellerId = sellerId,
        viewModel = viewModel,
        favoriteIds = favoriteIds,
        onBack = { navController.popBackStack() },
        onOpenProduct = { pId -> navController.navigate(Routes.productDetails(pId)) },
        onOpenReport = { type, id, title -> navController.navigate(Routes.report(type, id, title)) },
      )
    }

    composable(
      route = Routes.REPORT,
      arguments = listOf(
        navArgument("targetType") { type = NavType.StringType },
        navArgument("targetId") { type = NavType.StringType },
        navArgument("targetTitle") { type = NavType.StringType },
      ),
    ) { entry ->
      val targetType = Uri.decode(entry.arguments?.getString("targetType").orEmpty())
      val targetId = Uri.decode(entry.arguments?.getString("targetId").orEmpty())
      val targetTitle = Uri.decode(entry.arguments?.getString("targetTitle").orEmpty())
      ReportListingScreen(
        targetType = targetType,
        targetId = targetId,
        targetTitle = targetTitle,
        reporterName = user.fullName,
        isBusy = isBusy,
        onSubmit = { reason, details ->
          viewModel.submitReport(
            reporterName = user.fullName,
            targetType = targetType,
            targetId = targetId,
            targetTitle = targetTitle,
            reason = reason,
            details = details,
          ) {
            navController.popBackStack()
          }
        },
        onBack = { navController.popBackStack() },
      )
    }

    // Seller Routes
    composable(Routes.SELLER_DASHBOARD) {
      SellerDashboardScreen(
        user = user,
        sellerProfile = mySellerProfile,
        myProductsState = myProductsState,
        enquiriesState = sellerEnquiriesState,
        unreadNotifications = unreadNotifications,
        onAddProduct = { navController.navigate(Routes.ADD_PRODUCT) },
        onOpenMyProducts = { onNavigateTab(Routes.SELLER_PRODUCTS) },
        onOpenEditSellerProfile = { navController.navigate(Routes.SELLER_PROFILE_EDIT) },
        onOpenEnquiries = { onNavigateTab(Routes.ENQUIRIES) },
        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
        onOpenBusinessTips = { navController.navigate(Routes.BUSINESS_TIPS) },
        onOpenPublicShop = { navController.navigate(Routes.sellerPublic(user.userId)) },
      )
    }

    composable(Routes.SELLER_PRODUCTS) {
      SellerProductsScreen(
        myProductsState = myProductsState,
        onAddProduct = { navController.navigate(Routes.ADD_PRODUCT) },
        onEditProduct = { prodId -> navController.navigate(Routes.editProduct(prodId)) },
        onOpenProduct = { prodId -> navController.navigate(Routes.productDetails(prodId)) },
        onDeleteProduct = { prodId -> viewModel.deleteProduct(prodId) },
      )
    }

    composable(Routes.ADD_PRODUCT) {
      AddEditProductScreen(
        existingProduct = null,
        sellerProfile = mySellerProfile,
        user = user,
        isBusy = isBusy,
        onSaveProduct = { existingId, prod, status ->
          viewModel.saveProduct(existingId, prod, status) {
            onNavigateTab(Routes.SELLER_PRODUCTS)
          }
        },
        onDeleteProduct = {},
        onBack = { onNavigateTab(Routes.SELLER_DASHBOARD) },
      )
    }

    composable(
      route = Routes.EDIT_PRODUCT,
      arguments = listOf(navArgument("productId") { type = NavType.StringType }),
    ) { entry ->
      val productId = Uri.decode(entry.arguments?.getString("productId").orEmpty())
      val existing = remember(myProducts, productId) { myProducts.firstOrNull { it.id == productId } }
      AddEditProductScreen(
        existingProduct = existing,
        sellerProfile = mySellerProfile,
        user = user,
        isBusy = isBusy,
        onSaveProduct = { existingId, prod, status ->
          viewModel.saveProduct(existingId, prod, status) {
            navController.popBackStack()
          }
        },
        onDeleteProduct = { pId ->
          viewModel.deleteProduct(pId) {
            navController.popBackStack()
          }
        },
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.SELLER_PROFILE_EDIT) {
      SellerProfileEditScreen(
        user = user,
        existingProfile = mySellerProfile,
        isBusy = isBusy,
        onSave = { profile ->
          viewModel.saveSellerProfile(profile) {
            navController.popBackStack()
          }
        },
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.BUSINESS_TIPS) {
      BusinessTipsScreen(onBack = { navController.popBackStack() })
    }

    // Enquiries
    composable(Routes.ENQUIRIES) {
      val isSellerView = user.userRole == UserRole.SELLER && !isAdminMode
      EnquiriesScreen(
        isSellerView = isSellerView,
        enquiriesState = if (isSellerView) sellerEnquiriesState else customerEnquiriesState,
        onOpenEnquiry = { enqId -> navController.navigate(Routes.enquiryDetails(enqId)) },
        onBack = if (isSellerView) null else ({ navController.popBackStack() }),
      )
    }

    composable(
      route = Routes.ENQUIRY_DETAILS,
      arguments = listOf(navArgument("enquiryId") { type = NavType.StringType }),
    ) { entry ->
      val enqId = Uri.decode(entry.arguments?.getString("enquiryId").orEmpty())
      val isSellerView = user.userRole == UserRole.SELLER && !isAdminMode
      val list = if (isSellerView) sellerEnquiries else customerEnquiries
      val enquiry = remember(list, enqId) { list.firstOrNull { it.id == enqId } }
      EnquiryDetailsScreen(
        enquiry = enquiry,
        isSellerView = isSellerView,
        onMarkStatus = viewModel::markEnquiryStatus,
        onOpenProduct = { pId -> navController.navigate(Routes.productDetails(pId)) },
        onBack = { navController.popBackStack() },
      )
    }

    // Admin Routes
    composable(Routes.ADMIN_DASHBOARD) {
      AdminDashboardScreen(
        usersState = adminUsersState,
        productsState = adminProductsState,
        reportsState = adminReportsState,
        onOpenUsers = { onNavigateTab(Routes.ADMIN_USERS) },
        onOpenListings = { onNavigateTab(Routes.ADMIN_LISTINGS) },
        onOpenReports = { onNavigateTab(Routes.ADMIN_REPORTS) },
        onExitAdminMode = { viewModel.setAdminMode(false) },
      )
    }

    composable(Routes.ADMIN_USERS) {
      AdminUsersScreen(
        usersState = adminUsersState,
        currentAdminUid = user.userId,
        onToggleUserStatus = viewModel::adminToggleUserStatus,
      )
    }

    composable(Routes.ADMIN_LISTINGS) {
      AdminListingsScreen(
        productsState = adminProductsState,
        onApprove = viewModel::adminApproveProduct,
        onReject = viewModel::adminRejectProduct,
        onDelete = viewModel::adminDeleteProduct,
      )
    }

    composable(Routes.ADMIN_REPORTS) {
      AdminReportsScreen(
        reportsState = adminReportsState,
        onResolveReport = viewModel::adminResolveReport,
      )
    }

    // Shared Profile & Settings Routes
    composable(Routes.PROFILE) {
      UserProfileScreen(
        user = user,
        isAdmin = isAdmin,
        isAdminMode = isAdminMode,
        onEditUserProfile = { navController.navigate(Routes.EDIT_USER_PROFILE) },
        onEditSellerProfile = { navController.navigate(Routes.SELLER_PROFILE_EDIT) },
        onSwitchRole = viewModel::switchRole,
        onToggleAdminMode = viewModel::setAdminMode,
        onOpenEnquiries = { navController.navigate(Routes.ENQUIRIES) },
        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
        onOpenBusinessTips = { navController.navigate(Routes.BUSINESS_TIPS) },
        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
        onOpenLanguage = { navController.navigate(Routes.LANGUAGE) },
        onOpenHelp = { navController.navigate(Routes.HELP) },
        onOpenAbout = { navController.navigate(Routes.ABOUT) },
        onSignOut = onSignOut,
      )
    }

    composable(Routes.EDIT_USER_PROFILE) {
      EditUserProfileScreen(
        user = user,
        isBusy = isBusy,
        onSave = { f, l, p, c, photo ->
          viewModel.updateAccount(f, l, p, c, photo) {
            navController.popBackStack()
          }
        },
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.SETTINGS) {
      SettingsScreen(
        rememberMe = rememberMe,
        onRememberMeChange = onRememberMeChange,
        onOpenLanguage = { navController.navigate(Routes.LANGUAGE) },
        onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
        onOpenTerms = { navController.navigate(Routes.TERMS) },
        onOpenHelp = { navController.navigate(Routes.HELP) },
        onOpenAbout = { navController.navigate(Routes.ABOUT) },
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.LANGUAGE) {
      LanguageSelectionScreen(
        currentLanguage = currentLanguage,
        onSelectLanguage = onSelectLanguage,
        onBack = { navController.popBackStack() },
      )
    }

    composable(Routes.HELP) { HelpSupportScreen(onBack = { navController.popBackStack() }) }
    composable(Routes.ABOUT) { AboutScreen(onBack = { navController.popBackStack() }) }
    composable(Routes.PRIVACY) { PrivacyPolicyScreen(onBack = { navController.popBackStack() }) }
    composable(Routes.TERMS) { TermsScreen(onBack = { navController.popBackStack() }) }
  }
}
