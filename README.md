# Mobile Automation Framework

Appium + Java + TestNG + Maven + ExtentReports framework automating the
Dominos Android app order-placement flow:

**Launch → Login → Search product → Add to cart → Checkout → Validate successful order**

---

## 1.Goal (from the assignment) | How it's addressed |
|---|---|
| Framework design | Screen Object Model (`screens/`) + centralised driver/config/reporting (`driver/`, `config/`, `reporting/`) |
| Maintainability | One `BaseScreen` holds all reusable actions (click, sendKeys, wait, swipe) so a UI change only needs a locator update, not a rewrite |
| Readability | Test class reads like the user journey itself — 6 named steps, no low-level Appium calls inside the test |
| Reusability | Screens return the *next* screen from each action (`goToLogin()` returns `LoginScreen`), so flows chain naturally and screens are composable across future tests |
| Reporting | ExtentReports (Spark HTML report), one entry per journey step, auto screenshot on failure |
| Coding standards | Page Factory + `@AndroidFindBy`-style locators, thread-local driver (parallel-safe), config externalised, secrets never hardcoded |

This mirrors the same "root per platform, shared base utils" architecture used
in the Part 1 strategy document — this project *is* the `app/` root from
that design.

---

## 2. Project structure

```
dominos-mobile-automation/
├── pom.xml
├── testng.xml
├── apps/                         → place dominos.apk here
├── src/main/java/com/qa/mobile/
│   ├── config/                   → ConfigManager (env/device/app settings)
│   ├── driver/                   → AppiumDriverManager (thread-local session)
│   ├── screens/                  → Screen Object Model (one class per screen)
│   ├── reporting/                → ExtentManager (report singleton)
│   ├── listeners/                → TestListener, RetryAnalyzer, RetryTransformer
│   └── utils/                    → ScreenshotUtils
├── src/main/resources/
│   ├── config.properties         → default runtime config
│   └── log4j2.xml
└── src/test/java/com/qa/mobile/tests/
    └── OrderPlacementTest.java   → the end-to-end scenario
```

---

## 3. Prerequisites (run once on your machine)

1. **Java 11+** and **Maven 3.8+** installed.
2. **Node.js**, then Appium server:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   appium   # starts server on http://127.0.0.1:4723
   ```
3. **Android SDK + emulator** (via Android Studio), or a real device with
   USB debugging enabled. Confirm it's visible:
   ```bash
   adb devices what ever the emulator you have to put in "deviceName" in config.properties 
   ```
4. The **Dominos APK** — place it at `apps/dominos.apk`.

---

## 4. One-time setup: capturing real locators

Every locator in `screens/*.java` is currently a placeholder marked:
```java
// TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
```
This is intentional — the actual `resourceId`/`accessibilityId` values can only
be captured by inspecting the *running* app, which needs a real device/emulator.
To fill them in:

1. Install the APK on your emulator/device: `adb install apps/dominos.apk`
2. Open **Appium Inspector**, connect using the same capabilities as
   `config.properties`, and start a session.
3. For each screen in the flow, click the element and copy its
   `resource-id` (preferred) or `accessibility id` / `content-desc`.
4. Paste each value into the matching `By` field in the corresponding
   `*Screen.java` file. No other code changes are needed — the rest of the
   framework (waits, actions, reporting) works unchanged once locators are real.

This is a one-time, ~30–45 minute task the first time you wire up the framework
against a new app.

---

## 5. Execution steps

appium-doctor output should be like this 
appium-doctor
info AppiumDoctor Appium Doctor v.1.16.0
info AppiumDoctor ### Diagnostic for necessary dependencies starting ###
info AppiumDoctor  ✔ The Node.js binary was found at: /opt/homebrew/bin/node
info AppiumDoctor  ✔ Node version is 22.23.1
info AppiumDoctor  ✔ Xcode is installed at: /Applications/Xcode.app/Contents/Developer
info AppiumDoctor  ✔ Xcode Command Line Tools are installed in: /Applications/Xcode.app/Contents/Developer
info AppiumDoctor  ✔ DevToolsSecurity is enabled.
info AppiumDoctor  ✔ The Authorization DB is set up properly.
info AppiumDoctor  ✔ Carthage was found at: /opt/homebrew/bin/carthage. Installed version is: 0.39.1
info AppiumDoctor  ✔ HOME is set to: /Users/ayush.kulshrestha
info AppiumDoctor  ✔ ANDROID_HOME is set to: /Users/ayush.kulshrestha/Library/Android/sdk
info AppiumDoctor  ✔ JAVA_HOME is set to: /Library/Java/JavaVirtualMachines/jdk-17.0.4.jdk/Contents/Home
info AppiumDoctor    Checking adb, android, emulator
info AppiumDoctor      'adb' is in /Users/ayush.kulshrestha/Library/Android/sdk/platform-tools/adb
info AppiumDoctor      'android' is in /Users/ayush.kulshrestha/Library/Android/sdk/tools/android
info AppiumDoctor      'emulator' is in /Users/ayush.kulshrestha/Library/Android/sdk/emulator/emulator
info AppiumDoctor  ✔ adb, android, emulator exist: /Users/ayush.kulshrestha/Library/Android/sdk
info AppiumDoctor  ✔ 'bin' subfolder exists under '/Library/Java/JavaVirtualMachines/jdk-17.0.4.jdk/Contents/Home'
```bash
# from the project root
mvn clean test
```

Override any setting from the command line without touching code:
```bash
mvn clean test \
  -DdeviceName="Pixel_6_API_34" \
  -DappPath="apps/dominos.apk" \
  -DappiumServerUrl="http://127.0.0.1:4723/"
```

To run against a specific TestNG suite file explicitly:
```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

---

## 6. Reports & logs

| Artifact | Location |
|---|---|
| ExtentReports HTML | `test-output/ExtentReport/DominosOrderReport.html` |
| Screenshots (on failure only) | `test-output/screenshots/` |
| Execution log | `test-output/logs/execution.log` |

A **reference/sample report** (`sample-report/DominosOrderReport_SAMPLE.html`)
is included so the expected report layout can be reviewed before the first
real run. It's a static mockup of the Extent Spark report this framework
produces (same step names, same PASS/FAIL structure, same system-info panel)
— it was hand-built to match what `ExtentManager` will generate, not produced
by an actual test execution, since that requires a real device/emulator.
Running `mvn clean test` will produce the real, live report at the path in
the table above.

---

## 7. Design notes / assumptions

- **Payment**: the flow uses **Cash on Delivery** as the checkout payment
  mode — sandbox-safe, no real payment details are entered anywhere in the
  automation.
- **Test data**: login credentials and search keyword are externalised in
  `config.properties`, not hardcoded in the test — swap in valid test-account
  credentials before running.
- **One end-to-end test vs. six separate tests**: the six steps are kept as
  one `@Test` method because each step depends on state from the previous one
  (you can't check out without a cart, can't add to cart without a search
  result). Each step is still individually asserted and individually logged
  to the report, so a failure is immediately traceable to the exact step —
  giving the readability of six steps without the cost of re-running setup
  six times.
- **Retry on failure**: every test automatically gets one `RetryAnalyzer`
  (applied via `RetryTransformer` — no per-test annotation needed). The
  retry count is a QA-controlled parameter, not hardcoded:
  - Default: `retryCount=1` in `config.properties`
  - Override per run: `mvn clean test -DretryCount=2`
  - `retryCount=0` disables retries entirely
  Every attempt (pass or fail) is logged into the Extent report under the
  same test node, so a test that only passes on retry is visible with its
  full attempt history — not silently marked green — matching the flaky-test
  strategy from Part 1.


---

## 8. What's out of scope for this submission

Per the assignment brief ("the focus is not on the number of test cases"),
this submission intentionally has **one well-built end-to-end scenario**
rather than many shallow ones. Negative-path tests (invalid login, empty
search results, out-of-stock product, payment failure) would be the natural
next `@Test` methods added to `OrderPlacementTest`, reusing the exact same
screen objects.
