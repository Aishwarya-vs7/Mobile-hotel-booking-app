package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

enum class CurrencyCode(val code: String, val symbol: String, val inrToCurrencyRate: Double) {
    INR("INR", "₹", 1.0),
    USD("USD", "$", 1.0 / 84.0);

    fun convertFromInr(amountInr: Double): Double =
        if (this == INR) amountInr else amountInr * inrToCurrencyRate

    fun formatAmount(amountInSelectedCurrency: Double, includeDecimals: Boolean = false): String {
        return when (this) {
            INR -> {
                val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
                "₹${formatter.format(amountInSelectedCurrency.roundToInt())}"
            }
            USD -> {
                if (includeDecimals) {
                    String.format(Locale.US, "$%.2f", amountInSelectedCurrency)
                } else {
                    val formatter = NumberFormat.getIntegerInstance(Locale.US)
                    "$${formatter.format(amountInSelectedCurrency.roundToInt())}"
                }
            }
        }
    }

    fun formatFromInr(amountInr: Int, includeDecimals: Boolean = false): String =
        formatAmount(convertFromInr(amountInr.toDouble()), includeDecimals)

    companion object {
        fun fromCode(raw: String?): CurrencyCode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: INR
    }
}

enum class BookingStatus {
    UPCOMING,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    RATING_HIGH("Guest Rating"),
}

data class DestinationItem(
    val id: String,
    val name: String,
    val fullQuery: String,
    val startingPriceInr: Int,
    val imageUrl: String,
)

data class PromoOffer(
    val id: String,
    val badge: String,
    val title: String,
    val description: String,
    val code: String,
    val discountPercent: Int,
    val flatDiscountInr: Int,
    val useSecondaryGradient: Boolean,
)

data class RoomOption(
    val id: String,
    val name: String,
    val badgeLabel: String,
    val breakfastIncluded: Boolean,
    val bedInfo: String,
    val sizeSqm: Int,
    val freeCancellation: Boolean,
    val pricePerNightInr: Int,
    val imageUrl: String,
)

data class HotelReview(
    val id: String,
    val guestName: String,
    val stayDate: String,
    val rating: Double,
    val comment: String,
)

data class Hotel(
    val id: String,
    val name: String,
    val city: String,
    val area: String,
    val locationSubtitle: String,
    val fullAddress: String,
    val rating: Double,
    val ratingLabel: String,
    val reviewCountLabel: String,
    val starCategory: Int,
    val pricePerNightInr: Int,
    val originalPricePerNightInr: Int,
    val taxesPerNightInr: Int,
    val dealBadge: String?,
    val savingsBadge: String?,
    val amenities: List<String>,
    val freeCancellation: Boolean,
    val breakfastIncluded: Boolean,
    val overviewText: String,
    val imageUrls: List<String>,
    val totalPhotoCount: Int,
    val mapRelativeX: Float,
    val mapRelativeY: Float,
    val featuredOnHome: Boolean,
    val rooms: List<RoomOption>,
    val reviews: List<HotelReview>,
) {
    val primaryImageUrl: String get() = imageUrls.firstOrNull().orEmpty()
}

// --- FIRESTORE PERSISTED MODELS (Strictly matching firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Mr.",
    val fullName: String = "Guest Traveler",
    val email: String = "",
    val countryCode: String = "+91 (IN)",
    val phone: String = "",
    val currency: String = "INR",
    val language: String = "EN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedHotelRecord(
    @DocumentId val id: String = "",
    val hotelId: String = "",
    val hotelName: String = "",
    val location: String = "",
    val imageUrl: String = "",
    val rating: Double = 4.5,
    val pricePerNightInr: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookingRecord(
    @DocumentId val id: String = "",
    val bookingCode: String = "",
    val hotelId: String = "",
    val hotelName: String = "",
    val location: String = "",
    val imageUrl: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val nights: Long = 1L,
    val roomsCount: Long = 1L,
    val adultsCount: Long = 2L,
    val guestTitle: String = "Mr.",
    val guestFullName: String = "",
    val guestEmail: String = "",
    val guestPhone: String = "",
    val specialRequests: List<String> = emptyList(),
    val promoCode: String = "",
    val currency: String = "INR",
    val basePrice: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxesAndFees: Double = 0.0,
    val resortFee: Double = 0.0,
    val totalPayable: Double = 0.0,
    val status: String = BookingStatus.UPCOMING.name,
    val checkInInstructions: String = "Standard 3:00 PM · ID required",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bookingStatus: BookingStatus get() = BookingStatus.fromRaw(status)
    val currencyCode: CurrencyCode get() = CurrencyCode.fromCode(currency)
}

data class BookingDraft(
    val hotel: Hotel,
    val room: RoomOption,
    val checkInDate: String,
    val checkOutDate: String,
    val nights: Int,
    val roomsCount: Int,
    val adultsCount: Int,
    val guestTitle: String,
    val guestFullName: String,
    val guestEmail: String,
    val guestPhone: String,
    val specialRequests: List<String>,
    val promoCode: String,
    val currency: CurrencyCode,
    val basePrice: Double,
    val discountAmount: Double,
    val taxesAndFees: Double,
    val resortFee: Double,
    val totalPayable: Double,
)

data class AppNotification(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val unread: Boolean,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
