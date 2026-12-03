package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.FavoriteItem
import com.example.data.model.ModerationStatus
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.ProductListing
import com.example.data.model.ReportItem
import com.example.data.model.ReportStatus
import com.example.data.model.Review
import com.example.data.model.SellerProfile
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HunarGharRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun <T> Flow<T>.handleStreamError(uid: String, op: OperationType, path: String): Flow<T> =
    catch { error ->
      val fsErr =
        generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
      if (fsErr == null && error is CancellationException) throw error
      val ex = fsErr ?: (error as? Exception)
      if (ex != null && auth.currentUser?.uid == uid) {
        handleFirestoreError(ex, op, path)
      }
      throw error
    }

  suspend fun checkIsAdmin(uid: String, email: String?, isEmailVerified: Boolean): Boolean {
    if (isEmailVerified && email?.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) == true) {
      return true
    }
    return try {
      val doc = db.collection("admins").document(uid).get().await()
      doc.exists()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  // --- REAL-TIME STREAMS ---

  fun observeUser(uid: String): Flow<UserAccount?> = flow {
    requireUserId()
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snap -> snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .handleStreamError(uid, OperationType.GET, path)
    )
  }

  fun observeSellerProfile(sellerId: String): Flow<SellerProfile?> = flow {
    val uid = requireUserId()
    val path = "sellerProfiles/$sellerId"
    emitAll(
      db.collection("sellerProfiles").document(sellerId)
        .snapshots()
        .map { snap -> snap.toObject(SellerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .handleStreamError(uid, OperationType.GET, path)
    )
  }

  fun observeActiveSellers(): Flow<List<SellerProfile>> = flow {
    val uid = requireUserId()
    val path = "sellerProfiles"
    emitAll(
      db.collection("sellerProfiles")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap ->
          snap.toObjects(SellerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeApprovedProducts(): Flow<List<ProductListing>> = flow {
    val uid = requireUserId()
    val path = "products"
    emitAll(
      db.collection("products")
        .whereEqualTo("moderationStatus", ModerationStatus.APPROVED.wireValue)
        .snapshots()
        .map { snap ->
          snap.toObjects(ProductListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeSellerProducts(sellerId: String): Flow<List<ProductListing>> = flow {
    val uid = requireUserId()
    val path = "products"
    emitAll(
      db.collection("products")
        .whereEqualTo("sellerId", sellerId)
        .snapshots()
        .map { snap ->
          snap.toObjects(ProductListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeProduct(productId: String): Flow<ProductListing?> = flow {
    val uid = requireUserId()
    val path = "products/$productId"
    emitAll(
      db.collection("products").document(productId)
        .snapshots()
        .map { snap -> snap.toObject(ProductListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .handleStreamError(uid, OperationType.GET, path)
    )
  }

  fun observeFavorites(uid: String): Flow<List<FavoriteItem>> = flow {
    requireUserId()
    val path = "users/$uid/favorites"
    emitAll(
      db.collection("users").document(uid).collection("favorites")
        .snapshots()
        .map { snap ->
          snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeSellerEnquiries(sellerId: String): Flow<List<Enquiry>> = flow {
    val uid = requireUserId()
    val path = "enquiries"
    emitAll(
      db.collection("enquiries")
        .whereEqualTo("sellerId", sellerId)
        .snapshots()
        .map { snap ->
          snap.toObjects(Enquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeCustomerEnquiries(customerId: String): Flow<List<Enquiry>> = flow {
    val uid = requireUserId()
    val path = "enquiries"
    emitAll(
      db.collection("enquiries")
        .whereEqualTo("customerId", customerId)
        .snapshots()
        .map { snap ->
          snap.toObjects(Enquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeProductReviews(productId: String): Flow<List<Review>> = flow {
    val uid = requireUserId()
    val path = "reviews"
    emitAll(
      db.collection("reviews")
        .whereEqualTo("productId", productId)
        .snapshots()
        .map { snap ->
          snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeSellerReviews(sellerId: String): Flow<List<Review>> = flow {
    val uid = requireUserId()
    val path = "reviews"
    emitAll(
      db.collection("reviews")
        .whereEqualTo("sellerId", sellerId)
        .snapshots()
        .map { snap ->
          snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
    requireUserId()
    val path = "users/$uid/notifications"
    emitAll(
      db.collection("users").document(uid).collection("notifications")
        .snapshots()
        .map { snap ->
          snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeUserReports(uid: String): Flow<List<ReportItem>> = flow {
    requireUserId()
    val path = "reports"
    emitAll(
      db.collection("reports")
        .whereEqualTo("reporterId", uid)
        .snapshots()
        .map { snap ->
          snap.toObjects(ReportItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  // Admin queries
  fun observeAllUsersAdmin(): Flow<List<UserAccount>> = flow {
    val uid = requireUserId()
    val path = "users"
    emitAll(
      db.collection("users")
        .snapshots()
        .map { snap ->
          snap.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeAllProductsAdmin(): Flow<List<ProductListing>> = flow {
    val uid = requireUserId()
    val path = "products"
    emitAll(
      db.collection("products")
        .snapshots()
        .map { snap ->
          snap.toObjects(ProductListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  fun observeAllReportsAdmin(): Flow<List<ReportItem>> = flow {
    val uid = requireUserId()
    val path = "reports"
    emitAll(
      db.collection("reports")
        .snapshots()
        .map { snap ->
          snap.toObjects(ReportItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .handleStreamError(uid, OperationType.LIST, path)
    )
  }

  // --- MUTATIONS ---

  suspend fun registerUserAccount(
    firstName: String,
    lastName: String,
    email: String,
    phone: String,
    city: String,
    role: UserRole,
    photoUrl: String,
    language: AppLanguage,
  ): Result<Unit> {
    var docPath = "users/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val payload = mapOf(
          "userId" to uid,
          "firstName" to firstName.trim().take(50),
          "lastName" to lastName.trim().take(50),
          "email" to email.trim().take(120),
          "phone" to phone.trim().take(25),
          "city" to city.trim().take(60),
          "role" to role.wireValue,
          "status" to AccountStatus.ACTIVE.wireValue,
          "photoUrl" to photoUrl.take(150_000),
          "language" to language.code,
          "acceptedTerms" to true,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      } else {
        docRef.update(
          mapOf(
            "firstName" to firstName.trim().take(50),
            "lastName" to lastName.trim().take(50),
            "phone" to phone.trim().take(25),
            "city" to city.trim().take(60),
            "role" to role.wireValue,
            "photoUrl" to photoUrl.take(150_000),
            "language" to language.code,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      if (role == UserRole.SELLER) {
        val sellerRef = db.collection("sellerProfiles").document(uid)
        val sellerSnap = sellerRef.get().await()
        if (!sellerSnap.exists()) {
          val fullName = "$firstName $lastName".trim()
          sellerRef.set(
            mapOf(
              "sellerId" to uid,
              "fullName" to fullName.take(100),
              "businessName" to "$fullName Crafts".take(100),
              "city" to city.trim().take(60),
              "area" to "",
              "bio" to "",
              "skills" to emptyList<String>(),
              "businessDescription" to "",
              "availability" to "Mon - Sat, 10:00 AM - 6:00 PM",
              "photoUrl" to photoUrl.take(150_000),
              "publicPhone" to phone.trim().take(25),
              "publicWhatsapp" to phone.trim().take(25),
              "publicEmail" to email.trim().take(120),
              "showPhone" to true,
              "showWhatsapp" to true,
              "showEmail" to false,
              "active" to true,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      }

      // Send welcome notification if new user
      if (!existing.exists()) {
        val notifRef = db.collection("users").document(uid).collection("notifications").document()
        notifRef.set(
          mapOf(
            "recipientId" to uid,
            "senderId" to uid,
            "title" to "Welcome to HunarGhar!",
            "body" to "Your Skills, Your Home, Your Earnings. Explore local handmade goods or set up your seller profile.",
            "type" to NotificationType.ACCOUNT.wireValue,
            "referenceId" to uid,
            "read" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateUserProfile(
    firstName: String,
    lastName: String,
    phone: String,
    city: String,
    photoUrl: String,
  ): Result<Unit> {
    var docPath = "users/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "firstName" to firstName.trim().take(50),
          "lastName" to lastName.trim().take(50),
          "phone" to phone.trim().take(25),
          "city" to city.trim().take(60),
          "photoUrl" to photoUrl.take(150_000),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateUserRole(role: UserRole): Result<Unit> {
    var docPath = "users/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "role" to role.wireValue,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateUserLanguage(language: AppLanguage): Result<Unit> {
    var docPath = "users/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      if (docRef.get().await().exists()) {
        docRef.update(
          mapOf(
            "language" to language.code,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveSellerProfile(profile: SellerProfile): Result<Unit> {
    var docPath = "sellerProfiles/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("sellerProfiles").document(uid)
      docPath = docRef.path
      val snap = docRef.get().await()
      val cleanSkills = profile.skills.map { it.trim() }.filter { it.isNotBlank() }.take(15)
      if (!snap.exists()) {
        docRef.set(
          mapOf(
            "sellerId" to uid,
            "fullName" to profile.fullName.trim().take(100),
            "businessName" to profile.businessName.trim().take(100),
            "city" to profile.city.trim().take(60),
            "area" to profile.area.trim().take(80),
            "bio" to profile.bio.trim().take(400),
            "skills" to cleanSkills,
            "businessDescription" to profile.businessDescription.trim().take(1000),
            "availability" to profile.availability.trim().take(120),
            "photoUrl" to profile.photoUrl.take(150_000),
            "publicPhone" to profile.publicPhone.trim().take(25),
            "publicWhatsapp" to profile.publicWhatsapp.trim().take(25),
            "publicEmail" to profile.publicEmail.trim().take(120),
            "showPhone" to profile.showPhone,
            "showWhatsapp" to profile.showWhatsapp,
            "showEmail" to profile.showEmail,
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.update(
          mapOf(
            "fullName" to profile.fullName.trim().take(100),
            "businessName" to profile.businessName.trim().take(100),
            "city" to profile.city.trim().take(60),
            "area" to profile.area.trim().take(80),
            "bio" to profile.bio.trim().take(400),
            "skills" to cleanSkills,
            "businessDescription" to profile.businessDescription.trim().take(1000),
            "availability" to profile.availability.trim().take(120),
            "photoUrl" to profile.photoUrl.take(150_000),
            "publicPhone" to profile.publicPhone.trim().take(25),
            "publicWhatsapp" to profile.publicWhatsapp.trim().take(25),
            "publicEmail" to profile.publicEmail.trim().take(120),
            "showPhone" to profile.showPhone,
            "showWhatsapp" to profile.showWhatsapp,
            "showEmail" to profile.showEmail,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun createOrUpdateProduct(
    existingProductId: String?,
    product: ProductListing,
    targetStatus: ModerationStatus,
  ): Result<String> {
    var docPath = "products"
    return try {
      val uid = requireUserId()
      val safeStatus =
        if (targetStatus == ModerationStatus.DRAFT) ModerationStatus.DRAFT else ModerationStatus.PENDING
      val cleanImages = product.images.filter { it.isNotBlank() }.take(4)

      if (existingProductId.isNullOrBlank()) {
        val docRef = db.collection("products").document()
        docPath = docRef.path
        docRef.set(
          mapOf(
            "sellerId" to uid,
            "sellerName" to product.sellerName.trim().take(100),
            "sellerPhotoUrl" to product.sellerPhotoUrl.take(150_000),
            "title" to product.title.trim().take(120),
            "description" to product.description.trim().take(2000),
            "categoryId" to product.categoryId.trim().take(60),
            "categoryName" to product.categoryName.trim().take(80),
            "pricePkr" to product.pricePkr.coerceIn(0.0, 10_000_000.0),
            "city" to product.city.trim().take(60),
            "deliveryAvailable" to product.deliveryAvailable,
            "deliveryInfo" to product.deliveryInfo.trim().take(200),
            "availabilityStatus" to product.availabilityStatus,
            "moderationStatus" to safeStatus.wireValue,
            "images" to cleanImages,
            "publicPhone" to product.publicPhone.trim().take(25),
            "publicWhatsapp" to product.publicWhatsapp.trim().take(25),
            "publicEmail" to product.publicEmail.trim().take(120),
            "viewsCount" to 0L,
            "favoritesCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        Result.success(docRef.id)
      } else {
        val docRef = db.collection("products").document(existingProductId)
        docPath = docRef.path
        docRef.update(
          mapOf(
            "sellerName" to product.sellerName.trim().take(100),
            "sellerPhotoUrl" to product.sellerPhotoUrl.take(150_000),
            "title" to product.title.trim().take(120),
            "description" to product.description.trim().take(2000),
            "categoryId" to product.categoryId.trim().take(60),
            "categoryName" to product.categoryName.trim().take(80),
            "pricePkr" to product.pricePkr.coerceIn(0.0, 10_000_000.0),
            "city" to product.city.trim().take(60),
            "deliveryAvailable" to product.deliveryAvailable,
            "deliveryInfo" to product.deliveryInfo.trim().take(200),
            "availabilityStatus" to product.availabilityStatus,
            "moderationStatus" to safeStatus.wireValue,
            "images" to cleanImages,
            "publicPhone" to product.publicPhone.trim().take(25),
            "publicWhatsapp" to product.publicWhatsapp.trim().take(25),
            "publicEmail" to product.publicEmail.trim().take(120),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        Result.success(existingProductId)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteProduct(productId: String): Result<Unit> {
    var docPath = "products/$productId"
    return try {
      requireUserId()
      require(productId.isNotBlank()) { "Product ID must not be blank." }
      val docRef = db.collection("products").document(productId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun incrementProductView(productId: String): Result<Unit> {
    val docPath = "products/$productId"
    return try {
      requireUserId()
      db.collection("products").document(productId)
        .update(mapOf("viewsCount" to FieldValue.increment(1L)))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleFavorite(product: ProductListing, currentlyFavorited: Boolean): Result<Unit> {
    var docPath = "users/unauthenticated/favorites/${product.id}"
    return try {
      val uid = requireUserId()
      val favRef = db.collection("users").document(uid).collection("favorites").document(product.id)
      docPath = favRef.path
      if (currentlyFavorited) {
        favRef.delete().await()
        if (product.favoritesCount > 0L && product.moderation == ModerationStatus.APPROVED) {
          runCatching {
            db.collection("products").document(product.id)
              .update(mapOf("favoritesCount" to FieldValue.increment(-1L)))
              .await()
          }
        }
      } else {
        favRef.set(
          mapOf(
            "userId" to uid,
            "productId" to product.id,
            "title" to product.title.take(120),
            "pricePkr" to product.pricePkr,
            "categoryName" to product.categoryName.take(80),
            "sellerName" to product.sellerName.take(100),
            "city" to product.city.take(60),
            "thumbnailUrl" to product.primaryImage.take(150_000),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        if (product.moderation == ModerationStatus.APPROVED) {
          runCatching {
            db.collection("products").document(product.id)
              .update(mapOf("favoritesCount" to FieldValue.increment(1L)))
              .await()
          }
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun removeFavoriteById(productId: String): Result<Unit> {
    var docPath = "users/unauthenticated/favorites/$productId"
    return try {
      val uid = requireUserId()
      val favRef = db.collection("users").document(uid).collection("favorites").document(productId)
      docPath = favRef.path
      favRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun sendEnquiry(
    product: ProductListing,
    customerName: String,
    customerPhone: String,
    message: String,
  ): Result<String> {
    var docPath = "enquiries"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("enquiries").document()
      docPath = docRef.path
      docRef.set(
        mapOf(
          "customerId" to uid,
          "sellerId" to product.sellerId,
          "productId" to product.id,
          "productTitle" to product.title.take(120),
          "customerName" to customerName.trim().take(100),
          "customerPhone" to customerPhone.trim().take(25),
          "message" to message.trim().take(1000),
          "status" to EnquiryStatus.UNREAD.wireValue,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      // Notify seller
      val notifRef =
        db.collection("users").document(product.sellerId).collection("notifications").document()
      runCatching {
        notifRef.set(
          mapOf(
            "recipientId" to product.sellerId,
            "senderId" to uid,
            "title" to "New Enquiry: ${product.title.take(70)}",
            "body" to "${customerName.trim()} sent an enquiry: ${message.trim().take(180)}",
            "type" to NotificationType.ENQUIRY.wireValue,
            "referenceId" to docRef.id,
            "read" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateEnquiryStatus(enquiryId: String, status: EnquiryStatus): Result<Unit> {
    val docPath = "enquiries/$enquiryId"
    return try {
      requireUserId()
      db.collection("enquiries").document(enquiryId)
        .update(
          mapOf(
            "status" to status.wireValue,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun submitReview(
    product: ProductListing,
    enquiryId: String,
    customerName: String,
    rating: Int,
    comment: String,
  ): Result<Unit> {
    var docPath = "reviews"
    return try {
      val uid = requireUserId()
      val reviewId = "${product.id}_$uid"
      val docRef = db.collection("reviews").document(reviewId)
      docPath = docRef.path
      docRef.set(
        mapOf(
          "productId" to product.id,
          "sellerId" to product.sellerId,
          "customerId" to uid,
          "enquiryId" to enquiryId,
          "customerName" to customerName.trim().take(100),
          "rating" to rating.coerceIn(1, 5),
          "comment" to comment.trim().take(800),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun markNotificationRead(notificationId: String): Result<Unit> {
    var docPath = "users/unauthenticated/notifications/$notificationId"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "read" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteNotification(notificationId: String): Result<Unit> {
    var docPath = "users/unauthenticated/notifications/$notificationId"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun clearAllNotifications(ids: List<String>): Result<Unit> {
    var docPath = "users/unauthenticated/notifications"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid/notifications"
      val col = db.collection("users").document(uid).collection("notifications")
      ids.chunked(400).forEach { batchIds ->
        val batch = db.batch()
        batchIds.forEach { id -> batch.delete(col.document(id)) }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun submitReport(
    reporterName: String,
    targetType: String,
    targetId: String,
    targetTitle: String,
    reason: String,
    details: String,
  ): Result<Unit> {
    var docPath = "reports"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("reports").document()
      docPath = docRef.path
      docRef.set(
        mapOf(
          "reporterId" to uid,
          "reporterName" to reporterName.trim().take(100),
          "targetType" to targetType,
          "targetId" to targetId,
          "targetTitle" to targetTitle.take(120),
          "reason" to reason.trim().take(100),
          "details" to details.trim().take(800),
          "status" to ReportStatus.OPEN.wireValue,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // --- ADMIN ACTIONS ---

  suspend fun adminSetUserStatus(targetUserId: String, status: AccountStatus): Result<Unit> {
    val docPath = "users/$targetUserId"
    return try {
      val adminUid = requireUserId()
      db.collection("users").document(targetUserId)
        .update(
          mapOf(
            "status" to status.wireValue,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      // Sync seller profile active flag if exists
      val sellerRef = db.collection("sellerProfiles").document(targetUserId)
      runCatching {
        if (sellerRef.get().await().exists()) {
          sellerRef.update(
            mapOf(
              "active" to (status == AccountStatus.ACTIVE),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      }

      // Notify user
      runCatching {
        val notifRef = db.collection("users").document(targetUserId).collection("notifications").document()
        notifRef.set(
          mapOf(
            "recipientId" to targetUserId,
            "senderId" to adminUid,
            "title" to if (status == AccountStatus.ACTIVE) "Account Activated" else "Account Suspended",
            "body" to if (status == AccountStatus.ACTIVE) {
              "Your HunarGhar account is active again."
            } else {
              "Your account has been suspended by moderation. Contact support for help."
            },
            "type" to NotificationType.ACCOUNT.wireValue,
            "referenceId" to targetUserId,
            "read" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun adminModerateProduct(
    product: ProductListing,
    newStatus: ModerationStatus,
    rejectionReason: String = "",
  ): Result<Unit> {
    val docPath = "products/${product.id}"
    return try {
      val adminUid = requireUserId()
      db.collection("products").document(product.id)
        .update(
          mapOf(
            "moderationStatus" to newStatus.wireValue,
            "rejectionReason" to rejectionReason.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      // Notify seller
      runCatching {
        val notifRef = db.collection("users").document(product.sellerId).collection("notifications").document()
        val approved = newStatus == ModerationStatus.APPROVED
        notifRef.set(
          mapOf(
            "recipientId" to product.sellerId,
            "senderId" to adminUid,
            "title" to if (approved) "Listing Approved: ${product.title.take(60)}" else "Listing Rejected: ${product.title.take(60)}",
            "body" to if (approved) {
              "Your listing is now live on the HunarGhar marketplace!"
            } else {
              "Your listing was not approved. ${rejectionReason.ifBlank { "Please review our marketplace guidelines." }}"
            },
            "type" to NotificationType.LISTING_STATUS.wireValue,
            "referenceId" to product.id,
            "read" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun adminUpdateReport(
    reportId: String,
    status: ReportStatus,
    adminNotes: String,
  ): Result<Unit> {
    val docPath = "reports/$reportId"
    return try {
      requireUserId()
      db.collection("reports").document(reportId)
        .update(
          mapOf(
            "status" to status.wireValue,
            "adminNotes" to adminNotes.trim().take(400),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  companion object {
    const val BOOTSTRAP_ADMIN_EMAIL = "digitalmarketingwithseo444@gmail.com"
  }
}
