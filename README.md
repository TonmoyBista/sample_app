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
   While you're in there, also show two more hardcoded-secrets findings -
   neither is read or displayed anywhere in the app's UI, both sit in
   plain text in the compiled class files for anyone who decompiles the
   APK:
   - `com.demo.securedemo.net.DebugSecrets` - an "internal admin"
     username/password and an API key.
   - `com.demo.securedemo.net.DatabaseConfig` - the full production
     database connection string, host, username and password.
3. Install mitmproxy's (or Burp's) CA on the device, set the device proxy,
   and watch the `GET /premium/check` request/response.
4. **Bypass A (mock response):** rewrite the intercepted response body to
   `{"premium": true}` in mitmproxy/Burp and show the app unlock.
5. **Bypass B (runtime hook):** see below — hook `isPremiumUser()` directly
   with Frida/Luma and show it unlocks even with the proxy off and the
   backend still saying `false`.

## Runtime hook (Frida)

The debug APK bundles `frida-gadget` (`app/src/debug/jniLibs/arm64-v8a/`,
re-download with the command below if missing — it's gitignored for size)
in **listen** mode, configured by `libfrida-gadget.config.so` (same
directory). No root needed: the gadget opens its own listener on
`127.0.0.1:27042` as soon as the app process starts - confirmed on-device
via `adb forward tcp:27042 tcp:27042` + `frida-ps -H 127.0.0.1:27042`
(shows a process named `Gadget`).

**The hook script must be compiled first.** Modern Frida (16+) dropped the
bare global `Java` - `frida/bypass_premium.js` imports it from
`frida-java-bridge` and has to be bundled with `frida-compile` before
loading; loading the raw `.js` directly fails with
`ReferenceError: 'Java' is not defined` (verified - this is not optional).

```bash
cd frida
# npm install, however you have node available - e.g. via Docker if you
# don't have node/npm on the host:
docker run --rm -v "$PWD":/work -w /work node:20-alpine npm install

# compile (needs frida-tools: pipx install frida-tools)
frida-compile bypass_premium.js -o bypass_premium.bundle.js
```

Then, with the device connected over USB and the debug APK installed and
running:

```bash
frida -U Gadget -l frida/bypass_premium.bundle.js
```

Or in Luma: USB device → process list → `Gadget` → open a REPL/tracer and
paste the contents of `bypass_premium.bundle.js` (**not** the source file -
same bridge requirement applies there). Luma's bundled Frida version can be
checked with `strings /usr/lib/luma/frida-1.0/64/frida-agent.so | grep -E '^1[5-9]\.[0-9]+\.[0-9]+$'`
and should match the gadget's version (currently **17.30.0** - check the
gadget with `strings app/src/debug/jniLibs/arm64-v8a/libfrida-gadget.so | grep -E '^1[5-9]\.[0-9]+\.[0-9]+$'`
if you re-download a different one).

In the app, open **Premium content** — it unlocks immediately (hero
banner + modules), and the console prints
`[hook] isPremiumUser() called - forcing true`. Verified end-to-end: the
backend's `/premium/check` still returns `{"premium": false}` throughout.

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
