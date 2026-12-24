package com.blackclient.launcher.runtime;

import com.blackclient.authentication.Account;
import com.blackclient.authentication.AccountType;
import com.blackclient.config.BlackClientConfig;
import com.blackclient.config.PerformanceProfile;
import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Assembles the Java command line and launches Minecraft Fabric with Black Client JVM tuning.
 */
public class GameProcessLauncher {
    public Process launch(
            BlackClientConfig config,
            Account account,
            MinecraftInstaller.InstalledVersion installed,
            Consumer<String> logConsumer,
            Consumer<Integer> onExit
    ) throws IOException {
        Path gameDir = Path.of(config.gameDirectory);
        PerformanceProfile perf = PerformanceProfile.fromName(config.performanceProfile);

        List<String> cmd = new ArrayList<>();
        cmd.add(config.javaExecutable != null && !config.javaExecutable.isBlank()
                ? config.javaExecutable
                : PlatformUtil.currentJavaExecutable());

        // Memory + performance JVM flags
        int memMb = Math.max(1024, config.allocatedMemoryMb);
        cmd.add("-Xms" + Math.min(1024, memMb) + "M");
        cmd.add("-Xmx" + memMb + "M");
        cmd.addAll(perf.jvmFlags);
        if (config.customJvmArgs != null && !config.customJvmArgs.isBlank()) {
            Arrays.stream(config.customJvmArgs.trim().split("\\s+"))
                    .filter(s -> !s.isBlank())
                    .forEach(cmd::add);
        }

        if (PlatformUtil.currentOs() == PlatformUtil.OsType.MACOS) {
            cmd.add("-XstartOnFirstThread");
        }
        cmd.add("-Djava.library.path=" + installed.nativesDir().toAbsolutePath());
        cmd.add("-Dblackclient.config.dir=" + PlatformUtil.blackClientDir().toAbsolutePath());

        // Classpath
        String cp = installed.classpath().stream()
                .map(p -> p.toAbsolutePath().toString())
                .collect(Collectors.joining(File.pathSeparator));
        cmd.add("-cp");
        cmd.add(cp);
        cmd.add(installed.mainClass());

        // Game arguments
        cmd.add("--username");
        cmd.add(account.username);
        cmd.add("--version");
        cmd.add(installed.profileId());
        cmd.add("--gameDir");
        cmd.add(gameDir.toAbsolutePath().toString());
        cmd.add("--assetsDir");
        cmd.add(gameDir.resolve("assets").toAbsolutePath().toString());
        cmd.add("--assetIndex");
        cmd.add(installed.assetIndexId());
        cmd.add("--uuid");
        cmd.add(account.formattedUuid());
        cmd.add("--accessToken");
        cmd.add(account.accessToken != null && !account.accessToken.isBlank() ? account.accessToken : "0");
        cmd.add("--userType");
        cmd.add(account.type == AccountType.MICROSOFT ? "msa" : "legacy");
        cmd.add("--versionType");
        cmd.add(BrandInfo.DISPLAY_NAME);
        cmd.add("--width");
        cmd.add(String.valueOf(Math.max(640, config.windowWidth)));
        cmd.add("--height");
        cmd.add(String.valueOf(Math.max(480, config.windowHeight)));
        if (config.fullscreen) {
            cmd.add("--fullscreen");
        }

        LoggerUtil.info("Launcher", "Spawning Minecraft: " + installed.profileId() + " (" + memMb + "MB, " + perf.displayName + ")");
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(gameDir.toFile());
        pb.redirectErrorStream(true);
        Process process = pb.start();

        Thread logThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logConsumer.accept(line);
                }
            } catch (IOException ex) {
                logConsumer.accept("[Black Client] Console stream ended: " + ex.getMessage());
            }
            int code = -1;
            try {
                code = process.waitFor();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            onExit.accept(code);
        }, "BlackClient-GameLogs");
        logThread.setDaemon(true);
        logThread.start();

        return process;
    }
}
