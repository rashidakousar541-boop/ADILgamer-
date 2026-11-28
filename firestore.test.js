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
    ticketCostTokens: 0,
    audienceTicketTokens: 0,
    audienceCount: 0,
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
    tokenBalance: 0,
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
  await assertFails(unauthDb.collection("topup_requests").get());
  await assertFails(unauthDb.collection("app_config").doc("topup_settings").get());
  await assertFails(
    unauthDb.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  await assertFails(
    spoofDb.collection("tournaments").doc("tourn_1").set(makeTournamentPayload({ createdBy: "spoof_uid" }))
  );
  await assertFails(
    spoofDb.collection("app_config").doc("topup_settings").set({
      upiId: "attacker@upi",
      merchantName: "Fake",
      tokenRateNote: "1 Token = ₹1",
      packsSpec: "10:10",
      instructions: "",
      supportContact: "",
      minInr: 10,
      maxInr: 5000,
      topUpEnabled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Player profile isolation, zero-token start, and direct balance tampering prevention", async () => {
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const p2Db = testEnv.authenticatedContext(PLAYER2_UID).firestore();

  // Valid create starts at 0 tokens
  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );

  // Reject creating profile with self-minted tokens
  await assertFails(
    p2Db.collection("users").doc(PLAYER2_UID).set(makeProfilePayload(PLAYER2_UID, { tokenBalance: 500 }))
  );

  // Reject ghost RBAC field
  await assertFails(
    p2Db.collection("users").doc(PLAYER2_UID).set(makeProfilePayload(PLAYER2_UID, { isAdmin: true }))
  );

  // Reject self-incrementing tokenBalance directly
  await assertFails(
    p1Db.collection("users").doc(PLAYER1_UID).update({
      tokenBalance: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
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

test("Top-Up-In INR UPI settings, player request submission, and Admin approval credit", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const p2Db = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );

  // Admin saves Top-Up-In UPI settings
  await assertSucceeds(
    adminDb.collection("app_config").doc("topup_settings").set({
      upiId: "adilgamer@okicici",
      merchantName: "ADILgamer@#",
      tokenRateNote: "1 Token = ₹1 INR",
      packsSpec: "10:10,25:25,50:52,100:105,250:270",
      instructions: "Pay via UPI and enter 12-digit UTR.",
      supportContact: "@ADILgamer_support",
      minInr: 10,
      maxInr: 10000,
      topUpEnabled: true,
      updatedAt: now,
    })
  );

  // Regular player can read config, cannot modify it
  await assertSucceeds(p1Db.collection("app_config").doc("topup_settings").get());
  await assertFails(
    p1Db.collection("app_config").doc("topup_settings").update({ upiId: "hack@upi", updatedAt: now })
  );

  // Player cannot submit pre-approved topup request
  const topupPayload = {
    userId: PLAYER1_UID,
    playerName: "ArjunFF",
    playerEmail: "arjun@example.com",
    ffUid: "2849103845",
    amountInr: 100,
    tokensRequested: 105,
    paymentApp: "Google Pay",
    upiRefId: "432819405812",
    upiIdPaidTo: "adilgamer@okicici",
    status: "PENDING",
    adminNote: "",
    reviewedBy: "",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(
    p1Db.collection("topup_requests").doc("topup_fake").set({ ...topupPayload, status: "APPROVED" })
  );

  // Valid PENDING top-up request succeeds
  await assertSucceeds(
    p1Db.collection("topup_requests").doc("topup_1").set(topupPayload)
  );

  // Player cannot self-approve own request; Player2 cannot read Player1's request
  await assertFails(
    p1Db.collection("topup_requests").doc("topup_1").update({ status: "APPROVED", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(p2Db.collection("topup_requests").doc("topup_1").get());
  await assertSucceeds(p1Db.collection("topup_requests").where("userId", "==", PLAYER1_UID).get());

  // Admin approves request & credits 105 tokens atomically
  const approveBatch = adminDb.batch();
  approveBatch.update(adminDb.collection("topup_requests").doc("topup_1"), {
    status: "APPROVED",
    adminNote: "UTR verified in UPI",
    reviewedBy: "ADILgamer@#",
    updatedAt: new Date(Date.now() - 500),
  });
  approveBatch.update(adminDb.collection("users").doc(PLAYER1_UID), {
    tokenBalance: 105,
    updatedAt: new Date(Date.now() - 500),
  });
  approveBatch.set(adminDb.collection("wallet_transactions").doc("tx_topup_1"), {
    userId: PLAYER1_UID,
    type: "TOPUP_CREDIT",
    amountTokens: 105,
    amountInr: 100,
    title: "Top-Up-In ₹100 INR (Google Pay)",
    referenceId: "topup_1",
    createdAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(approveBatch.commit());
});

test("Paid Match Ticket & Audience Ticket atomic deduction, refund, and Map Room Code/Password unlock", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const p2Db = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Seed Player1 with 50 tokens and Player2 with 20 tokens
  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );
  await assertSucceeds(
    p2Db.collection("users").doc(PLAYER2_UID).set(makeProfilePayload(PLAYER2_UID))
  );
  await assertSucceeds(
    adminDb.collection("users").doc(PLAYER1_UID).update({ tokenBalance: 50, updatedAt: now })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(PLAYER2_UID).update({ tokenBalance: 20, updatedAt: now })
  );

  const tournId = "tourn_paid_1";
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).set(
      makeTournamentPayload({
        entryFee: "20 Tokens (₹20)",
        ticketCostTokens: 20,
        audienceTicketTokens: 10,
        scheduledAtMillis: Date.now() + 3600000,
        roomReady: false,
      })
    )
  );
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").set({
      roomId: "99481203",
      roomPassword: "ADIL77",
      releaseTimeMillis: Date.now() + 3600000,
      notes: "Bermuda Map • Join 10 mins early",
      updatedAt: now,
    })
  );

  // Player1 cannot join without paying full 20 tokens
  const badBatch = p1Db.batch();
  badBatch.set(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`), {
    tournamentId: tournId,
    tournamentTitle: "ADILgamer Daily Bermuda Clash",
    userId: PLAYER1_UID,
    playerName: "ArjunFF",
    ffUid: "2849103845",
    mode: "SQUAD",
    teamName: "Team Bharat",
    region: "Maharashtra",
    ticketType: "PLAYER",
    ticketPaidTokens: 0,
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
  });
  badBatch.update(p1Db.collection("tournaments").doc(tournId), {
    registeredCount: 1,
    updatedAt: now,
  });
  await assertFails(badBatch.commit());

  // Player1 pays 20 tokens atomically for PLAYER ticket
  const payBatch = p1Db.batch();
  payBatch.set(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`), {
    tournamentId: tournId,
    tournamentTitle: "ADILgamer Daily Bermuda Clash",
    userId: PLAYER1_UID,
    playerName: "ArjunFF",
    ffUid: "2849103845",
    mode: "SQUAD",
    teamName: "Team Bharat",
    region: "Maharashtra",
    ticketType: "PLAYER",
    ticketPaidTokens: 20,
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
  });
  payBatch.update(p1Db.collection("tournaments").doc(tournId), {
    registeredCount: 1,
    updatedAt: now,
  });
  payBatch.update(p1Db.collection("users").doc(PLAYER1_UID), {
    tokenBalance: 30,
    matchesJoined: 1,
    lastTicketTournamentId: tournId,
    updatedAt: now,
  });
  payBatch.set(p1Db.collection("wallet_transactions").doc("tx_p1_ticket"), {
    userId: PLAYER1_UID,
    type: "MATCH_TICKET",
    amountTokens: -20,
    amountInr: 0,
    title: "Match Ticket: ADILgamer Daily Bermuda Clash",
    referenceId: tournId,
    createdAt: now,
  });
  await assertSucceeds(payBatch.commit());

  // Player2 buys AUDIENCE ticket for 10 tokens
  const audBatch = p2Db.batch();
  audBatch.set(p2Db.collection("registrations").doc(`${tournId}_${PLAYER2_UID}`), {
    tournamentId: tournId,
    tournamentTitle: "ADILgamer Daily Bermuda Clash",
    userId: PLAYER2_UID,
    playerName: "RohitFF",
    ffUid: "1122334455",
    mode: "SQUAD",
    teamName: "Audience Pass",
    region: "Delhi NCR",
    ticketType: "AUDIENCE",
    ticketPaidTokens: 10,
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
  });
  audBatch.update(p2Db.collection("tournaments").doc(tournId), {
    audienceCount: 1,
    updatedAt: now,
  });
  audBatch.update(p2Db.collection("users").doc(PLAYER2_UID), {
    tokenBalance: 10,
    matchesJoined: 1,
    lastTicketTournamentId: tournId,
    updatedAt: now,
  });
  audBatch.set(p2Db.collection("wallet_transactions").doc("tx_p2_aud"), {
    userId: PLAYER2_UID,
    type: "AUDIENCE_TICKET",
    amountTokens: -10,
    amountInr: 0,
    title: "Audience Ticket: ADILgamer Daily Bermuda Clash",
    referenceId: tournId,
    createdAt: now,
  });
  await assertSucceeds(audBatch.commit());

  // Before match start (roomReady == false), room credentials remain locked
  await assertFails(
    p1Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );
  await assertFails(
    p2Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );

  // Admin starts match (LIVE + roomReady = true) -> BOTH ticketed player and audience unlock Map Code & Password
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).update({
      roomReady: true,
      status: "LIVE",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    p1Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );
  await assertSucceeds(
    p2Db.collection("tournaments").doc(tournId).collection("room_credentials").doc("access").get()
  );
});

test("Player leaving UPCOMING paid match gets exact atomic token refund; forged refund is blocked", async () => {
  const adminDb = adminContext().firestore();
  const p1Db = testEnv.authenticatedContext(PLAYER1_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    p1Db.collection("users").doc(PLAYER1_UID).set(makeProfilePayload(PLAYER1_UID))
  );
  await assertSucceeds(
    adminDb.collection("users").doc(PLAYER1_UID).update({ tokenBalance: 40, updatedAt: now })
  );

  const tournId = "tourn_refund_1";
  await assertSucceeds(
    adminDb.collection("tournaments").doc(tournId).set(
      makeTournamentPayload({ entryFee: "15 Tokens (₹15)", ticketCostTokens: 15 })
    )
  );

  const payBatch = p1Db.batch();
  payBatch.set(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`), {
    tournamentId: tournId,
    tournamentTitle: "ADILgamer Daily Bermuda Clash",
    userId: PLAYER1_UID,
    playerName: "ArjunFF",
    ffUid: "2849103845",
    mode: "SQUAD",
    teamName: "Team Bharat",
    region: "Maharashtra",
    ticketType: "PLAYER",
    ticketPaidTokens: 15,
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
  });
  payBatch.update(p1Db.collection("tournaments").doc(tournId), {
    registeredCount: 1,
    updatedAt: now,
  });
  payBatch.update(p1Db.collection("users").doc(PLAYER1_UID), {
    tokenBalance: 25,
    matchesJoined: 1,
    lastTicketTournamentId: tournId,
    updatedAt: now,
  });
  await assertSucceeds(payBatch.commit());

  // Forged over-refund (trying to get +100 instead of +15) fails
  const forgedBatch = p1Db.batch();
  forgedBatch.delete(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`));
  forgedBatch.update(p1Db.collection("tournaments").doc(tournId), { registeredCount: 0, updatedAt: now });
  forgedBatch.update(p1Db.collection("users").doc(PLAYER1_UID), {
    tokenBalance: 125,
    matchesJoined: 0,
    lastTicketTournamentId: tournId,
    updatedAt: now,
  });
  await assertFails(forgedBatch.commit());

  // Exact 15-token refund succeeds
  const refundBatch = p1Db.batch();
  refundBatch.delete(p1Db.collection("registrations").doc(`${tournId}_${PLAYER1_UID}`));
  refundBatch.update(p1Db.collection("tournaments").doc(tournId), { registeredCount: 0, updatedAt: now });
  refundBatch.update(p1Db.collection("users").doc(PLAYER1_UID), {
    tokenBalance: 40,
    matchesJoined: 0,
    lastTicketTournamentId: tournId,
    updatedAt: now,
  });
  refundBatch.set(p1Db.collection("wallet_transactions").doc("tx_refund_1"), {
    userId: PLAYER1_UID,
    type: "TICKET_REFUND",
    amountTokens: 15,
    amountInr: 0,
    title: "Ticket Refund: ADILgamer Daily Bermuda Clash",
    referenceId: tournId,
    createdAt: now,
  });
  await assertSucceeds(refundBatch.commit());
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
