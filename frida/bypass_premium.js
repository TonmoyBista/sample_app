/**
 * Demo hook: force PremiumChecker.isPremiumUser() to always return true,
 * regardless of what the backend says.
 *
 * IMPORTANT: this file must be compiled with `frida-compile` before use -
 * modern Frida (16+) no longer injects a bare global `Java`, so it has to
 * be imported from the `frida-java-bridge` package and bundled in. Loading
 * this .ts/.js file directly with `frida -l` will fail with
 * "ReferenceError: 'Java' is not defined". See frida/README.md.
 */

import Java from 'frida-java-bridge';

Java.perform(function () {
    var PremiumChecker = Java.use('com.demo.securedemo.net.PremiumChecker');

    PremiumChecker.isPremiumUser.implementation = function () {
        console.log('[hook] isPremiumUser() called - forcing true');
        return true;
    };

    console.log('[hook] PremiumChecker.isPremiumUser() is now hooked');
});
