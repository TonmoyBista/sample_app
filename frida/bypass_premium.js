/**
 * Demo hook: force PremiumChecker.isPremiumUser() to always return true,
 * regardless of what the backend says.
 *
 * Use with the bundled Frida gadget (debug builds only - see
 * SecureDemoApp.java and app/src/debug/jniLibs/arm64-v8a/libfrida-gadget.so):
 *
 *   1. Install and launch the debug APK on the device (USB connected).
 *   2. Attach with the `frida` CLI:
 *        frida -U Gadget -l frida/bypass_premium.js
 *      or paste this file's contents into Luma's REPL/tracer after
 *      attaching to the "Gadget" process over USB.
 *   3. In the app, tap "View premium content" - it now unlocks even
 *      though the backend's /premium/check still returns false.
 */

Java.perform(function () {
    var PremiumChecker = Java.use('com.demo.securedemo.net.PremiumChecker');

    PremiumChecker.isPremiumUser.implementation = function () {
        console.log('[hook] isPremiumUser() called - forcing true');
        return true;
    };

    console.log('[hook] PremiumChecker.isPremiumUser() is now hooked');
});
