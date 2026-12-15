const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_py_123";
const BOB_UID = "bob_py_456";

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

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      xp: 0,
      streakDays: 1,
      completedChallengeIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("snippets").get()
  );
});

test("UserProfile: owner can create and partially update, rejects ghost fields and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Coder",
      xp: 50,
      streakDays: 1,
      completedChallengeIds: ["var_swap"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update of xp and completedChallengeIds succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      completedChallengeIds: ["var_swap", "even_check"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 999,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile, challenges, quizzes, or snippets", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      xp: 100,
      streakDays: 2,
      completedChallengeIds: [],
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_1").set({
      userId: ALICE_UID,
      title: "Fibonacci",
      code: "print(1)",
      lastOutput: "1",
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("snippets").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("challenge_progress").doc("c1").set({
      userId: BOB_UID,
      challengeId: "c1",
      code: "print(1)",
      passed: true,
      attempts: 1,
      xpEarned: 50,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("ChallengeProgress, QuizResult, and PlaygroundSnippet subcollections match Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list queries must succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("challenge_progress").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("snippets").get());

  // Create & update ChallengeProgress (no @DocumentId "id" key!)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("challenge_progress").doc("var_swap").set({
      userId: ALICE_UID,
      challengeId: "var_swap",
      code: "a, b = b, a",
      passed: true,
      attempts: 1,
      xpEarned: 50,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("challenge_progress").doc("var_swap").update({
      code: "a, b = b, a\nprint(a, b)",
      passed: true,
      attempts: 2,
      xpEarned: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject including @DocumentId "id" field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("challenge_progress").doc("other_c").set({
      id: "other_c",
      userId: ALICE_UID,
      challengeId: "other_c",
      code: "x = 1",
      passed: false,
      attempts: 1,
      xpEarned: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create & update QuizResult
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("variables").set({
      userId: ALICE_UID,
      topicId: "variables",
      bestScore: 80,
      totalQuestions: 5,
      correctCount: 4,
      attempts: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("variables").update({
      bestScore: 100,
      correctCount: 5,
      attempts: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create & delete PlaygroundSnippet
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_abc").set({
      userId: ALICE_UID,
      title: "Hello Loop",
      code: "for i in range(3):\n    print(i)",
      lastOutput: "0\n1\n2",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_abc").delete()
  );
});

test("Cross-account reads and deletes denied on every learning subcollection", async () => {
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  for (const collection of ["challenge_progress", "quiz_results", "snippets"]) {
    const path = "users/" + ALICE_UID + "/" + collection;
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection(path).doc("sample").set({ userId: ALICE_UID });
    });
    await assertSucceeds(alice.collection(path).doc("sample").get());
    await assertFails(bob.collection(path).get());
    await assertFails(bob.collection(path).doc("sample").get());
    await assertFails(bob.collection(path).doc("sample").update({ userId: BOB_UID }));
    await assertFails(bob.collection(path).doc("sample").delete());
  }
  await assertFails(bob.collection("users").get());
});

test("Owner cannot transfer document ownership or write unknown collections", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const ref = alice.collection("users").doc(ALICE_UID).collection("snippets").doc("sample");
  await assertSucceeds(ref.set({
    userId: ALICE_UID, title: "Example", code: "print(1)", lastOutput: "1",
    createdAt: now, updatedAt: now
  }));
  await assertFails(ref.update({ userId: BOB_UID }));
  await assertFails(alice.collection("users").doc(ALICE_UID).collection("unknown").doc("sample").set({ value: true }));
});
