# KnowMyAge Android App

Companion Android application for [KnowMyAge.com](https://www.knowmyage.com/) — featuring a live chronological age calculator, human life statistics, pet age models, appliance & vintage serial decoders, safety expiration checkers, and science & space tools.

## Build an APK from GitHub Actions

This repository includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds an installable `.apk` file directly on GitHub.

### 1. Instant Debug APK (No Setup Required)
1. Push this project to your GitHub repository.
2. Open the **Actions** tab in GitHub and select **Build Android APK**.
3. Click **Run workflow**, keep `build_type` as `debug`, and click **Run workflow** (or simply push to `main`).
4. Once finished, download `KnowMyAge-debug-apk` from the **Artifacts** section at the bottom of the workflow run (or enable **create_github_release** to attach `KnowMyAge-debug.apk` to a GitHub Release).

### 2. Signed Release APK (Optional)
To generate a Play Store / signed release APK from GitHub Actions:
1. Create a signing keystore with key alias `upload` and base64-encode it:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
2. In your GitHub repo, go to **Settings → Secrets and variables → Actions** and add:
   - `KEYSTORE_BASE64`: base64 contents of your `.jks` keystore
   - `STORE_PASSWORD`: your keystore password
   - `KEY_PASSWORD`: your `upload` key password
3. Run **Build Android APK** with `build_type = release` (or push a version tag such as `v1.0.0` to automatically create a GitHub Release with `KnowMyAge-release.apk`).
