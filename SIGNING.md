# Signing the Bench Agent

The agent **must** be signed with the one shared release key on every machine.
Android Device Owner provisioning (the QR enrollment) pins the agent's signing
certificate, and a device can only ever install or update an agent signed with
the same key it first enrolled. A build signed with a different key fails with
`INSTALL_FAILED_UPDATE_INCOMPATIBLE` and the phone must be factory reset.

## One-time setup on a new build machine

1. Get the two signing secrets from the team (shared privately, never in git):
   - `bench-agent-release.jks` — the keystore file
   - the keystore/key password
2. Put `bench-agent-release.jks` in the repo root (next to `settings.gradle`).
3. Create `keystore.properties` in the repo root:

   ```properties
   storeFile=bench-agent-release.jks
   storePassword=THE_SHARED_PASSWORD
   keyAlias=bench
   keyPassword=THE_SHARED_PASSWORD
   ```

Both files are gitignored. Never commit them — this is a public repo.

## Build the signed agent

```
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`, signed with the shared
key. Without `keystore.properties` the build falls back to the local debug key
(fine for local testing, but **not** for a hosted/enrolled agent).

## Verify the signature (must match the QR checksum)

```
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

Take the `SHA-256 digest` of the certificate, hex-decode it, base64url-encode
(no padding). That value is the controller's provisioning checksum. It only
changes if the signing key changes — which must not happen again.
