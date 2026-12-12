const { initializeApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');

const projectId = 'demo-wandertrack-ci';

async function main() {
  if (process.env.FIREBASE_AUTH_EMULATOR_HOST !== '127.0.0.1:9099') {
    throw new Error('Refusing to seed a Firebase account outside the local Auth Emulator.');
  }

  initializeApp({ projectId });
  const user = await getAuth().createUser({
    email: 'ci-map@example.test',
    password: 'WanderTrack-ci-only-123!',
    emailVerified: true,
  });

  console.log(`Created verified Firebase Emulator account (${user.uid}).`);
}

main().catch((error) => {
  console.error(`Firebase Emulator seed failed: ${error.message}`);
  process.exitCode = 1;
});
