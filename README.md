# SecureDemo

A sample Android app + backend built for a reverse-engineering / interception
demo: decompile the APK, intercept its HTTPS traffic, and show two ways to
bypass a client-side `isPremiumUser()` check (mocked server response, and a
runtime hook).

## Structure

- `app/` — Android app (Java). Package: `com.demo.securedemo`.
- `backend/` — Node/Express API the app talks to.

## App flow

1. **Login** (`LoginActivity`) — signs in against the backend, stores a JWT.
   - Hidden shortcut: tap the shield logo **5 times** within 2 seconds to
     open **Server settings**, where you can change the base URL if the
     ngrok tunnel URL changes. Stored in `SharedPreferences`, read fresh on
     every API call — no rebuild needed.
2. **Profile** (`ProfileActivity`) — calls `GET /me`, shows user details.
3. **Premium** (`PremiumActivity`) — calls `PremiumChecker.isPremiumUser()`,
   which calls `GET /premium/check`, and renders a locked or unlocked state.
   `isPremiumUser()` is a plain synchronous method that returns `boolean` -
   no callback interface - so it's a one-line target for a Frida hook.

Debug builds also bundle the Frida gadget (`frida-gadget`, loaded in
`SecureDemoApp.onCreate()` - see `app/src/debug/jniLibs/`), so the app can be
hooked over USB without rooting the device. See **Runtime hook (Frida)**
below.

## Backend

```bash
cd backend
npm install
npm start
```

Demo logins:
- Normal (free) account: username `demo`, password `demo1234`
- Premium account: username `premium`, password `premium1234`

Endpoints:
- `POST /login` → `{ token }`
- `GET /me` (Bearer token) → profile
- `GET /premium/check` (Bearer token) → `{ premium: boolean }`
- `POST /admin/toggle-premium` (Bearer token) — flips the demo user's
  premium flag live, handy for the demo without needing a proxy.

Expose it for the phone/emulator to reach:

```bash
ngrok http 3000
```

Then open the app's hidden **Server settings** screen and paste the
`https://xxxx.ngrok-free.app` URL ngrok gives you.

Emulator-only shortcut: the app defaults to `http://10.0.2.2:3000`, which
reaches a backend running on your host machine from the Android emulator
without ngrok at all.

## Building the app

Open the `sample_app` folder in Android Studio and let it sync - it will
generate the Gradle wrapper automatically. Or, if you have Gradle installed:

```bash
gradle wrapper --gradle-version 8.4
./gradlew assembleDebug
```

The debug build's `AndroidManifest.xml` points at
`network_security_config_debug.xml`, which trusts user-added CA
certificates (`src="user"`) so you can intercept its traffic with
mitmproxy or Burp by installing their CA on the device/emulator. The
release config (`network_security_config.xml`) only trusts system CAs.

## Demo script (reverse engineering + bypass)

1. Install the debug APK, log in, show the premium screen is locked.
2. `jadx -d out app-debug.apk` and find `com.demo.securedemo.net.PremiumChecker.isPremiumUser()`.
3. Install mitmproxy's (or Burp's) CA on the device, set the device proxy,
   and watch the `GET /premium/check` request/response.
4. **Bypass A (mock response):** rewrite the intercepted response body to
   `{"premium": true}` in mitmproxy/Burp and show the app unlock.
5. **Bypass B (runtime hook):** see below — hook `isPremiumUser()` directly
   with Frida/Luma and show it unlocks even with the proxy off and the
   backend still saying `false`.

## Runtime hook (Frida)

The debug APK bundles `frida-gadget` (`app/src/debug/jniLibs/arm64-v8a/`,
re-download with the command below if missing — it's gitignored for size).
No root needed: the gadget starts its own listener as soon as the app
process starts.

1. Install [Luma](https://luma.frida.re/) (the official Frida GUI) or the
   `frida-tools` CLI (`pipx install frida-tools`), matching the gadget's
   Frida version (currently **17.30.0** - check with
   `strings app/src/debug/jniLibs/arm64-v8a/libfrida-gadget.so | grep -E '^1[5-9]\.[0-9]+\.[0-9]+$'`
   if you re-download a different one).
2. Connect the device over USB, install and launch the debug APK.
3. Attach to the **Gadget** process:
   ```bash
   frida -U Gadget -l frida/bypass_premium.js
   ```
   Or in Luma: USB device → process list → `Gadget` → open a REPL/tracer
   and paste the contents of `frida/bypass_premium.js`.
4. In the app, open **Premium content** — it unlocks immediately, and the
   console prints `[hook] isPremiumUser() called - forcing true`.

To re-download the gadget for a different arch/version:
```bash
curl -L -o gadget.so.xz \
  https://github.com/frida/frida/releases/download/<version>/frida-gadget-<version>-android-<arch>.so.xz
unxz gadget.so.xz
mv gadget.so app/src/debug/jniLibs/<arch>/libfrida-gadget.so
```
(`<arch>` is `arm64-v8a`, `armeabi-v7a`, `x86`, or `x86_64` to match the
device; the gadget filename uses `arm64`/`arm`/`x86`/`x86_64`.)

## Notes

- This is demo/training code only: the "auth" is a single hardcoded user,
  the JWT secret is a placeholder, and there's no real purchase flow behind
  "Upgrade now". Don't reuse this backend or app as-is for anything real.
