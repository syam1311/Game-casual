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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts, overrides = {}) {
  const displayName = overrides.displayName || "Arya Gamer";
  return {
    userId: uid,
    playerId: "12345678",
    displayName,
    displayNameLower: displayName.toLowerCase(),
    email: `${uid}@example.com`,
    photoUrl: "https://example.com/avatar.png",
    soloPoints: 0,
    multiplayerPoints: 0,
    totalPoints: 0,
    soloWins: 0,
    soloLosses: 0,
    mpWins: 0,
    mpLosses: 0,
    bestStage: 0,
    totalQuizCorrect: 0,
    totalQuizAnswered: 0,
    gold: 25000,
    diamonds: 10,
    itemFiftyFifty: 0,
    itemAiFriend: 0,
    itemAutoAnswer: 0,
    winnerEffectPermanent: false,
    winnerEffectExpiresAtMs: 0,
    entryEffectPermanent: false,
    entryEffectExpiresAtMs: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validLeaderboard(uid, ts, overrides = {}) {
  const displayName = overrides.displayName || "Arya Gamer";
  return {
    userId: uid,
    playerId: "12345678",
    displayName,
    displayNameLower: displayName.toLowerCase(),
    photoUrl: "https://example.com/avatar.png",
    soloPoints: 0,
    multiplayerPoints: 0,
    totalPoints: 0,
    soloWins: 0,
    soloLosses: 0,
    mpWins: 0,
    mpLosses: 0,
    bestStage: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validRoom(hostUid, roomCode, ts, overrides = {}) {
  return {
    roomCode,
    hostUid,
    hostName: "Arya",
    hostPoints: 120,
    hostSubjects: ["bahasa_inggris", "bahasa_indonesia"],
    hostScore: 0,
    hostAnswered: 0,
    hostCorrect: 0,
    hostHasEntryEffect: false,
    hostHasWinnerEffect: false,
    guestUid: "",
    guestName: "",
    guestPoints: 0,
    guestSubjects: [],
    guestScore: 0,
    guestAnswered: 0,
    guestCorrect: 0,
    guestHasEntryEffect: false,
    guestHasWinnerEffect: false,
    activeSubjects: ["bahasa_inggris", "bahasa_indonesia"],
    subjectPoolSource: "host",
    questionCount: 10,
    questionSeed: 123456,
    status: "waiting",
    winnerUid: "",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("leaderboard").where("soloPoints", ">=", 0).get());
  await assertFails(unauth.collection("rooms").where("status", "==", "waiting").get());
  await assertFails(unauth.collection("friendships").doc(`${ALICE_UID}_${BOB_UID}`).get());
  await assertFails(unauth.collection("tournaments").doc("2026-W52").get());
});

test("8-digit playerId, starter economy, item max caps, and match batch writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Reject bad playerId (not 8 digits)
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts, { playerId: "1234" }))
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts, { playerId: "ABCDEFGH" }))
  );
  // Reject mismatched totalPoints
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(
      validProfile(ALICE_UID, ts, { soloPoints: 50, multiplayerPoints: 20, totalPoints: 99 })
    )
  );
  // Reject item caps exceeded on create
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts, { itemFiftyFifty: 6 }))
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts, { itemAiFriend: 6 }))
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts, { itemAutoAnswer: 4 }))
  );

  // Valid atomic init with 25,000 Gold & 10 Diamonds
  const initBatch = alice.batch();
  initBatch.set(alice.collection("users").doc(ALICE_UID), validProfile(ALICE_UID, ts));
  initBatch.set(alice.collection("leaderboard").doc(ALICE_UID), validLeaderboard(ALICE_UID, ts));
  await assertSucceeds(initBatch.commit());

  // playerId is immutable once created
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      playerId: "87654321",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Shop purchase within caps succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      gold: 10000,
      itemFiftyFifty: 1,
      itemAiFriend: 1,
      updatedAt: new Date(Date.now() - 2500),
    })
  );

  // Item cap overflow on update fails
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      itemFiftyFifty: 6,
      updatedAt: new Date(Date.now() - 2200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      itemAutoAnswer: 4,
      updatedAt: new Date(Date.now() - 2200),
    })
  );

  // Atomic Adventure match result
  const resTs = new Date(Date.now() - 1000);
  const matchBatch = alice.batch();
  matchBatch.set(alice.collection("users").doc(ALICE_UID).collection("matches").doc("adv1"), {
    mode: "solo",
    result: "defeat",
    reachedQuestion: 14,
    quizCorrect: 13,
    quizTotal: 14,
    pointsGained: 130,
    penaltyApplied: 10,
    netPoints: 120,
    subjectsLabel: "13 Mapel (Adventure)",
    durationSeconds: 112,
    createdAt: resTs,
  });
  matchBatch.update(alice.collection("users").doc(ALICE_UID), {
    soloPoints: 120,
    multiplayerPoints: 0,
    totalPoints: 120,
    soloLosses: 1,
    bestStage: 14,
    totalQuizCorrect: 13,
    totalQuizAnswered: 14,
    updatedAt: resTs,
  });
  matchBatch.update(alice.collection("leaderboard").doc(ALICE_UID), {
    soloPoints: 120,
    multiplayerPoints: 0,
    totalPoints: 120,
    soloLosses: 1,
    bestStage: 14,
    updatedAt: resTs,
  });
  await assertSucceeds(matchBatch.commit());

  // Tournament mode match record allowed
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("matches").doc("tourn1").set({
      mode: "tournament",
      result: "victory",
      reachedQuestion: 12,
      quizCorrect: 11,
      quizTotal: 12,
      pointsGained: 110,
      penaltyApplied: 0,
      netPoints: 110,
      subjectsLabel: "Turnamen Mingguan",
      durationSeconds: 95,
      createdAt: resTs,
    })
  );

  // Reject negative gold/diamonds/bestStage > 500
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      gold: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      diamonds: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      bestStage: 501,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Legacy profile migration adds economy, displayNameLower, and playerId without touching createdAt", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Arya Legacy",
      email: `${ALICE_UID}@example.com`,
      totalQuizCorrect: 5,
      totalQuizAnswered: 8,
      createdAt: ts,
      updatedAt: ts,
    });
    await adminDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Arya Legacy",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const migTs = new Date(Date.now() - 1000);
  const migBatch = alice.batch();
  migBatch.update(alice.collection("users").doc(ALICE_UID), {
    playerId: "24681357",
    displayNameLower: "arya legacy",
    photoUrl: "",
    soloPoints: 0,
    multiplayerPoints: 0,
    totalPoints: 0,
    soloWins: 0,
    soloLosses: 0,
    mpWins: 0,
    mpLosses: 0,
    bestStage: 0,
    gold: 25000,
    diamonds: 10,
    itemFiftyFifty: 0,
    itemAiFriend: 0,
    itemAutoAnswer: 0,
    winnerEffectPermanent: false,
    winnerEffectExpiresAtMs: 0,
    entryEffectPermanent: false,
    entryEffectExpiresAtMs: 0,
    updatedAt: migTs,
  });
  migBatch.update(alice.collection("leaderboard").doc(ALICE_UID), {
    playerId: "24681357",
    displayNameLower: "arya legacy",
    photoUrl: "",
    soloPoints: 0,
    multiplayerPoints: 0,
    totalPoints: 0,
    soloWins: 0,
    soloLosses: 0,
    mpWins: 0,
    mpLosses: 0,
    bestStage: 0,
    updatedAt: migTs,
  });
  await assertSucceeds(migBatch.commit());
});

test("Dual leaderboard pagination, exact ID/name search, and cross-user PII denial", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts1 = new Date(Date.now() - 10000);
  const ts2 = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts1)));
  await assertSucceeds(
    alice.collection("leaderboard").doc(ALICE_UID).set(
      validLeaderboard(ALICE_UID, ts1, { soloPoints: 300, multiplayerPoints: 50, totalPoints: 350 })
    )
  );
  await assertSucceeds(
    bob.collection("leaderboard").doc(BOB_UID).set(
      validLeaderboard(BOB_UID, ts2, { playerId: "99887766", displayName: "Bima", soloPoints: 100, multiplayerPoints: 250, totalPoints: 350 })
    )
  );

  // Cross-user PII read/write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("leaderboard").doc(ALICE_UID).update({ soloPoints: 9999, totalPoints: 10049 }));

  // Exact search by 8-digit playerId
  const byId = await assertSucceeds(
    alice.collection("leaderboard").where("playerId", "==", "99887766").where("totalPoints", ">=", 0).get()
  );
  if (byId.size !== 1) throw new Error(`Expected 1 match by playerId, got ${byId.size}`);

  // Exact search by displayNameLower
  const byName = await assertSucceeds(
    alice.collection("leaderboard").where("displayNameLower", "==", "bima").where("totalPoints", ">=", 0).get()
  );
  if (byName.size !== 1) throw new Error(`Expected 1 match by displayNameLower, got ${byName.size}`);

  // Solo leaderboard query + cursor pagination
  const soloP1 = await assertSucceeds(
    bob.collection("leaderboard").where("soloPoints", ">=", 0).orderBy("soloPoints", "desc").limit(1).get()
  );
  await assertSucceeds(
    bob.collection("leaderboard").where("soloPoints", ">=", 0).orderBy("soloPoints", "desc").startAfter(soloP1.docs[0]).limit(1).get()
  );

  // Multiplayer leaderboard query + cursor pagination
  const mpP1 = await assertSucceeds(
    alice.collection("leaderboard").where("multiplayerPoints", ">=", 0).orderBy("multiplayerPoints", "desc").limit(1).get()
  );
  await assertSucceeds(
    alice.collection("leaderboard").where("multiplayerPoints", ">=", 0).orderBy("multiplayerPoints", "desc").startAfter(mpP1.docs[0]).limit(1).get()
  );
});

test("Bilateral friendships enforce requester/target roles and block third parties", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const pairId = `${ALICE_UID}_${BOB_UID}`;

  const reqDoc = {
    userIds: [ALICE_UID, BOB_UID],
    requesterUid: ALICE_UID,
    targetUid: BOB_UID,
    requesterName: "Arya",
    targetName: "Bima",
    status: "pending",
    createdAt: ts,
    updatedAt: ts,
  };

  // Charlie cannot spoof Alice's request
  await assertFails(charlie.collection("friendships").doc(pairId).set(reqDoc));
  // Alice creates pending request
  await assertSucceeds(alice.collection("friendships").doc(pairId).set(reqDoc));
  // Third party cannot read or delete
  await assertFails(charlie.collection("friendships").doc(pairId).get());
  await assertFails(charlie.collection("friendships").doc(pairId).delete());
  // Requester cannot self-accept
  await assertFails(
    alice.collection("friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  // Target accepts
  await assertSucceeds(
    bob.collection("friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  // List own friendships succeeds
  const list = await assertSucceeds(
    alice.collection("friendships").where("userIds", "array-contains", ALICE_UID).get()
  );
  if (list.size !== 1) throw new Error(`Expected 1 friendship, got ${list.size}`);
  // Either participant can unfriend
  await assertSucceeds(alice.collection("friendships").doc(pairId).delete());
});

test("Weekly tournaments allow registration, owner-only score updates, and immutable effect broadcasts", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const weekKey = "2026-W52";

  // Create tournament room
  await assertSucceeds(
    alice.collection("tournaments").doc(weekKey).set({
      weekKey,
      questionCount: 12,
      questionSeed: 424242,
      participantCount: 1,
      status: "open",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice registers self
  const pRef = alice.collection("tournaments").doc(weekKey).collection("participants").doc(ALICE_UID);
  await assertSucceeds(
    pRef.set({
      userId: ALICE_UID,
      playerId: "12345678",
      displayName: "Arya",
      photoUrl: "",
      score: 0,
      answered: 0,
      correct: 0,
      hasWinnerEffect: true,
      hasEntryEffect: false,
      rewardClaimed: false,
      finished: false,
      updatedAt: ts,
    })
  );

  // Bob cannot overwrite Alice's participant doc
  await assertFails(
    bob.collection("tournaments").doc(weekKey).collection("participants").doc(ALICE_UID).update({
      score: 999,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob cannot spoof Alice's effect broadcast
  await assertFails(
    bob.collection("tournaments").doc(weekKey).collection("events").doc("evt_bad").set({
      senderUid: ALICE_UID,
      type: "winner",
      senderName: "Arya",
      senderPhotoUrl: "",
      roundNumber: 3,
      createdAt: ts,
    })
  );

  // Alice emits winner effect broadcast (immutable)
  const evtRef = alice.collection("tournaments").doc(weekKey).collection("events").doc("evt_ok");
  await assertSucceeds(
    evtRef.set({
      senderUid: ALICE_UID,
      type: "winner",
      senderName: "Arya",
      senderPhotoUrl: "",
      roundNumber: 3,
      createdAt: ts,
    })
  );
  await assertFails(evtRef.update({ roundNumber: 4 }));
  await assertFails(evtRef.delete());
});

test("Multiplayer rooms enforce min 2 valid subjects, effect flags, immutability & cancel", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Reject fewer than 2 subjects
  await assertFails(
    alice.collection("rooms").doc("ROOM11").set(
      validRoom(ALICE_UID, "ROOM11", ts, { hostSubjects: ["matematika"], activeSubjects: ["matematika"] })
    )
  );
  // Reject removed subject (mulok_bta)
  await assertFails(
    alice.collection("rooms").doc("ROOM11").set(
      validRoom(ALICE_UID, "ROOM11", ts, { hostSubjects: ["matematika", "mulok_bta"], activeSubjects: ["matematika", "mulok_bta"] })
    )
  );

  // Valid room create with effect flags
  await assertSucceeds(
    alice.collection("rooms").doc("ROOM11").set(
      validRoom(ALICE_UID, "ROOM11", ts, { hostHasEntryEffect: true, hostHasWinnerEffect: true })
    )
  );

  // Guest joins with HIGHER points + guest effect flags
  await assertSucceeds(
    bob.collection("rooms").doc("ROOM11").update({
      guestUid: BOB_UID,
      guestName: "Nadia",
      guestPoints: 500,
      guestSubjects: ["ipa", "informatika", "fikih"],
      guestHasEntryEffect: true,
      guestHasWinnerEffect: false,
      activeSubjects: ["ipa", "informatika", "fikih"],
      subjectPoolSource: "guest",
      status: "playing",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Third party CANNOT read active room
  await assertFails(charlie.collection("rooms").doc("ROOM11").get());

  // activeSubjects & subjectPoolSource immutable once playing
  await assertFails(
    alice.collection("rooms").doc("ROOM11").update({
      activeSubjects: ["matematika", "pkn"],
      updatedAt: new Date(Date.now() - 2500),
    })
  );
  await assertFails(
    bob.collection("rooms").doc("ROOM11").update({
      subjectPoolSource: "random",
      updatedAt: new Date(Date.now() - 2500),
    })
  );

  // Host cancels a separate waiting room cleanly with empty guestSubjects
  await assertSucceeds(alice.collection("rooms").doc("WAIT99").set(validRoom(ALICE_UID, "WAIT99", ts)));
  await assertSucceeds(
    alice.collection("rooms").doc("WAIT99").update({
      status: "finished",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
});
