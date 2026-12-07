# Student Portal — Android Version

This repository lets you run **Student Portal System** on your Android phone in **three ways**:

---

## 1. GitHub Pages Link (`docs/`) — Live URL for Any Phone
Once pushed to GitHub, you can host the mobile PWA directly at `https://<your-username>.github.io/<repo-name>/`:
1. Push this folder to a GitHub repository (`main` branch).
2. In your GitHub repo, open **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select **`main`** and **`/docs`**, and click **Save**.
4. Open the generated `https://<your-username>.github.io/<repo-name>/` URL in **Chrome on your Android phone**, then tap **Install app / Add to Home screen**.
   - On GitHub Pages, data is saved directly on your phone (`localStorage`) and works offline.

---

## 2. Automatic `.apk` Download via GitHub Actions (`.github/workflows/build-apk.yml`)
Every push to `main` or `master` automatically builds a native Android `.apk` in the cloud—no Android Studio required on your PC:
1. Push this repository to GitHub.
2. Open the **Actions** tab in your GitHub repo and wait for **Build Android APK** to finish.
3. Under **Artifacts**, download **`student-portal-debug-apk`** (unzip to get `app-debug.apk`).
4. Transfer or download it on your Android phone and tap to install.

*(You can also open `android-studio-project/` locally in Android Studio to build or debug via USB.)*

---

## 3. Local PC Wi-Fi Server (`mobile-pwa/`)
If you want shared persistence across devices on your home Wi-Fi:
1. Double-click `mobile-pwa/start-phone-portal.bat` (or run `node server.js` inside `mobile-pwa/`).
2. Open the printed Phone URL (e.g. `http://192.168.x.x:8080`) in Chrome on your phone.
3. Changes persist in `mobile-pwa/data.json`.

---

## Demo Accounts
| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Teacher | `teacher1` | `pass123` |
| Teacher | `teacher2` | `pass123` |
| Student | `student1` | `pass123` |
| Student | `student2` | `pass123` |
| Student | `student3` | `pass123` |
