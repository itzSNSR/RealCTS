# v1.4 manual test build

Built in an existing GitHub Codespace over SSH using JDK 17, Gradle wrapper 8.14.2 and compile SDK 36. The build produced release-type, non-debuggable APKs. Both test artifacts were then signed locally with the existing v1.3 debug certificate. They are candidates for an in-place test update, not production-signed releases.

| Check | Standard | Advanced |
|---|---|---|
| Assemble release | Passed | Passed |
| JVM unit tests | 21 passed | 21 passed |
| Android lint | 0 errors, 5 warnings | 0 errors, 8 warnings |
| Signed APK SHA-256 | `390dc55233534058f06e2cd2c54a1a497c16210f8ece37db72eabeedcdd33582` | `daa1c5c023a776de2e36278b5b2d2ab1cd2058359281cd3e4cff29a3822db8b5` |

The suites cover trigger selection, supported Google voice configurations, duplicate requests, restoration ownership, consent-dependent event filtering and exact package/class matching. Android service disconnection and bank behavior require manual tests. Lint highlights private platform APIs, framework resource lookup, API-specific XML/backup attributes and the wrapper version. Advanced also has warnings for module/reflection access and a synchronous journal write.

Verified both APKs with Android build tools. Package is `com.realcts.app`, version code 5, version name 1.4. Both verify with APK Signature Scheme v3, certificate SHA-256 `3aaf2b8094cf222cabdd68060b7cc5d5abdf1786b79fdac8c644b880cde104ed`. Inspected compiled accessibility XML and packaged permissions. Standard requests only VIBRATE and the AndroidX package-signature receiver permission. See the [security audit](SECURITY-AUDIT.md) and [manual test plan](TESTING-v1.4.md).
