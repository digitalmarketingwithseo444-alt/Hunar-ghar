package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val wireValue: String) {
  CUSTOMER("customer"),
  SELLER("seller");

  companion object {
    fun fromWire(raw: String?): UserRole =
      entries.firstOrNull { it.wireValue == raw } ?: CUSTOMER
  }
}

enum class AccountStatus(val wireValue: String) {
  ACTIVE("active"),
  SUSPENDED("suspended");

  companion object {
    fun fromWire(raw: String?): AccountStatus =
      entries.firstOrNull { it.wireValue == raw } ?: ACTIVE
  }
}

enum class AvailabilityStatus(val wireValue: String, val labelEn: String, val labelUr: String) {
  AVAILABLE("available", "Available", "دستیاب ہے"),
  MADE_TO_ORDER("made_to_order", "Made to Order", "آرڈر پر تیار"),
  OUT_OF_STOCK("out_of_stock", "Out of Stock", "اسٹاک ختم");

  companion object {
    fun fromWire(raw: String?): AvailabilityStatus =
      entries.firstOrNull { it.wireValue == raw } ?: AVAILABLE
  }
}

enum class ModerationStatus(val wireValue: String, val labelEn: String, val labelUr: String) {
  DRAFT("draft", "Draft", "مسودہ"),
  PENDING("pending", "Pending Review", "جائزہ باقی"),
  APPROVED("approved", "Approved", "منظور شدہ"),
  REJECTED("rejected", "Rejected", "مسترد شدہ");

  companion object {
    fun fromWire(raw: String?): ModerationStatus =
      entries.firstOrNull { it.wireValue == raw } ?: PENDING
  }
}

enum class EnquiryStatus(val wireValue: String, val labelEn: String, val labelUr: String) {
  UNREAD("unread", "Unread", "نیا پیغام"),
  READ("read", "Read", "پڑھا گیا"),
  REPLIED("replied", "Replied", "جواب دیا گیا");

  companion object {
    fun fromWire(raw: String?): EnquiryStatus =
      entries.firstOrNull { it.wireValue == raw } ?: UNREAD
  }
}

enum class NotificationType(val wireValue: String) {
  ENQUIRY("enquiry"),
  LISTING_STATUS("listing_status"),
  ACCOUNT("account"),
  ANNOUNCEMENT("announcement");

  companion object {
    fun fromWire(raw: String?): NotificationType =
      entries.firstOrNull { it.wireValue == raw } ?: ANNOUNCEMENT
  }
}

enum class ReportStatus(val wireValue: String, val labelEn: String) {
  OPEN("open", "Open"),
  REVIEWED("reviewed", "Reviewed"),
  DISMISSED("dismissed", "Dismissed"),
  ACTION_TAKEN("action_taken", "Action Taken");

  companion object {
    fun fromWire(raw: String?): ReportStatus =
      entries.firstOrNull { it.wireValue == raw } ?: OPEN
  }
}

enum class AppLanguage(val code: String, val displayName: String) {
  ENGLISH("en", "English"),
  URDU("ur", "اردو (Urdu)");

  companion object {
    fun fromCode(raw: String?): AppLanguage =
      entries.firstOrNull { it.code == raw } ?: ENGLISH
  }
}

enum class SortOption(val labelEn: String, val labelUr: String) {
  NEWEST("Newest First", "تازہ ترین"),
  PRICE_LOW_HIGH("Price: Low to High", "کم سے زیادہ قیمت"),
  PRICE_HIGH_LOW("Price: High to Low", "زیادہ سے کم قیمت"),
  MOST_POPULAR("Most Popular", "سب سے مقبول")
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val firstName: String = "",
  val lastName: String = "",
  val email: String = "",
  val phone: String = "",
  val city: String = "",
  val role: String = UserRole.CUSTOMER.wireValue,
  val status: String = AccountStatus.ACTIVE.wireValue,
  val photoUrl: String = "",
  val language: String = AppLanguage.ENGLISH.code,
  val acceptedTerms: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val fullName: String
    get() = "$firstName $lastName".trim().ifBlank { email.substringBefore("@") }

  val userRole: UserRole
    get() = UserRole.fromWire(role)

  val accountStatus: AccountStatus
    get() = AccountStatus.fromWire(status)

  val appLanguage: AppLanguage
    get() = AppLanguage.fromCode(language)
}

@Keep
@IgnoreExtraProperties
data class SellerProfile(
  @DocumentId val id: String = "",
  val sellerId: String = "",
  val fullName: String = "",
  val businessName: String = "",
  val city: String = "",
  val area: String = "",
  val bio: String = "",
  val skills: List<String> = emptyList(),
  val businessDescription: String = "",
  val availability: String = "",
  val photoUrl: String = "",
  val publicPhone: String = "",
  val publicWhatsapp: String = "",
  val publicEmail: String = "",
  val showPhone: Boolean = true,
  val showWhatsapp: Boolean = true,
  val showEmail: Boolean = false,
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ProductListing(
  @DocumentId val id: String = "",
  val sellerId: String = "",
  val sellerName: String = "",
  val sellerPhotoUrl: String = "",
  val title: String = "",
  val description: String = "",
  val categoryId: String = "",
  val categoryName: String = "",
  val pricePkr: Double = 0.0,
  val city: String = "",
  val deliveryAvailable: Boolean = true,
  val deliveryInfo: String = "",
  val availabilityStatus: String = AvailabilityStatus.AVAILABLE.wireValue,
  val moderationStatus: String = ModerationStatus.PENDING.wireValue,
  val rejectionReason: String = "",
  val images: List<String> = emptyList(),
  val publicPhone: String = "",
  val publicWhatsapp: String = "",
  val publicEmail: String = "",
  val viewsCount: Long = 0L,
  val favoritesCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val availability: AvailabilityStatus
    get() = AvailabilityStatus.fromWire(availabilityStatus)

  val moderation: ModerationStatus
    get() = ModerationStatus.fromWire(moderationStatus)

  val primaryImage: String
    get() = images.firstOrNull().orEmpty()
}

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
  @DocumentId val id: String = "",
  val userId: String = "",
  val productId: String = "",
  val title: String = "",
  val pricePkr: Double = 0.0,
  val categoryName: String = "",
  val sellerName: String = "",
  val city: String = "",
  val thumbnailUrl: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Enquiry(
  @DocumentId val id: String = "",
  val customerId: String = "",
  val sellerId: String = "",
  val productId: String = "",
  val productTitle: String = "",
  val customerName: String = "",
  val customerPhone: String = "",
  val message: String = "",
  val status: String = EnquiryStatus.UNREAD.wireValue,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val enquiryStatus: EnquiryStatus
    get() = EnquiryStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class Review(
  @DocumentId val id: String = "",
  val productId: String = "",
  val sellerId: String = "",
  val customerId: String = "",
  val enquiryId: String = "",
  val customerName: String = "",
  val rating: Long = 5L,
  val comment: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
  @DocumentId val id: String = "",
  val recipientId: String = "",
  val senderId: String = "",
  val title: String = "",
  val body: String = "",
  val type: String = NotificationType.ANNOUNCEMENT.wireValue,
  val referenceId: String = "",
  val read: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val notificationType: NotificationType
    get() = NotificationType.fromWire(type)
}

@Keep
@IgnoreExtraProperties
data class ReportItem(
  @DocumentId val id: String = "",
  val reporterId: String = "",
  val reporterName: String = "",
  val targetType: String = "product",
  val targetId: String = "",
  val targetTitle: String = "",
  val reason: String = "",
  val details: String = "",
  val status: String = ReportStatus.OPEN.wireValue,
  val adminNotes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val reportStatus: ReportStatus
    get() = ReportStatus.fromWire(status)
}

data class CategoryInfo(
  val id: String,
  val nameEn: String,
  val nameUr: String,
  val subtitleEn: String,
  val sortOrder: Int,
  val isService: Boolean,
)

data class BusinessTipInfo(
  val id: String,
  val category: String,
  val categoryUr: String,
  val titleEn: String,
  val titleUr: String,
  val summaryEn: String,
  val summaryUr: String,
  val contentEn: String,
  val contentUr: String,
  val readMinutes: Int,
)

object PakistanCities {
  val list = listOf(
    "Lahore",
    "Karachi",
    "Islamabad",
    "Rawalpindi",
    "Faisalabad",
    "Multan",
    "Peshawar",
    "Quetta",
    "Sialkot",
    "Gujranwala",
    "Hyderabad",
    "Bahawalpur",
    "Sargodha",
    "Abbottabad",
    "Sukkur",
    "Swat",
    "Mardan",
    "Rahim Yar Khan",
  )
}

object HunarGharCategories {
  val all = listOf(
    CategoryInfo("clothing_stitching", "Clothing and Stitching", "ملبوسات اور سلائی", "Custom tailoring, bridal wear & pret", 1, false),
    CategoryInfo("handmade_crafts", "Handmade Crafts", "دستکاری", "Pottery, baskets, woven & heritage crafts", 2, false),
    CategoryInfo("embroidery_crochet", "Embroidery and Crochet", "کڑھائی اور کروشیا", "Phulkari, Mirror work, Crochet apparel", 3, false),
    CategoryInfo("homemade_food", "Homemade Food", "گھریلو کھانے", "Tiffins, pickles, spices & frozen meals", 4, false),
    CategoryInfo("baking_cakes", "Baking and Cakes", "بیکنگ اور کیک", "Custom cakes, pastries & artisan breads", 5, false),
    CategoryInfo("jewellery_making", "Jewellery Making", "زیورات سازی", "Handcrafted earrings, bangles & bridal sets", 6, false),
    CategoryInfo("beauty_makeup", "Beauty and Makeup Services", "بیوٹی اور میک اپ", "Home salon, party & bridal makeup", 7, true),
    CategoryInfo("mehndi_services", "Mehndi Services", "مہندی سروسز", "Bridal, Eid & festive henna artistry", 8, true),
    CategoryInfo("home_decoration", "Home Decoration", "گھر کی سجاوٹ", "Cushions, wall art, resin & table decor", 9, false),
    CategoryInfo("art_painting", "Art and Painting", "آرٹ اور پینٹنگ", "Calligraphy, canvas art & portraits", 10, false),
    CategoryInfo("tutoring_education", "Tutoring and Education", "ٹیوشن اور تعلیم", "School subjects, Quran & skill classes", 11, true),
    CategoryInfo("graphic_designing", "Graphic Designing", "گرافک ڈیزائننگ", "Logos, invitations & brand kits", 12, true),
    CategoryInfo("digital_marketing", "Digital Marketing", "ڈیجیٹل مارکیٹنگ", "Social media management & SEO", 13, true),
    CategoryInfo("freelancing_services", "Freelancing Services", "فری لانسنگ سروسز", "Writing, data entry & virtual assistance", 14, true),
    CategoryInfo("other_services", "Other Home-Based Services", "دیگر گھریلو خدمات", "Gift wrapping, tailoring repairs & more", 15, true),
  )

  fun findById(id: String): CategoryInfo? = all.firstOrNull { it.id == id }
}

object HunarGharBusinessTips {
  val categories = listOf("All", "Business Tips", "Marketing Tips", "Skill Development", "Entrepreneurship")

  val all = listOf(
    BusinessTipInfo(
      id = "tip_start_home",
      category = "Entrepreneurship",
      categoryUr = "کاروباری آغاز",
      titleEn = "How to Start a Home-Based Business",
      titleUr = "گھر سے کاروبار کیسے شروع کریں",
      summaryEn = "Turn your everyday talent into reliable income with low startup cost.",
      summaryUr = "کم سرمائے کے ساتھ اپنی صلاحیت کو مستقل آمدنی میں بدلیں۔",
      contentEn = "1. Choose one core skill you enjoy and can deliver consistently.\n2. Calculate material, packaging, and delivery costs before quoting.\n3. Start with 3 to 5 signature listings on HunarGhar with clear descriptions.\n4. Keep a simple daily notebook or digital log of orders, expenses, and customer feedback.\n5. Deliver on time—word of mouth across neighbourhoods is your strongest growth engine.",
      contentUr = "1۔ اپنی ایک بہترین مہارت منتخب کریں جسے آپ مستقل معیار کے ساتھ فراہم کر سکیں۔\n2۔ قیمت طے کرنے سے پہلے خام مال، پیکجنگ اور ڈیلیوری کے اخراجات کا حساب لگائیں۔\n3۔ ہنر گھر پر 3 سے 5 معیاری مصنوعات یا خدمات سے آغاز کریں۔\n4۔ روزانہ کے آرڈرز اور اخراجات کا سادہ ریکارڈ رکھیں۔\n5۔ وقت کی پابندی آپ کی سب سے بڑی پہچان ہے۔",
      readMinutes = 4,
    ),
    BusinessTipInfo(
      id = "tip_product_photos",
      category = "Skill Development",
      categoryUr = "مہارت میں بہتری",
      titleEn = "How to Take Attractive Product Pictures",
      titleUr = "مصنوعات کی پرکشش تصاویر کیسے بنائیں",
      summaryEn = "Natural daylight and clean backgrounds make handmade items shine.",
      summaryUr = "قدرتی روشنی اور صاف پس منظر سے اپنی مصنوعات کو نمایاں کریں۔",
      contentEn = "1. Shoot near a bright window during morning or late afternoon; avoid harsh flash.\n2. Use a plain cream cloth, wooden tray, or light surface so colours stay true.\n3. Take at least 3 angles: full product, close-up detail (stitching/texture), and scale in use.\n4. Wipe your phone lens before shooting and hold steady for crisp focus.",
      contentUr = "1۔ صبح یا سہ پہر کی قدرتی روشنی میں کھڑکی کے قریب تصویر لیں، فلیش سے گریز کریں۔\n2۔ سادہ کریم کپڑا یا صاف میز استعمال کریں تاکہ ڈیزائن نمایاں ہو۔\n3۔ کم از کم 3 زاویوں سے تصاویر لیں: مکمل تصویر، باریک کام کا کلوز اپ، اور استعمال کی جھلک۔\n4۔ تصویر لینے سے پہلے کیمرہ لینس صاف کریں۔",
      readMinutes = 3,
    ),
    BusinessTipInfo(
      id = "tip_pricing",
      category = "Business Tips",
      categoryUr = "کاروباری مشورے",
      titleEn = "How to Set Fair Product Prices in PKR",
      titleUr = "مصنوعات کی مناسب قیمت کیسے طے کریں",
      summaryEn = "Price your craft to cover materials, your skilled time, and healthy profit.",
      summaryUr = "لاگت، محنت اور مناسب منافع کو شامل کر کے صحیح قیمت مقرر کریں۔",
      contentEn = "Use the simple formula: Material Cost + Packaging + Your Labour Time + 20% to 30% Profit Margin.\nNever underprice your handwork just to compete—Pakistani buyers gladly pay fair PKR prices when craftsmanship, hygiene, and neat packaging are clearly shown in your listing.",
      contentUr = "سادہ فارمولا اپنائیں: خام مال کی لاگت + پیکجنگ + آپ کی محنت کا معاوضہ + 20 سے 30 فیصد منافع۔\nاپنے ہاتھ کے ہنر کی قیمت کم نہ کریں؛ معیار اور صفائی کی صورت میں گاہک مناسب قیمت خوشی سے ادا کرتے ہیں۔",
      readMinutes = 4,
    ),
    BusinessTipInfo(
      id = "tip_social_media",
      category = "Marketing Tips",
      categoryUr = "مارکیٹنگ مشورے",
      titleEn = "Promote Products on Social Media",
      titleUr = "سوشل میڈیا پر کاروبار کی تشہیر",
      summaryEn = "Share short behind-the-scenes stories to build trust with local buyers.",
      summaryUr = "اپنے کام کی جھلکیاں شیئر کر کے گاہکوں کا اعتماد جیتیں۔",
      contentEn = "1. Post short clips showing your embroidery, baking, or craft process—people love seeing authentic makers.\n2. Share your HunarGhar listing link in local community groups and women networks.\n3. Highlight seasonal occasions like Eid, Ramadan, wedding season, and winter collections.",
      contentUr = "1۔ سلائی، کڑھائی یا بیکنگ کے دوران مختصر ویڈیوز یا تصاویر شیئر کریں۔\n2۔ اپنے ہنر گھر لنک کو مقامی کمیونٹی گروپس میں شیئر کریں۔\n3۔ عید، رمضان، شادی سیزن اور سردیوں کے مطابق خصوصی پیشکشیں بنائیں۔",
      readMinutes = 4,
    ),
    BusinessTipInfo(
      id = "tip_whatsapp_business",
      category = "Marketing Tips",
      categoryUr = "مارکیٹنگ مشورے",
      titleEn = "How to Use WhatsApp Business Effectively",
      titleUr = "واٹس ایپ بزنس کا مؤثر استعمال",
      summaryEn = "Organize customer catalogues, quick replies, and order confirmations.",
      summaryUr = "کیٹلاگ، فوری جوابات اور آرڈر کی تصدیق کو منظم بنائیں۔",
      contentEn = "1. Set up a clear Business Profile with working hours and city.\n2. Use Quick Replies for common questions like delivery charges, advance policy, and turnaround days.\n3. Label chats as New Enquiry, Confirmed Order, and Delivered so no customer message is missed.",
      contentUr = "1۔ اپنے واٹس ایپ بزنس پروفائل میں شہر اور کام کے اوقات واضح لکھیں۔\n2۔ ڈیلیوری چارجز اور تیاری کے وقت کے لیے Quick Replies سیٹ کریں۔\n3۔ گاہکوں کی چیٹس پر لیبل لگائیں تاکہ کوئی آرڈر رہ نہ جائے۔",
      readMinutes = 3,
    ),
    BusinessTipInfo(
      id = "tip_customer_communication",
      category = "Business Tips",
      categoryUr = "کاروباری مشورے",
      titleEn = "Communicating Professionally with Customers",
      titleUr = "گاہکوں سے پروفیشنل انداز میں گفتگو",
      summaryEn = "Warm, clear communication turns first-time enquiries into loyal clients.",
      summaryUr = "شائستہ اور واضح گفتگو نئے گاہکوں کو مستقل گاہک بناتی ہے۔",
      contentEn = "1. Respond to HunarGhar enquiries politely within a few hours.\n2. Confirm exact size, colour, flavour, city delivery timeline, and total PKR amount in writing.\n3. Update the buyer proactively if custom work takes an extra day.",
      contentUr = "1۔ ہنر گھر پر آنے والے پیغامات کا جلد اور خوش اخلاقی سے جواب دیں۔\n2۔ سائز، رنگ، قیمت اور ڈیلیوری کا وقت تحریری طور پر واضح کریں۔\n3۔ اگر تیاری میں وقت لگے تو گاہک کو پیشگی آگاہ کریں۔",
      readMinutes = 3,
    ),
    BusinessTipInfo(
      id = "tip_digital_marketing",
      category = "Marketing Tips",
      categoryUr = "مارکیٹنگ مشورے",
      titleEn = "Digital Marketing Basics for Artisans",
      titleUr = "ہنرمند خواتین کے لیے ڈیجیٹل مارکیٹنگ",
      summaryEn = "Use keywords Pakistani shoppers actually search for.",
      summaryUr = "ایسے الفاظ استعمال کریں جو گاہک تلاش کرتے ہیں۔",
      contentEn = "Include clear keywords in your product titles: e.g. 'Handmade Phulkari Shawl Lahore' or 'Homemade Chicken Samosas Islamabad'. Mention delivery options (COD / Rider / Pickup) and turnaround time right in the first two lines.",
      contentUr = "اپنے پروڈکٹ کے عنوان میں واضح الفاظ اور شہر کا نام لکھیں، مثلاً 'ہاتھ سے کڑھا پھلکاری دوپٹہ لاہور'۔ ڈیلیوری کی سہولت اور تیاری کے دن ابتدائی سطروں میں بیان کریں۔",
      readMinutes = 4,
    ),
    BusinessTipInfo(
      id = "tip_manage_orders",
      category = "Entrepreneurship",
      categoryUr = "آرڈرز کا انتظام",
      titleEn = "How to Manage Customer Orders Smoothly",
      titleUr = "گاہکوں کے آرڈرز کا بہترین انتظام",
      summaryEn = "Avoid overbooking and deliver every order stress-free.",
      summaryUr = "بغیر دباؤ کے ہر آرڈر کو وقت پر مکمل کرنے کے طریقے۔",
      contentEn = "1. Track weekly capacity honestly—mark listings as 'Made to Order' when busy.\n2. Prepare packaging supplies in advance.\n3. Keep confirmed orders sorted by due date and send a photo of the finished item before dispatch.",
      contentUr = "1۔ اپنی ہفتہ وار گنجائش کے مطابق آرڈرز لیں اور مصروف ہونے پر 'آرڈر پر تیار' کا انتخاب کریں۔\n2۔ پیکجنگ کا سامان پہلے سے تیار رکھیں۔\n3۔ روانہ کرنے سے پہلے تیار شدہ چیز کی تصویر گاہک کو بھیجیں۔",
      readMinutes = 3,
    ),
    BusinessTipInfo(
      id = "tip_product_quality",
      category = "Skill Development",
      categoryUr = "معیار میں بہتری",
      titleEn = "Improving Product Quality & Packaging",
      titleUr = "معیار اور پیکجنگ کو بہتر بنانا",
      summaryEn = "Small finishing touches create 5-star reviews and repeat orders.",
      summaryUr = "عمدہ فنشنگ اور صاف پیکجنگ 5 اسٹار ریویوز دلاتی ہے۔",
      contentEn = "1. Inspect every piece in bright light before packing (trim loose threads, check seals on food jars).\n2. Add a small thank-you note with your HunarGhar business name.\n3. Ask satisfied buyers to leave an honest review on your listing!",
      contentUr = "1۔ پیک کرنے سے پہلے ہر چیز کا اچھی طرح معائنہ کریں۔\n2۔ اپنے کاروبار کے نام کا چھوٹا شکریہ کارڈ ساتھ رکھیں۔\n3۔ مطمئن گاہکوں سے ہنر گھر پر ریویو دینے کی درخواست کریں۔",
      readMinutes = 3,
    ),
  )
}
