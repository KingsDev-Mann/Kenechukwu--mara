const test = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0927879409';
const DATABASE_ID = 'ai-studio-android-kira-bba4c0a3-8ac0-4ac9-80a2-ff9b80c3a608';

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync('firestore.rules', 'utf8'),
      databaseId: DATABASE_ID,
    },
  });
});

test.after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

function samplePost(overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    authorId: 'alice',
    authorName: 'Alice',
    title: 'Terracotta Morning',
    description: 'Golden shadows across plaster',
    category: 'ARCHITECTURE',
    filter: 'WARM_FILM',
    bundledResKey: 'mara_terracotta',
    aspectRatio: 0.75,
    visibility: 'PUBLIC',
    allowedViewerIds: [],
    likeCount: 0,
    commentCount: 0,
    viewCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test('unauthenticated users cannot read or write posts', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection('posts').doc('p1').get());
  await assertFails(unauth.collection('posts').doc('p1').set(samplePost()));
});

test('public posts are readable by any signed-in user; private posts only by publisher', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  await assertSucceeds(alice.collection('posts').doc('pub1').set(samplePost({ visibility: 'PUBLIC' })));
  await assertSucceeds(alice.collection('posts').doc('priv1').set(samplePost({ visibility: 'PRIVATE' })));

  await assertSucceeds(bob.collection('posts').doc('pub1').get());
  await assertFails(bob.collection('posts').doc('priv1').get());
  await assertSucceeds(alice.collection('posts').doc('priv1').get());
});

test('restricted posts only allow publisher and allowlisted viewers', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const carol = testEnv.authenticatedContext('carol').firestore();

  await assertSucceeds(
    alice.collection('posts').doc('res1').set(samplePost({ visibility: 'RESTRICTED', allowedViewerIds: ['bob'] }))
  );
  await assertSucceeds(bob.collection('posts').doc('res1').get());
  await assertFails(carol.collection('posts').doc('res1').get());
});

test('comment authorReply cannot be spoofed by non-author', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(alice.collection('posts').doc('p1').set(samplePost()));

  await assertFails(
    bob.collection('posts').doc('p1').collection('comments').doc('c1').set({
      authorId: 'bob',
      authorName: 'Bob',
      text: 'Fake author tag',
      authorReply: true,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bob.collection('posts').doc('p1').collection('comments').doc('c2').set({
      authorId: 'bob',
      authorName: 'Bob',
      text: 'Love the light!',
      authorReply: false,
      createdAt: now,
    })
  );
});

test('viewer audit log can only be listed by the publisher', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(alice.collection('posts').doc('p1').set(samplePost()));

  await assertSucceeds(
    bob.collection('posts').doc('p1').collection('views').doc('bob').set({
      viewerId: 'bob',
      viewerName: 'Bob',
      viewedAt: now,
      viewCount: 1,
    })
  );
  await assertFails(bob.collection('posts').doc('p1').collection('views').get());
  await assertSucceeds(alice.collection('posts').doc('p1').collection('views').get());
});

test('viewers can increment likeCount by 1 only', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(alice.collection('posts').doc('p1').set(samplePost()));

  await assertSucceeds(bob.collection('posts').doc('p1').update({ likeCount: 1, updatedAt: now }));
  await assertFails(bob.collection('posts').doc('p1').update({ likeCount: 99, updatedAt: now }));
  await assertFails(bob.collection('posts').doc('p1').update({ title: 'Hacked', updatedAt: now }));
});
