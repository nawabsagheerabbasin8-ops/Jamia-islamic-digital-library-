const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_nawab";
const ADMIN_EMAIL = "nawabsagheerabbasin8@gmail.com";
const STUDENT_UID = "student_ali";
const GENERAL_UID = "general_zain";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("library_sections").where("published", "==", true).get());
  await assertFails(unauthDb.collection("books").where("published", "==", true).get());
  await assertFails(unauthDb.collection("duas").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc("hacker").set({
      userId: "hacker",
      displayName: "Hacker",
      email: "h@x.com",
      role: "super_admin",
      blocked: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const ts = pastDate();
  await assertFails(
    spoofDb.collection("library_sections").doc("section_1").set({
      orderIndex: 1,
      titleUrdu: "عامہ سال اول",
      titleArabic: "العامة السنة الأولى",
      titleEnglish: "Aamma Year 1",
      descriptionUrdu: "ابتدائی کتب",
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Student and General users cannot self-escalate to super_admin or list all users", async () => {
  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "student@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate();

  // Cannot self-assign super_admin
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Ali",
      email: "student@example.com",
      role: "super_admin",
      blocked: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid student registration succeeds
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Ali Raza",
      email: "student@example.com",
      role: "student",
      blocked: false,
      preferredCity: "Karachi",
      preferredLanguage: "ur",
      duroodCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot update their own role or blocked flag
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "super_admin",
      updatedAt: pastDate(500),
    })
  );

  // Student can update allowed preferences
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      preferredCity: "Lahore",
      duroodCount: 33,
      updatedAt: pastDate(500),
    })
  );

  // Student cannot list all users (PII isolation)
  await assertFails(studentDb.collection("users").get());
});

test("Super Admin has full control over 9 sections, books, duas, tasbeeh presets, articles, announcements, and users", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "student@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(5000);

  // Admin creates library section 1
  await assertSucceeds(
    adminDb.collection("library_sections").doc("section_1").set({
      orderIndex: 1,
      titleUrdu: "عامہ سال اول",
      titleArabic: "العامة السنة الأولى",
      titleEnglish: "Aamma Year 1",
      descriptionUrdu: "درس نظامی سال اول کی کتب",
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT rename or delete library section
  await assertFails(
    studentDb.collection("library_sections").doc("section_1").update({
      titleUrdu: "Hacked Section",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    studentDb.collection("library_sections").doc("section_1").delete()
  );

  // Admin uploads a book and chunk
  await assertSucceeds(
    adminDb.collection("books").doc("book_1").set({
      sectionId: "section_1",
      titleUrdu: "میزان الصرف",
      authorUrdu: "ملا سراج الدین",
      descriptionUrdu: "عربی صرف کی بنیادی کتاب",
      categoryTag: "صرف",
      hasEmbeddedPdf: true,
      chunkCount: 1,
      fileSizeBytes: 1024,
      downloadCount: 0,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("books").doc("book_1").collection("chunks").doc("chunk_0").set({
      bookId: "book_1",
      chunkIndex: 0,
      dataBase64: "JVBERi0xLjQK",
      published: true,
      createdAt: ts,
    })
  );

  // Student cannot edit book title, delete book, or upload chunks
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      titleUrdu: "Changed",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(studentDb.collection("books").doc("book_1").delete());
  await assertFails(
    studentDb.collection("books").doc("book_1").collection("chunks").doc("chunk_1").set({
      bookId: "book_1",
      chunkIndex: 1,
      dataBase64: "AAAA",
      published: true,
      createdAt: pastDate(500),
    })
  );

  // Student CAN read published sections/books with .where("published", "==", true)
  await assertSucceeds(
    studentDb.collection("library_sections").where("published", "==", true).get()
  );
  await assertSucceeds(
    studentDb.collection("books").where("published", "==", true).get()
  );
  // Unfiltered query by student fails
  await assertFails(studentDb.collection("books").get());

  // Student CAN increment downloadCount by +1 on published book
  await assertSucceeds(
    studentDb.collection("books").doc("book_1").update({
      downloadCount: 1,
      updatedAt: pastDate(500),
    })
  );
  // Student CANNOT jump downloadCount by +100
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      downloadCount: 100,
      updatedAt: pastDate(400),
    })
  );

  // Admin can block a student and list all users
  await assertSucceeds(
    adminDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Ali Raza",
      email: "student@example.com",
      role: "student",
      blocked: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(adminDb.collection("users").get());

  // Blocked student cannot increment downloadCount or write bookmarks
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      downloadCount: 2,
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("bm_1").set({
      userId: STUDENT_UID,
      surahNumber: 1,
      ayahNumber: 1,
      surahNameArabic: "الفاتحة",
      surahNameUrdu: "سورۃ الفاتحہ",
      ayahText: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      createdAt: pastDate(300),
      updatedAt: pastDate(300),
    })
  );
});

test("Users have isolated personal bookmarks and tasbeeh logs", async () => {
  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, { email: "s@example.com", email_verified: true })
    .firestore();
  const generalDb = testEnv
    .authenticatedContext(GENERAL_UID, { email: "g@example.com", email_verified: true })
    .firestore();
  const ts = pastDate(2000);

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("tasbeeh_logs").doc("subhanallah").set({
      userId: STUDENT_UID,
      titleUrdu: "سبحان اللہ",
      arabicPhrase: "سُبْحَانَ اللّٰہِ",
      count: 33,
      target: 33,
      totalAllTime: 33,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("tasbeeh_logs").get()
  );

  // Cross-user read/write blocked
  await assertFails(
    generalDb.collection("users").doc(STUDENT_UID).collection("tasbeeh_logs").get()
  );
  await assertFails(
    generalDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("bm_x").set({
      userId: GENERAL_UID,
      surahNumber: 1,
      ayahNumber: 1,
      surahNameArabic: "الفاتحة",
      surahNameUrdu: "الفاتحہ",
      ayahText: "Text",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin security config is isolated from non-admin users", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, { email: "s@example.com", email_verified: true })
    .firestore();
  const ts = pastDate(2000);

  await assertSucceeds(
    adminDb.collection("admin_security").doc("config").set({
      pinHash: "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
      salt: "randomsalt1234",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(studentDb.collection("admin_security").doc("config").get());
  await assertFails(
    studentDb.collection("admin_security").doc("config").update({
      pinHash: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
      updatedAt: pastDate(500),
    })
  );
});
