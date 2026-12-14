package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.BookingDraft
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.data.CurrencyCode
import com.example.data.Hotel
import com.example.data.HotelCatalog
import com.example.data.PromoOffer
import com.example.data.RoomOption
import com.example.data.SavedHotelRecord
import com.example.data.SortOption
import com.example.data.StayEaseRepository
import com.example.data.UiState
import com.example.data.UserProfileRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class SearchParams(
    val destination: String = "Goa, India",
    val checkInShort: String = "14 Aug",
    val checkOutShort: String = "17 Aug",
    val checkInFull: String = "14 Aug 2026",
    val checkOutFull: String = "17 Aug 2026",
    val nights: Int = 3,
    val adults: Int = 2,
    val rooms: Int = 1,
) {
    val dateRangeLabel: String get() = "$checkInShort – $checkOutShort"
    val guestsRoomLabel: String
        get() = "$adults ${if (adults == 1) "Adult" else "Adults"} · $rooms ${if (rooms == 1) "Room" else "Rooms"}"
    val compactSummaryLabel: String
        get() = "${destination.substringBefore(",").trim().ifEmpty { "All Stays" }} · $dateRangeLabel · $adults Guests"
}

data class SearchFilterState(
    val sortOption: SortOption = SortOption.RECOMMENDED,
    val maxPriceInr: Int? = null,
    val minStarRating: Int? = null,
    val freeCancellationOnly: Boolean = false,
    val breakfastIncludedOnly: Boolean = false,
    val mapViewEnabled: Boolean = false,
)

data class CheckoutFormState(
    val guestTitle: String = "Mr.",
    val guestFullName: String = "",
    val guestEmail: String = "",
    val countryCode: String = "+91 (IN)",
    val phoneNumber: String = "",
    val selectedRequests: Set<String> = setOf("Late Check-in"),
    val promoInput: String = "STAY20",
    val appliedPromo: PromoOffer? = HotelCatalog.findPromoByCode("STAY20"),
    val promoError: String? = null,
    val isSubmitting: Boolean = false,
    val validationError: String? = null,
)

data class PriceBreakdown(
    val currency: CurrencyCode,
    val nights: Int,
    val roomsCount: Int,
    val nightlyRate: Double,
    val basePrice: Double,
    val discountAmount: Double,
    val taxesAndFees: Double,
    val resortFee: Double,
    val totalPayable: Double,
)

class StayEaseViewModel(
    private val repository: StayEaseRepository,
    val currentUserId: String,
    private val authDisplayName: String?,
    private val authEmail: String?,
) : ViewModel() {

    private val _searchParams = MutableStateFlow(SearchParams())
    val searchParams: StateFlow<SearchParams> = _searchParams.asStateFlow()

    private val _filterState = MutableStateFlow(SearchFilterState())
    val filterState: StateFlow<SearchFilterState> = _filterState.asStateFlow()

    private val _selectedHotelId = MutableStateFlow(HotelCatalog.hotels.first().id)
    val selectedHotelId: StateFlow<String> = _selectedHotelId.asStateFlow()

    private val _selectedRoomId = MutableStateFlow(HotelCatalog.hotels.first().rooms.first().id)
    val selectedRoomId: StateFlow<String> = _selectedRoomId.asStateFlow()

    private val _checkoutForm = MutableStateFlow(
        CheckoutFormState(
            guestFullName = authDisplayName?.takeIf { it.isNotBlank() } ?: "Alexander Wright",
            guestEmail = authEmail?.takeIf { it.isNotBlank() } ?: "alexander.wright@example.com",
            phoneNumber = "98765-43210",
        )
    )
    val checkoutForm: StateFlow<CheckoutFormState> = _checkoutForm.asStateFlow()

    private val _latestConfirmedBooking = MutableStateFlow<BookingRecord?>(null)
    val latestConfirmedBooking: StateFlow<BookingRecord?> = _latestConfirmedBooking.asStateFlow()

    private val _selectedTripTab = MutableStateFlow(BookingStatus.UPCOMING)
    val selectedTripTab: StateFlow<BookingStatus> = _selectedTripTab.asStateFlow()

    private val _notifications = MutableStateFlow(HotelCatalog.defaultNotifications)
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfileRecord?>> = repository.observeProfile(currentUserId)
        .map<UserProfileRecord?, UiState<UserProfileRecord?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val savedHotelsState: StateFlow<UiState<List<SavedHotelRecord>>> = repository.observeSavedHotels(currentUserId)
        .map<List<SavedHotelRecord>, UiState<List<SavedHotelRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing saved hotels", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load saved stays"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val bookingsState: StateFlow<UiState<List<BookingRecord>>> = repository.observeBookings(currentUserId)
        .map<List<BookingRecord>, UiState<List<BookingRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing bookings", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load bookings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val currency: StateFlow<CurrencyCode> = profileState
        .map { state ->
            val record = (state as? UiState.Success)?.data
            CurrencyCode.fromCode(record?.currency)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CurrencyCode.INR,
        )

    val savedHotelIds: StateFlow<Set<String>> = savedHotelsState
        .map { state ->
            ((state as? UiState.Success)?.data ?: emptyList()).map { it.hotelId }.toSet()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet(),
        )

    val filteredSearchResults: StateFlow<List<Hotel>> = combine(_searchParams, _filterState) { params, filter ->
        val base = HotelCatalog.searchHotels(params.destination)
        val filtered = base.filter { hotel ->
            val matchesPrice = filter.maxPriceInr == null || hotel.pricePerNightInr <= filter.maxPriceInr
            val matchesStars = filter.minStarRating == null || hotel.starCategory >= filter.minStarRating
            val matchesCancel = !filter.freeCancellationOnly || hotel.freeCancellation
            val matchesBreakfast = !filter.breakfastIncludedOnly || hotel.breakfastIncluded
            matchesPrice && matchesStars && matchesCancel && matchesBreakfast
        }
        when (filter.sortOption) {
            SortOption.RECOMMENDED -> filtered
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.pricePerNightInr }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.pricePerNightInr }
            SortOption.RATING_HIGH -> filtered.sortedByDescending { it.rating }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HotelCatalog.searchHotels("Goa, India"),
    )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, authDisplayName, authEmail)
        }
        viewModelScope.launch {
            profileState.collect { state ->
                val profile = (state as? UiState.Success)?.data ?: return@collect
                _checkoutForm.update { current ->
                    current.copy(
                        guestTitle = profile.title.ifBlank { current.guestTitle },
                        guestFullName = profile.fullName.ifBlank { current.guestFullName },
                        guestEmail = profile.email.ifBlank { current.guestEmail },
                        countryCode = profile.countryCode.ifBlank { current.countryCode },
                        phoneNumber = profile.phone.ifBlank { current.phoneNumber },
                    )
                }
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun updateDestination(destination: String) {
        _searchParams.update { it.copy(destination = destination) }
    }

    fun updateDates(checkInShort: String, checkOutShort: String, checkInFull: String, checkOutFull: String, nights: Int) {
        _searchParams.update {
            it.copy(
                checkInShort = checkInShort,
                checkOutShort = checkOutShort,
                checkInFull = checkInFull,
                checkOutFull = checkOutFull,
                nights = nights.coerceIn(1, 30),
            )
        }
    }

    fun updateGuestsAndRooms(adults: Int, rooms: Int) {
        _searchParams.update {
            it.copy(
                adults = adults.coerceIn(1, 12),
                rooms = rooms.coerceIn(1, 6),
            )
        }
    }

    fun updateSortOption(option: SortOption) {
        _filterState.update { it.copy(sortOption = option) }
    }

    fun updateMaxPriceInr(maxPriceInr: Int?) {
        _filterState.update { it.copy(maxPriceInr = maxPriceInr) }
    }

    fun updateMinStarRating(minStars: Int?) {
        _filterState.update { it.copy(minStarRating = minStars) }
    }

    fun toggleFreeCancellationFilter() {
        _filterState.update { it.copy(freeCancellationOnly = !it.freeCancellationOnly) }
    }

    fun toggleBreakfastIncludedFilter() {
        _filterState.update { it.copy(breakfastIncludedOnly = !it.breakfastIncludedOnly) }
    }

    fun toggleMapView() {
        _filterState.update { it.copy(mapViewEnabled = !it.mapViewEnabled) }
    }

    fun resetFilters() {
        _filterState.value = SearchFilterState()
    }

    fun selectHotel(hotelId: String) {
        val hotel = HotelCatalog.findHotelById(hotelId)
        _selectedHotelId.value = hotel.id
        _selectedRoomId.value = hotel.rooms.first().id
    }

    fun selectRoom(roomId: String) {
        _selectedRoomId.value = roomId
    }

    fun getSelectedHotel(): Hotel = HotelCatalog.findHotelById(_selectedHotelId.value)

    fun getSelectedRoom(hotel: Hotel = getSelectedHotel()): RoomOption =
        hotel.rooms.firstOrNull { it.id == _selectedRoomId.value } ?: hotel.rooms.first()

    fun toggleCurrency() {
        val next = if (currency.value == CurrencyCode.INR) CurrencyCode.USD else CurrencyCode.INR
        viewModelScope.launch {
            val result = repository.updateCurrency(currentUserId, next)
            if (result.isSuccess) {
                showMessage("Currency switched to ${next.code}")
            } else {
                showMessage("Could not update currency preference")
            }
        }
    }

    fun toggleSavedHotel(hotel: Hotel) {
        val currentlySaved = savedHotelIds.value.contains(hotel.id)
        viewModelScope.launch {
            val result = repository.toggleSavedHotel(currentUserId, hotel, currentlySaved)
            result.onSuccess { nowSaved ->
                showMessage(if (nowSaved) "Saved ${hotel.name} to wishlist" else "Removed ${hotel.name} from wishlist")
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Failed to update saved stays")
            }
        }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(unread = false) } }
    }

    fun updateGuestTitle(title: String) {
        _checkoutForm.update { it.copy(guestTitle = title, validationError = null) }
    }

    fun updateGuestFullName(name: String) {
        _checkoutForm.update { it.copy(guestFullName = name, validationError = null) }
    }

    fun updateGuestEmail(email: String) {
        _checkoutForm.update { it.copy(guestEmail = email, validationError = null) }
    }

    fun updateCountryCode(code: String) {
        _checkoutForm.update { it.copy(countryCode = code, validationError = null) }
    }

    fun updatePhoneNumber(phone: String) {
        _checkoutForm.update { it.copy(phoneNumber = phone, validationError = null) }
    }

    fun toggleSpecialRequest(requestLabel: String) {
        _checkoutForm.update { current ->
            val updated = if (requestLabel in current.selectedRequests) {
                current.selectedRequests - requestLabel
            } else {
                current.selectedRequests + requestLabel
            }
            current.copy(selectedRequests = updated)
        }
    }

    fun updatePromoInput(input: String) {
        _checkoutForm.update { it.copy(promoInput = input.uppercase(), promoError = null) }
    }

    fun applyPromoCode(codeOverride: String? = null) {
        val candidate = (codeOverride ?: _checkoutForm.value.promoInput).trim().uppercase()
        if (candidate.isEmpty()) {
            _checkoutForm.update { it.copy(promoError = "Enter a promo code like STAY20 or HDFC15") }
            return
        }
        val promo = HotelCatalog.findPromoByCode(candidate)
        if (promo != null) {
            _checkoutForm.update {
                it.copy(
                    promoInput = promo.code,
                    appliedPromo = promo,
                    promoError = null,
                )
            }
            showMessage("Promo code ${promo.code} applied!")
        } else {
            _checkoutForm.update {
                it.copy(
                    promoError = "Invalid code. Try STAY20 or HDFC15.",
                )
            }
        }
    }

    fun removePromoCode() {
        _checkoutForm.update {
            it.copy(
                appliedPromo = null,
                promoInput = "",
                promoError = null,
            )
        }
    }

    fun calculatePriceBreakdown(
        room: RoomOption = getSelectedRoom(),
        params: SearchParams = _searchParams.value,
        appliedPromo: PromoOffer? = _checkoutForm.value.appliedPromo,
        currencyCode: CurrencyCode = currency.value,
    ): PriceBreakdown {
        val baseInr = room.pricePerNightInr.toDouble() * params.nights * params.rooms
        val discountInr = when {
            appliedPromo == null -> 0.0
            appliedPromo.discountPercent > 0 -> (baseInr * appliedPromo.discountPercent / 100.0)
            else -> appliedPromo.flatDiscountInr.toDouble().coerceAtMost(baseInr * 0.5)
        }
        val taxableInr = (baseInr - discountInr).coerceAtLeast(0.0)
        val taxesInr = taxableInr * 0.10
        val resortFeeInr = 750.0 * params.rooms
        val totalInr = taxableInr + taxesInr + resortFeeInr

        fun conv(v: Double): Double {
            val raw = currencyCode.convertFromInr(v)
            return if (currencyCode == CurrencyCode.INR) raw.roundToInt().toDouble()
            else (raw * 100.0).roundToInt() / 100.0
        }

        return PriceBreakdown(
            currency = currencyCode,
            nights = params.nights,
            roomsCount = params.rooms,
            nightlyRate = conv(room.pricePerNightInr.toDouble()),
            basePrice = conv(baseInr),
            discountAmount = conv(discountInr),
            taxesAndFees = conv(taxesInr),
            resortFee = conv(resortFeeInr),
            totalPayable = conv(totalInr),
        )
    }

    fun submitBooking(onSuccess: () -> Unit) {
        val form = _checkoutForm.value
        val hotel = getSelectedHotel()
        val room = getSelectedRoom(hotel)
        val params = _searchParams.value
        val breakdown = calculatePriceBreakdown(room, params, form.appliedPromo, currency.value)

        val fullName = form.guestFullName.trim()
        val email = form.guestEmail.trim()
        val phone = form.phoneNumber.trim()
        if (fullName.isEmpty()) {
            _checkoutForm.update { it.copy(validationError = "Please enter the guest's full name.") }
            return
        }
        if (email.length < 3 || !email.contains("@")) {
            _checkoutForm.update { it.copy(validationError = "Please enter a valid email address.") }
            return
        }
        if (phone.length < 3) {
            _checkoutForm.update { it.copy(validationError = "Please enter a valid mobile number.") }
            return
        }

        _checkoutForm.update { it.copy(isSubmitting = true, validationError = null) }

        val draft = BookingDraft(
            hotel = hotel,
            room = room,
            checkInDate = params.checkInFull,
            checkOutDate = params.checkOutFull,
            nights = params.nights,
            roomsCount = params.rooms,
            adultsCount = params.adults,
            guestTitle = form.guestTitle,
            guestFullName = fullName,
            guestEmail = email,
            guestPhone = "${form.countryCode.substringBefore(" ")} $phone",
            specialRequests = form.selectedRequests.toList(),
            promoCode = form.appliedPromo?.code ?: "",
            currency = breakdown.currency,
            basePrice = breakdown.basePrice,
            discountAmount = breakdown.discountAmount,
            taxesAndFees = breakdown.taxesAndFees,
            resortFee = breakdown.resortFee,
            totalPayable = breakdown.totalPayable,
        )

        viewModelScope.launch {
            val result = repository.createBooking(currentUserId, draft)
            _checkoutForm.update { it.copy(isSubmitting = false) }
            result.onSuccess { record ->
                _latestConfirmedBooking.value = record
                _selectedTripTab.value = BookingStatus.UPCOMING
                showMessage("Booking ${record.bookingCode} confirmed!")
                onSuccess()
            }.onFailure { err ->
                _checkoutForm.update {
                    it.copy(validationError = err.localizedMessage ?: "Unable to complete booking.")
                }
            }
        }
    }

    fun selectTripTab(status: BookingStatus) {
        _selectedTripTab.value = status
    }

    fun dismissConfirmationBanner() {
        _latestConfirmedBooking.value = null
    }

    fun modifyUpcomingBooking(
        bookingId: String,
        checkInDate: String,
        checkOutDate: String,
        nights: Int,
        specialRequests: List<String>,
        guestFullName: String,
        guestEmail: String,
        guestPhone: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.modifyBooking(
                userId = currentUserId,
                bookingId = bookingId,
                checkInDate = checkInDate,
                checkOutDate = checkOutDate,
                nights = nights,
                specialRequests = specialRequests,
                guestFullName = guestFullName,
                guestEmail = guestEmail,
                guestPhone = guestPhone,
            )
            result.onSuccess {
                showMessage("Booking updated successfully")
                onComplete()
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Failed to modify booking")
            }
        }
    }

    fun cancelUpcomingBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.cancelBooking(currentUserId, bookingId)
            result.onSuccess {
                showMessage("Booking cancelled")
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Failed to cancel booking")
            }
        }
    }

    fun saveUserProfile(
        title: String,
        fullName: String,
        email: String,
        countryCode: String,
        phone: String,
        currency: CurrencyCode,
    ) {
        viewModelScope.launch {
            val result = repository.updateProfile(
                userId = currentUserId,
                title = title,
                fullName = fullName,
                email = email,
                countryCode = countryCode,
                phone = phone,
                currency = currency.code,
                language = "EN",
            )
            result.onSuccess {
                showMessage("Profile saved to cloud")
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    private companion object {
        const val TAG = "StayEaseVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
