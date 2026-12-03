const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_seller_123";
const BOB_UID = "bob_customer_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").where("moderationStatus", "==", "approved").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("products").doc("prod_1").set({
      sellerId: ALICE_UID,
      sellerName: "Ayesha",
      title: "Handmade Shawl",
      description: "Embroidered wool shawl from Swat",
      categoryId: "clothing_stitching",
      categoryName: "Clothing and Stitching",
      pricePkr: 3500,
      city: "Lahore",
      deliveryAvailable: true,
      availabilityStatus: "available",
      moderationStatus: "pending",
      viewsCount: 0,
      favoritesCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User registration enforces role restrictions and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  // Escalating to admin during registration must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      firstName: "Ayesha",
      lastName: "Khan",
      email: "alice@example.com",
      phone: "+923001234567",
      city: "Lahore",
      role: "admin",
      status: "active",
      acceptedTerms: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid seller registration succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      firstName: "Ayesha",
      lastName: "Khan",
      email: "alice@example.com",
      phone: "+923001234567",
      city: "Lahore",
      role: "seller",
      status: "active",
      language: "en",
      acceptedTerms: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user PII read & list must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // User cannot suspend/unsuspend themselves
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      status: "suspended",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      city: "Karachi",
      language: "ur",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Seller creates listing, admin approves, customer reads, views, favorites, enquires, and leaves verified review", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ active: true });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const t1 = new Date(Date.now() - 10000);
  const t2 = new Date(Date.now() - 5000);
  const t3 = new Date(Date.now() - 1000);

  // Seller profile create
  await assertSucceeds(
    aliceDb.collection("sellerProfiles").doc(ALICE_UID).set({
      sellerId: ALICE_UID,
      fullName: "Ayesha Khan",
      businessName: "Ayesha Crafts",
      city: "Lahore",
      area: "Gulberg",
      bio: "Handcrafted embroidery from Lahore",
      skills: ["Embroidery", "Stitching"],
      businessDescription: "Custom handmade outfits and shawls.",
      availability: "Mon-Sat 10am-6pm",
      publicPhone: "+923001234567",
      publicWhatsapp: "+923001234567",
      showPhone: true,
      showWhatsapp: true,
      showEmail: false,
      active: true,
      createdAt: t1,
      updatedAt: t1,
    })
  );

  // Seller cannot directly create an approved listing
  await assertFails(
    aliceDb.collection("products").doc("prod_1").set({
      sellerId: ALICE_UID,
      sellerName: "Ayesha Crafts",
      title: "Phulkari Dupatta",
      description: "Beautiful handmade phulkari dupatta",
      categoryId: "embroidery_crochet",
      categoryName: "Embroidery and Crochet",
      pricePkr: 4500,
      city: "Lahore",
      deliveryAvailable: true,
      availabilityStatus: "available",
      moderationStatus: "approved",
      viewsCount: 0,
      favoritesCount: 0,
      createdAt: t1,
      updatedAt: t1,
    })
  );

  // Seller creates pending listing
  await assertSucceeds(
    aliceDb.collection("products").doc("prod_1").set({
      sellerId: ALICE_UID,
      sellerName: "Ayesha Crafts",
      title: "Phulkari Dupatta",
      description: "Beautiful handmade phulkari dupatta",
      categoryId: "embroidery_crochet",
      categoryName: "Embroidery and Crochet",
      pricePkr: 4500,
      city: "Lahore",
      deliveryAvailable: true,
      availabilityStatus: "available",
      moderationStatus: "pending",
      viewsCount: 0,
      favoritesCount: 0,
      createdAt: t1,
      updatedAt: t1,
    })
  );

  // Customer cannot read pending listing
  await assertFails(bobDb.collection("products").doc("prod_1").get());
  // Unfiltered products list query fails for non-admin
  await assertFails(bobDb.collection("products").get());

  // Admin approves listing
  await assertSucceeds(
    adminDb.collection("products").doc("prod_1").update({
      moderationStatus: "approved",
      updatedAt: t2,
    })
  );

  // Customer query aligned with moderationStatus == approved succeeds
  await assertSucceeds(
    bobDb.collection("products").where("moderationStatus", "==", "approved").get()
  );

  // Customer increments view count by +1
  await assertSucceeds(
    bobDb.collection("products").doc("prod_1").update({ viewsCount: 1 })
  );

  // Customer saves favorite
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("favorites").doc("prod_1").set({
      userId: BOB_UID,
      productId: "prod_1",
      title: "Phulkari Dupatta",
      pricePkr: 4500,
      categoryName: "Embroidery and Crochet",
      sellerName: "Ayesha Crafts",
      city: "Lahore",
      createdAt: t2,
    })
  );

  // Review without enquiry must fail
  await assertFails(
    bobDb.collection("reviews").doc(`prod_1_${BOB_UID}`).set({
      productId: "prod_1",
      sellerId: ALICE_UID,
      customerId: BOB_UID,
      enquiryId: "missing_enq",
      customerName: "Sana Ali",
      rating: 5,
      comment: "Lovely work!",
      createdAt: t3,
      updatedAt: t3,
    })
  );

  // Customer sends enquiry
  await assertSucceeds(
    bobDb.collection("enquiries").doc("enq_1").set({
      customerId: BOB_UID,
      sellerId: ALICE_UID,
      productId: "prod_1",
      productTitle: "Phulkari Dupatta",
      customerName: "Sana Ali",
      customerPhone: "+923219876543",
      message: "Is pink color available?",
      status: "unread",
      createdAt: t2,
      updatedAt: t2,
    })
  );

  // Seller updates enquiry status to replied
  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_1").update({
      status: "replied",
      updatedAt: t3,
    })
  );

  // Verified review succeeds once
  await assertSucceeds(
    bobDb.collection("reviews").doc(`prod_1_${BOB_UID}`).set({
      productId: "prod_1",
      sellerId: ALICE_UID,
      customerId: BOB_UID,
      enquiryId: "enq_1",
      customerName: "Sana Ali",
      rating: 5,
      comment: "Beautiful embroidery and quick reply!",
      createdAt: t3,
      updatedAt: t3,
    })
  );

  // Bootstrapped admin email also works when email_verified == true
  const bootstrappedAdminDb = testEnv
    .authenticatedContext("random_uid", {
      email: "digitalmarketingwithseo444@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(bootstrappedAdminDb.collection("users").get());
  await assertSucceeds(bootstrappedAdminDb.collection("products").get());

  // Spoofed unverified admin email must fail
  const spoofedAdminDb = testEnv
    .authenticatedContext("attacker_uid", {
      email: "digitalmarketingwithseo444@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofedAdminDb.collection("users").get());
  await assertFails(spoofedAdminDb.collection("products").get());
});

test("Notifications and reports enforce ownership and admin moderation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ active: true });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Customer creates enquiry notification for seller
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
      recipientId: ALICE_UID,
      senderId: BOB_UID,
      title: "New Enquiry",
      body: "Sana asked about Phulkari Dupatta",
      type: "enquiry",
      referenceId: "enq_1",
      read: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer cannot read seller's notifications
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());

  // Seller reads & marks notification read
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").update({
      read: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Customer submits report
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterId: BOB_UID,
      reporterName: "Sana Ali",
      targetType: "product",
      targetId: "prod_1",
      targetTitle: "Phulkari Dupatta",
      reason: "Misleading price",
      details: "Listed price differs from quote",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot resolve report or list all reports
  await assertFails(bobDb.collection("reports").doc("rep_1").update({ status: "dismissed", updatedAt: new Date(Date.now() - 200) }));
  await assertFails(aliceDb.collection("reports").get());

  // Admin can list and resolve reports
  await assertSucceeds(adminDb.collection("reports").get());
  await assertSucceeds(
    adminDb.collection("reports").doc("rep_1").update({
      status: "reviewed",
      adminNotes: "Checked with seller",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

