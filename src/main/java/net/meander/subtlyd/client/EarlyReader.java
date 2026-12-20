package net.meander.subtlyd.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class EarlyReader {
    private static final String SERVER_SAFE_MODE_KEY = "server_safe_mode:";
    private static boolean isInitialized = false;
    private static boolean isServerSafeMode = false;

    private EarlyReader() {

    }

    public static boolean serverSafeMode() {
        if (!isInitialized) {
            isInitialized = true;
            isServerSafeMode = readFromOptionsFile(SERVER_SAFE_MODE_KEY);
        }

        return isServerSafeMode;
    }

    private static boolean readFromOptionsFile(String optionKey) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            Path options = FabricLoader.getInstance().getGameDir().resolve("options.txt");

            if (Files.isRegularFile(options)) {
                try (Stream<String> lines = Files.lines(options, StandardCharsets.UTF_8)) {
                    return lines
                            .map(String::trim)
                            .filter(line -> line.startsWith(optionKey))
                            .map(line -> line.substring(optionKey.length()).trim())
                            .map(Boolean::parseBoolean)
                            .findFirst()
                            .orElse(false);
                } catch (IOException ignored) {
                    return false;
                }
            }
        }

        return false;
    }
}
