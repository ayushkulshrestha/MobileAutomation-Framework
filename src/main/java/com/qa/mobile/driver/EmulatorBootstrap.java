package com.qa.mobile.driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Ensures an Android emulator is online and responsive before Appium starts.
 * IntelliJ often does not put platform-tools on PATH, so we always call the
 * absolute SDK binaries. We also avoid Appium's {@code avd} auto-launch, which
 * races with {@code -delay-adb} emulators and times out at 10s.
 */
final class EmulatorBootstrap {

    private static final Logger LOGGER = LogManager.getLogger(EmulatorBootstrap.class);
    private static final long READY_TIMEOUT_MS = 180_000L;

    private EmulatorBootstrap() {
    }

    static String sdkRoot() {
        String fromEnv = firstNonBlank(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT"));
        if (fromEnv != null) {
            return fromEnv;
        }
        return System.getProperty("user.home") + "/Library/Android/sdk";
    }

    static String adbPath() {
        return sdkRoot() + "/platform-tools/adb";
    }

    static String emulatorPath() {
        return sdkRoot() + "/emulator/emulator";
    }

    /**
     * @return udid of a ready device (e.g. emulator-5554)
     */
    static String ensureReady(String avdName) {
        String udid = findOnlineUdid();
        if (udid != null && isShellResponsive(udid)) {
            LOGGER.info("Emulator already ready: {}", udid);
            return udid;
        }

        if (udid != null) {
            LOGGER.warn("Device {} listed but shell not responding — restarting adb", udid);
            run(adbPath(), "kill-server");
            run(adbPath(), "start-server");
            sleep(2000);
            udid = findOnlineUdid();
            if (udid != null && isShellResponsive(udid)) {
                return udid;
            }
        }

        if (avdName == null || avdName.isBlank()) {
            throw new IllegalStateException(
                    "No Android device online and no AVD configured. Start an emulator or set avd= in config.");
        }

        LOGGER.info("Starting AVD '{}' ...", avdName);
        startAvd(avdName);
        return waitUntilReady();
    }

    private static void startAvd(String avdName) {
        File emulator = new File(emulatorPath());
        if (!emulator.exists()) {
            throw new IllegalStateException("Emulator binary not found at " + emulator.getAbsolutePath());
        }
        try {
            new ProcessBuilder(
                    emulator.getAbsolutePath(),
                    "-avd", avdName,
                    "-netdelay", "none",
                    "-netspeed", "full")
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
        } catch (Exception e) {
            throw new RuntimeException("Failed to start AVD '" + avdName + "'", e);
        }
    }

    private static String waitUntilReady() {
        long deadline = System.currentTimeMillis() + READY_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            String udid = findOnlineUdid();
            if (udid != null && isBootCompleted(udid) && isShellResponsive(udid)) {
                LOGGER.info("Emulator ready: {}", udid);
                return udid;
            }
            sleep(2000);
        }
        throw new IllegalStateException(
                "Timed out waiting for emulator to become ready after " + READY_TIMEOUT_MS + "ms. "
                        + "adb devices:\n" + runAndCapture(adbPath(), "devices", "-l"));
    }

    private static String findOnlineUdid() {
        String output = runAndCapture(adbPath(), "devices");
        for (String line : output.split("\n")) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("List of devices")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length >= 2 && "device".equals(parts[1])) {
                return parts[0];
            }
        }
        return null;
    }

    private static boolean isBootCompleted(String udid) {
        String value = runAndCapture(adbPath(), "-s", udid, "shell", "getprop", "sys.boot_completed").trim();
        return "1".equals(value);
    }

    private static boolean isShellResponsive(String udid) {
        String value = runAndCapture(adbPath(), "-s", udid, "shell", "echo", "ok").trim();
        return value.contains("ok");
    }

    private static String runAndCapture(String... command) {
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(15, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                LOGGER.warn("Command timed out: {}", String.join(" ", command));
                return "";
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            LOGGER.warn("Command failed ({}): {}", String.join(" ", command), e.getMessage());
            return "";
        }
    }

    private static void run(String... command) {
        runAndCapture(command);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
