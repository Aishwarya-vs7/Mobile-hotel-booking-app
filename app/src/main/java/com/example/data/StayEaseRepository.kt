package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class StayEaseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user Firestore operation." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfileRecord?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedHotels(userId: String): Flow<List<SavedHotelRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/saved_hotels"
        emitAll(
            db.collection("users").document(uid).collection("saved_hotels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedHotelRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookings(userId: String): Flow<List<BookingRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BookingRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(
        userId: String,
        displayName: String?,
        email: String?,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(100) ?: "StayEase Guest"
                val safeEmail = email?.trim()?.take(120) ?: ""
                val payload = mapOf(
                    "userId" to uid,
                    "title" to "Mr.",
                    "fullName" to safeName,
                    "email" to safeEmail,
                    "countryCode" to "+91 (IN)",
                    "phone" to "",
                    "currency" to CurrencyCode.INR.code,
                    "language" to "EN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        title: String,
        fullName: String,
        email: String,
        countryCode: String,
        phone: String,
        currency: String,
        language: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeTitle = if (title in HotelCatalog.guestTitles) title else "Mr."
            val safeName = fullName.trim().take(100)
            require(safeName.isNotEmpty()) { "Full name cannot be empty." }
            val safeEmail = email.trim().take(120)
            val safeCountryCode = countryCode.trim().ifEmpty { "+91 (IN)" }.take(20)
            val safePhone = phone.trim().take(30)
            val safeCurrency = CurrencyCode.fromCode(currency).code
            val safeLanguage = language.trim().ifEmpty { "EN" }.take(10)

            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "fullName" to safeName,
                        "email" to safeEmail,
                        "countryCode" to safeCountryCode,
                        "phone" to safePhone,
                        "currency" to safeCurrency,
                        "language" to safeLanguage,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to safeTitle,
                        "fullName" to safeName,
                        "email" to safeEmail,
                        "countryCode" to safeCountryCode,
                        "phone" to safePhone,
                        "currency" to safeCurrency,
                        "language" to safeLanguage,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCurrency(userId: String, currency: CurrencyCode): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "currency" to currency.code,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ensureProfileExists(uid, auth.currentUser?.displayName, auth.currentUser?.email)
                docRef.update(
                    mapOf(
                        "currency" to currency.code,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavedHotel(
        userId: String,
        hotel: Hotel,
        currentlySaved: Boolean,
    ): Result<Boolean> {
        val path = "users/$userId/saved_hotels/${hotel.id}"
        return try {
            val uid = requireUserId(userId)
            require(hotel.id.matches(Regex("^[a-zA-Z0-9_\\-]{1,64}$"))) { "Invalid hotel identifier." }
            val docRef = db.collection("users").document(uid)
                .collection("saved_hotels").document(hotel.id)
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "hotelId" to hotel.id,
                    "hotelName" to hotel.name.take(120),
                    "location" to hotel.locationSubtitle.take(160),
                    "imageUrl" to hotel.primaryImageUrl.take(1000),
                    "rating" to hotel.rating.coerceIn(0.0, 5.0),
                    "pricePerNightInr" to hotel.pricePerNightInr.coerceIn(0, 1000000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlySaved) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createBooking(userId: String, draft: BookingDraft): Result<BookingRecord> {
        var path = "users/$userId/bookings"
        return try {
            val uid = requireUserId(userId)
            val safeFullName = draft.guestFullName.trim().take(100)
            val safeEmail = draft.guestEmail.trim().take(120)
            val safePhone = draft.guestPhone.trim().take(40)
            require(safeFullName.isNotEmpty()) { "Please enter the guest's full name." }
            require(safeEmail.length >= 3 && safeEmail.contains("@")) { "Please enter a valid email address." }
            require(safePhone.length >= 3) { "Please enter a valid mobile number." }

            val safeTitle = if (draft.guestTitle in HotelCatalog.guestTitles) draft.guestTitle else "Mr."
            val bookingCode = "#SE-${Random.nextInt(100000, 999999)}"
            val docRef = db.collection("users").document(uid).collection("bookings").document()
            path = docRef.path

            val safeRequests = draft.specialRequests.take(10).map { it.take(60) }
            val instructions = "Standard 3:00 PM · ID required"

            val payload = mapOf(
                "bookingCode" to bookingCode,
                "hotelId" to draft.hotel.id.take(64),
                "hotelName" to draft.hotel.name.take(120),
                "location" to draft.hotel.area.take(160),
                "imageUrl" to draft.hotel.primaryImageUrl.take(1000),
                "roomId" to draft.room.id.take(64),
                "roomName" to draft.room.name.take(100),
                "checkInDate" to draft.checkInDate.take(40),
                "checkOutDate" to draft.checkOutDate.take(40),
                "nights" to draft.nights.coerceIn(1, 60),
                "roomsCount" to draft.roomsCount.coerceIn(1, 10),
                "adultsCount" to draft.adultsCount.coerceIn(1, 20),
                "guestTitle" to safeTitle,
                "guestFullName" to safeFullName,
                "guestEmail" to safeEmail,
                "guestPhone" to safePhone,
                "specialRequests" to safeRequests,
                "promoCode" to draft.promoCode.trim().uppercase().take(32),
                "currency" to draft.currency.code,
                "basePrice" to draft.basePrice.coerceIn(0.0, 10000000.0),
                "discountAmount" to draft.discountAmount.coerceIn(0.0, 10000000.0),
                "taxesAndFees" to draft.taxesAndFees.coerceIn(0.0, 10000000.0),
                "resortFee" to draft.resortFee.coerceIn(0.0, 10000000.0),
                "totalPayable" to draft.totalPayable.coerceIn(0.0, 10000000.0),
                "status" to BookingStatus.UPCOMING.name,
                "checkInInstructions" to instructions,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()

            Result.success(
                BookingRecord(
                    id = docRef.id,
                    bookingCode = bookingCode,
                    hotelId = draft.hotel.id,
                    hotelName = draft.hotel.name,
                    location = draft.hotel.area,
                    imageUrl = draft.hotel.primaryImageUrl,
                    roomId = draft.room.id,
                    roomName = draft.room.name,
                    checkInDate = draft.checkInDate,
                    checkOutDate = draft.checkOutDate,
                    nights = draft.nights.toLong(),
                    roomsCount = draft.roomsCount.toLong(),
                    adultsCount = draft.adultsCount.toLong(),
                    guestTitle = safeTitle,
                    guestFullName = safeFullName,
                    guestEmail = safeEmail,
                    guestPhone = safePhone,
                    specialRequests = safeRequests,
                    promoCode = draft.promoCode.trim().uppercase(),
                    currency = draft.currency.code,
                    basePrice = draft.basePrice,
                    discountAmount = draft.discountAmount,
                    taxesAndFees = draft.taxesAndFees,
                    resortFee = draft.resortFee,
                    totalPayable = draft.totalPayable,
                    status = BookingStatus.UPCOMING.name,
                    checkInInstructions = instructions,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun modifyBooking(
        userId: String,
        bookingId: String,
        checkInDate: String,
        checkOutDate: String,
        nights: Int,
        specialRequests: List<String>,
        guestFullName: String,
        guestEmail: String,
        guestPhone: String,
    ): Result<Unit> {
        val path = "users/$userId/bookings/$bookingId"
        return try {
            val uid = requireUserId(userId)
            require(bookingId.isNotBlank()) { "Booking ID cannot be blank." }
            val safeName = guestFullName.trim().take(100)
            val safeEmail = guestEmail.trim().take(120)
            val safePhone = guestPhone.trim().take(40)
            require(safeName.isNotEmpty()) { "Guest name is required." }
            require(safeEmail.length >= 3 && safeEmail.contains("@")) { "Valid email is required." }
            require(safePhone.length >= 3) { "Valid phone number is required." }

            val docRef = db.collection("users").document(uid)
                .collection("bookings").document(bookingId)
            docRef.update(
                mapOf(
                    "checkInDate" to checkInDate.trim().take(40),
                    "checkOutDate" to checkOutDate.trim().take(40),
                    "nights" to nights.coerceIn(1, 60),
                    "specialRequests" to specialRequests.take(10).map { it.take(60) },
                    "guestFullName" to safeName,
                    "guestEmail" to safeEmail,
                    "guestPhone" to safePhone,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(userId: String, bookingId: String): Result<Unit> {
        val path = "users/$userId/bookings/$bookingId"
        return try {
            val uid = requireUserId(userId)
            require(bookingId.isNotBlank()) { "Booking ID cannot be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("bookings").document(bookingId)
            docRef.update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
