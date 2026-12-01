# TradeVision AI

Production-ready native Android app (Kotlin 2.0 + Jetpack Compose, Material 3) that turns a trading-chart screenshot into a probabilistic trade setup. It combines multimodal Gemini vision with a **local 10,000-path Monte Carlo simulation** and stores every setup in Room for accuracy tracking.

> ⚠️ Educational/analytical tool only. It is not financial advice and never places trades.

---

## 1. What it does

| Feature | Implementation |
|---|---|
| Upload chart screenshot | Android Photo Picker / `GetContent()` → `ImageProcessor` (EXIF-aware downscale to 2400 px, JPEG) |
| Quick paste / share intent | Clipboard image URI + `ACTION_SEND` / `ACTION_SEND_MULTIPLE` filters in `AndroidManifest.xml`; app is `singleTask` and uses a conflated `Channel<Uri>` so nothing is lost when backgrounded |
| Camera capture | `TakePicture` contract + `FileProvider` (`@xml/file_paths.xml`) |
| Vision AI | Gemini `generateContent` with `inline_data` base64 image, `responseMimeType=application/json`, strict `responseSchema`, API key in `x-goog-api-key` header |
| AI prompt | Institutional price-action analyst: structure (HH/HL, LH/LL, BOS/CHoCH), candlesticks, S/R zones, liquidity sweeps, RSI/MACD/MA/VWAP if visible, historical base rates, drift + ATR estimation |
| High-tech loading | Three animated stages: *Extracting Candlestick Patterns* → *Identifying Support/Resistance & Trendlines* → *Running 10,000 Monte Carlo Simulations*, with scan-line overlay and progress bar |
| Probabilistic engine | Vision output is validated, then the app runs **10,000 geometric-random paths** with barrier hits (TP1/TP2/TP3 vs SL), conservative intra-bar tie-breaking, and reports win %, stop %, TP2/TP3 %, EV in R |
| Signal dashboard | Huge color-coded `STRONG BUY (UP)` / `STRONG SELL (DOWN)` / `NO TRADE / WAIT` badge, animated circular gauge, copyable Entry/SL/TP1/TP2/TP3, R:R, EV, 3–4 reasoning bullets, mandatory risk disclaimer |
| History | Room DB + private screenshot files, filters (All/Wins/Losses/Open), delete, mark Win/Loss, accuracy stats |
| Settings | API key (masked), model ID (Gemini 2.0 Flash default, 1.5 Pro / custom), temperature, advanced prompt toggle, connection test, delete-all |

---

## 1b. Install on your Android phone (3 ways)

**A. Fastest if you have a PC — Android Studio**
1. Install Android Studio (Ladybug+) and SDK 35, open the project folder, wait for Gradle sync.
2. Enable developer options on the phone (*Settings → About phone → tap Build number 7 times*) and USB debugging.
3. Connect by USB, trust the computer, choose the phone in the device dropdown and press ▶ **Run 'app'**. No APK install step is needed — Android Studio installs it for you.

**B. No PC — build in the cloud with GitHub Actions (free)**
1. Create a new public GitHub repository and upload/push this whole `TradeVisionAI` folder (`git init && git add . && git commit -m init && git remote add origin … && git push -u origin main`).
2. The included [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) runs automatically (or via *Actions → Run workflow*).
3. When the job finishes, open the run → **Artifacts** → download `tradevision-ai-debug-apk` (a ZIP) on your phone.
4. Unzip it, tap `app-debug.apk`, allow *Install unknown apps* for your file manager/browser, and install.

**C. Copy an APK from someone else**
Get `app-debug.apk`, tap it on the phone, allow unknown-source installation, and install. If an older version exists, uninstall it first. The package name is `com.tradevision.ai`.

After installing: open the app → **Settings** → paste your Gemini API key → **Save** → **Test Connection**, then upload or share a chart.

> Building directly inside Termux on the phone is not practical: Android SDK / build-tools binaries are compiled for x86‑64 Linux, while phones use ARM64. Use a PC, cloud CI, or someone else's machine.

## 2. Project structure

```
TradeVisionAI/
├── settings.gradle.kts
├── build.gradle.kts                 # AGP 8.6.1, Kotlin 2.0.20, KSP 2.0.20-1.0.25
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/wrapper/                  # Gradle 8.9 wrapper (jar included)
└── app/
    ├── build.gradle.kts             # Compose BOM 2024.10, Room 2.6.1, DataStore, OkHttp, kotlinx.serialization
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml  # INTERNET, LAUNCHER + SHARE intents, FileProvider
        │   ├── java/com/tradevision/ai/
        │   │   ├── TradeVisionApplication.kt
        │   │   ├── MainActivity.kt               # share-intent entry point
        │   │   ├── core/
        │   │   │   ├── AppContainer.kt           # manual DI
        │   │   │   ├── AppError.kt, Result.kt
        │   │   │   └── Constants.kt              # models, 10,000 paths, stages
        │   │   ├── analysis/
        │   │   │   ├── PromptBuilder.kt          # institutional analyst prompt
        │   │   │   └── MonteCarloSimulator.kt    # 10,000-path engine
        │   │   ├── image/
        │   │   │   ├── ImageProcessor.kt         # EXIF/downscale/base64
        │   │   │   └── ImageStore.kt             # app-private files + camera URI
        │   │   ├── data/
        │   │   │   ├── model/                    # TradeAnalysis, Signal, SimulationResult
        │   │   │   ├── local/                    # Room DB, DAO, Entity, Converters
        │   │   │   ├── preferences/              # DataStore settings
        │   │   │   ├── remote/                   # Gemini DTOs, request factory, parser, mapper
        │   │   │   └── repository/               # Analysis / Settings / Trade repositories
        │   │   ├── ui/
        │   │   │   ├── theme/, components/       # dark palette, gauge, cards, badges
        │   │   │   ├── navigation/               # routes + graph
        │   │   │   ├── home/, analysis/, result/, history/, settings/
        │   │   │   ├── viewmodel/                # 5 ViewModels
        │   │   │   └── TradeVisionApp.kt         # Scaffold + bottom nav
        │   │   └── util/                         # prices, dates, clipboard
        │   └── res/                              # manifest theme, adaptive icon, strings
        └── test/java/.../MonteCarloSimulatorTest.kt
```

**Architecture:** MVVM + unidirectional state flows (`StateFlow`/`SharedFlow`), repositories over Room/DataStore/OkHttp, no reflection-based DI. Every async boundary maps failures to a typed `AppError`; the UI never displays raw exceptions.

---

## 3. Build instructions (Android Studio)

### Prerequisites
- Android Studio **Ladybug (2024.2)** or newer with **Android SDK 35** installed (SDK Manager → SDK Platforms → Android 15/API 35).
- JDK 17 (Android Studio bundles one; set `Gradle JDK = 17` in *Settings → Build Tools → Gradle* if needed).
- Internet access for first Gradle sync (AGP, Compose, Room, OkHttp).

### Steps
1. **Open** Android Studio → *File → Open…* → select the `TradeVisionAI` folder (the one containing `settings.gradle.kts`).
2. Confirm **Trust Project** if prompted. Wait for the initial Gradle sync to finish. The Gradle 8.9 wrapper jar is already included, so no extra setup is needed.
3. **Run on device/emulator**: pick a device (API 26+) and press ▶ *Run 'app'*. Debug build is unsigned and installs directly.
4. **Build an APK**:
   - Debug: *Build → Build Bundle(s)/APK(s) → Build APK(s)* → output: `app/build/outputs/apk/debug/app-debug.apk`.
   - Release signed: *Build → Generate Signed Bundle / APK… → APK* → create/select a keystore → finish. Output: `app/build/outputs/apk/release/app-release.apk`.
   - Command line (with JDK 17 + `ANDROID_HOME` set):
     ```bash
     ./gradlew assembleDebug      # or: ./gradlew assembleRelease
     ```

---

## 4. Adding your Gemini API key

1. Go to **Google AI Studio → Get API key** (<https://aistudio.google.com/app/apikey>) and sign in with a Google account.
2. Create/select a Google Cloud project and generate a key. Make sure the **Gemini API / Generative Language API** is enabled for that project (AI Studio usually does this automatically). Free-tier quotas apply; billing may be required for higher `gemini-1.5-pro` usage.
3. In the app, open **Settings** (gear on Home or bottom tab).
4. Paste the key into **Gemini API key**, tap **Save**, then **Test Connection**. A green *Connected to gemini-2.0-flash* chip means you are ready.
5. Optional: change **Model ID** to `gemini-1.5-pro` (deeper reasoning, slower) or any current Gemini model ID. Lower **Creativity** for more deterministic readings.
6. **Remove key** clears it from the device at any time.

The key is stored in `DataStore Preferences` on-device and is only sent as an HTTP header to `generativelanguage.googleapis.com`. For a public production release, move it to encrypted storage (Android Keystore / encrypted DataStore) or a backend proxy — plain DataStore is convenient for personal use but not hardened against physical device compromise.

---

## 5. Analysing a chart

- **Upload**: Home → *Upload Chart Screenshot* → pick an image. Wide/zoomed-out screenshots work best; the visible Y-axis labels must be legible because all levels are read from them.
- **Share**: in TradingView/Binance/your broker app tap *Share* → *TradeVision AI*. The app opens and starts analysing immediately.
- **Quick Paste**: copy/copy-image a screenshot, then Home → *Quick Paste / Share Intent*.
- **Camera**: *Take Photo With Camera* captures the screen of another device/chart if needed.

The pipeline shows the three stages, then opens the signal dashboard. Levels are copyable with the icon on each row; the top-right copy action copies the whole signal as text. After price plays out, open the setup from **History** and tap **Mark Win** / **Mark Loss** to build your accuracy stat.

---

## 6. How the probability is calculated

1. The model returns a validated `TradeAnalysis`: entry, stop, TP1–TP3, per-bar ATR as a % of price (`estimatedVolatilityPct`), expected bars to TP1 (`expectedBars`), conviction (0–100), and a directional label.
2. If the price axis or level geometry is unreadable, the mapper forces `NO_TRADE` — the app never fabricates levels.
3. `MonteCarloSimulator` runs `10_000` paths: each bar adds `drift = direction × conviction × ATR × 0.30` plus a Gaussian shock of size `ATR`. Downside barriers are checked *before* upside barriers inside a bar, so a jump crossing both is counted as a stop (conservative).
4. Reported metrics: `winProbability` = paths touching TP1 before stop, plus TP2/TP3 hit rates, stop-out rate, no-touch rate, and expected value in R. The gauge animates to this locally computed number — it is not a number invented by the language model.

---

## 7. Troubleshooting

| Symptom | Fix |
|---|---|
| *API key required* | Settings → paste key → Save → Test Connection. |
| `401 / 403` | Wrong key, or Gemini API not enabled for the Cloud project. Regenerate the key in AI Studio. |
| `400` | Usually an unsupported model ID or malformed request — check the **Model ID** field. |
| `429` | Free-tier quota exhausted. Wait, or switch to `gemini-2.0-flash-lite`. |
| Model deprecated | Enter a current model ID in Settings → *Model ID*; the prompt/schema are model-agnostic. |
| *Response was not JSON* / empty response | Retry; if persistent, raise temperature slightly or switch models. |
| Signal is `NO TRADE / WAIT` | Intended behaviour when the chart lacks readable levels or confluence. Nothing was fabricated. |
| Share target not listed | Reinstall the app; the `ACTION_SEND` filter is declared in the manifest. |
| Clipboard button says no image | Android clipboard may hold only text; use Share or Upload instead. |

---

## 8. Notes on data & risk

- Screenshots are saved in app-private storage (`filesDir/images`); metadata in `tradevision.db`. Both are removed on uninstall or via *Delete All Trade History*.
- The only network call is the Gemini `generateContent` request for the image you submit. No analytics/telemetry is included.
- All predictions are probabilistic estimates from pattern statistics and a random simulation. They are not guarantees. Position sizing, stop discipline and verification against your own analysis remain your responsibility.
