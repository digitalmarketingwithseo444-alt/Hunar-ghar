package com.example.util

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

data class HunarGharStrings(
  val isUrdu: Boolean,
  val appName: String = if (isUrdu) "ہنر گھر" else "HunarGhar",
  val tagline: String = if (isUrdu) "آپ کا ہنر، آپ کا گھر، آپ کی کمائی" else "Your Skills, Your Home, Your Earnings.",
  val supportCta: String = if (isUrdu) "ہنرمند خواتین کا ساتھ دیں — مقامی خریدیں" else "Support Women Entrepreneurs – Shop Local.",
  val searchHint: String = if (isUrdu) "مصنوعات، خدمات، شہر یا ہنرمند تلاش کریں..." else "Search products, services, sellers, or cities...",
  val browseCategories: String = if (isUrdu) "اقسام دیکھیں" else "Browse Categories",
  val featuredProducts: String = if (isUrdu) "نمایاں مصنوعات" else "Featured Products",
  val popularServices: String = if (isUrdu) "مقبول خدمات" else "Popular Services",
  val recentlyAdded: String = if (isUrdu) "حالیہ شامل کردہ" else "Recently Added",
  val recommendedSellers: String = if (isUrdu) "تجویز کردہ ہنرمند" else "Recommended Sellers",
  val nearbySellers: String = if (isUrdu) "قریبی ہنرمند خواتین" else "Nearby Sellers",
  val viewDetails: String = if (isUrdu) "تفصیل دیکھیں" else "View Details",
  val home: String = if (isUrdu) "ہوم" else "Home",
  val categories: String = if (isUrdu) "اقسام" else "Categories",
  val favorites: String = if (isUrdu) "پسندیدہ" else "Favorites",
  val notifications: String = if (isUrdu) "اطلاعات" else "Notifications",
  val profile: String = if (isUrdu) "پروفائل" else "Profile",
  val dashboard: String = if (isUrdu) "ڈیش بورڈ" else "Dashboard",
  val myProducts: String = if (isUrdu) "میری مصنوعات" else "My Products",
  val addProduct: String = if (isUrdu) "نیا شامل کریں" else "Add Product",
  val enquiries: String = if (isUrdu) "پیغامات" else "Enquiries",
  val users: String = if (isUrdu) "صارفین" else "Users",
  val listings: String = if (isUrdu) "فہرستیں" else "Listings",
  val reports: String = if (isUrdu) "رپورٹس" else "Reports",
  val businessTips: String = if (isUrdu) "کاروباری مشورے" else "Business Tips",
  val settings: String = if (isUrdu) "ترتیبات" else "Settings",
  val signOut: String = if (isUrdu) "لاگ آؤٹ" else "Sign Out",
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalStrings = staticCompositionLocalOf { HunarGharStrings(isUrdu = false) }

object FormatUtils {
  fun formatPkr(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = 0
    return "PKR ${nf.format(amount.toLong())}"
  }

  fun formatTimestamp(ts: Timestamp?): String {
    val date = ts?.toDate() ?: return "Just now"
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    return sdf.format(date)
  }

  fun normalizePakistaniPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() || it == '+' }.trim()
    return when {
      digits.startsWith("+92") -> digits
      digits.startsWith("92") && digits.length >= 11 -> "+$digits"
      digits.startsWith("03") && digits.length >= 10 -> "+92${digits.drop(1)}"
      else -> digits
    }
  }

  fun isValidPakistaniPhone(raw: String): Boolean {
    val normalized = normalizePakistaniPhone(raw)
    return normalized.matches(Regex("^\\+923\\d{9}$")) ||
      normalized.matches(Regex("^\\+92\\d{9,10}$"))
  }

  fun whatsAppUrl(phone: String, message: String): String {
    val digits = normalizePakistaniPhone(phone).filter { it.isDigit() }
    val encoded = java.net.URLEncoder.encode(message, "UTF-8")
    return "https://wa.me/$digits?text=$encoded"
  }
}
