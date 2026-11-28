const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_adil";
const ADMIN_EMAIL = "shakilakhanam50@gmail.com";
const PLAYER1_UID = "player_arjun";
const PLAYER2_UID = "player_rohit";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function makeTournamentPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    title: "ADILgamer Daily Bermuda Clash",
    mode: "SQUAD",
    mapName: "Bermuda",
    matchDate: "2026-11-28",
    matchTime: "08:00 PM IST",
    scheduledAtMillis: Date.now() + 3600000,
    entryFee: "FREE",
    prizePool: "₹1,500 Glory Pool",
    maxPlayers: 48,
    registeredCount: 0,
    status: "UPCOMING",
    registrationOpen: true,
    roomReady: false,
    regionTag: "All India",
    bannerKey: "SQUAD",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function makeProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    playerName: "ADIL_Pro",
    ffUid: "2849103845",
    preferredMode: "SQUAD",
    region: "Maharashtra",
    email: "player@example.com",
    matchesJoined: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tournaments").get());
  await assertFails(unauthDb.collection("leaderboard").get());
  await assertFails(unauthDb.collection("match_results").get());
  await assertFails(
    unauthDb.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  await assertFails(
    spoofDb.collection("tournaments").doc("tourn_1").set(makeTournamentPayload({ createdBy: "spoof_uid" }))
  );
});

test("Player profile isolation & ghost field blocking", async () => {
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const p2Db = testEnv.authenticatedContext(PLAYER2_UID).firestore();

  // Valid create
  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );

  // Reject ghost RBAC field
  await assertFails(
    p2Db.collection("users").doc(PLAYER2_UID).set(makeProfilePayload(PLAYER2_UID, { isAdmin: true }))
  );

  // Reject cross-user read or write
  await assertFails(p2Db.collection("users").doc(PLAYER1_UID).get());
  await assertFails(p2Db.collection("users").get());
  await assertFails(
    p2Db.collection("users").doc(PLAYER1_UID).update({ playerName: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );

  // Valid partial update by owner
  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).update({
      playerName: "ArjunFF",
      preferredMode: "SOLO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin creates tournament; regular player cannot create or tamper tournament", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();

  await assertSucceeds(
    adminDb.collection("tournaments").doc("tourn_daily_1").set(makeTournamentPayload())
  );

  await assertFails(
    p1Db.collection("tournaments").doc("tourn_fake").set(makeTournamentPayload({ createdBy: PLAYER1_UID }))
  );

  await assertFails(
    p1Db.collection("tournaments").doc("tourn_daily_1").update({
      prizePool: "₹999999",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Atomic player registration increments registeredCount and gates room credentials", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const p2Db = testEnv.authenticatedContext(PLAYER2_UID).firestore();

  const tournId = "tourn_atomic_1";
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).set(
      makeTournamentPayload({ scheduledAtMillis: Date.now() + 3600000, roomReady: false })
    )
  );

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").set({
      roomId: "99481203",
      roomPassword: "ADIL77",
      releaseTimeMillis: Date.now() + 3600000,
      notes: "Join 10 mins early",
      updatedAt: now,
    })
  );

  // Unregistered player cannot read room credentials
  await assertFails(
    p1Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );

  // Player1 cannot create registration without incrementing registeredCount atomically
  const regPayload = {
    tournamentId: tournId,
    tournamentTitle: "ADILgamer Daily Bermuda Clash",
    userId: PLAYER1_UID,
    playerName: "ArjunFF",
    ffUid: "2849103845",
    mode: "SQUAD",
    teamName: "Team Bharat",
    region: "Maharashtra",
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(
    p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`).set(regPayload)
  );

  // Atomic WriteBatch succeeds
  const batch = p1Db.batch();
  batch.set(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`), regPayload);
  batch.update(p1Db.collection("tournaments").doc(tournId), {
    registeredCount: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch.commit());

  // Registered player queries own registrations (matching allow list)
  await assertSucceeds(
    p1Db.collection("registrations").where("userId", "==", PLAYER1_UID).get()
  );
  // Unfiltered list on registrations fails for regular player
  await assertFails(p1Db.collection("registrations").get());

  // Room credentials are STILL locked before scheduled time when roomReady is false
  await assertFails(
    p1Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );

  // Admin releases room credentials (roomReady = true)
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).update({
      roomReady: true,
      status: "LIVE",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Now registered Player1 CAN read room credentials, while unregistered Player2 CANNOT
  await assertSucceeds(
    p1Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );
  await assertFails(
    p2Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );
});

test("Admin publishes match results & leaderboard; players can read but not tamper", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("match_results").doc("res_1").set({
      tournamentId: "tourn_atomic_1",
      tournamentTitle: "ADILgamer Daily Bermuda Clash",
      mode: "SQUAD",
      matchDate: "2026-11-28",
      winnerName: "Team Bharat",
      winnerFfUid: "2849103845",
      winnerKills: 18,
      runnerUpName: "Mumbai Strikers",
      thirdPlaceName: "Delhi Royals",
      mvpName: "ArjunFF",
      mvpKills: 9,
      summaryNotes: "Booyah in final Bermuda zone!",
      publishedBy: "ADILgamer@#",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("leaderboard").doc("lb_2849103845").set({
      playerName: "ArjunFF",
      ffUid: "2849103845",
      region: "Maharashtra",
      mode: "SQUAD",
      matchesPlayed: 5,
      booyahWins: 2,
      totalKills: 34,
      totalPoints: 240,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(adminDb.collection("registrations").get());
  await assertSucceeds(
    adminDb.collection("match_results").doc("res_1").update({
      winnerKills: 20,
      mvpKills: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(p1Db.collection("match_results").get());
  await assertSucceeds(p1Db.collection("leaderboard").get());

  await assertFails(
    p1Db.collection("leaderboard").doc("lb_2849103845").update({
      totalPoints: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    p1Db.collection("match_results").doc("res_1").delete()
  );
});
