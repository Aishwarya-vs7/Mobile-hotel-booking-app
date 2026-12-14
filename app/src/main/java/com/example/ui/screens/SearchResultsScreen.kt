package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyCode
import com.example.data.Hotel
import com.example.data.SortOption
import com.example.ui.components.StayEaseAsyncImage
import com.example.ui.theme.StayInverseOnSurface
import com.example.ui.theme.StayInverseSurface
import com.example.ui.theme.StayPrimaryFixed
import com.example.ui.theme.StaySecondaryContainer
import com.example.ui.theme.StayStarAmber
import com.example.viewmodel.SearchFilterState
import com.example.viewmodel.SearchParams
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    searchParams: SearchParams,
    filterState: SearchFilterState,
    hotels: List<Hotel>,
    currency: CurrencyCode,
    savedHotelIds: Set<String>,
    onBack: () -> Unit,
    onOpenNotifications: () -> Unit,
    onUpdateDestination: (String) -> Unit,
    onUpdateSort: (SortOption) -> Unit,
    onUpdateMaxPriceInr: (Int?) -> Unit,
    onUpdateMinStarRating: (Int?) -> Unit,
    onToggleFreeCancellation: () -> Unit,
    onToggleBreakfast: () -> Unit,
    onToggleMapView: () -> Unit,
    onResetFilters: () -> Unit,
    onToggleSaveHotel: (Hotel) -> Unit,
    onViewRooms: (Hotel) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSortSheet by remember { mutableStateOf(false) }
    var showPriceSheet by remember { mutableStateOf(false) }
    var showEditSearchSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Header matching Mobile_Hotel_Search_Results.html
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("results_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        // Summary Pill
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                                .clip(CircleShape)
                                .clickable { showEditSearchSheet = true }
                                .testTag("search_summary_pill"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = searchParams.compactSummaryLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit search",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("results_notifications_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Filter & Sort Pill Bar
                    LazyRow(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterPillChip(
                                label = if (filterState.sortOption == SortOption.RECOMMENDED) {
                                    stringResource(R.string.results_sort)
                                } else {
                                    filterState.sortOption.label
                                },
                                selected = filterState.sortOption != SortOption.RECOMMENDED,
                                leadingIcon = Icons.Rounded.Tune,
                                onClick = { showSortSheet = true },
                                testTag = "filter_sort_pill",
                            )
                        }
                        item {
                            FilterPillChip(
                                label = if (filterState.maxPriceInr == null) {
                                    stringResource(R.string.results_price)
                                } else {
                                    "≤ ${currency.formatFromInr(filterState.maxPriceInr)}"
                                },
                                selected = true,
                                trailingIcon = Icons.Rounded.ExpandMore,
                                onClick = { showPriceSheet = true },
                                testTag = "filter_price_pill",
                            )
                        }
                        item {
                            FilterPillChip(
                                label = if (filterState.minStarRating == null) {
                                    stringResource(R.string.results_star_rating)
                                } else {
                                    "${filterState.minStarRating}★ Only"
                                },
                                selected = filterState.minStarRating != null,
                                trailingIcon = Icons.Rounded.Star,
                                onClick = {
                                    val next = if (filterState.minStarRating == null) 5 else null
                                    onUpdateMinStarRating(next)
                                },
                                testTag = "filter_stars_pill",
                            )
                        }
                        item {
                            FilterPillChip(
                                label = stringResource(R.string.results_free_cancellation),
                                selected = filterState.freeCancellationOnly,
                                onClick = onToggleFreeCancellation,
                                testTag = "filter_free_cancel_pill",
                            )
                        }
                        item {
                            FilterPillChip(
                                label = stringResource(R.string.results_breakfast_included),
                                selected = filterState.breakfastIncludedOnly,
                                onClick = onToggleBreakfast,
                                testTag = "filter_breakfast_pill",
                            )
                        }
                    }
                }
            }

            if (filterState.mapViewEnabled) {
                InteractiveHotelMapView(
                    hotels = hotels,
                    currency = currency,
                    onViewRooms = onViewRooms,
                    modifier = Modifier.weight(1f),
                )
            } else if (hotels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "No matching hotels found",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Try loosening your price or amenity filters to discover more stays.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onResetFilters, shape = RoundedCornerShape(10.dp)) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(hotels, key = { it.id }) { hotel ->
                            SearchResultHotelCard(
                                hotel = hotel,
                                currency = currency,
                                saved = savedHotelIds.contains(hotel.id),
                                onToggleSave = { onToggleSaveHotel(hotel) },
                                onViewRooms = { onViewRooms(hotel) },
                            )
                        }
                    }
                }
            }
        }

        // Floating "Map View" / "List View" Pill Button
        Surface(
            color = StayInverseSurface,
            contentColor = StayInverseOnSurface,
            shape = CircleShape,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleMapView)
                .testTag("map_view_toggle_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (filterState.mapViewEnabled) Icons.AutoMirrored.Rounded.List else Icons.Rounded.Map,
                    contentDescription = null,
                    tint = StayPrimaryFixed,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (filterState.mapViewEnabled) {
                        stringResource(R.string.results_list_view)
                    } else {
                        stringResource(R.string.results_map_view)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = StayInverseOnSurface,
                )
            }
        }
    }

    // Sort Bottom Sheet
    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Sort Hotels By",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SortOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onUpdateSort(option)
                                showSortSheet = false
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = filterState.sortOption == option,
                            onClick = {
                                onUpdateSort(option)
                                showSortSheet = false
                            },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Price Cap Bottom Sheet
    if (showPriceSheet) {
        val priceOptions = listOf(
            null to "Any Price",
            6000 to "Up to ${currency.formatFromInr(6000)} / night",
            8000 to "Up to ${currency.formatFromInr(8000)} / night",
            10000 to "Up to ${currency.formatFromInr(10000)} / night",
        )
        ModalBottomSheet(
            onDismissRequest = { showPriceSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Price Per Night",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                priceOptions.forEach { (limit, label) ->
                    val selected = filterState.maxPriceInr == limit
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StayPrimaryFixed else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateMaxPriceInr(limit)
                                showPriceSheet = false
                            },
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Quick Edit Search Destination Sheet
    if (showEditSearchSheet) {
        var draftDest by remember(searchParams.destination) { mutableStateOf(searchParams.destination) }
        ModalBottomSheet(
            onDismissRequest = { showEditSearchSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Update Destination",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = draftDest,
                    onValueChange = { draftDest = it },
                    label = { Text("City or hotel name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onUpdateDestination("")
                            showEditSearchSheet = false
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Show All")
                    }
                    Button(
                        onClick = {
                            onUpdateDestination(draftDest)
                            showEditSearchSheet = false
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Update")
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchResultHotelCard(
    hotel: Hotel,
    currency: CurrencyCode,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onViewRooms: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewRooms)
            .testTag("result_hotel_card_${hotel.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 16:9 Image Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                StayEaseAsyncImage(
                    url = hotel.primaryImageUrl,
                    contentDescription = hotel.name,
                    modifier = Modifier.fillMaxSize(),
                )

                if (hotel.dealBadge != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = hotel.dealBadge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                // Wishlist Heart
                Surface(
                    color = StayInverseSurface.copy(alpha = 0.55f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(38.dp),
                ) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("results_save_${hotel.id}"),
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_save),
                            tint = if (saved) StaySecondaryContainer else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Rating Pill
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StayStarAmber,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${String.format("%.1f", hotel.rating)}/5 ${hotel.ratingLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Card Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = hotel.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = hotel.locationSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Amenity Tags
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    hotel.amenities.take(3).forEach { amenity ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = amenity,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                // Pricing & Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = currency.formatFromInr(hotel.originalPricePerNightInr),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val savingsInr = hotel.originalPricePerNightInr - hotel.pricePerNightInr
                            if (savingsInr > 0) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(4.dp),
                                ) {
                                    Text(
                                        text = "Save ${currency.formatFromInr(savingsInr)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = currency.formatFromInr(hotel.pricePerNightInr),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "/ night",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.results_includes_taxes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }

                    Button(
                        onClick = onViewRooms,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("view_rooms_${hotel.id}"),
                    ) {
                        Text(
                            text = stringResource(R.string.results_view_rooms),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveHotelMapView(
    hotels: List<Hotel>,
    currency: CurrencyCode,
    onViewRooms: (Hotel) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedHotel by remember(hotels) { mutableStateOf(hotels.firstOrNull()) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3EEF8)),
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Stylized Coastal Map Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Landmass
            val landPath = Path().apply {
                moveTo(size.width * 0.25f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width * 0.12f, size.height)
                cubicTo(
                    size.width * 0.22f, size.height * 0.7f,
                    size.width * 0.14f, size.height * 0.35f,
                    size.width * 0.25f, 0f,
                )
                close()
            }
            drawPath(landPath, color = Color(0xFFF3F5F8))

            // Coastal highway & roads
            val roadColor = Color(0xFFD5DCE6)
            for (i in 1..6) {
                val y = size.height * (i / 7f)
                drawLine(roadColor, Offset(size.width * 0.2f, y), Offset(size.width, y - 30f), strokeWidth = 5f)
            }
            drawLine(
                color = Color(0xFFBAC8DC),
                start = Offset(size.width * 0.34f, 0f),
                end = Offset(size.width * 0.24f, size.height),
                strokeWidth = 9f,
            )

            // Green park zones
            drawCircle(
                color = Color(0xFFD6ECD9),
                radius = size.minDimension * 0.12f,
                center = Offset(size.width * 0.68f, size.height * 0.28f),
            )
            drawCircle(
                color = Color(0xFFD6ECD9),
                radius = size.minDimension * 0.10f,
                center = Offset(size.width * 0.54f, size.height * 0.62f),
            )
            drawPath(landPath, color = Color(0xFFB3D3F2), style = Stroke(width = 6f))
        }

        // Price Pins for each matching hotel
        hotels.forEach { hotel ->
            val isSelected = selectedHotel?.id == hotel.id
            val pinX = (hotel.mapRelativeX * widthPx).roundToInt().coerceIn(40, (widthPx - 140).roundToInt().coerceAtLeast(40))
            val pinY = (hotel.mapRelativeY * heightPx * 0.65f).roundToInt().coerceIn(30, (heightPx * 0.6f).roundToInt().coerceAtLeast(30))

            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                shape = CircleShape,
                shadowElevation = if (isSelected) 6.dp else 3.dp,
                border = BorderStroke(
                    1.5.dp,
                    if (isSelected) Color.White else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .offset { IntOffset(pinX, pinY) }
                    .clip(CircleShape)
                    .clickable { selectedHotel = hotel },
            ) {
                Text(
                    text = currency.formatFromInr(hotel.pricePerNightInr),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        // Selected Hotel Mini Preview Card above floating button
        selectedHotel?.let { hotel ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 76.dp)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clickable { onViewRooms(hotel) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StayEaseAsyncImage(
                        url = hotel.primaryImageUrl,
                        contentDescription = hotel.name,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = hotel.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = hotel.locationSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${currency.formatFromInr(hotel.pricePerNightInr)}/night",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Button(
                                onClick = { onViewRooms(hotel) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text("View", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
