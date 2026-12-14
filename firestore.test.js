const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    title: "Mr.",
    fullName: "Alexander Wright",
    email: "alexander.wright@example.com",
    countryCode: "+91 (IN)",
    phone: "98765-43210",
    currency: "INR",
    language: "EN",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSavedHotelPayload(hotelId, ts) {
  return {
    hotelId,
    hotelName: "The Coastal Grand Resort",
    location: "Candolim, Goa · 1.2 km from beach",
    imageUrl: "https://example.com/coastal.jpg",
    rating: 4.8,
    pricePerNightInr: 4899,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBookingPayload(ts, status = "UPCOMING") {
  return {
    bookingCode: "#SE-849201",
    hotelId: "grand-sunset-resort",
    hotelName: "The Grand Sunset Resort & Spa",
    location: "Baga Beach, Goa",
    imageUrl: "https://example.com/sunset.jpg",
    roomId: "deluxe-king",
    roomName: "Deluxe King Room",
    checkInDate: "14 Aug 2026",
    checkOutDate: "17 Aug 2026",
    nights: 3,
    roomsCount: 1,
    adultsCount: 2,
    guestTitle: "Mr.",
    guestFullName: "Alexander Wright",
    guestEmail: "alexander.wright@example.com",
    guestPhone: "+91 98765-43210",
    specialRequests: ["Late Check-in"],
    promoCode: "STAY20",
    currency: "INR",
    basePrice: 29997,
    discountAmount: 5999,
    taxesAndFees: 2880,
    resortFee: 1500,
    totalPayable: 28378,
    status,
    checkInInstructions: "Standard 3:00 PM · ID required",
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

// --- UNAUTHENTICATED ACCESS TESTS ---

test("Unauthenticated user: denied all reads and writes across users, saved_hotels, and bookings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("saved_hotels").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b1").set(validBookingPayload(now))
  );
});

// --- USER PROFILE TESTS ---

test("UserProfile: owner create, partial update, and currency preference update succeed; cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create valid profile (matches Kotlin UserRepository.upsertProfile)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // List on /users is strictly forbidden
  await assertFails(aliceDb.collection("users").get());

  // Cross-user read/write blocked (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial currency preference update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currency: "USD",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field / shadow update fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future User",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// --- SAVED HOTELS (WISHLIST) TESTS ---

test("SavedHotels: owner create, list, delete succeed; cross-user & invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // List empty subcollection succeeds (verifies allow list doesn't inspect existing())
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_hotels").get());

  // Create saved hotel matching Kotlin payload
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_hotels")
      .doc("coastal-grand-resort")
      .set(validSavedHotelPayload("coastal-grand-resort", created))
  );

  // Reject hotelId mismatch
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_hotels")
      .doc("other-hotel")
      .set(validSavedHotelPayload("wrong-id", created))
  );

  // Reject unexpected @DocumentId 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_hotels")
      .doc("with-id")
      .set({ ...validSavedHotelPayload("with-id", created), id: "with-id" })
  );

  // Cross-user read & delete denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_hotels").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_hotels").doc("coastal-grand-resort").delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_hotels").doc("coastal-grand-resort").delete()
  );
});

// --- BOOKINGS (MY TRIPS) TESTS ---

test("Bookings: owner create, list, modify upcoming, and cancel succeed; terminal lock & tampering fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty list query succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookings").get());

  // Create booking matching Kotlin StayEaseRepository.createBooking
  const bookingRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001");
  await assertSucceeds(bookingRef.set(validBookingPayload(created, "UPCOMING")));

  // Modify upcoming booking dates & special requests succeeds
  await assertSucceeds(
    bookingRef.update({
      checkInDate: "15 Aug 2026",
      checkOutDate: "19 Aug 2026",
      nights: 4,
      specialRequests: ["Late Check-in", "High Floor"],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Reject immutable bookingCode modification
  await assertFails(
    bookingRef.update({
      bookingCode: "#SE-000000",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Reject ghost field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("booking_ghost")
      .set({ ...validBookingPayload(created), isFree: true })
  );

  // Cross-user list, get, cancel denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cancel upcoming booking succeeds
  await assertSucceeds(
    bookingRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: modifying or reactivating a CANCELLED booking must fail
  await assertFails(
    bookingRef.update({
      status: "UPCOMING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bookingRef.update({
      nights: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
