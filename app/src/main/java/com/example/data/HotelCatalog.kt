package com.example.data

object HotelCatalog {

    private const val IMG_GOA_DEST =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuCDpGTYknDyGQpr1eTdGfMblw4-FJlemKhVuC6B_VyBLckzJki9QxqwqxbSwn-xcbnNLxJkJweS4S2a7yrGwe4ZW1CEqaBnO_nKMwdXi-jM07QbXszIljhwbqxQE4w_9NOqd6Np5TrgQEu-FV68GheS_d3fnQXXTXQ3cFgea8UyrAtXIVvT4pcsOPhDSa46NtPBDDa52Mz_Vl5I0qsgaeM7Simtq6CpDOsPkibQimU"
    private const val IMG_JAIPUR_DEST =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBC9Y4mi4AKx9Vzs8xSL-SQErEqdp2u5OSgZXM2NCLLunJL28VBs12dgtffYrZwrSsQAp0N4byydTyilU_mQ5Y5YzKfqBGSdnvCRURLx9weXC3gRmmh3ifc-4Ohv1XIMlko3FMlhrXpkpCN80vRjjwDcrnwBdliK21MvIqALhhQSGhg5ZkNlqz-tUkJBYouMunSd0JfTcmLC9Cr-jpOH-lBAxMJJlZK0KL9fNWvBdo"
    private const val IMG_MUNNAR_DEST =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuA2qV4RcmSBifpnKUzpgqEd-ucQarE-NM0wS9pcKtj5zRe1v7QESUAlZ3MgLzI4Er98lLc6f79EB2bwFs_E66mWIw6JAOWfOB_raFwSQNNP4K-BkeQO4-Fr_uzdV4vEFuCBwskOiIJe4_xJpvhhDGVEmJMWsTrz2VhODKS_n23IAi0ZG4dcL_qTA_1j-HVOGWpOKvEbOEdG7AL1wi7ulo2LiAmQuxjlPVR2OZIJ_2s"
    private const val IMG_MANALI_DEST =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAYh-bfJ2v0EGabSIZ0w08hTfjO2em12bUrFeGJZ77HpVsqJntQe2lsMOpgXnPaUQo_q4KEGt8MpNGC41LZvelMM0XUgirn5mCealK8cpPOkKu2-aylrcjBciSKDtkxOGpcc593Xf4_LmP6wi4D4E_TNEULUp0DAg3xpbjpAatt7t9hztDLfzSw-CgX9nzP5D-OrfS81wRx-K03t9LiJRZZzt2I6S7h7oYTZlX8dFg"
    private const val IMG_DUBAI_DEST =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuCvqP2p0FOfm5bioD44p1SBGCSYAJtqEaLrJtA2lBNumbzk0brSMLtqr5HDQeOBoxwai5lFI0kTmCv9brAtdPbgFGuDYtJi7o_g-W963ZePPyGodIkFeXahOszk0ChD1yCjKQDQMo8H3fFQl8rTMKKmx7sQ0iyIkosfPXK1AGEWPkbdECWT08ad_W60MjLAPe2VvyUJf3ZArHjw6brWgWFo9fUErVsvj7RHj335H-o"

    private const val IMG_COASTAL_GRAND =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDfPFwZSrd6hH8Vsill7PTE5djGYgyZWMnmmAxL6ckCl3fFsvhWzBZYINxqFk3bGlEU5_GHXvlbwcxQ9BGNCZtk6YnbZc1LsIrdTtyY3bahUkAlG2jU-JdHgQZ5Ehi-sD4X6DKvYFq-vIvA9GdpITO5G5j0Iib_CUp4i_HTgNq4epBp1zKc9NJKh_len8LGEMrsIW9j-LLJE7GXz9tREFnw9kG2BIV-1oVzyUwhY8c"
    private const val IMG_HERITAGE_PALM =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDrMBVBx6lEQpJCIb_iZ5AU53wwZYYMVIqVNKElMEd_VLvjVnc5PwV-fhrkFOIFuzv93pRmoprbg1_X1f9TqKQKMsAw1U3va-QnL6p5LZ0N9pkoFgvCm65-wLrni3Kxk1K4ketG58bgtnD7sClPrvN0lS7D417TFz6eLdoZBKlpRhIz-19KohIQrSKtq_02LbtxPhQig8Bbmh0O396allzfGqc74hArGhb-lBnIMCQ"
    private const val IMG_GRAND_SUNSET =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDJFm1fWWgHkwLwhQbFeswhy93otUVMt_fJz2oB6ODCysA_7VQVcES3CU_OxX_d1jZsgo2clmnxdZ69uN6w-YOOnbcB1fgWjAh1P_zq1MMNh6BtQsRjARS-nQ_u_Z7DdvFkGXZve1bcF5-Ql4Tu-IDfw2erx7FYTK13R9lwr9whDT8fgOd-RKp0fqaRO58L0r68KVg5koIdpp8KzaW3Oo2GxfGMukpAmfDEnXnT0Qk"
    private const val IMG_CASA_PALMS =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBdG83ERALtfpiEYGs3ubiOeorcZV4TFkokr3TPsx1Rm0hqyeUPHi31aTvKIMRC0wIZ0bBnZANYooRO65Kc7FGCgi9TmD293uwloqz4ciApQSOMnnj4XIAAOCbG5BFFwn_QkBv8GeVcRwF_MZYbjvF01CaWcoeQVz0s2cBor9c1o8STpGfLUNMbvO2NsJDa47sP3LWcR3N78_X7ZFIMPZuJVIxgw5vgkl6rTgeEgog"
    private const val IMG_OCEAN_BREEZE =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDhpgD82BHhubfb-ZuCVogMzY3u1MN0g2WOuy8DMBq--6IFxmDHjGIJb0USE7bfS1Hpz8Q9JYLgCsvb-1S1su8GKJptWbfOOSW_JpNJnknI_YDOAlTkEyBWKFlSLq7aZ_wGhWG2kWSzKEp5pCKkKm-_EHAxDFDc1sclaoocDSMZCQkNxHoPiB0W52KqYq9T5E76lhk4WLx95Bm7K8JYdJTBk9Fa9Y9IiK--LZtRf_A"
    private const val IMG_GRAND_AZURE_HERO =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuC7EkzFhVicLnJ24HNE6K0I2oPykO4nNXAHDkDYK79e4nJJbCI6cwtWQc1IPcxsB-t6PmWc0LEWkXyiJueXO4MGCHCNQ5DutuPruvJ79GpyWsxeBWeZ8db4CRObTcTaq6prugKxuPn_4Qsy7JUUvuW9eckSqDYRiYkk9wO9UikpSqyV5rHscZinOZJ_PZmDwXiKmmjLBsbkX_3mB2mYhYFAhYKY1HEKEms-kY2PbTM"
    private const val IMG_ROOM_DELUXE_KING =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDZC1__aFdBtkjvePsAiyE3Z_5HMoQyIQiOOPlO85DkGRHc1C8BvZOLc4gRc1EnDiHEAdmSU_bOCSHUG5gHETybAaITA81hkL04VfuirK4wdWk6NXMM8dBwQ-O5BISn2I7jPT5zXbsiJnXBn3u2NR3gFhDDlQ1hFoeab_bwI4blzlNtPKtIXGHcfLObNz0N2Z_q5ywWyobJjab4QoJlysEK-NWFaI-j2hpRdT0yRxQ"
    private const val IMG_ROOM_OCEAN_SUITE =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDoGIbb7adki3U_GeDQ1BXiB9ihdiNgbwLUCPMElB4zWCzJNU0FKDnNYJV87h4uYDxBob_EQRXmcoRg9ll0uu3khao9Cr7BSNPk-76uG-s5jSOEvEkn1MxebIZdVl95iwXydLhsBiaRnPw6PtiJ6kdAteSyx4_ENEuwc-Aq346XtuYnvcopFHw-VRjYNIMbi7KV2QpJHcS0rHz99Z2-FqVGsUABOx3bar3YfnIGXFc"
    private const val IMG_ROOM_CLUB =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAkFZJolqGoc9Jjd8fV0L5gIitnLmvr1u6NfLHMfQ3O8gYhJJbRREOdzmIjxDeL5chvl4injzKN2oZigy2UpHb-LpbjuHNPUkqh9XQFrzO7oAzovDQJ34dSvY9iEzKEXCRbyzUg8zuFjqpqlVjq3QkWid01XOBRxU9cpOwJ1j6PMmJShXuIcYyZ3gd2GhH1ZRp0KPjCTNyp-EaIbcyqiUbsHDUfj_ywlGIQChqRAvA"
    private const val IMG_CHECKOUT_HORIZON =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuAq3X5vErG6YLpica4YPDVLQy2iRf2QqY_79a4dfWG-ykOYVS1tGb5XdfgCUeTu9_lBp9TbfNKw0YPn9NYX_zCP-p10-9Y4B0pSqwj-CV5QEkKFxMHFg7v0LYwAwvKN9aauDxk3u7tIE84rsFbVlLZbAnqMzMgaCpsCAh2IOOwAMKKAE_UXJIe2nM8VdQ_g7-fFWrXw2UYU3is0pLBGMys14gpsd8iZSeJVVmUX9_A"
    private const val IMG_URBAN_LUXE =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuA473a5Z5hYeqam63xVs8hZex-uRgvoKy39tZ9bwOb9ydAgcuKj1Redz14S9POIwAoTR6U-2vN-9Nog6IjydW3iIGBGxh5qG3tVRVLK6qikZG1Hq32dDXkKNhwL36NC18uAv9CGtb8-_D_qkDER3cLFMldWzievJFzM31F5gOTQVYCEnAWdcyKT_DxOJLVfD7LOZSNV6-iyGEpH6vaSbyIj5gQMhCXggesmW4gtPu8"
    private const val IMG_AZURE_VILLA =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuCiZzLPR7WrHVV1tu3V3oytPBj2PzIivtM78ZoWABPDKBkykmgpRiW7R1pWIVZ_KKf-Y-pAszmIZzIIqLD01De-z7NhkfPp8RhzqF7-t8PY5yfc5DE7Xz7wDFHsQiKRyUkdgiU3qjQ-EYcf7dtAzgX04iEj2KT5ELAKnQMjrKXqQ5N72ElAbr-8suG9Kf1KNgrh9NblfV7kJNz3w7AfXljL84ULtDywovICABJ5JxI"

    val destinations: List<DestinationItem> = listOf(
        DestinationItem("goa", "Goa", "Goa, India", 2400, IMG_GOA_DEST),
        DestinationItem("jaipur", "Jaipur", "Jaipur, India", 1800, IMG_JAIPUR_DEST),
        DestinationItem("munnar", "Munnar", "Munnar, Kerala", 2100, IMG_MUNNAR_DEST),
        DestinationItem("manali", "Manali", "Manali, Himachal", 2900, IMG_MANALI_DEST),
        DestinationItem("dubai", "Dubai", "Dubai, UAE", 6500, IMG_DUBAI_DEST),
    )

    val promoOffers: List<PromoOffer> = listOf(
        PromoOffer(
            id = "stay20",
            badge = "20% OFF",
            title = "Staycation Special",
            description = "Get flat 20% discount on your first booking using code below.",
            code = "STAY20",
            discountPercent = 20,
            flatDiscountInr = 0,
            useSecondaryGradient = false,
        ),
        PromoOffer(
            id = "hdfc15",
            badge = "HDFC Bank Offer",
            title = "Save ₹1,500 Instantly",
            description = "Valid on all HDFC credit and debit card transactions.",
            code = "HDFC15",
            discountPercent = 0,
            flatDiscountInr = 1500,
            useSecondaryGradient = true,
        ),
    )

    val specialRequestOptions: List<String> = listOf(
        "Late Check-in",
        "High Floor",
        "Twin Beds",
        "Airport Transfer",
        "Quiet Room",
    )

    val guestTitles: List<String> = listOf("Mr.", "Ms.", "Mrs.", "Dr.")

    val countryCodes: List<String> = listOf("+91 (IN)", "+1 (US)", "+44 (UK)", "+61 (AU)", "+81 (JP)")

    private fun buildRooms(basePriceInr: Int): List<RoomOption> = listOf(
        RoomOption(
            id = "deluxe-king",
            name = "Deluxe King Room",
            badgeLabel = "Breakfast Included",
            breakfastIncluded = true,
            bedInfo = "1 King Bed",
            sizeSqm = 38,
            freeCancellation = true,
            pricePerNightInr = basePriceInr,
            imageUrl = IMG_ROOM_DELUXE_KING,
        ),
        RoomOption(
            id = "ocean-view-suite",
            name = "Ocean View Suite",
            badgeLabel = "Breakfast Included",
            breakfastIncluded = true,
            bedInfo = "1 King & Sofa",
            sizeSqm = 55,
            freeCancellation = true,
            pricePerNightInr = (basePriceInr * 1.55).toInt(),
            imageUrl = IMG_ROOM_OCEAN_SUITE,
        ),
        RoomOption(
            id = "club-room",
            name = "Club Room",
            badgeLabel = "Room Only",
            breakfastIncluded = false,
            bedInfo = "2 Queen Beds",
            sizeSqm = 42,
            freeCancellation = true,
            pricePerNightInr = (basePriceInr * 1.12).toInt(),
            imageUrl = IMG_ROOM_CLUB,
        ),
    )

    private val defaultReviews: List<HotelReview> = listOf(
        HotelReview(
            id = "rev_1",
            guestName = "Ananya Sharma",
            stayDate = "Stayed Jul 2026",
            rating = 4.9,
            comment = "Immaculate poolside ambiance, attentive staff, and effortless check-in. The sunrise breakfast spread was unforgettable.",
        ),
        HotelReview(
            id = "rev_2",
            guestName = "Rohan Mehta",
            stayDate = "Stayed Jun 2026",
            rating = 4.8,
            comment = "Spacious Deluxe King room with crisp linens and fast Wi-Fi. Just a short stroll from the coastline.",
        ),
        HotelReview(
            id = "rev_3",
            guestName = "Elena Vance",
            stayDate = "Stayed May 2026",
            rating = 4.7,
            comment = "Calm architectural design and wonderful wellness spa. Free cancellation gave us total peace of mind.",
        ),
    )

    val hotels: List<Hotel> = listOf(
        Hotel(
            id = "grand-sunset-resort",
            name = "The Grand Sunset Resort & Spa",
            city = "Goa",
            area = "Baga Beach",
            locationSubtitle = "Baga Beach · 350m from shore",
            fullAddress = "350 Baga Coastal Promenade, North Goa 403516",
            rating = 4.6,
            ratingLabel = "Excellent",
            reviewCountLabel = "(1,428 verified reviews)",
            starCategory = 5,
            pricePerNightInr = 9999,
            originalPricePerNightInr = 12500,
            taxesPerNightInr = 950,
            dealBadge = "20% Off Today",
            savingsBadge = "Save ₹2,500",
            amenities = listOf("Free Wi-Fi", "Beachfront Pool", "Spa & Wellness", "Private Cabanas", "24h Concierge"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Set steps from golden Baga sands, The Grand Sunset Resort & Spa pairs sunlit white coastal architecture with an infinity pool, full-service Ayurveda spa, and sunset dining deck.",
            imageUrls = listOf(IMG_GRAND_SUNSET, IMG_GRAND_AZURE_HERO, IMG_ROOM_OCEAN_SUITE, IMG_ROOM_DELUXE_KING),
            totalPhotoCount = 24,
            mapRelativeX = 0.28f,
            mapRelativeY = 0.34f,
            featuredOnHome = false,
            rooms = buildRooms(9999),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "casa-palms-heritage",
            name = "Casa Palms Heritage Villa",
            city = "Goa",
            area = "Candolim",
            locationSubtitle = "Candolim · 1.2 km from beach",
            fullAddress = "18 Fort Aguada Road, Candolim, Goa 403515",
            rating = 4.8,
            ratingLabel = "Exceptional",
            reviewCountLabel = "(962 verified reviews)",
            starCategory = 5,
            pricePerNightInr = 7200,
            originalPricePerNightInr = 8400,
            taxesPerNightInr = 720,
            dealBadge = null,
            savingsBadge = "Save ₹1,200",
            amenities = listOf("Breakfast Included", "Free Cancellation", "Heritage Stay", "Garden Pool", "Airport Shuttle"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "An intimate Indo-Portuguese heritage estate featuring sunlit ochre facades, terracotta verandas, lush frangipani courtyards, and complimentary gourmet coastal breakfast.",
            imageUrls = listOf(IMG_CASA_PALMS, IMG_HERITAGE_PALM, IMG_ROOM_DELUXE_KING, IMG_ROOM_CLUB),
            totalPhotoCount = 18,
            mapRelativeX = 0.62f,
            mapRelativeY = 0.52f,
            featuredOnHome = false,
            rooms = buildRooms(7200),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "ocean-breeze-wave",
            name = "Ocean Breeze Wave Hotel",
            city = "Goa",
            area = "Anjuna",
            locationSubtitle = "Anjuna · 500m from cliffs",
            fullAddress = "42 Anjuna Cliffside Avenue, North Goa 403509",
            rating = 4.4,
            ratingLabel = "Very Good",
            reviewCountLabel = "(680 verified reviews)",
            starCategory = 4,
            pricePerNightInr = 5150,
            originalPricePerNightInr = 6500,
            taxesPerNightInr = 520,
            dealBadge = "Limited Deal",
            savingsBadge = "Save ₹1,350",
            amenities = listOf("Rooftop Bar", "Sea View", "Free Wi-Fi", "Infinity Pool"),
            freeCancellation = true,
            breakfastIncluded = false,
            overviewText = "A contemporary coastal lifestyle hotel overlooking Anjuna's dramatic red cliffs, complete with glass-balcony ocean suites, turquoise rooftop plunge pool, and artisanal cocktail lounge.",
            imageUrls = listOf(IMG_OCEAN_BREEZE, IMG_COASTAL_GRAND, IMG_ROOM_CLUB, IMG_ROOM_OCEAN_SUITE),
            totalPhotoCount = 16,
            mapRelativeX = 0.44f,
            mapRelativeY = 0.72f,
            featuredOnHome = false,
            rooms = buildRooms(5150),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "coastal-grand-resort",
            name = "The Coastal Grand Resort",
            city = "Goa",
            area = "Candolim, Goa",
            locationSubtitle = "Candolim, Goa · 1.2 km from beach",
            fullAddress = "104 Candolim Beach Road, Goa 403515",
            rating = 4.8,
            ratingLabel = "Exceptional",
            reviewCountLabel = "(1.2k reviews)",
            starCategory = 5,
            pricePerNightInr = 4899,
            originalPricePerNightInr = 5750,
            taxesPerNightInr = 499,
            dealBadge = "15% OFF TODAY",
            savingsBadge = "Save ₹851",
            amenities = listOf("Beachfront Pool", "Free Wi-Fi", "Free Cancellation", "Spa & Wellness"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "A modern boutique coastal retreat illuminated by warm twilight architecture, reflecting pools, and palm-lined sun decks moments from Candolim beach.",
            imageUrls = listOf(IMG_COASTAL_GRAND, IMG_GRAND_AZURE_HERO, IMG_ROOM_DELUXE_KING, IMG_ROOM_OCEAN_SUITE),
            totalPhotoCount = 24,
            mapRelativeX = 0.74f,
            mapRelativeY = 0.28f,
            featuredOnHome = true,
            rooms = buildRooms(4899),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "heritage-palm-grove",
            name = "Heritage Palm Grove Villa",
            city = "Goa",
            area = "Assagao, Goa",
            locationSubtitle = "Assagao, Goa · Peaceful retreat",
            fullAddress = "27 Palm Grove Lane, Assagao, Goa 403507",
            rating = 4.9,
            ratingLabel = "Exceptional",
            reviewCountLabel = "(840 reviews)",
            starCategory = 5,
            pricePerNightInr = 6200,
            originalPricePerNightInr = 7500,
            taxesPerNightInr = 620,
            dealBadge = "Free Breakfast",
            savingsBadge = "Save ₹1,300",
            amenities = listOf("Breakfast Included", "Free Cancellation", "Private Garden", "Free Wi-Fi"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Nestled amidst Assagao's emerald canopy, Heritage Palm Grove Villa offers handcrafted teak suites, lantern-lit courtyards, and farm-to-table morning feasts.",
            imageUrls = listOf(IMG_HERITAGE_PALM, IMG_AZURE_VILLA, IMG_ROOM_OCEAN_SUITE, IMG_ROOM_DELUXE_KING),
            totalPhotoCount = 20,
            mapRelativeX = 0.22f,
            mapRelativeY = 0.64f,
            featuredOnHome = true,
            rooms = buildRooms(6200),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "grand-azure-resort",
            name = "Grand Azure Resort & Spa",
            city = "Santa Monica",
            area = "Santa Monica, CA",
            locationSubtitle = "742 Coastal Highway, Santa Monica, CA",
            fullAddress = "742 Coastal Highway, Santa Monica, CA",
            rating = 4.9,
            ratingLabel = "Exceptional",
            reviewCountLabel = "Based on 1,428 verified reviews",
            starCategory = 5,
            pricePerNightInr = 12600,
            originalPricePerNightInr = 15200,
            taxesPerNightInr = 1150,
            dealBadge = "Luxury Pick",
            savingsBadge = "Save ₹2,600",
            amenities = listOf("Oceanfront Pool", "Breakfast Included", "Free Cancellation", "Valet Parking", "Spa & Wellness"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "An iconic five-star Pacific sanctuary showcasing glass-wrapped ocean suites, curated twilight gardens, and seamless beach club privileges along Santa Monica's shore.",
            imageUrls = listOf(IMG_GRAND_AZURE_HERO, IMG_CHECKOUT_HORIZON, IMG_ROOM_DELUXE_KING, IMG_ROOM_OCEAN_SUITE),
            totalPhotoCount = 24,
            mapRelativeX = 0.50f,
            mapRelativeY = 0.45f,
            featuredOnHome = false,
            rooms = buildRooms(12600),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "pink-palace-haveli",
            name = "Rajputana Pink Palace Haveli",
            city = "Jaipur",
            area = "C-Scheme, Jaipur",
            locationSubtitle = "Near Hawa Mahal · 900m to Old City",
            fullAddress = "14 Heritage Sandstone Marg, Jaipur, Rajasthan",
            rating = 4.8,
            ratingLabel = "Exceptional",
            reviewCountLabel = "(712 verified reviews)",
            starCategory = 5,
            pricePerNightInr = 4400,
            originalPricePerNightInr = 5600,
            taxesPerNightInr = 450,
            dealBadge = "Heritage Deal",
            savingsBadge = "Save ₹1,200",
            amenities = listOf("Breakfast Included", "Rooftop Courtyard", "Free Cancellation", "Free Wi-Fi"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Carved pink sandstone arches, royal jharokha balconies, and rooftop dinners overlooking Jaipur's illuminated forts.",
            imageUrls = listOf(IMG_JAIPUR_DEST, IMG_CASA_PALMS, IMG_ROOM_DELUXE_KING),
            totalPhotoCount = 19,
            mapRelativeX = 0.35f,
            mapRelativeY = 0.42f,
            featuredOnHome = false,
            rooms = buildRooms(4400),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "misty-tea-ridge",
            name = "Misty Tea Ridge Eco Resort",
            city = "Munnar",
            area = "Chinnakanal, Munnar",
            locationSubtitle = "Tea Valley View · 2.1 km from viewpoints",
            fullAddress = "88 Estate Ridge Road, Munnar, Kerala",
            rating = 4.7,
            ratingLabel = "Excellent",
            reviewCountLabel = "(530 verified reviews)",
            starCategory = 4,
            pricePerNightInr = 3950,
            originalPricePerNightInr = 4900,
            taxesPerNightInr = 390,
            dealBadge = "Free Breakfast",
            savingsBadge = "Save ₹950",
            amenities = listOf("Breakfast Included", "Valley Balcony", "Guided Tea Walk", "Free Wi-Fi"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Wake up above rolling emerald tea plantations wrapped in cool Western Ghats mist with private wooden decks and spice-infused Kerala cuisine.",
            imageUrls = listOf(IMG_MUNNAR_DEST, IMG_HERITAGE_PALM, IMG_ROOM_OCEAN_SUITE),
            totalPhotoCount = 15,
            mapRelativeX = 0.58f,
            mapRelativeY = 0.36f,
            featuredOnHome = false,
            rooms = buildRooms(3950),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "snowline-pine-retreat",
            name = "Snowline Pine Mountain Retreat",
            city = "Manali",
            area = "Old Manali",
            locationSubtitle = "Old Manali · Panoramic Himalayan views",
            fullAddress = "11 Cedar Valley Drive, Manali, Himachal Pradesh",
            rating = 4.7,
            ratingLabel = "Excellent",
            reviewCountLabel = "(490 verified reviews)",
            starCategory = 4,
            pricePerNightInr = 4600,
            originalPricePerNightInr = 5800,
            taxesPerNightInr = 460,
            dealBadge = "Mountain Escape",
            savingsBadge = "Save ₹1,200",
            amenities = listOf("Heated Rooms", "Free Cancellation", "Mountain View", "Free Wi-Fi"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Warm cedar chalets framing snow-dusted Himalayan peaks, complete with fireside dining and guided pine forest trails.",
            imageUrls = listOf(IMG_MANALI_DEST, IMG_AZURE_VILLA, IMG_ROOM_CLUB),
            totalPhotoCount = 14,
            mapRelativeX = 0.45f,
            mapRelativeY = 0.50f,
            featuredOnHome = false,
            rooms = buildRooms(4600),
            reviews = defaultReviews,
        ),
        Hotel(
            id = "skyline-marina-grand",
            name = "Skyline Marina Grand Hotel",
            city = "Dubai",
            area = "Dubai Marina",
            locationSubtitle = "Dubai Marina · 400m from Marina Walk",
            fullAddress = "120 Marina Promenade, Dubai, UAE",
            rating = 4.9,
            ratingLabel = "Exceptional",
            reviewCountLabel = "(2,140 verified reviews)",
            starCategory = 5,
            pricePerNightInr = 11800,
            originalPricePerNightInr = 14500,
            taxesPerNightInr = 1200,
            dealBadge = "18% Off Today",
            savingsBadge = "Save ₹2,700",
            amenities = listOf("Skyline Infinity Pool", "Breakfast Included", "Free Cancellation", "Spa & Wellness"),
            freeCancellation = true,
            breakfastIncluded = true,
            overviewText = "Soaring architectural luxury overlooking Dubai Marina with floor-to-ceiling skyline vistas, rooftop infinity deck, and private beach transfer.",
            imageUrls = listOf(IMG_DUBAI_DEST, IMG_URBAN_LUXE, IMG_ROOM_OCEAN_SUITE),
            totalPhotoCount = 28,
            mapRelativeX = 0.60f,
            mapRelativeY = 0.40f,
            featuredOnHome = false,
            rooms = buildRooms(11800),
            reviews = defaultReviews,
        ),
    )

    val defaultNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            title = "Flash Sale: 20% OFF with STAY20",
            subtitle = "Apply code STAY20 at checkout for instant savings on Goa & luxury resorts.",
            timeLabel = "Just now",
            unread = true,
        ),
        AppNotification(
            id = "notif_2",
            title = "HDFC Bank Instant Discount",
            subtitle = "Save ₹1,500 instantly using promo code HDFC15 on your next reservation.",
            timeLabel = "2h ago",
            unread = true,
        ),
        AppNotification(
            id = "notif_3",
            title = "Free Cancellation Guarantee",
            subtitle = "Most Goa resorts include flexible free cancellation right up to check-in.",
            timeLabel = "Yesterday",
            unread = false,
        ),
    )

    fun findHotelById(hotelId: String): Hotel =
        hotels.firstOrNull { it.id == hotelId } ?: hotels.first()

    fun findPromoByCode(rawCode: String): PromoOffer? =
        promoOffers.firstOrNull { it.code.equals(rawCode.trim(), ignoreCase = true) }

    fun getHomeTrendingHotels(): List<Hotel> = hotels.filter { it.featuredOnHome }

    fun searchHotels(query: String): List<Hotel> {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return hotels
        val primaryToken = cleaned.substringBefore(",").trim()
        val exactCity = hotels.filter {
            it.city.contains(primaryToken, ignoreCase = true) ||
                it.area.contains(primaryToken, ignoreCase = true) ||
                it.name.contains(primaryToken, ignoreCase = true) ||
                it.locationSubtitle.contains(primaryToken, ignoreCase = true)
        }
        return exactCity.ifEmpty { hotels }
    }
}
