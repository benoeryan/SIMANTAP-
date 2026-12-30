const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ijef_123";
const BOB_UID = "bob_ijef_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write user profile or students", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-01").set({
      userId: ALICE_UID,
      namaLengkap: "Bagus Adi",
      email: "adisaputrabagus35@gmail.com",
      noHp: "08123456789",
      kategoriKandidat: "SISWA IJEF - Offline",
      statusPendaftaran: "Terdaftar",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner can create and partially update profile, student, and job", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "hokageijefcorp@gmail.com",
      displayName: "Super Admin IJEF",
      activePortal: "ADMIN_SISWA",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-IJEF-BAGUS-001").set({
      userId: ALICE_UID,
      namaLengkap: "Bagus Adi Saputra",
      namaPanggilan: "Bagus",
      email: "adisaputrabagus35@gmail.com",
      noHp: "081234567890",
      kategoriKandidat: "SISWA IJEF - Offline",
      statusPendaftaran: "Terdaftar",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-IJEF-BAGUS-001").update({
      statusPendaftaran: "Siap Interview",
      updatedAt: updated,
    })
  );

  // Reject extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-02").set({
      id: "SISWA-02",
      userId: ALICE_UID,
      namaLengkap: "Bad Payload",
      email: "bad@example.com",
      noHp: "081",
      kategoriKandidat: "SISWA IJEF - Offline",
      statusPendaftaran: "Terdaftar",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-03").set({
      userId: ALICE_UID,
      namaLengkap: "Future Time",
      email: "future@example.com",
      noHp: "081",
      kategoriKandidat: "SISWA IJEF - Offline",
      statusPendaftaran: "Terdaftar",
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Valid job create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("jobs").doc("JOB-SEIBI-01").set({
      userId: ALICE_UID,
      kodeJob: "SEIBI-01",
      judulPekerjaan: "JIDOUSHA SEIBI",
      kategoriTarget: "Manufaktur",
      perusahaanJepang: "Kagoshima Motors",
      lokasiPrefektur: "Kagoshima",
      gajiBulananYen: 225000,
      gajiEstimasiIdr: 23625000,
      kuotaSiswa: 5,
      statusJob: "Aktif",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("jobs").get()
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-01").set({
      userId: ALICE_UID,
      namaLengkap: "Alice Student",
      email: "alice@example.com",
      noHp: "08123",
      kategoriKandidat: "SISWA IJEF - Offline",
      statusPendaftaran: "Terdaftar",
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-01").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("students").doc("SISWA-01").update({
      statusPendaftaran: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Lead, Application, Submission, and HealthRecord owner operations succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("leads").doc("LEAD-01").set({
      userId: ALICE_UID,
      namaLengkap: "Raka Pratama",
      noWhatsapp: "081299990000",
      email: "raka@example.com",
      kotaDomisili: "Bandung",
      kategoriKandidat: "SISWA IJEF - Offline",
      bidangMinat: "Kaigo",
      sumberLead: "Instagram",
      statusLead: "LEAD_BARU",
      integratedToAdmin1: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("APP-01").set({
      userId: ALICE_UID,
      jobId: "JOB-01",
      jobJudul: "JIDOUSHA SEIBI",
      perusahaanJepang: "TSK Partner",
      siswaId: "SISWA-01",
      namaSiswa: "Bagus Adi",
      tanggalLamar: "2026-12-30",
      statusLamaran: "Nihongo Check Admin Doc",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("submissions").doc("SUB-01").set({
      userId: ALICE_UID,
      submissionType: "REGISTRASI_SISWA",
      mitraId: "MTR-AQNESIA-SOLO",
      mitraName: "LPK AQNESIA GLOBAL SOLO",
      targetId: "SISWA-01",
      targetTitle: "Bagus Adi",
      submittedAt: "2026-12-30 10:00",
      status: "MENUNGGU_APPROVAL",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("health_records").doc("SISWA-01").set({
      userId: ALICE_UID,
      siswaId: "SISWA-01",
      namaSiswa: "Bagus Adi",
      tinggiBadan: 172,
      beratBadan: 65,
      bmiIndex: 22.0,
      statusFit: "FIT",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Candidates CRUD allows owner with all 11 fields and blocks cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("candidates").doc("CND-01").set({
      userId: ALICE_UID,
      namaLengkap: "Pia purianti",
      agama: "Islam",
      alamatLengkap: "Bandung, Jawa Barat",
      alasanKaigofukushishi: "Ingin menjadi perawat profesional bersertifikat",
      alasanKeJepang: "Meningkatkan keterampilan kerja di Jepang",
      alasanMelamarBidang: "Minat pada bidang Kaigo",
      alergi: "Tidak ada",
      beratBadan: 52,
      bidangKerja: "Kaigo",
      bidangKerjaLainnya: "Pengolahan Makanan",
      butaWarna: "Tidak",
      cvRirekisho: "https://example.com/rirekisho/pia",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("candidates").doc("CND-01").update({
      beratBadan: 53,
      updatedAt: later,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("candidates").doc("CND-01").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("candidates").doc("CND-01").delete()
  );
});

