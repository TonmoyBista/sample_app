/**
 * Demo hook: log the username/password passed into ApiClient.login(),
 * then let the real call proceed and log the token it returns.
 *
 * Needs the Java bridge available as a global (install frida-java-bridge
 * with global_alias "Java" first - see frida/README section in the main
 * project README).
 */

Java.perform(function () {
    var ApiClient = Java.use('com.demo.securedemo.net.ApiClient');

    ApiClient.login.implementation = function (username, password) {
        console.log('[hook] login() called');
        console.log('[hook]   username: ' + username);
        console.log('[hook]   password: ' + password);

        var token = this.login(username, password);

        console.log('[hook]   token: ' + token);
        return token;
    };

    console.log('[hook] ApiClient.login() is now hooked');
});
