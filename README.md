# Virtual Ananta — Personal AI Digital Twin

Virtual Ananta is an autonomous digital clone and smart communication interceptor designed for Ananta. It operates with a strict Financial & Privacy Shield, low-confidence pause workflows, proactive learning, and Kathmandu Roman Nepali / English code-switching.

---

## 📱 How to Get the APK on Your Android Phone

You have **3 easy ways** to get and install the APK on your phone:

---

### Option 1: Automatic Build on GitHub (Recommended for GitHub Users) 🚀

This repository includes a ready-to-use GitHub Actions workflow (`.github/workflows/build-apk.yml`).

1. **Push your code to GitHub** (or push from Google AI Studio).
2. Go to your GitHub repository in your web browser.
3. Click on the **Actions** tab at the top.
4. Click on **"Build Android APK"** in the left sidebar.
5. Click **"Run workflow"** (or it will automatically run on every push).
6. Once the workflow finishes (green checkmark, ~2 minutes):
   - Click on the completed run.
   - Scroll down to the **Artifacts** section.
   - Click **`VirtualAnanta-Debug-APK`** to download the ZIP file containing the `.apk`.
7. Unzip the file to get `app-debug.apk`!

---

### Option 2: Direct Download from AI Studio ⚡

1. In the AI Studio interface, open the **Settings** or **Export** menu in the top right.
2. Select **Generate APK** or **Export Project**.
3. Download the generated APK directly to your computer or phone.

---

### Option 3: Build Locally with Android Studio / Terminal 💻

1. **Clone the repository**:
   ```bash
   git clone <your-repo-url>
   cd <repo-folder>
   ```
2. **Ensure environment and keystore**:
   ```bash
   cp .env.example .env
   base64 -d debug.keystore.base64 > debug.keystore
   ```
3. **Build the APK**:
   ```bash
   gradle assembleDebug
   ```
4. The generated APK will be located at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 📲 How to Install the APK on Your Phone

1. **Transfer the APK to your phone**:
   - Send `app-debug.apk` via Google Drive, Telegram/WhatsApp (to yourself), or connect your phone via USB cable and copy it to the `Downloads` folder.
   - Or open GitHub directly on your phone's browser and download the artifact directly.
2. **Install**:
   - Open your phone's **Files / File Manager** app and tap on `app-debug.apk`.
   - If prompted: **"For your security, your phone is not allowed to install unknown apps from this source"**, tap **Settings** and toggle **"Allow from this source"**.
   - Tap **Install**.
3. **Open App**: Tap **Open** and start using Virtual Ananta!
