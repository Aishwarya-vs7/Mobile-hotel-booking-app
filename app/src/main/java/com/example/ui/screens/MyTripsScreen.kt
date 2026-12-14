package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.data.HotelCatalog
import com.example.data.UiState
import com.example.ui.components.StayEaseAsyncImage
import com.example.ui.theme.StayOnPrimaryFixed
import com.example.ui.theme.StayOnSuccess
import com.example.ui.theme.StayOnSuccessContainer
import com.example.ui.theme.StayPrimaryFixed
import com.example.ui.theme.StaySuccess
import com.example.ui.theme.StaySuccessContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MyTripsScreen(
    bookingsState: UiState<List<BookingRecord>>,
    latestConfirmedBooking: BookingRecord?,
    selectedTab: BookingStatus,
    onSelectTab: (BookingStatus) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onModifyBooking: (
        bookingId: String,
        checkInDate: String,
        checkOutDate: String,
        nights: Int,
        specialRequests: List<String>,
        guestFullName: String,
        guestEmail: String,
        guestPhone: String,
        onComplete: () -> Unit,
    ) -> Unit,
    onCancelBooking: (String) -> Unit,
    onExploreHotels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var voucherBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var editingBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var cancellingBooking by remember { mutableStateOf<BookingRecord?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // TopAppBar matching Mobile_Booking_Confirmation___My_Trips.html
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("trips_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("trips_notifications_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val allBookings = (bookingsState as? UiState.Success)?.data ?: emptyList()
            val filteredBookings = allBookings.filter { it.bookingStatus == selectedTab }
            val heroConfirmation = latestConfirmedBooking ?: allBookings.firstOrNull { it.bookingStatus == BookingStatus.UPCOMING }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 1. Booking Confirmation Card
                if (heroConfirmation != null) {
                    item(key = "confirmation_banner") {
                        BookingConfirmationBanner(
                            booking = heroConfirmation,
                            onDownloadVoucher = { voucherBooking = heroConfirmation },
                        )
                    }
                }

                // 2. My Trips Header & Segmented Tabs
                item(key = "trips_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.nav_my_trips),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${allBookings.size} ${if (allBookings.size == 1) "Booking" else "Bookings"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Segmented Tab Control
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf(
                                    BookingStatus.UPCOMING to stringResource(R.string.trips_upcoming),
                                    BookingStatus.COMPLETED to stringResource(R.string.trips_completed),
                                    BookingStatus.CANCELLED to stringResource(R.string.trips_cancelled),
                                ).forEach { (status, label) ->
                                    val active = selectedTab == status
                                    Surface(
                                        color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        shape = RoundedCornerShape(7.dp),
                                        shadowElevation = if (active) 2.dp else 0.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(7.dp))
                                            .clickable { onSelectTab(status) }
                                            .testTag("trips_tab_${status.name.lowercase()}"),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 9.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Trip List States
                when (bookingsState) {
                    is UiState.Loading -> {
                        item(key = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    is UiState.Error -> {
                        item(key = "error") {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = bookingsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (filteredBookings.isEmpty()) {
                            item(key = "empty_trips") {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Luggage,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                            modifier = Modifier.size(44.dp),
                                        )
                                        Text(
                                            text = "No ${selectedTab.name.lowercase()} trips yet",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Book a resort or boutique villa from Explore and your instant voucher will appear right here.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Button(
                                            onClick = onExploreHotels,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("empty_trips_explore_button"),
                                        ) {
                                            Text("Explore Hotels")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filteredBookings, key = { it.id }) { booking ->
                                TripBookingCard(
                                    booking = booking,
                                    onViewClick = { voucherBooking = booking },
                                    onModifyClick = { editingBooking = booking },
                                    onCancelClick = { cancellingBooking = booking },
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    // Digital Voucher Bottom Sheet
    voucherBooking?.let { booking ->
        ModalBottomSheet(
            onDismissRequest = { voucherBooking = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            val showDecimals = booking.currencyCode.code == "USD"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Digital Hotel Voucher",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Booking ID ${booking.bookingCode}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Surface(
                        color = StaySuccessContainer,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "Voucher QR",
                            tint = StaySuccess,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(36.dp),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                VoucherDetailRow("Hotel", booking.hotelName)
                VoucherDetailRow("Location", booking.location)
                VoucherDetailRow("Room", booking.roomName)
                VoucherDetailRow("Stay Dates", "${booking.checkInDate} – ${booking.checkOutDate} (${booking.nights} nights)")
                VoucherDetailRow("Guest", "${booking.guestTitle} ${booking.guestFullName}")
                VoucherDetailRow("Contact", "${booking.guestEmail} · ${booking.guestPhone}")
                VoucherDetailRow("Check-in Policy", booking.checkInInstructions)
                if (booking.specialRequests.isNotEmpty()) {
                    VoucherDetailRow("Special Requests", booking.specialRequests.joinToString(", "))
                }
                VoucherDetailRow(
                    "Total Paid",
                    booking.currencyCode.formatAmount(booking.totalPayable, showDecimals),
                )

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val voucherText = buildString {
                            appendLine("StayEase Booking Voucher (${booking.bookingCode})")
                            appendLine("Hotel: ${booking.hotelName} - ${booking.location}")
                            appendLine("Room: ${booking.roomName}")
                            appendLine("Dates: ${booking.checkInDate} to ${booking.checkOutDate} (${booking.nights} nights)")
                            appendLine("Guest: ${booking.guestTitle} ${booking.guestFullName}")
                            appendLine("Total: ${booking.currencyCode.formatAmount(booking.totalPayable, showDecimals)}")
                            appendLine("Check-in: ${booking.checkInInstructions}")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "StayEase Voucher ${booking.bookingCode}")
                            putExtra(Intent.EXTRA_TEXT, voucherText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Voucher"))
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("share_voucher_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share / Save Voucher", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Modify Upcoming Booking Sheet
    editingBooking?.let { booking ->
        var checkIn by remember(booking.id) { mutableStateOf(booking.checkInDate) }
        var checkOut by remember(booking.id) { mutableStateOf(booking.checkOutDate) }
        var nights by remember(booking.id) { mutableIntStateOf(booking.nights.toInt().coerceAtLeast(1)) }
        var guestName by remember(booking.id) { mutableStateOf(booking.guestFullName) }
        var guestEmail by remember(booking.id) { mutableStateOf(booking.guestEmail) }
        var guestPhone by remember(booking.id) { mutableStateOf(booking.guestPhone) }
        var selectedReqs by remember(booking.id) { mutableStateOf(booking.specialRequests.toSet()) }

        ModalBottomSheet(
            onDismissRequest = { editingBooking = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Modify Reservation ${booking.bookingCode}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = checkIn,
                        onValueChange = { checkIn = it },
                        label = { Text("Check-in") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = checkOut,
                        onValueChange = { checkOut = it },
                        label = { Text("Check-out") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = guestName,
                    onValueChange = { guestName = it },
                    label = { Text("Guest Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = guestPhone,
                    onValueChange = { guestPhone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Special Requests",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HotelCatalog.specialRequestOptions.forEach { req ->
                        val active = req in selectedReqs
                        Surface(
                            shape = CircleShape,
                            color = if (active) StayPrimaryFixed else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedReqs = if (active) selectedReqs - req else selectedReqs + req
                                },
                        ) {
                            Text(
                                text = req,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) StayOnPrimaryFixed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onModifyBooking(
                            booking.id,
                            checkIn,
                            checkOut,
                            nights,
                            selectedReqs.toList(),
                            guestName,
                            guestEmail,
                            guestPhone,
                        ) {
                            editingBooking = null
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_booking_modification_button"),
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Cancel Confirmation Dialog
    cancellingBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { cancellingBooking = null },
            title = { Text("Cancel Booking ${booking.bookingCode}?") },
            text = {
                Text("Free cancellation applies to ${booking.hotelName}. Your booking will be moved to the Cancelled tab.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancelBooking(booking.id)
                        cancellingBooking = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Cancel Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { cancellingBooking = null }) {
                    Text("Keep Trip")
                }
            },
        )
    }
}

@Composable
private fun BookingConfirmationBanner(
    booking: BookingRecord,
    onDownloadVoucher: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StaySuccessContainer),
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = StayOnSuccessContainer.copy(alpha = 0.08f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 20.dp, y = 20.dp)
                .size(120.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(StaySuccess),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = StayOnSuccess,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.trips_success),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        ),
                        color = StaySuccess,
                    )
                    Text(
                        text = stringResource(R.string.trips_booking_confirmed),
                        style = MaterialTheme.typography.headlineMedium,
                        color = StayOnSuccessContainer,
                    )
                }
            }

            Surface(
                color = Color.White.copy(alpha = 0.68f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.trips_booking_id),
                            style = MaterialTheme.typography.bodySmall,
                            color = StayOnSuccessContainer.copy(alpha = 0.8f),
                        )
                        Text(
                            text = booking.bookingCode,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = StayOnSuccessContainer,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.trips_checkin_instructions),
                            style = MaterialTheme.typography.bodySmall,
                            color = StayOnSuccessContainer.copy(alpha = 0.8f),
                        )
                        Text(
                            text = booking.checkInInstructions,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = StayOnSuccessContainer,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }

            Button(
                onClick = onDownloadVoucher,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StaySuccess,
                    contentColor = StayOnSuccess,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("download_voucher_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.trips_download_voucher),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun TripBookingCard(
    booking: BookingRecord,
    onViewClick: () -> Unit,
    onModifyClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    val showDecimals = booking.currencyCode.code == "USD"
    val (badgeBg, badgeFg, badgeText) = when (booking.bookingStatus) {
        BookingStatus.UPCOMING -> Triple(StayPrimaryFixed, StayOnPrimaryFixed, "Upcoming")
        BookingStatus.COMPLETED -> Triple(StaySuccessContainer, StayOnSuccessContainer, "Completed")
        BookingStatus.CANCELLED -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "Cancelled",
        )
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trip_card_${booking.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StayEaseAsyncImage(
                    url = booking.imageUrl,
                    contentDescription = booking.hotelName,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = badgeBg,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = booking.currencyCode.formatAmount(booking.totalPayable, showDecimals),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Text(
                        text = booking.hotelName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = booking.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${booking.checkInDate} – ${booking.checkOutDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${booking.nights} ${if (booking.nights == 1L) "night" else "nights"}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // 3-Column Action Row matching Stitch design
            if (booking.bookingStatus == BookingStatus.UPCOMING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onViewClick)
                            .testTag("trip_view_${booking.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.trips_view),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onModifyClick)
                            .testTag("trip_modify_${booking.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.trips_modify),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCancelClick)
                            .testTag("trip_cancel_${booking.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.trips_cancel),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = onViewClick,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Receipt & Details", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun VoucherDetailRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}
