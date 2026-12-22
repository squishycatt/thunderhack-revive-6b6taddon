package com.thunderhack.revive6b6t;

import net.fabricmc.loader.api.FabricLoader;
import thunder.hack.features.modules.Module;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

final class AddonData {
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("thunderhack-revive-6b6t");

    private AddonData() {}

    static String server() {
        if (Module.mc.isLocalServer()) return "singleplayer";
        if (Module.mc.getConnection() != null && Module.mc.getConnection().getServerData() != null) {
            String ip = Module.mc.getConnection().getServerData().ip;
            if (ip != null && !ip.isBlank()) return safe(ip);
        }
        return "unknown-server";
    }

    static String dimension() {
        return Module.mc.level == null ? "unknown" : safe(Module.mc.level.dimension().identifier().toString());
    }

    static String safe(String value) {
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    static String field(String value) {
        return value.replace("\\", "\\\\").replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }

    static Path file(String name) {
        return ROOT.resolve(server()).resolve(name);
    }

    static synchronized boolean appendUnique(String name, String id, String line) {
        Path path = file(name);
        try {
            Files.createDirectories(path.getParent());
            if (Files.exists(path)) {
                for (String existing : Files.readAllLines(path, StandardCharsets.UTF_8))
                    if (existing.startsWith(id + "\t")) return false;
            }
            Files.writeString(path, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    static synchronized void append(String name, String line) {
        Path path = file(name);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }

    static synchronized void appendLimited(String name, String line, int limit) {
        Path path = file(name);
        try {
            Files.createDirectories(path.getParent());
            List<String> entries = Files.exists(path) ? Files.readAllLines(path, StandardCharsets.UTF_8) : new ArrayList<>();
            entries.add(line);
            if (entries.size() > limit) entries = new ArrayList<>(entries.subList(entries.size() - limit, entries.size()));
            Files.write(path, entries, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ignored) {
        }
    }
}
